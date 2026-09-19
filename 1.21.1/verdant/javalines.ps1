param (
    [Parameter(Mandatory = $true)]
    [string]$Path
)

if (-not (Test-Path $Path -PathType Container)) {
    Write-Error "Folder does not exist: $Path"
    exit 1
}

$totalLines   = 0
$blankLines   = 0
$commentLines = 0
$codeLines    = 0
$fileCount    = 0

Get-ChildItem -Path $Path -Filter "*.java" -File -Recurse | ForEach-Object {

    $fileCount++
    $inBlockComment = $false

    foreach ($line in [System.IO.File]::ReadLines($_.FullName)) {

        $totalLines++

        $trimmed = $line.Trim()

        # Blank line
        if ([string]::IsNullOrWhiteSpace($trimmed)) {
            $blankLines++
            continue
        }

        # Currently inside /* ... */ comment
        if ($inBlockComment) {
            $commentLines++

            if ($trimmed -match '\*/') {
                $inBlockComment = $false
            }

            continue
        }

        # Start of block comment
        if ($trimmed -match '^/\*') {
            $commentLines++

            # Block comment starts and ends on the same line
            if ($trimmed -notmatch '\*/') {
                $inBlockComment = $true
            }

            continue
        }

        # Single-line comments
        if ($trimmed -match '^//') {
            $commentLines++
            continue
        }

        # Javadoc
        if ($trimmed -match '^\*') {
            $commentLines++
            continue
        }

        # Otherwise, consider it code
        $codeLines++
    }
}

Write-Host ""
Write-Host "Java Code Statistics" -ForegroundColor Cyan
Write-Host "===================="
Write-Host "Project : $Path"
Write-Host "Files   : $fileCount"
Write-Host ""
Write-Host "Total lines   : $totalLines"
Write-Host "Blank lines   : $blankLines"
Write-Host "Comment lines : $commentLines"
Write-Host "Code lines    : $codeLines" -ForegroundColor Green
Write-Host ""