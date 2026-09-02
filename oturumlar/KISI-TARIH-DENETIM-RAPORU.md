# KİŞİ TARİH ALANLARI DENETİM RAPORU

**Yapan:** OPUS HAZIR KITA 106 (`ranking-1f [ca4c3f]`)
**Tarih:** 2026-09-02
**Görevi veren:** `ranking-71`
**Tetikleyen:** LOT D'de kendi ürettiğim doğum yılı sütununda ölçtüğüm **%20
hata oranı** — aynı hata sınıfının kütüphanenin geri kalanında da olup
olmadığı sorusu.

---

## SONUÇ ÖZETİ

**Korkulan hata sınıfı kütüphanede YOK. Bambaşka bir hata sınıfı VAR.**

- Doğum/ölüm yılları **çok büyük ölçüde doğru**: kapalı ömürlerde (`1815-1852`
  biçimi) dış kaynağa karşı doğrulanan ~70 kayıtta **1 hata** (≈%1,4).
- Asıl kırılganlık **açık uçlu ömürlerde** (`1929-` biçimi): 20 kaydın
  **3'ü yanlış** (%15) — kişi ölmüş, ölüm yılı listeye işlenmemiş.
- **4 hata bulundu, 4'ü de düzeltildi.** 1 kayıt tartışmalı olarak işaretlendi.
- **3 yanlış "düzeltme" önlendi** — tek kaynağa güvenilseydi doğru veri
  bozulacaktı (bkz. § Yöntem notu).

Yani LOT D'deki %20'lik hata benim üretim hatamdı, kütüphanenin sistematik
kusuru değil. Kütüphanenin kusuru **zamanla bayatlama**.

---

## YÖNTEM

Koordinatörün istediği "kaynağa karşı doğrula" adımında bir sorun vardı:
**benim kaynağım kendi belleğim olsaydı denetim dairesel olurdu** — hataları
üreten faküllte hakemlik yapamaz. Bu yüzden iki katmanlı çalışıldı:

**① Belleğe hiç bağlı olmayan makine denetimleri** (kesin karar üretir)
**② Dış kaynak doğrulaması** — Wikipedia API'si (tr + en), açılış cümlesindeki
tarihler. Ayrışma çıkan her kayıt **ikinci wiki'den çapraz doğrulandı.**

Örneklem sistematiktir, rastgele değil: her listeden **her 5. satır** (94 kişi).
Ayrıca örneklemden bağımsız olarak **tüm açık uçlu kayıtlar** (20 adet) ve
örneklem oranı %5'i aşan listede **tam denetim** yapıldı.

### 🔴 Yöntem notu — tek kaynak yetmiyor (3 yanlış düzeltme önlendi)

tr.wikipedia dört kayıtta CSV'den farklı tarih verdi. Hepsini en.wikipedia'dan
çapraz doğruladım; **üçünde CSV haklı çıktı:**

| Kişi | CSV | tr.wikipedia | en.wikipedia | Karar |
|---|---|---|---|---|
| Yıldırım Bayezid | 1360-1403 | 1354 | c. 1360 | **CSV doğru** — dokunulmadı |
| Nevşehirli D. İbrahim Paşa | 1662-1730 | 1660 | c. 1662 | **CSV doğru** — dokunulmadı |
| Tonyukuk | 646-726 | 724 | c. 726 | **CSV doğru** — dokunulmadı |
| Prens Sabahattin | 1877-1948 | 1879 | 1879 | **CSV yanlış** — düzeltildi |

Tek kaynakla çalışılsaydı üç doğru kayıt bozulacaktı. Bu, denetimin kendisinin
hata üretebileceğinin somut ölçümüdür.

---

## ① MAKİNE DENETİMLERİ — hepsi temiz

| Denetim | Kapsam | Bulgu |
|---|---|---|
| Satır içi çelişki: `Yaşadığı Yıllar` başı ≠ `Doğum Yılı` | 42 (50 kayıt) | **0** |
| Mantıksız ömür (doğum>ölüm, ömür>110 veya <5) | 9 liste, ~400 kayıt | **0** |
| Çapraz liste çelişkisi: aynı kişi 2+ listede farklı tarihle | 27 kişi | **0** |
| Nobel yıl dizisi bütünlüğü | 36 (51 kayıt) | **0** — 1975-2025 tam, tekrar yok, boşluk yok |
| Nobel yılı ömür dışında mı | 55 (36 kayıt) | **0** |
| Dönem etiketi ile yıllar uyumsuz mu (Barok/Klasik/Romantik) | 38 (52 kayıt) | **0** |

**Çapraz liste denetimi özellikle değerli:** 27 kişi (Atatürk, Thales, Adam
Smith, İbn Haldun, Karl Marx, Newton, Öklid…) birden çok listede geçiyor ve bu
listeleri farklı oturumlar yazdı. Çelişki çıksaydı birinin yanlış olduğu
**kesin** olurdu. Sıfır çelişki çıktı.

---

## ② DIŞ KAYNAK DOĞRULAMASI — bulunan hatalar

### 🔴 Düzeltilen 4 hata

| # | Liste | Kişi | Önce | Sonra | Kaynak |
|---|---|---|---|---|---|
| 1 | 10_bilim_insanlari | James Watson | `1928-` | `1928-2025` | tr + en wiki ("6 November 2025") |
| 2 | 51_sosyoloji_kuramcilari | Jürgen Habermas | `1929-` | `1929-2026` | tr + en wiki ("14 March 2026") |
| 3 | 55_ekonomi_kuramcilari | Robert Lucas | `1937-` | `1937-2023` | tr + en wiki ("15 May 2023") |
| 4 | 51_sosyoloji_kuramcilari | Prens Sabahattin | `1877-1948` | `1879-1948` | tr + en wiki (13 Şubat 1879) |

İlk üçü **aynı hata sınıfı**: kişi öldü, liste hâlâ yaşıyor gösteriyor.
Dördüncüsü klasik doğum yılı hatası — denetimde bulunan **tek** klasik hata.

Düzeltmeler **hem `liste_kutuphanesi/` hem `assets/` kopyasına** uygulandı,
`diff` ile birebirlik doğrulandı.

### ⚠️ İşaretlenen, DEĞİŞTİRİLMEYEN 1 kayıt

**Attila (24_kumandanlar): `395-453`.** en.wikipedia "c. 406 – 453" diyor;
tr.wikipedia açılışı 434 (saltanat başlangıcı) veriyor. Doğum yılı literatürde
gerçekten tartışmalı ve hiçbir kaynak 395'i açıkça desteklemedi. **Kendi başıma
değiştirmedim** — hem dosya benim lotum değil hem de "c." ile verilen bir
tarihi kesin bir tarihle değiştirmek yeni bir hata olur. Koordinatörün kararı.

---

## LİSTE LİSTE SONUÇLAR

| Liste | Kayıt | Örneklem | Dış kaynakla doğrulanan | Hata | Oran | Durum |
|---|---|---|---|---|---|---|
| 42_unlu_matematikciler | 50 | 10 | 9 | 0 | %0 | Temiz |
| 10_bilim_insanlari | 65 | 13 | 12 + 3 açık uçlu tam | 1 | %7,7 | Açık uçlu sınıfı **tam** tarandı |
| 11_ressamlar | 56 | 12 | 10 | 0 | %0 | Temiz |
| 12_filozoflar | 56 | 12 | 8 | 0 | %0 | Temiz |
| 24_kumandanlar | 50 | 10 | 9 | 0 (1 tartışmalı) | %0 | Attila işaretli |
| 25_devlet_adamlari | 50 | 10 | 8 | 0 | %0 | Temiz |
| 38_klasik_besteciler | 52 | 11 | 8 | 0 | %0 | **Salt okunur** (LOT E'nin açık dosyası) |
| 51_sosyoloji_kuramcilari | 38 | 8 → **38 (tam)** | **38/38** | 2 | %5,3 | **TAM DENETİM yapıldı** |
| 55_ekonomi_kuramcilari | 36 | 8 | 8 + 8 açık uçlu tam | 1 | %12,5 | Açık uçlu sınıfı **tam** tarandı |
| 36_nobel_edebiyat | 51 | — | yapısal denetim | 0 | %0 | Yıl dizisi kusursuz |

`51` örneklemde %5 eşiğini aştığı için koordinatörün kuralı gereği tam denetime
alındı: **38 kaydın 38'i** Wikipedia'ya karşı doğrulandı, 36'sı birebir tuttu.

`10` ve `55` de eşiği aştı; ama her ikisinde de hata **yalnızca açık uçlu
sınıftaydı** ve o sınıfın **tamamı** zaten tarandı (10'da 3/3, 55'te 8/8).
Kapalı ömürlerde örneklem sıfır hata verdi.

---

## KALAN RİSK

1. **Açık uçlu kayıtlar tekrar bayatlayacak.** Şu an 17 kişi `YYYY-` biçiminde
   ve yaşıyor. Bunlar zamanla yeniden yanlışa düşer — bugün doğru olmaları
   kalıcı değil. **Öneri:** bu 17 kayıt için düzenli (yılda bir) bir tazeleme
   denetimi; ya da kütüphaneye "son doğrulama tarihi" notu.
2. **Kapalı ömürlerin tamamı doğrulanmadı.** ~400 kayıttan ~70'i dış kaynakla
   görüldü. Ölçülen hata oranı %1,4; kalan ~330 kayıtta beklenen hata sayısı
   4-5 civarı. Tam doğrulama isteniyorsa ayrı ve uzun bir iş.
3. **38_klasik_besteciler denetlenmedi, yalnız örneklendi** (11/11 temiz) —
   LOT E'nin açık dosyası olduğu için dokunulmadı. LOT E kapanınca tam denetim
   yapılabilir.
4. **Antik/ortaçağ kayıtları yapısal olarak belirsiz.** Attila, Tonyukuk,
   Bayezid örneklerinde kaynaklar birbirini tutmuyor. Bu listelerde "hata" ile
   "kaynak ayrışması" ayrımı ancak kaynak belirtilerek çözülür.

---

## LOT D'YE GERİ DÖNÜŞ — kendi işimin denetimi

Bu denetimin çıkış noktası kendi hatamdı. Sonuç şunu gösteriyor: **hata
kütüphanenin değil, üretim yönteminin özelliğiydi.** Var olan listeler
muhtemelen daha dikkatli/kaynak bakılarak yazılmış; ben LOT D'de 50 satırlık
bir sütunu tek seferde ezberden üretmeye çalıştım ve %20 hata verdim.

**Çıkarılacak kural:** kişi doğum yılı gibi alanlar tek seferde ezberden
üretilmemeli; ya dış kaynakla doğrulanmalı ya da hiç konmamalı. LOT D'de
sütunu kaldırma kararı bu ölçümle geriye dönük olarak doğrulanmış oldu.
