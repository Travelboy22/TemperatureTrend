# Draws the arrow sheets used in place of the face on Cold Sweat's body temperature gauge:
#   src/main/resources/assets/temperaturetrend/textures/gui/body_trend.png     (normal)
#   src/main/resources/assets/temperaturetrend/textures/gui/body_trend_hc.png  (high contrast)
#
# Each sheet is 50 x 90: nine rows of 10 x 10 tiles, one per heat level from hottest (top) to coldest
# (bottom), the same order Cold Sweat uses, and five columns of symbols: steady bar, up, fast up, down,
# fast down. The tile colours match Cold Sweat's gauge palette so the arrow sits in naturally.
#
# Run from the repo root:  pwsh tools/make-arrow-textures.ps1

Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = 'Stop'

# Per heat level: border light / mid / dark, highlight left / right, fill, bottom shade, symbol colour.
$levels = @(
    @{bl='df8641';bm='d66528';bd='ce4400';h1='ffffff';h2='ffed82';f='ffc96f';s='ff974f';g='b83a00'},
    @{bl='df8641';bm='d66528';bd='ce4400';h1='ffffff';h2='ffed82';f='ffc96f';s='ff974f';g='ce4400'},
    @{bl='b53924';bm='992e1d';bd='761b11';h1='ffdd87';h2='ffa760';f='ff8e58';s='dd5c39';g='761b11'},
    @{bl='6f231f';bm='561412';bd='3e0606';h1='f1b788';h2='db9169';f='c6765c';s='9c4038';g='3e0606'},
    @{bl='3d3d3d';bm='1e1e1e';bd='000000';h1='cecece';h2='ababab';f='939393';s='5e5e5e';g='2e2e2e'},
    @{bl='232e5b';bm='05103d';bd='0c0e26';h1='b9c5e6';h2='869dd5';f='6b81b8';s='435289';g='0c0e26'},
    @{bl='1f4bb0';bm='1d4095';bd='19367a';h1='def0fe';h2='8edbfa';f='63b0f0';s='3f75d5';g='19367a'},
    @{bl='67a6eb';bm='4982cb';bd='315bb6';h1='ffffff';h2='aaffff';f='a7e8f9';s='53a7e2';g='315bb6'},
    @{bl='67a6eb';bm='4982cb';bd='315bb6';h1='ffffff';h2='aaffff';f='a7e8f9';s='53a7e2';g='2a63b8'}
)
# High contrast: Cold Sweat's high contrast gauge gives the two extreme levels a white frame; all symbols are black.
$hcBorder = @{0='ffffff';8='ffffff'}

# Symbols, 6 x 6, drawn at x 2..7, y 2..7 of each tile ('#' = symbol colour).
$symbols = @(
    @('......','......','######','######','......','......'),  # steady
    @('..##..','.####.','######','..##..','..##..','..##..'),  # up
    @('..##..','.####.','##..##','..##..','.####.','##..##'),  # fast up
    @('..##..','..##..','..##..','######','.####.','..##..'),  # down
    @('##..##','.####.','..##..','##..##','.####.','..##..')   # fast down
)

function C([string]$hex) { [System.Drawing.Color]::FromArgb(255, [Convert]::ToInt32($hex.Substring(0,2),16), [Convert]::ToInt32($hex.Substring(2,2),16), [Convert]::ToInt32($hex.Substring(4,2),16)) }

function Draw-Sheet([string]$path, [bool]$hc) {
    $bmp = New-Object System.Drawing.Bitmap 50, 90, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    for ($row = 0; $row -lt 9; $row++) {
        $p = $levels[$row]
        $bl = $p.bl; $bm = $p.bm; $bd = $p.bd; $glyph = $p.g
        if ($hc) {
            if ($hcBorder.ContainsKey($row)) { $bl = $hcBorder[$row]; $bm = $bl; $bd = $bl }
            $glyph = '000000'
        }
        for ($col = 0; $col -lt 5; $col++) {
            $ox = $col * 10; $oy = $row * 10
            for ($y = 0; $y -lt 10; $y++) {
                for ($x = 0; $x -lt 10; $x++) {
                    if ($x -eq 9 -or $y -eq 9) { $c = $bd }
                    elseif ($y -eq 0) { $c = if ($x -eq 8) { $bm } else { $bl } }
                    elseif ($x -eq 0) { $c = if ($y -lt 4) { $bl } elseif ($y -eq 4) { $bm } else { $bd } }
                    elseif ($y -eq 1) { $c = if ($x -le 4) { $p.h1 } else { $p.h2 } }
                    elseif ($y -eq 8) { $c = $p.s }
                    else { $c = $p.f }
                    $bmp.SetPixel($ox + $x, $oy + $y, (C $c))
                }
            }
            $sym = $symbols[$col]
            for ($sy = 0; $sy -lt 6; $sy++) {
                for ($sx = 0; $sx -lt 6; $sx++) {
                    if ($sym[$sy][$sx] -eq '#') { $bmp.SetPixel($ox + 2 + $sx, $oy + 2 + $sy, (C $glyph)) }
                }
            }
        }
    }
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

$out = Join-Path $PSScriptRoot '..\src\main\resources\assets\temperaturetrend\textures\gui'
New-Item -ItemType Directory -Force $out | Out-Null
Draw-Sheet (Join-Path $out 'body_trend.png') $false
Draw-Sheet (Join-Path $out 'body_trend_hc.png') $true
Write-Output "Wrote body_trend.png and body_trend_hc.png to $out"
