param([string]$WildFlyHome=$env:WILDFLY_HOME)
$ErrorActionPreference='Stop'
if (-not $WildFlyHome) { throw 'Set WILDFLY_HOME or pass -WildFlyHome.' }
foreach($name in 'DB_URL','DB_USER','DB_PASSWORD') {
    if (-not [Environment]::GetEnvironmentVariable($name)) { throw "Set $name" }
}
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    & mvn dependency:copy '-Dartifact=org.postgresql:postgresql:42.7.7' '-DoutputDirectory=target' '-Dmdep.stripVersion=true'
    if ($LASTEXITCODE -ne 0) { throw 'Failed to download PostgreSQL driver' }
    & (Join-Path $WildFlyHome 'bin/jboss-cli.bat') '--file=scripts/datasource.cli'
    if ($LASTEXITCODE -ne 0) { throw 'Datasource setup failed' }
} finally { Pop-Location }
