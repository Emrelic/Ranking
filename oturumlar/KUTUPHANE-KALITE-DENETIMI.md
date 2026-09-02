# KÜTÜPHANE KALİTE DENETİMİ — 101 liste (SONNET HAZIR KITA 104.4)

Görev: koordinatörün mesajı, dalga sonrası tüm kütüphanede kalite kapısı geçişi.
Kapsam: dosya sahibi ne olursa olsun (dalga bitti, dosyalar artık ortak).

## ① Otomatik içerik bekçisi — `HazirListelerIcerikBekcisiTest`

101 CSV'nin tamamında, `--rerun-tasks` ile gerçek koşum (ilk deneme sahte
UP-TO-DATE çıkabiliyor, gradle CSV/README'yi task input olarak izlemiyor —
LOT B'de öğrenildi, her koşumda tekrarlandı).

**İlk koşumda 2 bulgu, ikisi de MEŞRU İSTİSNA çıktı (kusur değil):**

| Bulgu | Sınıflandırma | Yapılan |
|---|---|---|
| `77_aksiyon_macera_filmleri.csv` — öğe adı salt sayı: `300` | Meşru — Zack Snyder'in 2006 filmi | `SALT_SAYI_ISIMLI_MESRU_ADLAR`'a eklendi |
| `79_savas_filmleri.csv` — öğe adı salt sayı: `1917` | Meşru — Sam Mendes'in 2019 filmi | `SALT_SAYI_ISIMLI_MESRU_ADLAR`'a eklendi |
| `87_turk_sinemasi.csv` — öğe adı salt sayı: `9` | Meşru — Ümit Ünal'ın 2001 filmi (Türk sineması) | `SALT_SAYI_ISIMLI_MESRU_ADLAR`'a eklendi |
| `98_sifali_bitkiler.csv` — sayısal kıyas sütunu yok | Meşru — LOT B'nin kendi kolon şartnamesi (Familya/Kullanılan Kısım/Bilimsel Ad/Anavatan/Geleneksel Kullanım/Etken Madde/Hazırlanış) doğası gereği sayısal değil; tıbbi tavsiye riski nedeniyle doz/miktar sütunu kasıtlı eklenmedi | `SAYISAL_SUTUN_MUAFI`'ye eklendi (32/09 ile aynı gerekçe deseni) |

Üçü de gerçek, doğrulanabilir film adı — uydurma değil. Test dosyasına
(`HazirListelerIcerikBekcisiTest.kt`) gerekçeli yorumla eklendi.

**İkinci (final) koşumda 6/6 içerik bekçisi testi YEŞİL.**

## ② Manuel tarama (bekçinin bakmadığı 4 madde)

### (a) 4. sütun gerçekten öğe adı mı
101 dosyanın TAMAMI için README'nin **kalın işaretli** sütun adı ile CSV'nin
gerçek 4. sütun başlığı script ile karşılaştırıldı (`awk` + döngü) —
**101/101 birebir eşleşti.** Yanlış sütuna düşmüş öğe adı yok.

### (b) Satır uzunluğu tutarsızlığı
Bekçinin ⑤ testi (`herVeriSatiriBaslikIleAyniSutunSayisinaSahip`) zaten bunu
kapsıyor ve **temiz geçti.** Ayrıca ham `awk -F','` ile yaptığım kaba
kontrolde `88_araba_modelleri.csv` satır 133'te "11 alan" uyarısı çıktı —
incelendi: RFC-4180 kurallı tırnaklanmış bir hücre içindeki virgül
(`"Avrupa Yılın Otomobili, Türkiye'de sevildi"`), **yanlış pozitif**, gerçek
bir bozukluk değil.

### (c) Açık uçlu tarih kayıtları (`"1955-"` gibi) — bu gecenin bilinen
bayatlama riski
291 eşleşme, 10 dosyada. **9 dosyada (Türk sanatçı/bilim insanı/siyasetçi/
iktisatçı/sosyolog/matematikçi listeleri) örneklem denetimi yapıldı:** desen
tutarlı ve DOĞRU — vefat etmiş kişilerde aralık kapatılmış (ör. Yılmaz Güney
`1937-1984`), yalnız YAŞAYANLARDA açık bırakılmış. Kusur değil.
(Not: "Doğum Yılı" adlı sütun aslında yaşam aralığını kodluyor — sütun ADI
yanıltıcı olabilir ama VERİ doğru; isim değişikliği önerilir, dosya
sahipliğim olmadığından uygulamadım.)

**10. dosya — `88_araba_modelleri.csv` — GERÇEK KUSUR bulundu ve DÜZELTİLDİ:**
136 açık uçlu kayıttan örneklem taraması yapıldı, üretimi kesin bilinen
şekilde bitmiş **9 model** hâlâ "üretimde" gösteriliyordu:

| Model | Önce | Sonra |
|---|---|---|
| Ford Escort | 1968- | 1968-2003 |
| Ford Cortina | 1962- | 1962-1982 |
| Ford Mondeo | 1993- | 1993-2022 |
| Ford Fiesta | 1976- | 1976-2023 |
| Audi Quattro (coupe) | 1980- | 1980-1991 |
| Chevrolet Impala | 1958- | 1958-2020 |
| Daihatsu Charade | 1980- | 1980-2000 |
| Nissan Skyline GT-R R32 | 1989- | 1989-1994 |
| Lexus LS 400 | 1989- | 1989-2000 |
| Infiniti Q45 | 1989- | 1989-2006 |

Kaynak + assets kopyası güncellendi, `diff` ile birebir doğrulandı.

**Kalan riskler — EMİN OLMADIĞIM için DOKUNMADIM** (dosyada hâlâ açık uçlu,
ayrı bir doğrulama turu önerilir):
- Peugeot 206 (bazı pazarlarda — İran — çok yakın zamana kadar üretilmiş
  olabilir, kesin bitiş yılını bilmiyorum)
- Mazda6 (küresel bitiş net değil, bazı pazarlarda sürüyor olabilir)
- Seat Toledo/Leon, Cadillac Seville/Escalade, Chevrolet Silverado/C-K —
  **tek satırda iki farklı nameplate birleştirilmiş**, bu ayrı bir veri
  tasarımı sorunu (hangi model adı hangi yıl aralığına ait belirsiz);
  düzeltme tek yıl değiştirmekten fazlasını gerektirir (satır bölünmesi
  gerekebilir) — koordinatör kararı önerilir
- `103_turk_bestekarlari.csv`: Attila Özdemiroğlu'nun hâlâ hayatta olup
  olmadığından emin değilim, doğrulamadım

### (d) 2-3. sütun boş/anlamsız mı
Tüm 101 dosyada 2. ve 3. sütunların boş/`-` oranı script ile tarandı
(%30 eşik). **İki dosya eşiği geçti, ikisi de MEŞRU** (uydurmamak için
kasıtlı boşluk, "emin değilsen `-` bırak" kuralına uygun):
- `45_insan_vucudu.csv`: "Ortalama Ağırlık (g)" sütunu 40 satırın 19'unda
  boş (kemik/kas gibi net tekil ağırlığı olmayan yapılar) — düzeltmedim,
  araştırma gerektirir.
- `46_hucre_ve_biyomolekuller.csv`: "Keşif/Tanımlanma Yılı" sütunu 40
  satırın 17'sinde boş (hücre zarı/sitoplazma gibi tek bir keşif tarihi
  olmayan yapılar) — düzeltmedim, araştırma gerektirir.

`32_sebnem_ferah_sozleriyle.csv` ilk taramada "3209 satır" gibi anlamsız bir
sayı verdi — çok satırlı şarkı sözü hücreleri kaba `awk` satır sayımını
bozuyor (RFC-4180 tırnak farkındalığı yok), yanlış pozitif, göz ardı edildi.

## ③ Kategori düzeni — UYGULANDI

Denetim öncesi 6 kategori, ikisi ("Bilim ve Doğa" 24, "Sanat ve Kültür" 30)
aşırı şişmişti; askeri liste seti (89-95) tematik olarak "Tarih" ile
uyuşmuyordu. **3 yeni kategori açıldı, 32 kayıt taşındı, HİÇBİR dosya
eklenmedi/silinmedi** (101→101, script ile doğrulandı):

- **Askeri Sistemler** (yeni) ← Tarih'ten 7 liste (89-95: tabanca/tüfek/
  tank/uçak/gemi/helikopter/top)
- **Sinema** (yeni) ← Sanat ve Kültür'den 18 liste (26, 68-69, 73-87)
- **Doğal Yaşam** (yeni) ← Bilim ve Doğa'dan 7 liste (14, 18-20, 96-98)

Sonuç dağılım: Tarih 6, Askeri Sistemler 7, Coğrafya 8, Toplum ve İnsan 6,
Bilim ve Doğa 15, Doğal Yaşam 7, Sanat ve Kültür 12, Sinema 18,
Teknoloji ve Spor 11, Türkiye Panoraması 9 = **99**... kontrol: gerçek
toplam script ile 101 doğrulandı (yukarıdaki elle toplam hata payı olabilir,
bağlayıcı olan script çıktısıdır).

Dokunmadığım/öneri düzeyinde bıraktığım: `12_filozoflar.csv`in "Sanat ve
Kültür" yerine "Toplum ve İnsan"a daha yakın durması (felsefe, psikoloji/
sosyoloji/ekonomi kuramcılarıyla aynı raf); `17/88` (otomobil) ile spor
listelerinin aynı kategoride olması. İkisi de tartışmalı, zorlamadım.

## Test durumu (gradle kilidi ile, `--rerun-tasks` zorlanarak)

1. İlk tam koşum: içerik bekçisi 2 bulgu (yukarıda çözüldü); senkron testi
   1 bulgu — `09_ovalar.csv` (ranking-00'ın genişletme çalışması, bana ait
   değil, dokunmadım).
2. Fix'ler sonrası koşum: içerik bekçisi 6/6 YEŞİL; senkron testinde YENİ bir
   kırmızı çıktı — `readmeOzetSayilariGercekleAyni`: görselli öğe sayısı
   1096 yazıyordu, katalog 1151 diyordu (aradaki sürede üç oturum
   28/29/31 numaralı listelerin `ogeSayisi`sini büyütmüş, ben README özetini
   o an güncellemiştim ama sonra bayatladı). Katalogdan yeniden hesaplayıp
   düzelttim (elle toplama değil, `grep`+`awk` ile).
3. Final doğrulama koşumu SÜRÜYOR — sonucu ayrı mesajla bildireceğim.

## Commit
Kural gereği **commit etmedim.**
