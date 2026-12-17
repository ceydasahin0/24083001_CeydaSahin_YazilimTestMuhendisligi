param($XmlPath,$OutputPath)
$ErrorActionPreference='Stop'
[xml]$doc=[IO.File]::ReadAllText($XmlPath)
$s=$doc.testsuite
$names=@{'TC01 GET'='Mevcut kitabı oku';'TC02 POST'='Yeni kitap ekle';'TC02 GET'='Eklenen kitabı oku';'TC03 GET'='Olmayan kaydı ara';'TC04 POST'='Boş kitap adı';'TC05 POST'='Sıfır sayfa';'TC06 POST'='Geçersiz JSON'}
$items=foreach($case in $s.testcase){
 $state=if($case.SelectSingleNode('failure|error')){'Hata'}elseif($case.SelectSingleNode('skipped')){'Atlandı'}else{'Geçti'}
 foreach($line in ($case.'system-out'.InnerText -split '\r?\n')){
  if($line -match '^(TC\d+)[ ]+(GET|POST) [|] HTTP (\d+) [|] (\d+) ms [|] (.*)$'){
   $key=$Matches[1]+' '+$Matches[2]
   [pscustomobject]@{Id=$Matches[1];Ad=$names[$key];Metot=$Matches[2];Kod=$Matches[3];Ms=[int]$Matches[4];Sonuc=$state;Json=[Net.WebUtility]::HtmlEncode($Matches[5])}
  }
 }
}
$items=@($items | Sort-Object Id, @{Expression='Metot';Descending=$true})
if(!$items.Count){throw 'HTTP sonuçları okunamadı.'}
$bad=[int]$s.errors+[int]$s.failures
$ok=[int]$s.tests-$bad-[int]$s.skipped
$max=($items | Measure-Object Ms -Maximum).Maximum
$summary="$ok/$($s.tests) test geçti   |   $bad hata   |   $($s.skipped) atlandı   |   $($items.Count) istek"
Write-Host "`n  KİTAP SERVİSİ   /   TEST SONUÇLARI`n" -ForegroundColor Cyan
$fmt='  {0,-6} {1,-22} {2,-6} {3,5} {4,9}   {5}'
Write-Host ($fmt -f 'Test','Senaryo','Metot','HTTP','Süre','Sonuç')
Write-Host ('  '+'-'*64)
$rows=foreach($i in $items){
 $color=if($i.Sonuc -eq 'Geçti'){'Green'}else{'Yellow'}
 Write-Host ($fmt -f $i.Id,$i.Ad,$i.Metot,$i.Kod,"$($i.Ms) ms",$i.Sonuc) -ForegroundColor $color
 $w=[math]::Min(100,$i.Ms/10)
 "<tr><td>$($i.Id)</td><td><details><summary>$($i.Ad)</summary><code>$($i.Json)</code></details></td><td>$($i.Metot)</td><td>$($i.Kod)</td><td>$($i.Ms) ms<div><i style='width:$w%'></i></div></td><td class='$($i.Sonuc)'>$($i.Sonuc)</td></tr>"
}
Write-Host ('  '+'-'*64)
Write-Host "  $summary`n  En uzun yanıt $max ms   |   Sınır < 1000 ms   |   JUnit $($s.time) sn`n"
$html=@"
<!doctype html><html lang="tr"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Kitap servisi • Test sonuçları</title>
<style>body{margin:5vw auto;width:92%;max-width:1040px;background:#f3f6fa;color:#142c43;font:17px/1.5 'Segoe UI',sans-serif}header{color:#006e64;font-weight:700;letter-spacing:2px;font-size:14px}h1{font-size:38px;margin:8px 0}section{background:#142c43;color:white;padding:20px 24px;border-radius:12px 12px 0 0;word-spacing:3px}article{overflow:auto}table{background:white;border-collapse:collapse;width:100%;text-align:left;font-variant-numeric:tabular-nums}th,td{padding:15px;border-bottom:1px solid #dee6ee;white-space:nowrap}th{font-size:14px;color:#476079}td:last-child{font-weight:bold;color:#ae3921}td.Geçti{color:#007569}summary{cursor:pointer}code{display:block;font-size:13px;white-space:normal;max-width:290px;color:#365f85}div{width:105px;background:#e3ebef;height:5px}i{display:block;height:100%;background:#008479}p{color:#476079}@media print{body{margin:0;width:100%;font-size:13px}section{color:black}th,td{padding:9px}}</style>
<header>KİTAP SERVİSİ &nbsp; / &nbsp; REGRESYON TESTLERİ</header><h1>Test sonuçları</h1>
<p>En uzun yanıt <b>$max ms</b> &nbsp; • &nbsp; Her istek için sınır <b>&lt; 1000 ms</b> &nbsp; • &nbsp; JUnit toplamı <b>$($s.time) sn</b></p>
<section>$summary</section><article><table><thead><tr><th>Test</th><th>Senaryo</th><th>Metot</th><th>HTTP</th><th>Yanıt süresi</th><th>Test sonucu</th></tr></thead><tbody>$($rows -join '')</tbody></table></article>
<p>Yanıt gövdesini görmek için senaryo adına tıkla. TC02 aynı kitap için iki istek gönderir. TC03–TC06 senaryolarında 404 veya 400 beklenir.</p></html>
"@
[IO.File]::WriteAllText($OutputPath,$html)
