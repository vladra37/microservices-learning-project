$ErrorActionPreference = 'Stop'
$version = '9.2.1'
$base = "https://raw.githubusercontent.com/gradle/gradle/v$version"
$root = $PSScriptRoot
$wrapper = Join-Path $root 'gradle/wrapper'
New-Item -ItemType Directory -Force -Path $wrapper | Out-Null
$temp = Join-Path $wrapper 'gradle-wrapper.jar.download'
try {
    Invoke-WebRequest -UseBasicParsing -Uri "$base/gradle/wrapper/gradle-wrapper.jar" -OutFile $temp
    $expected = (Invoke-RestMethod -Uri "https://services.gradle.org/distributions/gradle-$version-wrapper.jar.sha256").Trim().ToLowerInvariant()
    $actual = (Get-FileHash -Algorithm SHA256 $temp).Hash.ToLowerInvariant()
    if ($actual -ne $expected) { throw 'Gradle Wrapper checksum mismatch.' }
    Move-Item -Force $temp (Join-Path $wrapper 'gradle-wrapper.jar')
    Invoke-WebRequest -UseBasicParsing -Uri "$base/gradlew" -OutFile (Join-Path $root 'gradlew')
    Invoke-WebRequest -UseBasicParsing -Uri "$base/gradlew.bat" -OutFile (Join-Path $root 'gradlew.bat')
    Write-Host 'Official Gradle Wrapper installed. Run .\gradlew.bat --version.'
} finally {
    if (Test-Path $temp) { Remove-Item $temp -Force }
}
