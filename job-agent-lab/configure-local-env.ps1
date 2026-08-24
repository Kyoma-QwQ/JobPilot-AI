param(
    [switch]$Start
)

$ErrorActionPreference = "Stop"

function Set-SecureUserEnvironmentVariable {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Name,

        [Parameter(Mandatory = $true)]
        [string]$Prompt
    )

    $secureValue = Read-Host $Prompt -AsSecureString
    $valuePointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureValue)
    $plainValue = $null

    try {
        $plainValue = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($valuePointer)
        if ([string]::IsNullOrEmpty($plainValue)) {
            throw "$Name must not be empty."
        }
        if ($plainValue -ne $plainValue.Trim()) {
            throw "$Name has leading or trailing whitespace. Run the script again."
        }
        if ($Name -eq "MAIL_USERNAME" -and $plainValue -notmatch "^[^@\s]+@qq\.com$") {
            throw "MAIL_USERNAME must be a complete QQ email address."
        }

        [Environment]::SetEnvironmentVariable(
            $Name,
            $plainValue,
            [EnvironmentVariableTarget]::User
        )
    }
    finally {
        $plainValue = $null
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($valuePointer)
    }
}

function Ensure-JwtSecret {
    $existingSecret = [Environment]::GetEnvironmentVariable(
        "JWT_SECRET",
        [EnvironmentVariableTarget]::User
    )

    if (-not [string]::IsNullOrEmpty($existingSecret)) {
        $existingSecret = $null
        Write-Host "User-level JWT_SECRET already exists and was not changed."
        return
    }

    $secretBytes = New-Object byte[] 32
    $randomNumberGenerator = [Security.Cryptography.RandomNumberGenerator]::Create()
    $generatedSecret = $null

    try {
        $randomNumberGenerator.GetBytes($secretBytes)
        $generatedSecret = [Convert]::ToBase64String($secretBytes)
        [Environment]::SetEnvironmentVariable(
            "JWT_SECRET",
            $generatedSecret,
            [EnvironmentVariableTarget]::User
        )
    }
    finally {
        [Array]::Clear($secretBytes, 0, $secretBytes.Length)
        $generatedSecret = $null
        $randomNumberGenerator.Dispose()
    }

    Write-Host "User-level JWT_SECRET was generated securely and saved without printing it."
}

Write-Host "Enter local settings. Input is hidden and will not be printed."
Write-Host "MAIL_USERNAME and MAIL_AUTH_CODE must belong to the same QQ mailbox."

Set-SecureUserEnvironmentVariable -Name "DB_PASSWORD" -Prompt "MySQL root password"
Set-SecureUserEnvironmentVariable -Name "MAIL_USERNAME" -Prompt "Complete QQ email address"
Set-SecureUserEnvironmentVariable -Name "MAIL_AUTH_CODE" -Prompt "SMTP auth code for that QQ mailbox"
Set-SecureUserEnvironmentVariable -Name "DEEPSEEK_API_KEY" -Prompt "DeepSeek API Key"
Ensure-JwtSecret

Write-Host "User-level environment variables saved without printing their values."

$mysqlExecutable = Get-Command "mysql.exe" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($null -eq $mysqlExecutable) {
    Write-Warning "MySQL client not found. Connection check skipped."
}
else {
    $userPassword = [Environment]::GetEnvironmentVariable(
        "DB_PASSWORD",
        [EnvironmentVariableTarget]::User
    )
    $previousMysqlPassword = $env:MYSQL_PWD

    try {
        $env:MYSQL_PWD = $userPassword
        $mysqlArguments = @(
            "--protocol=TCP",
            "--host=localhost",
            "--port=3306",
            "--user=root",
            "--database=job_agent",
            "--batch",
            "--skip-column-names",
            "--execute=SELECT 1;"
        )
        $null = & $mysqlExecutable.Source $mysqlArguments 2>$null

        if ($LASTEXITCODE -eq 0) {
            Write-Host "User-level DB_PASSWORD connected to MySQL successfully."
        }
        else {
            Write-Warning "User-level DB_PASSWORD failed to connect to MySQL. Run this script again."
        }
    }
    finally {
        if ($null -eq $previousMysqlPassword) {
            Remove-Item -LiteralPath "Env:MYSQL_PWD" -ErrorAction SilentlyContinue
        }
        else {
            $env:MYSQL_PWD = $previousMysqlPassword
        }
        $userPassword = $null
        $previousMysqlPassword = $null
        $mysqlArguments = $null
    }
}

if ($Start) {
    & "$PSScriptRoot\start-local.ps1"
}
