param([string]$BaseUrl='http://127.0.0.1:18089')
$ErrorActionPreference='Stop'
Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body '{"username":"admin","password":"admin"}' -SessionVariable testSession -TimeoutSec 20 | Out-Null
function Read-Filtered($Resource,$Filters=@(),$Offset=0,$Expected=200) {
    $json=ConvertTo-Json -InputObject @($Filters) -Depth 8 -Compress
    $url="$BaseUrl/api/catalog/${Resource}?offset=$Offset&filters="+[Uri]::EscapeDataString($json)
    $response=Invoke-WebRequest -NoProxy -DisableKeepAlive $url -WebSession $testSession -SkipHttpErrorCheck -TimeoutSec 30
    if($response.StatusCode -ne $Expected){throw "Expected $Expected, received $($response.StatusCode): $($response.Content)"}
    if($Expected -eq 200){$response.Content | ConvertFrom-Json}
}
function All-Rows($Resource,$Filters=@()) {
    for($offset=0;$offset -le 100000;$offset+=100){
        $page=@(Read-Filtered $Resource $Filters $offset)
        $page | Write-Output
        if($page.Count -lt 100){return}
    }
    throw 'Pagination did not end'
}
function Filter($Field,$Operator,$Value='',$End='') { @{field=$Field;operator=$Operator;value=$Value;end=$End} }
function Plain-Text([string]$Text) {($Text.Normalize([Text.NormalizationForm]::FormD) -replace '\p{M}','').ToLowerInvariant().Replace('đ','d')}
function Same-Ids($Actual,$Expected,$Label) {
    $actualIds=(@($Actual)|ForEach-Object id|Sort-Object) -join ','
    $expectedIds=(@($Expected)|ForEach-Object id|Sort-Object) -join ','
    if($actualIds -ne $expectedIds){throw "Mismatched filter results: $Label"}
    "PASS $Label ($(@($Actual).Count) rows)"
}
$all=@(All-Rows member)
if($all.Count -lt 1000){throw 'This check requires the full demo dataset'}
$last=$all[-1]
Same-Ids @(All-Rows member @((Filter id eq ([string]$last.id)))) @($last) 'ID beyond first page'
$sample=$all|Where-Object plan_name|Select-Object -First 1
Same-Ids @(All-Rows member @((Filter plan_name eq $sample.plan_name))) @($all|Where-Object plan_name -eq $sample.plan_name) 'Plan name across all pages'
foreach($state in @('CURRENT','SCHEDULED','RENEWABLE','EXPIRED','NONE')){
    Same-Ids @(All-Rows member @((Filter membership_status eq $state))) @($all|Where-Object membership_status -eq $state) "Membership state $state"
}
$date=([DateTime]$sample.plan_ends_at).ToString('yyyy-MM-dd')
Same-Ids @(All-Rows member @((Filter plan_ends_at between $date $date))) @($all|Where-Object {$_.plan_ends_at -and ([DateTime]$_.plan_ends_at).ToString('yyyy-MM-dd') -eq $date}) 'Inclusive date range'
Same-Ids @(All-Rows member @((Filter plan_name empty))) @($all|Where-Object {!$_.plan_name}) 'Empty plan'
Same-Ids @(All-Rows member @((Filter is_active eq 'false'))) @($all|Where-Object {!$_.is_active}) 'Boolean state'
$name=$sample.full_name.Split(' ')[0]
$combined=@((Filter full_name contains $name),(Filter plan_name eq $sample.plan_name))
Same-Ids @(All-Rows member $combined) @($all|Where-Object {(Plain-Text $_.full_name).Contains((Plain-Text $name)) -and $_.plan_name -eq $sample.plan_name}) 'Combined text and plan conditions'
foreach($resource in @('staff','plan','service','attendance','day-pass','equipment','repair','cost','branch','license')) {Read-Filtered $resource | Out-Null}
$staff=@(All-Rows staff)
Same-Ids @(All-Rows staff @((Filter managed_members contains '1'))) @($staff|Where-Object {([string]$_.managed_members).Contains('1')}) 'Search derived staff member count'
$branches=@(All-Rows branch)
$opening=$branches[0].opens_at
Same-Ids @(All-Rows branch @((Filter opens_at eq $opening))) @($branches|Where-Object opens_at -eq $opening) 'Time-of-day column'
Same-Ids @(All-Rows branch @((Filter opens_at contains '05'))) @($branches|Where-Object {([string]$_.opens_at).Contains('05')}) 'Partial time search'
Same-Ids @(All-Rows member @((Filter id contains '12'))) @($all|Where-Object {([string]$_.id).Contains('12')}) 'Partial ID search'
Same-Ids @(All-Rows member @((Filter plan_ends_at gte $date))) @($all|Where-Object {$_.plan_ends_at -and ([DateTime]$_.plan_ends_at).Date -ge [DateTime]$date}) 'Date from only'
Same-Ids @(All-Rows member @((Filter plan_ends_at lte $date))) @($all|Where-Object {$_.plan_ends_at -and ([DateTime]$_.plan_ends_at).Date -le [DateTime]$date}) 'Date to only'
if(@(All-Rows member @((Filter branch_id eq '99999999'))).Count){throw 'Branch filter escaped scope'}
Read-Filtered member @((Filter 'id) OR 1=1--' eq '1')) 0 400
Read-Filtered member @((Filter plan_ends_at eq '2026-13-33')) 0 400
Read-Filtered member @((Filter id between '200' '100')) 0 400
Read-Filtered staff @((Filter managed_members between '1' '10')) 0 400
Read-Filtered branch @((Filter opens_at between '05:00' '10:00')) 0 400
Read-Filtered member @((Filter id eq 'not-a-number')) 0 400
'PASS resource reads, branch isolation, invalid columns, dates, numbers and reversed ranges rejected.'
