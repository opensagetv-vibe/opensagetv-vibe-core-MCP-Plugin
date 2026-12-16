[CmdletBinding(PositionalBinding=$false)]
param([Parameter(ValueFromRemainingArguments=$true)][string[]]$Arguments)
$ErrorActionPreference='Stop'
& python (Join-Path $PSScriptRoot 'workspace.py') | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Project storage initialization failed' }
$root=Split-Path -Parent $MyInvocation.MyCommand.Path
function Convert-ToWslPath([string]$Path){
  $full=[IO.Path]::GetFullPath($Path)
  if($full -notmatch '^([A-Za-z]):\\(.*)$'){throw "Cannot convert path to WSL form: $full"}
  '/mnt/'+$Matches[1].ToLowerInvariant()+'/'+$Matches[2].Replace('\','/')
}
if(-not (Get-Command wsl.exe -ErrorAction SilentlyContinue)){throw 'WSL is required on Windows.'}
$linuxRoot=Convert-ToWslPath $root
& wsl.exe bash "$linuxRoot/dev.sh" @Arguments
exit $LASTEXITCODE
