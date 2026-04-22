# ═══════════════════════════════════════════════════════════════════
#  build.ps1  —  Build & Run script for Integrated HRMS
#
#  Usage (run from MultiCountryHRMS\):
#    .\build.ps1             -> compile + run standalone (no Benefits)
#    .\build.ps1 -integrated -> compile + run fully integrated
#    .\build.ps1 -compileOnly -> just compile, don't run
# ═══════════════════════════════════════════════════════════════════
param(
    [switch]$integrated,
    [switch]$compileOnly
)

$JAR          = "C:\Users\viraj\Downloads\hrms-database-1.0-SNAPSHOT.jar"
$BENEFITS_SRC = "C:\path\to\Benefits_Administration\OOAD_proj\src\main\java"  # <-- UPDATE THIS
$SRC          = "$PSScriptRoot\src"
$JAVAC        = "C:\Program Files\Java\jdk-25\bin\javac.exe"
$JAVA         = "C:\Program Files\Java\jdk-25\bin\java.exe"

Write-Host ""
Write-Host "═══════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  Multi-Country HRMS Build Script" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════════" -ForegroundColor Cyan

# ── Collect source files ─────────────────────────────────────────
$mcSources = Get-ChildItem "$SRC\com\hrms" -Recurse -Filter "*.java" |
             Select-Object -ExpandProperty FullName

if ($integrated) {
    Write-Host "[Build] Mode: INTEGRATED (Benefits + JAR)" -ForegroundColor Green
    $benefitsSources = Get-ChildItem $BENEFITS_SRC -Recurse -Filter "*.java" |
                       Select-Object -ExpandProperty FullName
    $allSources = $mcSources + $benefitsSources
    $classpath  = "$SRC;$JAR"
} else {
    Write-Host "[Build] Mode: STANDALONE (in-memory only)" -ForegroundColor Yellow
    # Exclude integration classes that depend on com.benefits.*
    $allSources = $mcSources | Where-Object {
        $_ -notmatch "\\integration\\" -and $_ -notmatch "IntegratedMain"
    }
    $classpath = $SRC
}

Write-Host "[Build] Compiling $($allSources.Count) source files..."

# ── Compile ──────────────────────────────────────────────────────
$sourceList = $allSources -join " "
$compileCmd = "& `"$JAVAC`" -cp `"$classpath`" -d `"$SRC`" $sourceList"
Invoke-Expression $compileCmd

if ($LASTEXITCODE -ne 0) {
    Write-Host "[Build] COMPILATION FAILED." -ForegroundColor Red
    exit 1
}
Write-Host "[Build] Compilation successful." -ForegroundColor Green

if ($compileOnly) { Write-Host "[Build] -compileOnly set. Done."; exit 0 }

# ── Run ──────────────────────────────────────────────────────────
Write-Host "[Build] Launching application..."
if ($integrated) {
    & "$JAVA" -cp "$classpath" com.hrms.IntegratedMain
} else {
    & "$JAVA" -cp "$SRC" com.hrms.Main
}
