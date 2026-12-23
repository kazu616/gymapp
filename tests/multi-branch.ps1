param([string]$BaseUrl='http://127.0.0.1:18089')
$ErrorActionPreference='Stop'
function Login($Username,$Password) {
    $user=Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body (ConvertTo-Json @{username=$Username;password=$Password}) -SessionVariable loginSession -TimeoutSec 30
    @{User=$user;Session=$loginSession}
}
function Read-Api($Session,$Path,$Expected=200) {
    $response=Invoke-WebRequest -NoProxy -DisableKeepAlive "$BaseUrl/api$Path" -WebSession $Session -SkipHttpErrorCheck -TimeoutSec 30
    if($response.StatusCode -ne $Expected){throw "$Path expected $Expected got $($response.StatusCode): $($response.Content)"}
    if($Expected -eq 200){$response.Content|ConvertFrom-Json}
}
function All-Rows($Session,$Resource) {
    for($offset=0;$offset -le 100000;$offset+=100) {
        $page=@(Read-Api $Session "/catalog/${Resource}?offset=$offset")
        $page|Write-Output
        if($page.Count -lt 100){return}
    }
    throw 'Pagination did not end'
}
$platform=Login platform 123456
$branches=@(Read-Api $platform.Session /catalog/branch)
$demo=@($branches|Where-Object {$_.code -in @('DEMO01','DEMO02','DEMO03')}|Sort-Object code)
if($demo.Count -ne 3 -or @($demo.tenant_id|Select-Object -Unique).Count -ne 1){throw 'Expected three branches owned by one tenant'}
$accounts=@('admin','admin-b2','admin-b3')
$sessions=@();$firstMembers=@();$reports=@()
$month=(Get-Date).AddMonths(-1).ToString('yyyy-MM')
for($i=0;$i -lt 3;$i++) {
    $login=Login $accounts[$i] admin
    $sessions+=,$login.Session
    if($login.User.branchId -ne $demo[$i].id){throw 'Manager account belongs to the wrong branch'}
    $members=@(All-Rows $login.Session member)
    if($members.Count -lt 2000 -or @($members|Where-Object {$_.branch_id -ne $demo[$i].id}).Count){throw 'Member data leaked across branches'}
    $firstMembers+=,$members[0]
    foreach($resource in @('staff','plan','service','equipment','repair','cost','license')) {
        $rows=@(All-Rows $login.Session $resource)
        if(!$rows.Count -or @($rows|Where-Object {$_.branch_id -ne $demo[$i].id}).Count){throw "Missing or cross-branch data in $resource"}
    }
    $staff=@(All-Rows $login.Session staff)
    if(@($staff|Where-Object {$_.role -eq 'PT' -and $_.gender -eq 'FEMALE'}).Count -ne 2 -or @($staff|Where-Object {$_.role -eq 'PT' -and $_.gender -eq 'MALE'}).Count -ne 2){throw 'Incorrect PT allocation'}
    $reports+=,(Read-Api $login.Session "/reports/month?month=$month")
    "PASS $($demo[$i].code): $($members.Count) members, independent staff/plans/services/equipment/costs/licenses and report."
}
for($i=0;$i -lt 3;$i++) {
    $other=($i+1)%3
    Read-Api $sessions[$i] "/catalog/member/$($firstMembers[$other].id)" 404
    Read-Api $sessions[$i] "/catalog/branch/$($demo[$other].id)" 403
    $filters=[Uri]::EscapeDataString((ConvertTo-Json -Compress -InputObject @(@{field='branch_id';operator='eq';value=[string]$demo[$other].id})))
    if(@(Read-Api $sessions[$i] "/catalog/member?filters=$filters").Count){throw 'Filter bypassed branch scope'}
}
if(@($reports.electricity_vnd|Select-Object -Unique).Count -ne 3 -or @($reports.revenue_vnd|Select-Object -Unique).Count -ne 3){throw 'Branches should have different demo reports'}
'PASS direct IDs and filters cannot read another branch; monthly revenue and costs differ by branch.'
