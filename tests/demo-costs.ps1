param([string]$BaseUrl='http://127.0.0.1:18089',[string]$Month=(Get-Date).ToString('yyyy-MM'))
$ErrorActionPreference='Stop'
function Login($Username){
    Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body (ConvertTo-Json @{username=$Username;password='123456'}) -SessionVariable session -TimeoutSec 30|Out-Null
    return $session
}
function Api($Session,$Method,$Path,$Body=$null){
    $options=@{Uri="$BaseUrl/api$Path";Method=$Method;WebSession=$Session;TimeoutSec=30;NoProxy=$true;DisableKeepAlive=$true}
    if($null -ne $Body){$options.ContentType='application/json';$options.Body=ConvertTo-Json $Body -Depth 10 -Compress}
    $result=Invoke-RestMethod @options
    if($result -is [Array]){foreach($row in $result){Write-Output $row}}else{Write-Output $result}
}
foreach($owner in @('citigym-owner','tiger-owner')) {
    $session=Login $owner
    $chain=Api $session GET "/reports/month?month=$Month"
    if(!$chain.monthly_cost_recorded -or [decimal]$chain.expenses_vnd -le 0){throw 'Chain current-month costs are missing'}
    $branches=@(Api $session GET /catalog/branch)
    $total=[decimal]0
    foreach($branch in $branches) {
        Api $session POST /session/branch @{branch_id=$branch.id}|Out-Null
        $report=Api $session GET "/reports/month?month=$Month"
        $cost=Api $session GET "/catalog/cost/$Month-01"
        $staff=@(Api $session GET /catalog/staff)
        $payroll=[decimal]0
        foreach($person in $staff){if($person.is_active){$payroll+=[decimal]$person.monthly_salary_vnd}}
        if([decimal]$cost.payroll_vnd -ne $payroll -or $payroll -le 0){throw 'Payroll snapshot differs from active staff salaries'}
        if([decimal]$report.electricity_vnd -ne [decimal]$cost.electricity_kwh*[decimal]$cost.electricity_rate_vnd){throw 'Electricity calculation mismatch'}
        if([decimal]$report.water_vnd -ne [decimal]$cost.water_m3*[decimal]$cost.water_rate_vnd){throw 'Water calculation mismatch'}
        if($cost.note -notlike '*thuê mặt bằng*' -or $cost.note -notlike '*dự kiến*'){throw 'Demo cost note is missing its breakdown or estimate explanation'}
        $expected=[decimal]0
        foreach($field in @('electricity_vnd','water_vnd','payroll_vnd','other_vnd','repairs_vnd')){
            if([decimal]$report.$field -le 0){throw "Missing demo expense source: $field"}
            $expected+=[decimal]$report.$field
        }
        if([decimal]$report.expenses_vnd -ne $expected -or [decimal]$report.net_vnd -ne ([decimal]$report.revenue_vnd-$expected)){throw 'Expense or net calculation mismatch'}
        $months=@(Api $session GET /catalog/cost)
        foreach($offset in 0..12){
            $period=([DateTime]::ParseExact("$Month-01",'yyyy-MM-dd',$null)).AddMonths(-$offset).ToString('yyyy-MM-dd')
            if(!@($months|Where-Object {([DateTime]$_.period_month).ToString('yyyy-MM-dd') -eq $period}).Count){throw "Missing cost month: $period"}
        }
        $repairs=@(Api $session GET /catalog/repair)
        $maintenance=@($repairs|Where-Object {$_.note -like '[[]DEMO_COST_MAINTENANCE[]]*' -and $_.finished_at -and ([DateTime]$_.finished_at).ToString('yyyy-MM') -eq $Month})
        if($maintenance.Count -ne 1){throw 'Demo maintenance was missing or duplicated'}
        $total+=[decimal]$report.expenses_vnd
        "PASS $($branch.code): payroll=$payroll, expenses=$($report.expenses_vnd), 13 months and one current maintenance record."
    }
    if([decimal]$chain.expenses_vnd -ne $total){throw 'Chain expenses differ from branch expenses'}
    "PASS $owner chain expenses equal the sum of its branches."
}
