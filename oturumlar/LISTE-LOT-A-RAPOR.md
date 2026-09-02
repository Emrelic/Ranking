# LOT A — FEN BİLİMLERİ LİSTELERİ — RAPOR

**İşçi:** OPUS HAZIR KITA 102 (`ranking-8e`) · **Şartname:** `oturumlar/LISTE-GENISLETME-PLANI.md` § LOT A
**Kapsam:** 41-48 numaralı sekiz yeni hazır liste

---

## 1. EKLENEN LİSTELER

| No | Dosya | Öğe | Sütun | Sıralamayı anlamlı kılan sayısal sütun |
|---|---|---|---|---|
| 41 | `41_matematik_sabitleri.csv` | 40 | 9 | **Yaklaşık Değer** (0.12 - 23.14 arası) |
| 42 | `42_unlu_matematikciler.csv` | 50 | 8 | **Doğum Yılı** (MÖ 624 - MS 1975) |
| 43 | `43_fizik_yasalari.csv` | 42 | 8 | **Bulunuş Yılı** (MÖ 250 - 1927) |
| 44 | `44_kimyasal_bilesikler.csv` | 45 | 9 | **Molekül Ağırlığı** + **Erime Noktası** |
| 45 | `45_insan_vucudu.csv` | 40 | 8 | **Ortalama Ağırlık (g)** (0.1 - 4000) |
| 46 | `46_hucre_ve_biyomolekuller.csv` | 40 | 8 | **Keşif/Tanımlanma Yılı** (1811 - 1966) |
| 47 | `47_unlu_bilimsel_deneyler.csv` | 42 | 8 | **Yıl** (MÖ 250 - 2019) |
| 48 | `48_matematik_teoremleri.csv` | 40 | 8 | **Kanıt Yılı** (MÖ 500 - 2013) + Kanıt Zorluğu |
| | **TOPLAM** | **339** | | |

Kütüphane 40 listeden **48 listeye**, 2475 öğeden **2814 öğeye** çıktı.

Koordinatörün istediği "kıyaslanabilir sayısal sütun" kuralına **sekiz listede
de** uyuldu; ayrıca 44'te iki, 48'de bir sayısal + bir sıralı kategorik
(Kanıt Zorluğu: Kolay/Orta/Zor/Çok zor) sütun var, yani turnuva birden çok
ölçütle oynanabilir.

## 2. DÖRTLÜ SENKRON

| Adım | Durum |
|---|---|
| `liste_kutuphanesi/NN_*.csv` (8 dosya) | ✅ |
| `app/src/main/assets/hazir_listeler/NN_*.csv` (birebir kopya) | ✅ `diff -q` ile 8/8 doğrulandı |
| `data/HazirListeler.kt` kaydı ("Bilim ve Doğa" kategorisi) | ✅ 8 satır |
| `liste_kutuphanesi/README.md` tablo satırı + özet cümlesi | ✅ 8 satır + 40→48 liste / 2475→2814 öğe |

Görselli liste eklenmedi; görsel özeti (742) değişmedi.

## 3. 🔴 VERİ DÜRÜSTLÜĞÜ — ne doğrulandı, ne doğrulanmadı

Şartname "uydurma YOK, emin olmadığın alanı boş bırak" diyor. Bu bölüm bu
sınavın en önemli kısmı ve **olduğundan iyi gösterilmedi.**

### Yöntem
Listeler yazıldıktan sonra **riskli sayısal alanlar tek tek gözden geçirildi**
(molekül ağırlıkları elle toplandı, sabitlerin değerleri ve keşif yılları
karşılaştırıldı). Bu iç denetimde **11 hata bulundu ve düzeltildi**:

| Liste | Alan | Yanlış | Doğru | Hatanın türü |
|---|---|---|---|---|
| 41 | Artin sabiti değeri | 0.28016949 | **0.37395581** | Yanlış sabit |
| 41 | Gelfond sabiti yılı | 1934 | **1929** | Yanlış yıl |
| 41 | Lemniskat sabiti yılı | 1798 | **-** | Doğrulanamadı → boşaltıldı |
| 43 | Radyoaktif bozunma yasası | Becquerel 1896 | **Rutherford ve Soddy 1902** | Keşif ≠ yasa |
| 44 | Sodyum nitrat MA | 85.10 | **84.99** | Aritmetik hata |
| 44 | Kalsiyum sülfat MA | 172.17 | **136.14** | Hidratlı hâlin ağırlığı |
| 44 | Bakır(II) sülfat MA | 249.68 | **159.61** | Hidratlı hâlin ağırlığı |
| 44 | Kloroform MA | 120.91 | **119.38** | Aritmetik hata |
| 46 | Hemoglobin keşif yılı | 1747 | **1840** | Yanlış yıl |
| 46 | Kromozom keşif yılı | 1953 | **1888** | Yanlış yıl |
| 48 | Dört Renk Teoremi kanıt yılı | 1852 | **1976** | Sanı yılı ≠ kanıt yılı |

Ayrıca **7 alan doğrulanamadığı için `-` yapıldı** (hücre zarı / RNA / nişasta /
kollajen tanımlanma yılları, lemniskat sabiti yılı, bakır sülfat erime noktası,
Öklid dışı geometri için Beltrami 1868'e düzeltildi).

### ⚠️ DOĞRULANMAYANLAR — dürüstlük beyanı

* **Dış kaynakla (web/veritabanı) TEK BİR ALAN BİLE karşılaştırılmadı.**
  Yukarıdaki denetim tamamen iç tutarlılık ve alan bilgisi üzerinden yapıldı.
  Yani "11 hata bulundu" cümlesi *bulabildiklerim* demektir, *hepsi* demek
  değildir.
* **Örnekleme oranı:** riskli saydığım ~120 sayısal alanın tamamı gözden
  geçirildi; metinsel alanlar (görev tanımları, kullanım alanları, "ne
  gösterdi" açıklamaları) **gözden geçirilmedi** — bunlar ders kitabı düzeyinde
  yerleşik bilgiler olduğu için düşük riskli sayıldı, ama ölçülmedi.
* **En riskli üç alan** (kullanacak kişi buralara güvenmeden önce baksın):
  1. `45_insan_vucudu` **Ortalama Ağırlık (g)** — organ ağırlıkları kişiden
     kişiye ve kaynaktan kaynağa geniş aralıkta değişir; buradaki sayılar
     yetişkin ortalaması olarak *yaklaşık* değerlerdir, klinik referans değil.
  2. `42_unlu_matematikciler` **antik çağ yaşam yılları** — Thales, Pythagoras,
     Eudoxus, Diophantus, Hypatia için kaynaklar yıllarca farklılaşır;
     geleneksel kabul edilen tarihler yazıldı.
  3. `41_matematik_sabitleri` **Bilinen/Adlandırma Yılı** — birçok sabitte
     "ilk hesaplandığı", "adlandırıldığı" ve "özelliğinin kanıtlandığı" yıllar
     farklıdır; hangisinin yazıldığı sabitten sabite değişebilir.
* **Telifli uzun metin yok** — hiçbir sütunda şarkı sözü/şiir/uzun alıntı
  kullanılmadı.
* **Görsel ve YouTube sütunu yok.** Doğrulanmış kimlik üretemeyeceğim için
  (oembed denetimi yapılmadı) şartnamenin "asla tahmin etme" kuralı gereği bu
  sütunlar hiç açılmadı.

## 4. SENKRON TESTİ SONUCU

**Koşum:** kilit altında 05:37:12 → 05:39:26, `--tests "*HazirListeler*" --tests "*CsvReader*"`

| Sınıf | Test | Geçti | Kaldı |
|---|---|---|---|
| `HazirListelerSenkronTest` | 10 | 7 | **3** |
| `CsvReaderDeepTest` | 53 | 53 | 0 |
| `CsvReaderTest` | 10 | 10 | 0 |
| `CsvReaderUcDurumSinaviTest` | 33 | 33 | 0 |

### 🔴 Üç kırılmanın HİÇBİRİ LOT A'dan değil

| Kırılan test | Sebep | Kimin |
|---|---|---|
| `assetKopyasiKutuphaneKaynagiylaBirebirAyni` | 35, 36, 37, 39, 40 numaralı dosyalarda kaynak ↔ assets ayrışması | LOT E (mevcut listeleri zenginleştirme, uçuşta) |
| `mukerrerOgeAdlariYalnizcaBilinenlerdenIbaret` | `68_tv_dizileri.csv` içinde "The Office" iki kez | LOT D |
| `yetimAssetVeMukerrerKatalogKaydiYok` | 49-56 ve 65-72 assets'te var, katalogda yok | LOT B ve LOT D (uçuşta) |

**LOT A'nın dört senkron adımı elle tek tek doğrulandı** (gradle'a gerek
kalmadan, koşum sonrası):

```
kaynak ↔ assets birebir : 41 OK · 42 OK · 43 OK · 44 OK · 45 OK · 46 OK · 47 OK · 48 OK
katalog kaydı           : 41-48 sekizi de HazirListeler.kt'de kayıtlı
README tablo satırı     : 8/8 duruyor
```
`katalogOgeSayilariCsvIleAyni`, `herAssetCsvParseEdilirVeBosAdIcermez`,
`herCsvEnAzDortSutunlu`, `readmeTablosuDosyalarVeKatalogaUyar` ve
`readmeOzetSayilariGercekleAyni` testlerinin **hepsi GEÇTİ** — yani LOT A'nın
CSV biçimi, öğe sayıları ve README kaydı doğru.

### ⚠️ Ortak dosyalarda yarış durumu (koordinatöre)

`README.md` ve `HazirListeler.kt` ORTAK dosyalar ve birden çok lot aynı anda
yazıyor. Somut kanıt: ben özeti **48 liste / 2814 öğe** yaptım, koşumdan sonra
baktığımda başka bir lot onu **56 liste / 3140 öğe** yapmıştı — benim
satırlarım korunmuş, çakışma OLMAMIŞ, ama bu şans eseri (ikimiz de dosyanın
farklı yerlerine yazdık).

Daha önemlisi: **senkron testi bu dalgada geçici olarak kırmızı kalacak.** Test
tüm kütüphaneyi bir bütün olarak denetliyor; bir lot dört adımdan üçünü bitirip
dördüncüsünü bitirmemişken koşarsa test kırmızı olur ve *hangi lotun* eksik
olduğu ancak hata mesajı okunarak anlaşılır. Öneri: dalga sonunda tek bir
"kapanış koşumu" yapılsın; ara koşumlarda kırmızı görülürse önce hata
mesajındaki DOSYA NUMARASINA bakılsın, panik yapılmasın.

## 5. KAPSANMAYAN / SONRAKİ ADIM

* Listelerin hiçbirinde **görsel sütunu** yok; LOT E bunları zenginleştirmek
  isterse 41-48 de aday.
* `44_kimyasal_bilesikler` **Erime Noktası** sütununda bazı bileşikler erimeden
  bozunur (CaCO3, NaHCO3, sükroz); bu satırlarda yazan değer *bozunma*
  sıcaklığıdır. Sütun başlığı bunu ayırt etmiyor — ayrı bir sütun ya da not
  eklenebilir.
* `42` listesinde **Doğum Yılı** sütunu MÖ tarihleri negatif sayı olarak
  tutuyor (`-624`). Sıralama motoru sayısal karşılaştırma yaparsa doğru çalışır;
  metin karşılaştırması yaparsa MÖ tarihleri yanlış sıralanır. **Uygulamada
  denenmedi.**
