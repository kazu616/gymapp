param([Parameter(Mandatory)][string]$ReferenceFile,[string]$BaseUrl='http://127.0.0.1:18089')
$ErrorActionPreference='Stop'
function Canonical($Value) {
    if($null -eq $Value){return 'null'}
    if($Value -is [DateTime]){return $Value.ToString('yyyy-MM-ddTHH:mm:ss.fffffff')}
    if($Value -is [string]){
        if($Value -match '^\d{4}-\d{2}-\d{2}(T|$)'){return ([DateTime]::Parse($Value)).ToString('yyyy-MM-ddTHH:mm:ss.fffffff')}
        return ($Value|ConvertTo-Json -Compress)
    }
    if($Value -is [bool]){return $Value.ToString().ToLowerInvariant()}
    if($Value -is [System.Collections.IDictionary]){
        return '{'+(($Value.Keys|Sort-Object|ForEach-Object{"$_="+(Canonical $Value[$_])}) -join ',')+'}'
    }
    if($Value -is [System.Collections.IEnumerable]){return '['+((@($Value)|ForEach-Object{Canonical $_}) -join ',')+']'}
    if($Value -is [ValueType]){return ([decimal]$Value).ToString('G29',[Globalization.CultureInfo]::InvariantCulture)}
    $map=@{};$Value.PSObject.Properties|ForEach-Object{$map[$_.Name]=$_.Value};return Canonical $map
}
$reference=Get-Content -Raw -LiteralPath $ReferenceFile|ConvertFrom-Json -AsHashtable
Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/session" -Method Post -ContentType application/json -Body '{"username":"admin","password":"admin"}' -SessionVariable paritySession -TimeoutSec 20|Out-Null
foreach($month in $reference.reports.Keys){
    $actual=Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/reports/month?month=$month" -WebSession $paritySession -TimeoutSec 30
    if((Canonical $actual) -ne (Canonical $reference.reports[$month])){throw "ORM report differs from JDBC baseline for $month"}
    "PASS JDBC/JPA report parity for $month"
}
foreach($path in $reference.catalogs.Keys){
    $actual=Invoke-RestMethod -NoProxy -DisableKeepAlive "$BaseUrl/api/catalog/$path" -WebSession $paritySession -TimeoutSec 30
    if((Canonical $actual) -ne (Canonical $reference.catalogs[$path])){throw "ORM entity/API data differs from JDBC baseline for $path"}
    "PASS JDBC/JPA entity/API parity for $path"
}
