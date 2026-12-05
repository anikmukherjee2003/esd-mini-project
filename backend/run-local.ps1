param(
    [ValidatePattern('^[^\s@]+@[^\s@]+\.[^\s@]+$')]
    [string]$AdminEmail,
    [string]$CredentialsPath = (Join-Path $env:USERPROFILE 'Downloads\client_secret_215509337179-qkg7dug45f7vbr238k3puocqiee7khg7.apps.googleusercontent.com.json')
)

$ErrorActionPreference = 'Stop'
$localConfigPath = Join-Path $PSScriptRoot '.env'
if ([string]::IsNullOrWhiteSpace($AdminEmail) -and (Test-Path -LiteralPath $localConfigPath)) {
    $adminLine = Get-Content -LiteralPath $localConfigPath | Where-Object { $_ -match '^ADMIN_EMAILS=' } | Select-Object -First 1
    if ($adminLine) { $AdminEmail = $adminLine.Substring('ADMIN_EMAILS='.Length).Trim() }
}
if ([string]::IsNullOrWhiteSpace($AdminEmail)) { throw 'Pass -AdminEmail or set ADMIN_EMAILS in backend/.env.' }
if (-not (Test-Path -LiteralPath $CredentialsPath)) {
    throw "OAuth credentials file not found: $CredentialsPath"
}
$credentials = Get-Content -Raw -LiteralPath $CredentialsPath | ConvertFrom-Json
if ($null -eq $credentials.web.client_id -or $null -eq $credentials.web.client_secret) {
    throw 'Expected a Google OAuth Web application credentials file.'
}

$env:GOOGLE_CLIENT_ID = $credentials.web.client_id
$env:GOOGLE_CLIENT_SECRET = $credentials.web.client_secret
$env:ADMIN_EMAILS = $AdminEmail.Trim().ToLowerInvariant()
$env:SPRING_DATASOURCE_URL = 'jdbc:h2:mem:academic-erp-oauth;DB_CLOSE_DELAY=-1'
Write-Host 'Starting Academic ERP backend with Google OAuth configured.'
Write-Host "Admin account: $env:ADMIN_EMAILS"
Write-Host 'Using a fresh in-memory OAuth database for this run; demo records reset when the backend stops.'
Write-Host 'Client secret is loaded from the credentials file and will not be displayed.'

$bundledMaven = Get-ChildItem (Join-Path $env:USERPROFILE '.m2\wrapper\dists\apache-maven-3.9.16-bin') -Filter 'mvn.cmd' -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
if ($bundledMaven) {
    & $bundledMaven.FullName spring-boot:run
} else {
    & mvn spring-boot:run
}
