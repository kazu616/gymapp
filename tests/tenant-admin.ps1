param([string]$BaseUrl='http://127.0.0.1:18089')
$ErrorActionPreference='Stop'
if($BaseUrl -ne 'http://127.0.0.1:18089'){throw 'Use the isolated test API on port 18089.'}
function Login($Username,$Password) {
    $user=Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body (ConvertTo-Json @{username=$Username;password=$Password}) -SessionVariable session -TimeoutSec 45
    @{User=$user;Session=$session}
}
function Api($Login,$Method,$Path,$Body=$null,$Expected=200) {
    $options=@{Uri="$BaseUrl/api$Path";Method=$Method;WebSession=$Login.Session;SkipHttpErrorCheck=$true;TimeoutSec=45;NoProxy=$true;DisableKeepAlive=$true}
    if($null -ne $Body){$options.ContentType='application/json';$options.Body=ConvertTo-Json $Body -Depth 12 -Compress}
    $response=Invoke-WebRequest @options
    if($response.StatusCode -ne $Expected){throw "$Method $Path expected $Expected got $($response.StatusCode): $($response.Content)"}
    if($Expected -eq 200){$response.Content|ConvertFrom-Json}
}
function Select-Branch($Login,$Branch=$null){Api $Login POST /session/branch @{branch_id=$Branch}}
function Rate($Numerator,$Denominator){if([decimal]$Denominator -ne 0){[Math]::Round(100*[decimal]$Numerator/[decimal]$Denominator,2,[MidpointRounding]::AwayFromZero)}}
$platform=Login platform 123456
$city=Login citigym-owner 123456
$tiger=Login tiger-owner 123456
$manager=Login admin admin
$cityBranches=@(Api $city GET /catalog/branch)
$tigerBranches=@(Api $tiger GET /catalog/branch)
if(@($cityBranches|Where-Object code -match '^DEMO0[1-3]$').Count -ne 3 -or @($tigerBranches|Where-Object code -match '^TIGER0[1-4]$').Count -ne 4){throw 'Missing demo tenant branches'}
if(@($cityBranches|Where-Object tenant_id -ne $city.User.tenantId).Count -or @($tigerBranches|Where-Object tenant_id -ne $tiger.User.tenantId).Count){throw 'Tenant branch list leaked'}
if($city.User.tenantId -eq $tiger.User.tenantId -or $city.User.branchId -or $tiger.User.branchId){throw 'Incorrect owner login scope'}
$foreign=$tigerBranches[0];$own=$cityBranches[0]
$foreignLicense=@(Api $tiger GET /catalog/license)[0]
Api $city GET "/catalog/branch/$($foreign.id)" $null 404
Api $city GET "/catalog/tenant/$($tiger.User.tenantId)" $null 404
Api $city GET "/catalog/license/$($foreignLicense.id)" $null 404
Api $city PUT "/catalog/branch/$($foreign.id)" @{name='Không được sửa'} 404
Api $city DELETE "/catalog/branch/$($foreign.id)" $null 404
Api $city POST /catalog/tenant @{code='INVALID';legal_name='Không được tạo'} 403
Api $city POST /catalog/branch @{tenant_id=$tiger.User.tenantId;name='Không được tạo'} 403
Api $city GET /catalog/member $null 400
Api $city POST /platform/tenants/1/owner @{username='invalid'} 403
Api $manager POST /session/branch @{branch_id=$foreign.id} 403
Api $city GET /me/attendance $null 403
'PASS 2 tenants, 3/4 branches, owner root scope and direct cross-tenant reads/writes are isolated.'

foreach($owner in @($city,$tiger)) {
    Select-Branch $owner|Out-Null
    $branches=@(Api $owner GET /catalog/branch)
    foreach($month in @('2026-06',(Get-Date).AddMonths(-1).ToString('yyyy-MM'))) {
        $aggregate=Api $owner GET "/reports/month?month=$month"
        $parts=@()
        foreach($branch in $branches) {
            $selected=Select-Branch $owner $branch.id
            if($selected.tenantId -ne $owner.User.tenantId -or $selected.branchId -ne $branch.id){throw 'Selection changed tenant identity'}
            $parts+=,(Api $owner GET "/reports/month?month=$month")
            $members=@(Api $owner GET /catalog/member)
            if(!$members.Count -or @($members|Where-Object branch_id -ne $branch.id).Count){throw 'Branch operation scope leaked'}
            Api $owner GET "/catalog/branch/$($branch.id)"|Out-Null
        }
        foreach($key in @('membership_vnd','day_pass_vnd','repairs_vnd','electricity_vnd','water_vnd','payroll_vnd','other_vnd','revenue_vnd','expenses_vnd','net_vnd','renewal_cohort','renewed','conversion_cohort','converted')) {
            $sum=[decimal]0;foreach($part in $parts){$sum+=[decimal]$part.$key}
            if([decimal]$aggregate.$key -ne $sum){throw "Incorrect aggregate $key for $month"}
        }
        $renewal=Rate $aggregate.renewed $aggregate.renewal_cohort
        $conversion=Rate $aggregate.converted $aggregate.conversion_cohort
        if(([Math]::Round([decimal]$aggregate.renewal_percent,2) -ne [decimal]$renewal) -or ([Math]::Round([decimal]$aggregate.conversion_percent,2) -ne [decimal]$conversion) -or ($null -eq $renewal -and $null -ne $aggregate.renewal_percent) -or ($null -eq $conversion -and $null -ne $aggregate.conversion_percent)){throw 'Tenant rates were not recomputed from totals'}
        if($aggregate.branch_count -ne $branches.Count -or @($aggregate.branches|Where-Object {$_.branch_id -notin $branches.id}).Count){throw 'Aggregate included foreign branches'}
        Select-Branch $owner|Out-Null
    }
}
'PASS chain reports equal the sum of their branch reports; renewal/conversion percentages use total denominators.'

Select-Branch $city $own.id|Out-Null
Api $city POST /session/branch @{branch_id=$foreign.id;tenant_id=$tiger.User.tenantId} 404
if((Api $city GET /session).branchId -ne $own.id){throw 'Failed selection changed active branch'}
Api $city PUT "/catalog/branch/$($own.id)" @{tenant_id=$tiger.User.tenantId} 403
Api $city POST "/platform/branches/$($own.id)/licenses" @{} 403
Api $city POST "/platform/licenses/$($foreignLicense.id)/revoke" @{} 403
Api $city POST /catalog/staff @{full_name='Không được nâng quyền';role='TENANT_ADMIN';username='bad-role';password='Invalid123'} 400
try {
    Api $platform PUT "/catalog/branch/$($own.id)" @{tenant_id=$tiger.User.tenantId}|Out-Null
    Api $city GET /catalog/member $null 404
    Select-Branch $city|Out-Null
    if(@(Api $city GET /catalog/branch|Where-Object id -eq $own.id).Count){throw 'Transferred branch remained visible to old owner'}
} finally {Api $platform PUT "/catalog/branch/$($own.id)" @{tenant_id=$city.User.tenantId}|Out-Null}
try {
    Api $platform PUT "/catalog/tenant/$($city.User.tenantId)" @{is_active=$false}|Out-Null
    Api $city GET /catalog/branch $null 403
} finally {Api $platform PUT "/catalog/tenant/$($city.User.tenantId)" @{is_active=$true}|Out-Null}
'PASS every request rechecks active tenant and branch ownership; stale sessions cannot retain transferred branches.'

$tag=[guid]::NewGuid().ToString('N').Substring(0,8)
$newBranch=(Api $city POST /catalog/branch @{code="OT$tag";name='Chi nhánh kiểm thử';opened_on='2026-01-01';opens_at='05:00';closes_at='21:00';payment_methods='CASH'}).id
if((Api $city GET "/catalog/branch/$newBranch").tenant_id -ne $city.User.tenantId){throw 'New branch tenant was not forced from owner scope'}
Api $tiger GET "/catalog/branch/$newBranch" $null 404
$managerId=(Api $city POST "/platform/branches/$newBranch/manager" @{full_name='Lê Minh Quân';username="owner-manager-$tag";password='OwnerTest123'}).id
if(!$managerId){throw 'Owner could not create own branch manager'}
Api $tiger POST "/platform/branches/$newBranch/manager" @{full_name='Không hợp lệ';username="other-$tag";password='OwnerTest123'} 404
Select-Branch $city|Out-Null
'PASS owner can create its own branch/manager, while other owners and branch managers cannot change scope.'
