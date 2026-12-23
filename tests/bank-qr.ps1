param([string]$BaseUrl='http://127.0.0.1:18089')
# This integration check creates demo members and payments. Use the isolated test project.
$ErrorActionPreference='Stop'
if($BaseUrl -notmatch '^http://127\.0\.0\.1:18089$'){throw 'Use the isolated test API on port 18089.'}
Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body '{"username":"admin","password":"admin"}' -SessionVariable testSession | Out-Null
function Qr-Api($Method,$Path,$Body=$null,$Expected=200) {
    $options=@{Uri="$BaseUrl/api$Path";Method=$Method;WebSession=$testSession;SkipHttpErrorCheck=$true;TimeoutSec=20}
    if($null -ne $Body){$options.ContentType='application/json';$options.Body=ConvertTo-Json -InputObject $Body -Depth 8 -Compress}
    $response=Invoke-WebRequest -NoProxy -DisableKeepAlive @options
    if($response.StatusCode -ne $Expected){throw "$Method $Path expected $Expected got $($response.StatusCode): $($response.Content)"}
    if($Expected -eq 200){$response.Content|ConvertFrom-Json}
}
function New-QrMember {
    $tag=Get-Random -Minimum 1000000 -Maximum 9999999
    (Qr-Api POST /catalog/member @{full_name='Nguyễn Thùy Dương';phone_e164="+8493$tag";nfc_uid="QR$tag"}).id
}
function Read-Tlv([string]$Data) {
    $parts=@{};$cursor=0
    while($cursor -lt $Data.Length){
        $tag=$Data.Substring($cursor,2);$length=[int]::Parse($Data.Substring($cursor+2,2));$cursor+=4
        $parts[$tag]=$Data.Substring($cursor,$length);$cursor+=$length
    }
    if($cursor -ne $Data.Length){throw 'Invalid TLV boundary'}
    return $parts
}
function Check-Qr($Order,$Bin,$Account) {
    if($Order.provider -ne 'BANK_QR' -or $Order.status -ne 'PENDING' -or $Order.checkout_url){throw 'Not a manual QR checkout'}
    $payload=$Order.bank_qr.payload
    $crc=65535
    foreach($octet in [Text.Encoding]::ASCII.GetBytes($payload.Substring(0,$payload.Length-4))){
        $crc=$crc -bxor ([int]$octet -shl 8)
        for($i=0;$i -lt 8;$i++){
            if($crc -band 32768){$crc=($crc -shl 1) -bxor 4129}else{$crc=$crc -shl 1}
            $crc=$crc -band 65535
        }
    }
    if($crc.ToString('X4') -ne $payload.Substring($payload.Length-4)){throw 'Wrong QR CRC'}
    $tlv=Read-Tlv $payload;$merchant=Read-Tlv $tlv['38'];$recipient=Read-Tlv $merchant['01'];$memo=Read-Tlv $tlv['62']
    if($merchant['00'] -ne 'A000000727' -or $merchant['02'] -ne 'QRIBFTTA' -or $recipient['00'] -ne $Bin -or $recipient['01'] -ne $Account){throw 'Wrong QR recipient'}
    if($tlv['53'] -ne '704' -or [decimal]$tlv['54'] -ne $Order.amount_vnd -or $memo['08'] -ne "GYM$($Order.id)"){throw 'Wrong QR amount or content'}
}
$branch=Qr-Api GET /catalog/branch/1
$restore=@{bank_name=$branch.bank_name;bank_account_no=$branch.bank_account_no;bank_account_holder=$branch.bank_account_holder}
$banks=Qr-Api GET /banks
if(!($banks|Where-Object {$_.code -eq 'VCB' -and $_.bin -eq '970436'})){throw 'Missing bank catalog'}
$plans=Qr-Api GET /catalog/plan
$low=($plans|Where-Object code -eq GT1).id
$higher=($plans|Where-Object code -eq GT2).id
$day=($plans|Where-Object kind -eq DAY_PASS).id
try {
    Qr-Api PUT /catalog/branch/1 @{bank_name=$null;bank_account_no=$null;bank_account_holder=$null}|Out-Null
    $member=New-QrMember
    $request=@{plan_id=$low;member_id=$member;payment_method='TRANSFER';request_key=[guid]::NewGuid().ToString()}
    Qr-Api POST /memberships $request 409
    Qr-Api PUT /catalog/branch/1 @{bank_name='VCB';bank_account_no='0000000000000';bank_account_holder='TAI KHOAN KIEM THU'}|Out-Null
    $order=Qr-Api POST /memberships $request
    Check-Qr $order '970436' '0000000000000'
    if((Qr-Api GET "/catalog/member/$member").membership_history.Count){throw 'QR display activated membership'}
    if((Qr-Api GET "/payments/$($order.id)").status -ne 'PENDING'){throw 'Payment automatically confirmed'}
    if((Qr-Api POST /memberships $request).id -ne $order.id){throw 'Duplicate request created another order'}
    $request.request_key=[guid]::NewGuid().ToString()
    if((Qr-Api POST /memberships $request).id -ne $order.id){throw 'Pending order not resumed'}
    Qr-Api PUT /catalog/branch/1 @{bank_name='BIDV';bank_account_no='1111111111111';bank_account_holder='TAI KHOAN KIEM THU'}|Out-Null
    Check-Qr (Qr-Api GET "/payments/$($order.id)") '970436' '0000000000000'
    'PASS missing bank config, QR recipient/amount/content/CRC, pending-only display, idempotent create and recipient snapshot.'

    $anonymous=Invoke-WebRequest -NoProxy -DisableKeepAlive "$BaseUrl/api/payments/$($order.id)/confirm" -Method Post -ContentType application/json -Body '{}' -SkipHttpErrorCheck
    if($anonymous.StatusCode -ne 401){throw 'Anonymous confirmation accepted'}
    Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body '{"username":"demo-pt1","password":"123456"}' -SessionVariable ptSession | Out-Null
    $denied=Invoke-WebRequest -NoProxy -DisableKeepAlive "$BaseUrl/api/payments/$($order.id)/confirm" -Method Post -ContentType application/json -Body '{}' -WebSession $ptSession -SkipHttpErrorCheck
    if($denied.StatusCode -ne 403){throw 'PT confirmed payment'}
    $paid=Qr-Api POST "/payments/$($order.id)/confirm" @{}
    if($paid.status -ne 'SUCCEEDED' -or !$paid.membership_id){throw 'Manual confirmation failed'}
    $again=Qr-Api POST "/payments/$($order.id)/confirm" @{}
    if($again.membership_id -ne $paid.membership_id -or (Qr-Api GET "/catalog/member/$member").membership_history.Count -ne 1){throw 'Confirmation duplicated membership'}
    'PASS authenticated manual confirmation, role check and exactly one membership.'

    $renewal=Qr-Api POST /memberships @{plan_id=$low;member_id=$member;renewed_from_id=$paid.membership_id;payment_method='TRANSFER';request_key=[guid]::NewGuid().ToString()}
    $renewed=Qr-Api POST "/payments/$($renewal.id)/confirm" @{}
    if($renewed.status -ne 'SUCCEEDED' -or (Qr-Api GET "/catalog/member/$member").membership_history.Count -ne 2){throw 'Renewal failed'}

    $member2=New-QrMember
    $cash=Qr-Api POST /memberships @{plan_id=$low;member_id=$member2;payment_method='CASH';request_key=[guid]::NewGuid().ToString()}
    $cashPaid=Qr-Api POST "/payments/$($cash.id)/confirm-cash" @{}
    if($cashPaid.status -ne 'SUCCEEDED'){throw 'Cash no longer works'}
    $upgrade=Qr-Api POST /memberships/upgrade @{plan_id=$higher;member_id=$member2;upgraded_from_id=$cashPaid.membership_id;payment_method='TRANSFER';request_key=[guid]::NewGuid().ToString()}
    $before=Qr-Api GET "/catalog/member/$member2"
    if($before.membership_history[0].superseded_at){throw 'Upgrade ended old package before confirmation'}
    if($upgrade.credit_amount_vnd -ne $cash.amount_vnd){throw 'Upgrade credit changed'}
    $upgraded=Qr-Api POST "/payments/$($upgrade.id)/confirm" @{}
    if($upgraded.status -ne 'SUCCEEDED'){throw 'Upgrade failed'}
    'PASS cash confirmation, QR renewal and upgrade credit after confirmation only.'

    $pass=Qr-Api POST /day-passes @{phone=('093'+(Get-Random -Minimum 1000000 -Maximum 9999999));payment_method='TRANSFER';request_key=[guid]::NewGuid().ToString()}
    $passPaid=Qr-Api POST "/payments/$($pass.id)/confirm" @{}
    if($passPaid.status -ne 'SUCCEEDED' -or !$passPaid.day_pass_id){throw 'Day pass failed'}
    $member3=New-QrMember
    $cancel=Qr-Api POST /memberships @{plan_id=$low;member_id=$member3;payment_method='TRANSFER';request_key=[guid]::NewGuid().ToString()}
    Qr-Api POST "/payments/$($cancel.id)/cancel" @{} | Out-Null
    Qr-Api POST "/payments/$($cancel.id)/confirm" @{} 409
    if((Qr-Api GET "/catalog/member/$member3").membership_history.Count){throw 'Cancelled order granted package'}
    Qr-Api POST /memberships @{plan_id=$low;member_id=$member3;payment_method='CARD';request_key=[guid]::NewGuid().ToString()} 400
    Qr-Api GET /payments/vnpay/ipn  $null 404
    $legacy=Qr-Api GET /payments/1
    if($legacy.provider -eq 'VNPAY'){Qr-Api POST /payments/1/confirm @{} 409}
    $member4=New-QrMember
    $review=Qr-Api POST /memberships @{plan_id=$low;member_id=$member4;payment_method='TRANSFER';request_key=[guid]::NewGuid().ToString()}
    $oldPrice=($plans|Where-Object id -eq $low).list_price_vnd
    try {
        Qr-Api PUT "/catalog/plan/$low" @{list_price_vnd=([decimal]$oldPrice+1000)}|Out-Null
        if((Qr-Api POST "/payments/$($review.id)/confirm" @{}).status -ne 'REQUIRES_REVIEW'){throw 'Changed quote not preserved for review'}
        if((Qr-Api GET "/catalog/member/$member4").membership_history.Count){throw 'Review created partial membership'}
    } finally {Qr-Api PUT "/catalog/plan/$low" @{list_price_vnd=$oldPrice}|Out-Null}
    'PASS QR day pass, cancellation, card checkout blocked and old gateway disabled.'
    'PASS changed conditions after receipt confirmation preserve order for review without partial entitlement.'
} finally {
    Qr-Api PUT /catalog/branch/1 $restore | Out-Null
}
