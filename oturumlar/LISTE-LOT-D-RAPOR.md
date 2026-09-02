# LOT D RAPORU — Spor, Popüler Kültür, Teknoloji (65-72)

**Yapan:** OPUS HAZIR KITA 106 (`ranking-1f [ca4c3f]`)
**Tarih:** 2026-09-02
**Görevi veren:** `ranking-71` (liste genişletme dalgası koordinatörü)
**Plan:** `oturumlar/LISTE-GENISLETME-PLANI.md` — LOT D

## Özet

**8 liste · 478 öğe · her listede 8 sütun.** Hedef "en az 30 öğe, en az 6 sütun"
idi; en küçük liste 55 öğe oldu.

| # | Dosya | Öğe | Sıralanacak Öğe (4. sütun) | Sayısal Kıyas Sütunu |
|---|-------|-----|---------------------------|----------------------|
| 65 | 65_olimpik_spor_dallari.csv | 55 | Spor Dalı | Olimpiyata Giriş Yılı |
| 66 | 66_efsane_sporcular.csv | 55 | Sporcu | Başlıca Ünvan Sayısı |
| 67 | 67_bilgisayar_oyunlari.csv | 61 | Oyun | Çıkış Yılı |
| 68 | 68_tv_dizileri.csv | 64 | Dizi | Başlangıç Yılı, Sezon Sayısı |
| 69 | 69_animasyon_filmleri.csv | 68 | Film | Yıl |
| 70 | 70_teknoloji_sirketleri.csv | 59 | Şirket | Kuruluş Yılı |
| 71 | 71_icatlar_ve_mucitleri.csv | 58 | İcat | Yıl |
| 72 | 72_uzay_gorevleri.csv | 58 | Görev | Fırlatma Yılı |

Dörtlü senkron tek commit'te yapıldı: `liste_kutuphanesi/` + `assets/hazir_listeler/`
(birebir, `diff` ile doğrulandı) + `HazirListeler.kt` kaydı + `README.md` tablo
satırı ve özet cümlesi.

Kategori yerleşimi: 65/66/67/70/71 → **Teknoloji ve Spor** · 68/69 → **Sanat ve
Kültür** · 72 → **Bilim ve Doğa**.

---

## 🔴 VERİ DÜRÜSTLÜĞÜ — ne doğrulandı, ne doğrulanmadı

Bu bölüm planın 3. kuralının karşılığıdır. **İnternet doğrulaması yapılmadı;**
veriler model bilgisinden üretildi. Bu yüzden hangi alan sınıfına ne kadar
güvenilebileceğini açıkça ayırıyorum.

### Kaldırılan sütun — bulunan gerçek kusur

**66'da "Doğum Yılı" sütunu yazıldı, sonra TÜMÜYLE KALDIRILDI.** Sebebi:
sütunu yazdıktan sonra kendi kendime denetledim ve 50 satırda **yaklaşık 10
hata** buldum — Muhammed Ali 1942 yerine 1936, Johan Cruyff 1947 yerine 1945,
Kenenisa Bekele 1982 yerine 1979, Sergey Bubka 1963 yerine 1959, Mike Tyson
1966 yerine 1962, Katie Ledecky 1997 yerine 1994, Hicham El Guerrouj 1974
yerine 1972, Steffi Graf 1969 yerine 1970…

Yani **beşte bir hata oranı**. Kural "emin olmadığın alanı boş bırak" dediği
için sütunun tamamı atıldı ve yerine ezberden güvenilir olan "Zirve Dönemi"
(on yıl çözünürlüğünde) kondu. Bu, listeyi zayıflatmıyor: sıralama turnuvası
için "Başlıca Ünvan Sayısı" zaten daha iyi bir kıyas sütunu.

**Aynı sebeple 67'ye SATIŞ RAKAMI KONMADI.** Koordinatör satışı kıyas sütunu
olarak önermişti; ama satış rakamları hem zamanla değişiyor hem de ezberden
±%20 sapıyor. Yerine "Çıkış Yılı" kıyas sütunu olarak bırakıldı. Doğrulanmış
satış verisi isteniyorsa ayrı bir görev olarak verilmeli.

### Alan sınıflarına göre güven düzeyi

| Alan sınıfı | Güven | Gerekçe |
|---|---|---|
| Öğe adları (4. sütun) | Yüksek | Hepsi yaygın bilinen adlar |
| Kurum/stüdyo/ajans/geliştirici | Yüksek | Kurumsal kimlikler sabit |
| Ülke, tür, kategori, teknik | Yüksek | Sınıflandırma bilgisi |
| Yıl — olimpiyat, icat, uzay, film, oyun, şirket | Orta-yüksek | Bunlar "olay yılı"; kişi doğum yıllarından çok daha sağlam |
| Kişi doğum yılları | **Düşük — bu yüzden hiç kullanılmadı** | Ölçüldü, %20 hata |
| Sezon sayısı (68) | Değişken | Emin olunmayanlar `-` bırakıldı |

### `-` ile boş bırakılan alanlar (uydurma yerine)

- **68**: devam eden ya da emin olunmayan dizilerde Sezon Sayısı / Bitiş Yılı
  (The Simpsons, Grey's Anatomy, True Detective, X-Files, Twin Peaks, Prison
  Break, Doctor Who, Black Mirror, Stranger Things ve Türkiye dizilerinin çoğu)
- **69**: Sarı Denizaltı ve Watership Down'ın yapım şirketi
- **70**: ASML, SK Hynix, ARM, SAP, Fujitsu, Canon kurucuları; Yandex merkezi
- **71**: GPS ve sabit disk yaygınlaşması gibi tek mucidi olmayan kalemler
- **66**: tek sayıya indirgenemeyen ünvanlarda (Mike Tyson) `-`

### Ayıklananlar

Yazım sırasında dört satır "ad? " biçiminde yer tutucu olarak kalmıştı
(66'da Ronald Koeman, Miguel Indurain, Roy Jones Jr., Karch Kiraly; 70'te
Symbolics). **Hepsi silindi** — yer tutucu bir satır turnuvada "Ronald Koeman?"
adlı bir öğe üretirdi. 66'da Indurain ayrıca doğru verisiyle yeniden eklendi.

Yazım sırasında düzeltilen ad hataları: 65'te "Sutopu Dışı Atlama" → **Su
Atlama** (1904) ve "Okçuluk Dışı Hokey" → **Çim Hokeyi** (1908); 69'da
"Wallace ve Gromit: Koyun Kapan" → **Yaramaz Tavşanın Laneti**, "Kimin Adı?"
→ **Your Name**, "Amerikan Kuyruğu" → **An American Tail**.

---

## Biçim doğrulaması

Commit öncesi makineyle denetlendi:

- Her dosyanın **her satırında tam 8 alan** var (`awk -F, 'NF!=8'` → sıfır bulgu).
  Bu kritik: eksik alanlı bir satırda 4. sütun kayar ve öğe adı yanlış hücreden
  gelir (bkz. `CsvReaderUcDurumSinaviTest` — `belgeleme_bozukSatir_...`).
- **Hiçbir satırda 4. sütun boş ya da `-` değil** — boş adlı satır parser
  tarafından sessizce düşürülürdü.
- Hücre içinde tırnak gerektiren virgül yok; tüm alanlar tırnaksız güvenli.
- `liste_kutuphanesi/` ↔ `assets/` kopyaları `diff` ile birebir doğrulandı.
- Katalogda yetim asset yok, mükerrer kayıt yok (commit öncesi tarandı).

## Sonradan yakalanan kusur — mükerrer öğe adı

Koordinatörün senkron bekçisi **68'de "The Office" adının iki kez** geçtiğini
yakaladı. Gerçek hataydı: ABD (2005, NBC) ve BBC (2001) versiyonları aynı adla
duruyordu. İkisi de değerli olduğu için silinmedi, adlar ayrıldı —
**"The Office (ABD)"** ve **"The Office (BBC)"**. Her iki kopyada uygulandı,
`diff` ile birebirlik yeniden doğrulandı.

Bunun üzerine LOT D'nin sekiz dosyası mükerrer öğe adı için baştan tarandı:
**başka mükerrer yok.**

## Senkron testi

`HazirListelerSenkronTest` gradle kilidi altında koşuldu: **10 testten 1'i
kırmızı** — `assetKopyasiKutuphaneKaynagiylaBirebirAyni`.

**Kırmızı LOT D'den DEĞİL.** Tüm kütüphane tarandı; kaynak ile assets şu dokuz
dosyada ayrışmış: 09_ovalar, 29_heykeller, 31_muzik_aletleri,
35_dunya_kupasi_turnuvalari, 36_nobel_edebiyat_odulleri, 37_gunes_sistemi,
38_klasik_besteciler, 39_yaz_olimpiyatlari, 40_programlama_dilleri. Hepsi
**LOT E'nin görev tanımındaki** dosyalar ve ayrışmanın yönü de bunu doğruluyor
— kaynak ileride, assets geride (09: 45↔30 öğe, 29: 40↔27, 37: 50/10 sütun ↔
35/9 sütun, 40: aynı öğe sayısı ama kaynakta bir sütun fazla). LOT E kütüphane
tarafını genişletmiş, assets kopyasını henüz atmamış.

**LOT D'nin sekiz dosyasında ayrışma yok** — "The Office" düzeltmesi sonrası
dahil, sekizi de `diff` ile tek tek doğrulandı.

Not — kendi hatam: sonuç gelmeden önce koordinatöre "koşum bayat, The Office
düzeltmesinden önce başladı" diye yazmıştım. Kırmızı olan test mükerrer ad
testi değilmiş; hangi testin düştüğüne bakmadan varsayımda bulunmuşum.
Koordinatörün kuralı ("kırmızı görünce önce hata mesajındaki dosya numarasına
bak") tam bunu önlüyor.

Commit yapılmadı — koordinatör lotları toplu alacağını bildirdi.

## Kütüphanenin yeni durumu

Toplam **64 liste**, **3618 öğe**, 742'si görselli. LOT D öncesi 56 liste /
3140 öğeydi.

## Notlar

- Görsel 🖼 / YouTube sütunu bu lotta **hiç kullanılmadı**: plan yalnız
  doğrulanmış kimlik yazılmasına izin veriyor, doğrulama yapılmadı. LOT E
  bu listelere görsel eklemek isterse kaynak doğrulamasıyla eklenebilir.
- 68'de Türkiye dizilerine ayrı bir blok ayrıldı (14 dizi) — kütüphanenin
  Türkiye içeriği zayıftı.
- Motorlara, ViewModel'e ve ekranlara dokunulmadı (plan kuralı 6).
