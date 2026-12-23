param([string]$BaseUrl='http://127.0.0.1:18089')
$ErrorActionPreference='Stop'
if($BaseUrl -ne 'http://127.0.0.1:18089'){throw 'Run against the isolated test project on port 18089.'}
Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body '{"username":"admin","password":"admin"}' -SessionVariable session | Out-Null
function Access-Api($Method,$Path,$Body=$null,$Expected=200) {
    $options=@{Uri="$BaseUrl/api$Path";Method=$Method;WebSession=$session;SkipHttpErrorCheck=$true;TimeoutSec=20}
    if($null -ne $Body){$options.ContentType='application/json';$options.Body=ConvertTo-Json -InputObject $Body -Compress}
    $response=Invoke-WebRequest -NoProxy -DisableKeepAlive @options
    if($response.StatusCode -ne $Expected){throw "$Method $Path expected $Expected got $($response.StatusCode): $($response.Content)"}
    if($Expected -eq 200){$response.Content|ConvertFrom-Json}
}
function New-DayRequest {
    @{phone=('093'+(Get-Random -Minimum 1000000 -Maximum 9999999));payment_method='CASH';request_key=[guid]::NewGuid().ToString()}
}
function Issue-Day($Request) {
    $pending=Access-Api POST /day-passes $Request
    if($pending.status -ne 'PENDING' -or $pending.access_code){throw 'Day code released before payment'}
    $paid=Access-Api POST "/payments/$($pending.id)/confirm" @{}
    if($paid.status -ne 'SUCCEEDED' -or $paid.access_code -notmatch '^GN1-\d+$'){throw 'No guest identity after confirmation'}
    return $paid
}
$originalBranch=Access-Api GET /catalog/branch/1
$originalTopMember=(Access-Api GET /catalog/member)[0].id
$restore=@{opens_at=$originalBranch.opens_at;closes_at=$originalBranch.closes_at;bank_name=$originalBranch.bank_name;bank_account_no=$originalBranch.bank_account_no;bank_account_holder=$originalBranch.bank_account_holder}
try {
    Access-Api PUT /catalog/branch/1 @{opens_at='00:00';closes_at='23:59';bank_name='VCB';bank_account_no='0000000000000';bank_account_holder='TAI KHOAN KIEM THU'}|Out-Null
    $offer=Access-Api GET /day-passes/offer
    if(!$offer.plan_id -or !$offer.visit_on -or !$offer.amount_vnd){throw 'Day offer missing automatic data'}
    Access-Api POST /day-passes @{payment_method='CASH';request_key=[guid]::NewGuid().ToString()} 400
    $request1=New-DayRequest;$request2=New-DayRequest
    $pending1=Access-Api POST /day-passes $request1
    if($pending1.access_code){throw 'Pending checkout exposed access code'}
    $second=Issue-Day $request2
    $first=Access-Api POST "/payments/$($pending1.id)/confirm" @{}
    if($first.status -ne 'SUCCEEDED' -or $first.access_code -eq $second.access_code){throw 'Pending or unused paid code was reused'}
    if((Access-Api POST /day-passes $request1).id -ne $first.id){throw 'Request replay created another bill'}
    if((Access-Api POST "/payments/$($first.id)/confirm" @{}).day_pass_id -ne $first.day_pass_id){throw 'Confirmation duplicated a bill'}
    'PASS phone-only day checkout, automatic plan/date/code, no grant before payment, pending reservations and pool growth.'

    $entry=Access-Api POST /attendance/scan @{code=$first.access_code}
    if($entry.action -ne 'CHECK_IN'){throw 'Guest entry failed'}
    $third=Issue-Day (New-DayRequest)
    if($third.access_code -in @($first.access_code,$second.access_code)){throw 'An occupied code was reused'}
    Start-Sleep -Milliseconds 1100
    $exit=Access-Api POST /attendance/scan @{code=$first.access_code}
    if($exit.action -ne 'CHECK_OUT' -or $exit.id -ne $entry.id){throw 'Guest exit failed'}
    $fourth=Issue-Day (New-DayRequest)
    if($fourth.access_code -ne $first.access_code -or $fourth.day_pass_id -eq $first.day_pass_id){throw 'Released code did not retain separate bill history'}
    $newEntry=Access-Api POST /attendance/scan @{code=$fourth.access_code}
    if($newEntry.action -ne 'CHECK_IN' -or $newEntry.id -eq $entry.id){throw 'Immediate reuse was incorrectly debounced or overwrote history'}
    Start-Sleep -Milliseconds 1100
    Access-Api POST /attendance/scan @{code=$fourth.access_code}|Out-Null
    Start-Sleep -Milliseconds 1100
    Access-Api POST /attendance/scan @{code=$fourth.access_code} 409
    $oldVisit=Access-Api GET "/catalog/attendance/$($entry.id)"
    $newVisit=Access-Api GET "/catalog/attendance/$($newEntry.id)"
    if($oldVisit.day_pass_id -ne $first.day_pass_id -or $newVisit.day_pass_id -ne $fourth.day_pass_id){throw 'Code reuse altered attendance history'}
    'PASS no reuse while checked in, reuse after checkout in the same day, one entry/exit per bill and independent history.'

    $cash=New-DayRequest
    $cash.plan_id=999999;$cash.visit_on='2000-01-01';$cash.nfc_uid='1'
    $automatic=Issue-Day $cash
    $bill=Access-Api GET "/catalog/day-pass/$($automatic.day_pass_id)"
    if($bill.plan_id -ne $offer.plan_id -or ([DateTime]$bill.visit_on).Date -ne ([DateTime]$offer.visit_on).Date){throw 'Caller overrode default plan or date'}
    $transfer=New-DayRequest;$transfer.payment_method='TRANSFER'
    $transferOrder=Access-Api POST /day-passes $transfer
    if(!$transferOrder.bank_qr -or $transferOrder.access_code){throw 'Bank QR was confused with entrance QR'}
    $paidTransfer=Access-Api POST "/payments/$($transferOrder.id)/confirm" @{}
    if(!$paidTransfer.access_code){throw 'Transfer did not issue entrance code after manual confirmation'}

    $cancel=Access-Api POST /day-passes (New-DayRequest)
    Access-Api POST "/payments/$($cancel.id)/cancel" @{}|Out-Null
    Access-Api POST "/payments/$($cancel.id)/confirm" @{} 409
    if((Access-Api GET /catalog/member)[0].id -ne $originalTopMember){throw 'Guest identities polluted the main member table'}
    'PASS caller cannot choose code/plan/date, transfer and cash issue only after confirmation, cancelled orders blocked and no fake members in main table.'

    $member=Access-Api GET /catalog/member/1
    if($member.access_code -ne '1' -or $member.PSObject.Properties.Name -contains 'nfc_uid'){throw 'Member code is not the member ID'}
    $checkIn=Access-Api POST /attendance/scan @{code='1'}
    if($checkIn.action -ne 'CHECK_IN'){throw 'Member ID entry failed'}
    Start-Sleep -Milliseconds 1100
    $checkOut=Access-Api POST /attendance/scan @{code='0001'}
    if($checkOut.action -ne 'CHECK_OUT' -or $checkOut.id -ne $checkIn.id){throw 'Member code normalization failed'}
    Access-Api POST /attendance/scan @{code='HV0001'} 404
    $staff=(Access-Api GET /catalog/staff|Where-Object role -eq PT|Select-Object -First 1)
    if($staff.access_code -ne "NV$($staff.id)"){throw 'Staff code missing'}
    if((Access-Api POST /attendance/scan @{code=$staff.access_code}).action -ne 'CHECK_IN'){throw 'Staff entry failed'}
    Start-Sleep -Milliseconds 1100
    if((Access-Api POST /attendance/scan @{code=$staff.access_code}).action -ne 'CHECK_OUT'){throw 'Staff exit failed'}
    Access-Api POST /attendance/scan @{code='GN999-000001'} 404
    'PASS member ID and staff ID codes for entry/exit, leading-zero normalization, physical UID removed and branch-scoped guest codes.'
} finally {Access-Api PUT /catalog/branch/1 $restore|Out-Null}
