$ErrorActionPreference = "Stop"

$requiredVariables = @(
    "DB_PASSWORD",
    "MAIL_USERNAME",
    "MAIL_AUTH_CODE",
    "DEEPSEEK_API_KEY",
    "JWT_SECRET"
)

foreach ($name in $requiredVariables) {
    $value = [Environment]::GetEnvironmentVariable(
        $name,
        [EnvironmentVariableTarget]::User
    )

    if ([string]::IsNullOrEmpty($value)) {
        throw "Missing User-level environment variable: $name. Run configure-local-env.ps1 first."
    }
    if ($value -ne $value.Trim()) {
        throw "User-level environment variable $name has leading or trailing whitespace."
    }

    Set-Item -LiteralPath "Env:$name" -Value $value
    $value = $null
}

$javaHome = "E:\JDK17"
$javaExecutable = Join-Path $javaHome "bin\java.exe"
if (-not (Test-Path -LiteralPath $javaExecutable -PathType Leaf)) {
    throw "E:\JDK17 was not found. Check the JDK 17 installation path."
}

$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$env:Path"

$wrapperPropertiesPath = Join-Path $PSScriptRoot ".mvn\wrapper\maven-wrapper.properties"
$wrapperProperties = Get-Content -LiteralPath $wrapperPropertiesPath -Raw | ConvertFrom-StringData
$distributionName = [IO.Path]::GetFileNameWithoutExtension($wrapperProperties.distributionUrl) -replace "-bin$", ""
$mavenCachePath = Join-Path $env:USERPROFILE ".m2\wrapper\dists\$distributionName"
$mavenExecutable = Get-ChildItem `
    -LiteralPath $mavenCachePath `
    -Recurse `
    -Filter "mvn.cmd" `
    -File `
    -ErrorAction SilentlyContinue | Select-Object -First 1

if ($null -eq $mavenExecutable) {
    throw "Cached Maven Wrapper distribution was not found."
}

Write-Host "Environment check passed. Starting the backend with JDK 17."
& $mavenExecutable.FullName spring-boot:run
exit $LASTEXITCODE
