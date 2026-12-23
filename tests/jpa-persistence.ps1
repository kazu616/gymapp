param([string]$BaseUrl='http://127.0.0.1:18089')
$ErrorActionPreference='Stop'
if($BaseUrl -ne 'http://127.0.0.1:18089'){throw 'Use the isolated test API on port 18089.'}
Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body '{"username":"admin","password":"admin"}' -SessionVariable jpaSession|Out-Null
function Jpa-Api($Method,$Path,$Body=$null){
    $options=@{Uri="$BaseUrl/api$Path";Method=$Method;WebSession=$jpaSession;TimeoutSec=30;NoProxy=$true;DisableKeepAlive=$true}
    if($null -ne $Body){$options.ContentType='application/json';$options.Body=ConvertTo-Json -InputObject $Body -Compress}
    Invoke-RestMethod @options
}
$tag=[guid]::NewGuid().ToString('N').Substring(0,8)
$first=(Jpa-Api POST /catalog/service @{code="JA$tag";name='Dịch vụ JPA thứ nhất'}).id
$second=(Jpa-Api POST /catalog/service @{code="JB$tag";name='Dịch vụ JPA thứ hai'}).id
$plan=(Jpa-Api POST /catalog/plan @{code="JP$tag";name='Gói kiểm tra JPA';kind='MEMBERSHIP';duration_value=1;duration_unit='MONTH';access_windows='AM,PM';list_price_vnd=400000;service_ids="$first,$second"}).id
$loaded=Jpa-Api GET "/catalog/plan/$plan"
if($loaded.service_ids -ne "$first,$second" -or $loaded.access_windows -ne 'AM,PM'){throw 'Composite plan-service mapping or SET column failed'}
Jpa-Api PUT "/catalog/plan/$plan" @{service_ids=[string]$second}|Out-Null
if((Jpa-Api GET "/catalog/plan/$plan").service_ids -ne [string]$second){throw 'Updating plan-service composite keys failed'}
Jpa-Api PUT "/catalog/plan/$plan" @{is_active=$false}|Out-Null
if((Jpa-Api GET "/catalog/plan/$plan").is_active){throw 'Unused plan could not be deactivated'}
Jpa-Api PUT "/catalog/plan/$plan" @{is_active=$true}|Out-Null
'PASS ORM service/plan creation, MySQL SET and composite plan-service relation updates.'

try {
    Jpa-Api POST /catalog/cost @{period_month='2099-01-01';electricity_kwh='123.456';electricity_rate_vnd='2300.50';water_m3='18.250';water_rate_vnd='10000.00';payroll_vnd=12000000;other_operating_vnd=250000}|Out-Null
    $cost=Jpa-Api GET /catalog/cost/2099-01-01
    if([decimal]$cost.electricity_kwh -ne 123.456 -or [decimal]$cost.electricity_rate_vnd -ne 2300.50){throw 'Composite cost key or decimal precision failed'}
    Jpa-Api PUT /catalog/cost/2099-01-01 @{water_m3='19.125'}|Out-Null
    if([decimal](Jpa-Api GET /catalog/cost/2099-01-01).water_m3 -ne 19.125){throw 'Composite cost update failed'}
} finally {Jpa-Api DELETE /catalog/cost/2099-01-01|Out-Null}
'PASS ORM branch/month composite key, decimal precision, update and deletion.'

$equipment=(Jpa-Api POST /catalog/equipment @{asset_code="JE$tag";name='Máy kiểm tra JPA';status='ACTIVE';unit_price_vnd=15000000;purchased_on='2026-01-01'}).id
$repair=(Jpa-Api POST /catalog/repair @{equipment_id=$equipment;started_at='2099-02-01T08:00'}).id
if((Jpa-Api GET "/catalog/equipment/$equipment").status -ne 'IN_REPAIR'){throw 'Repair did not update its equipment'}
Jpa-Api PUT "/catalog/repair/$repair" @{finished_at='2099-02-01T09:00';cost_vnd=750000}|Out-Null
if((Jpa-Api GET "/catalog/equipment/$equipment").status -ne 'ACTIVE'){throw 'Repair completion failed'}
'PASS ORM equipment-repair foreign key, date/time mapping and multi-entity status update.'

$member=(Jpa-Api POST /catalog/member @{full_name='Lê Minh Anh';phone_e164=('094'+(Get-Random -Minimum 1000000 -Maximum 9999999))}).id
$pending=Jpa-Api POST /memberships @{member_id=$member;plan_id=$plan;payment_method='CASH';request_key=[guid]::NewGuid().ToString()}
Add-Type -AssemblyName System.Net.Http
$handler=[Net.Http.HttpClientHandler]::new();$handler.UseProxy=$false;$client=[Net.Http.HttpClient]::new($handler)
try {
    $cookie=$jpaSession.Cookies.GetCookieHeader([Uri]$BaseUrl)
    $client.DefaultRequestHeaders.Add('Cookie',$cookie)
    $uri="$BaseUrl/api/payments/$($pending.id)/confirm"
    $a=$client.PostAsync($uri,[Net.Http.StringContent]::new('{}',[Text.Encoding]::UTF8,'application/json'))
    $b=$client.PostAsync($uri,[Net.Http.StringContent]::new('{}',[Text.Encoding]::UTF8,'application/json'))
    $ra=$a.GetAwaiter().GetResult();$rb=$b.GetAwaiter().GetResult()
    if([int]$ra.StatusCode -ne 200 -or [int]$rb.StatusCode -ne 200){throw 'Concurrent confirmation failed'}
    $firstPaid=$ra.Content.ReadAsStringAsync().GetAwaiter().GetResult()|ConvertFrom-Json
    $secondPaid=$rb.Content.ReadAsStringAsync().GetAwaiter().GetResult()|ConvertFrom-Json
    if($firstPaid.membership_id -ne $secondPaid.membership_id -or (Jpa-Api GET "/catalog/member/$member").membership_history.Count -ne 1){throw 'Concurrent confirmation issued two memberships'}
} finally {$client.Dispose();$handler.Dispose()}
'PASS concurrent JPA confirmations use a pessimistic branch lock and issue exactly one membership.'
$blocked=Invoke-WebRequest -NoProxy -DisableKeepAlive "$BaseUrl/api/catalog/plan/$plan" -WebSession $jpaSession -Method Put -ContentType application/json -Body '{"is_active":false}' -SkipHttpErrorCheck
if($blocked.StatusCode -ne 409 -or !(Jpa-Api GET "/catalog/plan/$plan").is_active){throw 'Plan with an active member was deactivated'}
$serviceBlocked=Invoke-WebRequest -NoProxy -DisableKeepAlive "$BaseUrl/api/catalog/service/$second" -WebSession $jpaSession -Method Delete -SkipHttpErrorCheck
if($serviceBlocked.StatusCode -ne 409){throw 'Service in active plan was deactivated'}
'PASS JPA active-member and active-service guards retain existing plan rules.'

$raceMember=(Jpa-Api POST /catalog/member @{full_name='Trần Khánh An';phone_e164=('094'+(Get-Random -Minimum 1000000 -Maximum 9999999))}).id
$raceOrder=Jpa-Api POST /memberships @{member_id=$raceMember;plan_id=$plan;payment_method='CASH';request_key=[guid]::NewGuid().ToString()}
$raceHandler=[Net.Http.HttpClientHandler]::new();$raceHandler.UseProxy=$false;$raceClient=[Net.Http.HttpClient]::new($raceHandler)
try {
    Jpa-Api PUT "/catalog/plan/$plan" @{list_price_vnd=401000}|Out-Null
    $raceClient.DefaultRequestHeaders.Add('Cookie',$jpaSession.Cookies.GetCookieHeader([Uri]$BaseUrl))
    $confirm=$raceClient.PostAsync("$BaseUrl/api/payments/$($raceOrder.id)/confirm",[Net.Http.StringContent]::new('{}',[Text.Encoding]::UTF8,'application/json'))
    $cancel=$raceClient.PostAsync("$BaseUrl/api/payments/$($raceOrder.id)/cancel",[Net.Http.StringContent]::new('{}',[Text.Encoding]::UTF8,'application/json'))
    $confirmResponse=$confirm.GetAwaiter().GetResult();$cancelResponse=$cancel.GetAwaiter().GetResult()
    $final=Jpa-Api GET "/payments/$($raceOrder.id)"
    if([int]$cancelResponse.StatusCode -ne 200){throw 'Concurrent cancellation failed'}
    if([int]$confirmResponse.StatusCode -eq 200){
        $confirmed=$confirmResponse.Content.ReadAsStringAsync().GetAwaiter().GetResult()|ConvertFrom-Json
        if($confirmed.status -ne 'REQUIRES_REVIEW' -or $final.status -ne 'REQUIRES_REVIEW'){throw 'Confirmed receipt disappeared during cancellation'}
    } elseif([int]$confirmResponse.StatusCode -ne 409 -or $final.status -ne 'CANCELLED'){throw 'Unexpected confirmation/cancellation race state'}
    if((Jpa-Api GET "/catalog/member/$raceMember").membership_history.Count){throw 'Failed/cancelled confirmation created a membership'}
} finally {Jpa-Api PUT "/catalog/plan/$plan" @{list_price_vnd=400000}|Out-Null;$raceClient.Dispose();$raceHandler.Dispose()}
'PASS confirmation/cancellation race retains review state after failed entitlement and never grants a partial membership.'
