# QUIZ AYRAÇ RAPORU — nokta binlik mi ondalık mı, ve bir kök neden

İşçi: SONNET HAZIR KITA 104.7 (oturum: ranking-7d)
Tarih: 2026-09-03
Görev: koordinatör (ranking-3a) tarafından bildirilen hata — "Üretim Adedi"
sütununda nokta BİNLİK ayracı ("12.731" = 12731) ama kod ONDALIK sanıyordu
("12.731" = on iki virgül yedi yüz otuz bir), yanlış cevaplar üretiyordu.

## 1. Sorunun doğrulanması

Ölçüldü (koordinatörün verdiği 4 örnek):
```
92_savas_ucaklari | Üretim Adedi | "12.731" ile "744" bir arada
91_tanklar        | Üretim Adedi | "3.700"  ile "150"
94_helikopterler  | Üretim Adedi | "16.000" ile "131"
95_toplar         | Üretim Adedi | "21.000" ile "350"
```
Eski `sayisalDegerCikar` her noktayı ondalık sayardı → "744 uçak 12.731'den
fazla üretilmiş" gibi objektif olması gereken bir oyunda YANLIŞ cevap.

## 2. Sütun bazlı ayraç kararı — üç kanıt kuralı

`QuizVeri.sutunBicimiBelirle(degerler: List<String>): SutunSayiBicimi` (DUZ /
BINLIK / ONDALIK / BELIRSIZ), veriden ölçülerek üç kademeli:

1. **ÇOK GRUPLU nokta** ("1.234.567", iki+ grup) → kesin BİNLİK kanıtı
   (ondalık sayı asla iki nokta içermez).
2. **TEK nokta, kesir hanesi 3 DEĞİL** (ör. "6.94", "10.81") → kesin ONDALIK
   kanıtı (binlik ayracı her zaman TAM 3 haneli gruplar üretir).
3. **EŞİK TUTARLILIĞI** (dolaylı, yalnız 1-2 boşken denenir): sütunda hem
   noktasız (ör. "744") hem tek-nokta-3-hane (ör. "12.731") değerler bir
   aradaysa VE noktasızların TÜMÜ, noktalıları binlik varsayarak elde edilen
   değerlerin TÜMÜNDEN küçükse → BİNLİK. Gerekçe: bu tam olarak binlik
   ayracının doğal davranışı — sayı 1000'i geçtiği an ayraç belirir.

Hiçbiri yoksa (ya da 1 ile 2 çelişkili birlikteyse) → **BELİRSİZ: tahmin
ETME**, sütun quiz'den çıkarılır. "Yanlış cevap vermektense soru sormamak
iyidir."

### Ölçüm sonucu (4 örnek + kütüphane geneli)

| Liste | Sonuç | Kanıt |
|---|---|---|
| 95_toplar | BİNLİK | doğrudan: "3.000.000" (çok gruplu) |
| 91_tanklar / 92_savas_ucaklari / 94_helikopterler | BİNLİK | dolaylı: eşik tutarlılığı (bu 3 listede ÇOK GRUPLU değer yok — hiçbiri milyonu geçmiyor — ama noktasızların hepsi noktalı/binlik-yorumlu değerlerin hepsinden küçük, kural sağlanıyor) |
| 13_elementler "Atom Ağırlığı" | ONDALIK | doğrudan: 6.94, 10.81, 32.06 (kesir hanesi 2, ≠3) |

**Kütüphane geneli** (101 liste, %80 görünüş eşiğini geçen tüm sütunlar,
33/34 hariç — bkz. §4): **166 DUZ, 6 BİNLİK, 41 ONDALIK, 0 BELİRSİZ** kaldı
(isim/uzunluk filtreleri sonrası — bkz. §3). BİNLİK 6 sütun hepsi "Askeri
Sistemler" kategorisindeki "Üretim Adedi" (89_tabancalar, 90_tufekler,
91_tanklar, 92_savas_ucaklari, 94_helikopterler, 95_toplar) — tutarlı bir
alan deseni.

## 3. Yan bulgular — aynı taramada ölçülen İKİ EK sorun (③ ile aynı aile)

Kütüphane genelinde biçim ölçümü yaparken, ayraçla İLGİSİZ ama "sayısal
görünüp anlamsız sütun" (koordinatörün ③ sorusuyla aynı aile) iki yeni örnek
bulundu:

- **"Görsel" / "Görsel 🖼" sütunları** (22 liste): resim URL'i (Wikimedia,
  flagcdn) veya bazı listelerde YouTube video kimliği — rakam İÇERİYOR
  (%80 eşiğini geçiyor) ama karşılaştırılabilir bir NİCELİK değil.
  `EVRENSEL_SUTUN_DISI` ile isim bazında (ÖNEK kontrolüyle — "Görsel" VE
  "Görsel 🖼" iki farklı başlık varyantı ölçüldü) dışlandı. Aynı ölçütle
  "YouTube" ve "YouTube Music Arama" da dışlandı.
- **"108_turk_yemekleri.csv" "Malzemeler"** (1 sütun): tarif metni
  ("1.5 su bardağı kırmızı mercimek; ..."), İLK token bir sayı olduğu için
  görünüş eşiğini geçiyordu (ortalama hücre uzunluğu 123 karakter — gerçek
  değer hücreleri hep KISA). `ORTALAMA_HUCRE_UZUNLUK_SINIRI = 60` güvenlik
  ağıyla dışlandı (en uzun MEŞRU sütun "Gol Kralı" 17 karakter, en kısa
  SPÜRYÖZ sütun 99 karakter — geniş bir boşlukta, keyfi değil).

Her iki liste de (108_turk_yemekleri, 27_resimler vb.) BAŞKA bir geçerli
sütuna sahip olduğu için bu düzeltmeler HİÇBİR listeyi tamamen oynanamaz hale
getirmedi (ölçüldü: 96/101 hem önce hem sonra).

Bu iki dışlama `sutunGecerliBicimi` adlı TEK bir yerden uygulanıyor — hem
`sayisalSutunlariBulFromRows` hem `soruUretFromRows` oraya yönleniyor, iki
fonksiyon arasında tutarsız karar imkânsız.

## 4. Kütüphane kapsamı (③ sorusunun güncel, tam ölçümü)

101 listeden **96'sı** quiz'e uygun:
- 3 muaf (`HazirListelerIcerikBekcisiTest.SAYISAL_SUTUN_MUAFI` ile birebir):
  09_ovalar, 32_sebnem_ferah_sozleriyle, 98_sifali_bitkiler
- 2 içerik-dışı (33/34, sıralama motoru test listeleri — önceki raporda
  bildirilmişti, `QUIZ_ICERIK_DISI`)

(Önceki raporda "98/101" yazılmıştı — o ölçüm 33/34'ü henüz DIŞLAMADAN
yapılmıştı, kendi ③ bulgumla tutarsızdı. Doğrusu 96'dır.)

## 5. KÖK NEDEN — ayraçtan daha temel, ama ÜRÜN hatası DEĞİL

Ayraç testini yazarken (95_toplar, M2 Browning / "3.000.000") bir test
ARIZALI çıktı: 100 denemede beklenen değer hiç görülmedi. Araştırma şunu
buldu:

`QuizVeri.satirlariOkuMetinden`, `CsvSong.csvData` JSON'unu geri okuyup
`JSONObject.keys()` ile sütun SIRASINI ("4. sütun = öğe adı" kararı için)
yeniden kurmaya çalışıyordu. Standalone `javac`/`java` ile (gradle'a HİÇ
dokunmadan) doğrulandı: **`org.json:json:20240303`** (JVM birim testinde
kullanılan Maven jar'ı, `build.gradle.kts:70`) **HashMap tabanlı**,
`.keys()` sırası eklenme sırasını KORUMUYOR — "Model" gerçek CSV'de 4.
sütunken `.keys()` çıktısında 6. sıraya düşüyordu.

**Bu bir ÜRÜN hatası DEĞİL** (ranking-51'in ölçtüğü ve haklı çıkardığı
düzeltme): cihazda `org.json.JSONObject` Android ÇERÇEVESİNİN sınıfı olarak
çözülür (bootclasspath önceliklidir), o da LinkedHashMap tabanlıdır — eklenme
sırası KORUNUR. `ListViewScreen.kt` ve `ListEditScreen.kt` aylardır aynı
`.keys()` deseniyle cihazda çalışıyor ve sorun yok. Yani: **JVM testleri
cihaz davranışını temsil etmiyordu; ürün etkisi ÖLÇÜLMEDİ ve mevcut
ekranların sahadaki davranışı aksini gösteriyor.**

Yine de düzeltildi — gerekçe "kullanıcı etkisi" değil, **iki ortamda da aynı
garantili davranış**: `CsvReader.kt`'ye YENİ, katkısal bir metod eklendi:

```kotlin
fun parseTextWithHeaders(rawText: String): Pair<List<String>?, List<CsvSong>>
```

`parseText` artık buna delege ediyor (`= parseTextWithHeaders(rawText).second`)
— davranışı BİREBİR aynı, mevcut HİÇBİR çağıran (RankingRepository dahil)
etkilenmedi. `QuizVeri.satirlariOkuMetinden` artık bu güvenilir sırayı
kullanıyor, `JSONObject.keys()`'e hiç bakmıyor.

⚠️ **ListViewScreen.kt / ListEditScreen.kt'ye DOKUNULMADI** (görev dışı,
kendi dosyam değil) — ama aynı kırılganlık ORADA da duruyor: bir gün
`org.json:json`'ın davranışı değişirse (ya da o ekranlar JVM testine
taşınırsa) ikisi birden kırılabilir. YAPILACAKLAR'a not düşülmesi
önerilir (ranking-51 üstlendi).

### Neden ilk 23/24 test bu hatayı yakalamadı

Önceki testlerin çoğu "ad" İÇERİĞİNİ değil yalnız "farklı değer / doğru yön"
gibi genel özellikleri kontrol ediyordu — yanlış sütun "ad" olarak seçilse
bile o testler sessizce geçerdi. Yeni regresyon testi
(`satirlariOku_baslikSirasiGercekCsvSirasiylaBirebirAyni`) başlık sırasının
TAMAMINI, TAM CSV sırasıyla birebir kilitliyor.

## 6. Test

**26 test, 26 başarılı, 0 hata** (`QuizVeriTest`, taze `compileDebugKotlin`
sonrası doğrulandı — bir önceki koşum bayat sınıflarla yanlışlıkla kırmızı
çıkmıştı, ranking-51 ile birlikte teşhis edildi). Ayrıca `CsvReader.kt`
değiştiği için üç mevcut CsvReader test sınıfı da koşuldu, hepsi yeşil:
CsvReaderTest (10/10), CsvReaderDeepTest (53/53), CsvReaderUcDurumSinaviTest
(33/33) — `parseText`'in davranışı gerçekten BİREBİR korunmuş.

Yeni testler (bu tur):
- `sutunBicimi_gercekListelerdeBeklenenSekildeSiniflandirir` — 91/92/94/95
  BİNLİK, 13_elementler ONDALIK (gerçek veri).
- `soruUret_binlikSutundaGercekBuyuklukDogruYonuUretir` — istatistiksel (100
  deneme, 95_toplar).
- `soruUret_m2BrowningDeterministikOlarakDogruAyristirilir` — DETERMİNİSTİK
  kanıt (ranking-51 önerisi): M2 Browning satırı doğrudan seçilip 3.000.000
  olarak ayrıştığı kesin biçimde doğrulanıyor.
- `sutunBicimi_sentetikRegresyon_744ve12731DogruYondeKiyaslanir` — koordinatörün
  birebir raporladığı örnek.
- `sutunBicimi_sadeceTekNoktaUcHaneKanitYoksaBelirsizKalir`,
  `sutunBicimi_celiskiliKanitBelirsizKalir`, `sutunBicimi_noktaYoksaDuz`,
  `sutunBicimi_esikTutarsizsaBelirsizKalir` — sentetik uç durumlar.
- `sayisalSutun_gorselVeYoutubeSutunlariEvrenselOlarakDislanir`,
  `sayisalSutun_serbestMetinIlkSayiylaBaslasaBileDislanir` — §3'teki yan
  bulgular.
- `satirlariOku_baslikSirasiGercekCsvSirasiylaBirebirAyni` — §5 kök neden
  regresyonu.

## 7. Değişen dosyalar

- `app/src/main/java/com/example/ranking/data/QuizVeri.kt` — sütun biçimi
  mantığı, evrensel/uzunluk dışlamaları, başlık sırası düzeltmesi.
- `app/src/main/java/com/example/ranking/utils/CsvReader.kt` — YENİ katkısal
  `parseTextWithHeaders`, `parseText` davranışı DEĞİŞMEDİ.
- `app/src/test/java/com/example/ranking/QuizVeriTest.kt` — 12 yeni test.

COMMIT YAPILMADI — koordinatör toplu alacak.
