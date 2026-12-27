param($dossier, $sortie)   # part des mots de chaque prise que la dictee de Windows reconnait
$ff = 'C:\Program Files\Lenovo\GamingAI\2.3.0109.1802\services\autoeditor\ffmpeg.exe'
$java = [IO.File]::ReadAllText('B:\mod\src\main\java\net\mcreator\uranium\UraniumBosses.java'); $blok = [regex]::Match($java, '(?s)SPEECHES = \{(.*?)\n\s*\};').Groups[1].Value
$lines = @([regex]::Matches($blok, '(?m)^\s*"(.*)",?\s*$') | ForEach-Object { $_.Groups[1].Value })
$job = { param($files, $lines, $ff)
  Add-Type -AssemblyName System.Speech; $rec = New-Object System.Speech.Recognition.SpeechRecognitionEngine([Globalization.CultureInfo]'en-GB'); $rec.LoadGrammar((New-Object System.Speech.Recognition.DictationGrammar))
  foreach ($f in $files) { $n = [IO.Path]::GetFileNameWithoutExtension($f); $w = "$env:TEMP\clair_$n.wav"; $up = if ($n -match '^(6|12|24|25|52)_[ab]') { 1.4 } elseif ($n -match '_a\d') { 1.28 } else { 1 }; & $ff -y -v error -i $f -af "aresample=48000,asetrate=$([int](48000*$up)),aresample=22050" -ac 1 $w; $rec.SetInputToWaveFile($w); $t = ''
    while ($true) { try { $r = $rec.Recognize() } catch { break }; if (-not $r) { break }; $t += $r.Text + ' ' }; $rec.SetInputToNull(); Remove-Item $w
    $i = [int]($n -replace '\D*(\d+).*', '$1'); $want = @($lines[$i].ToLower() -replace "[^a-z ]", '' -split ' ' | Where-Object { $_ }); $got = @($t.ToLower() -replace "[^a-z ]", '' -split ' ')
    [pscustomobject]@{ n = $n; c = [math]::Round(@($want | Where-Object { $got -contains $_ }).Count / $want.Count, 2) } } }
$all = @(Get-ChildItem $dossier -File | Where-Object Extension -in '.wav', '.ogg' | ForEach-Object FullName); $jobs = foreach ($k in 0..4) { $part = @(for ($i = $k; $i -lt $all.Count; $i += 5) { $all[$i] }); if ($part) { Start-Job $job -ArgumentList $part, $lines, $ff } }
$jobs | Wait-Job -Timeout 200 | Out-Null; $h = @{}; $jobs | Receive-Job | ForEach-Object { $h[$_.n] = $_.c }; $jobs | Remove-Job -Force
[IO.File]::WriteAllText($sortie, ($h | ConvertTo-Json)); "$($h.Count) sur $($all.Count) fichiers, moyenne " + [math]::Round(($h.Values | Measure-Object -Average).Average, 2)

