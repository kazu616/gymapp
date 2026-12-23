param([string]$BaseUrl='http://127.0.0.1:18089')
$ErrorActionPreference='Stop'
if($BaseUrl -ne 'http://127.0.0.1:18089'){throw 'Use the isolated test API on port 18089.'}
function Login($Username,$Password) {
    $user=Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body (ConvertTo-Json @{username=$Username;password=$Password}) -SessionVariable loginSession -TimeoutSec 30
    @{User=$user;Session=$loginSession}
}
function Api($Login,$Method,$Path,$Body=$null,$Expected=200) {
    $options=@{Uri="$BaseUrl/api$Path";Method=$Method;WebSession=$Login.Session;SkipHttpErrorCheck=$true;TimeoutSec=30;NoProxy=$true;DisableKeepAlive=$true}
    if($null -ne $Body){$options.ContentType='application/json';$options.Body=ConvertTo-Json $Body -Depth 10 -Compress}
    $response=Invoke-WebRequest @options
    if($response.StatusCode -ne $Expected){throw "$Method $Path expected $Expected got $($response.StatusCode): $($response.Content)"}
    if($Expected -eq 200){$response.Content|ConvertFrom-Json}
}
function All-Members($Login) {
    for($offset=0;$offset -le 100000;$offset+=100) {
        $page=@(Api $Login GET "/catalog/member?offset=$offset")
        $page|Write-Output
        if($page.Count -lt 100){return}
    }
    throw 'Pagination did not end'
}
$admin=Login admin admin
$pt=Login demo-pt1 123456
$otherPt=Login demo-pt2 123456
$desk=Login demo-desk1 123456
$students=@(All-Members $pt)
if($students.Count -ne 500 -or @($students|Where-Object {$_.coach_staff_id -ne $pt.User.id}).Count){throw 'PT saw students belonging to another coach'}
$otherStudent=@(Api $otherPt GET /catalog/member)[0]
Api $pt GET "/catalog/member/$($otherStudent.id)" $null 404
$detail=Api $pt GET "/catalog/member/$($students[0].id)"
foreach($forbiddenField in @('membership_history','package_value_vnd','current_plan_price_vnd','can_buy','can_renew','can_upgrade','access_code')) {
    if($detail.PSObject.Properties.Name -contains $forbiddenField -or $students[0].PSObject.Properties.Name -contains $forbiddenField){throw "PT received unnecessary financial/action data: $forbiddenField"}
}
if(!$detail.plan_services.Count){throw 'Assigned student is missing package services'}
$filter=[Uri]::EscapeDataString((ConvertTo-Json -Compress -InputObject @(@{field='coach_staff_id';operator='eq';value=[string]$otherPt.User.id})))
if(@(Api $pt GET "/catalog/member?filters=$filter").Count){throw 'Coach filter escaped assigned students'}
foreach($resource in @('attendance','day-pass','membership','staff','equipment','repair','cost','tenant','branch','license')) {Api $pt GET "/catalog/$resource" $null 403}
foreach($path in @('/payments','/day-passes/offer','/reports/month?month=2026-12','/reports/equipment')) {Api $pt GET $path $null 403}
Api $pt POST /attendance/scan @{code=[string]$students[0].id} 403
Api $pt POST /memberships @{member_id=$students[0].id;plan_id=$detail.plan_id;payment_method='CASH'} 403
Api $pt PUT "/catalog/member/$($students[0].id)" @{full_name='Không được sửa'} 403
$plan=Api $pt GET "/catalog/plan/$($detail.plan_id)"
if(!$plan.services.Count){throw 'PT cannot inspect services included in a plan'}
'PASS PT sees only 500 assigned students and package services; other students, financial history, sales and management APIs are blocked.'

foreach($person in @($pt,$desk)) {
    $before=Api $person GET '/me/attendance?staff_id=999999'
    if($before.access_code -ne "NV$($person.User.id)" -or $before.PSObject.Properties.Name -contains 'password_hash'){throw 'Personal attendance identity/profile is incorrect'}
    try {
        $clock=Api $person POST /me/attendance/scan @{staff_id=$otherPt.User.id;code="NV$($otherPt.User.id)"}
        if($clock.action -eq 'IGNORED'){Start-Sleep -Milliseconds 1100;$clock=Api $person POST /me/attendance/scan @{}}
        $record=Api $admin GET "/catalog/attendance/$($clock.id)"
        if($record.staff_id -ne $person.User.id -or $record.nfc_uid -ne "NV$($person.User.id)"){throw 'Personal clock accepted another staff identity'}
        $during=Api $person GET /me/attendance
        if($during.checked_in -eq $before.checked_in){throw 'Clock did not toggle personal attendance'}
        Api $person GET /catalog/attendance $null 403
    } finally {
        $current=Api $person GET /me/attendance
        if($current.checked_in -ne $before.checked_in){Start-Sleep -Milliseconds 1100;Api $person POST /me/attendance/scan @{}|Out-Null}
    }
}
'PASS PT and attendant can clock and view their own attendance; supplied staff IDs cannot clock someone else.'
if(@(Api $desk GET /catalog/member).Count -ne 100){throw 'Attendant lost member access'}
Api $desk GET /payments|Out-Null
Api $desk GET /day-passes/offer|Out-Null
foreach($resource in @('staff','equipment','repair','cost','license','tenant')){Api $desk GET "/catalog/$resource" $null 403}
Api $desk GET '/reports/month?month=2026-12' $null 403
Api $admin GET /catalog/attendance|Out-Null
'PASS attendant retains front-desk operations; management reports and HR/cost catalogs remain manager-only.'
