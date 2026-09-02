# LOT B — SOSYAL BİLİMLER LİSTELERİ (49-56) · RAPOR

**İşçi:** OPUS HAZIR KITA 104 (`ranking-fd`) · **Şartname:** `oturumlar/LISTE-GENISLETME-PLANI.md` LOT B
**Tarih:** 2 Eylül 2026 · **Koordinatör:** `ranking-71`
**Sınır:** yalnız `liste_kutuphanesi/`, `app/src/main/assets/hazir_listeler/`,
`data/HazirListeler.kt`, `liste_kutuphanesi/README.md`. Motor/ViewModel/ekran DEĞİŞMEDİ.

---

## 1. TESLİM EDİLEN — 8 liste, 326 öğe

| # | Dosya | Öğe | Sütun | Sıralanacak Öğe (4. sütun) |
|---|-------|-----|-------|---------------------------|
| 49 | 49_dunya_dilleri.csv | 31 | 8 | Dil |
| 50 | 50_psikoloji_akimlari.csv | 34 | 8 | Akım |
| 51 | 51_sosyoloji_kuramcilari.csv | 38 | 8 | Kuramcı |
| 52 | 52_turkiye_illeri.csv | 81 | 8 | İl |
| 53 | 53_antik_uygarliklar.csv | 40 | 8 | Uygarlık |
| 54 | 54_dunya_dinleri.csv | 32 | 9 | Din veya İnanç Sistemi |
| 55 | 55_ekonomi_kuramcilari.csv | 36 | 8 | İktisatçı |
| 56 | 56_unlu_psikoloji_deneyleri.csv | 34 | 8 | Deney |

Katalog yerleşimi: **53** → Tarih · **52** → Coğrafya · kalan altısı YENİ
**"Toplum ve İnsan"** kategorisi. README tablosuna 8 satır eklendi, özet cümlesi
katalog gerçeğine göre güncellendi.

---

## 2. VERİ DÜRÜSTLÜĞÜ — ne doğrulandı, ne doğrulanmadı

### 52 · Türkiye İlleri — 81/81 kaynaktan
Nüfus (2025) ve yüzölçümü değerlerinin **tamamı** `tr.wikipedia` "Türkiye'nin illeri"
tablosundan (TÜİK ADNKS) alındı; tek bir sayı elle yazılmadı. **Nüfus yoğunluğu
sütunu hesaplanmıştır** (betikle, nüfus ÷ yüzölçümü, yuvarlanmış) — aritmetik hata
riski böylece sıfırlandı.

🔍 **Şüphe ve doğrulaması:** kaynak tabloda Siirt ve Sinop'un yüzölçümü birebir aynı
çıktı (5.717 km²). Kopyalama hatası olabileceğini düşünüp **ikisini de kendi il
sayfalarından ayrı ayrı** doğruladım: Sinop 5.717 km², Siirt 5.718 km². Gerçekten
neredeyse aynılar — hata değil. Siirt için kaynaklar arasında ±1 km² fark var; tablo
içi tutarlılık bozulmasın diye 5.717 bırakıldı. (Nüfus değerleri de tuttu: Sinop
225.848, Siirt 332.369.)

"Öne Çıkan Özelliği" sütunu niteliksel ve kısa tutuldu (coğrafi/tarihî işaret).

### 49 · Dünya Dilleri — 31 satır, ve NİÇİN 50 değil
Konuşan sayıları Ethnologue 2026 verisinden (Wikipedia'nın iki listesi: ana dili
≥50 milyon olan 29 dil + toplam konuşan sıralamasının ilk 15'i). Kaynakta karşılığı
olmayan hiçbir sayı yazılmadı, "-" konuldu.

📌 **Liste 50'ye çıkarılabilirdi ama çıkarılmadı**: 50 milyon eşiğinin altındaki
dillerin konuşan sayısı elimdeki kaynakta yok; eklemek için sayıları tahmin etmek
gerekirdi. Şartnamenin 3. kuralı (uydurma yok) sayı şişirmeye ağır basar — 31 satır
gerçek, 50 satır yarı-uydurma olurdu.

### 54 · Dünya Dinleri — rakamın kaynağı SÜTUN olarak yazıldı
Bu listede 9. bir sütun açtım: **"Rakam Kaynağı"**. Her satır rakamının nereden
geldiğini kendisi söylüyor:
- **Pew 2020** (5 satır): Hristiyanlık 2.4 milyar · İslam 2.1 milyar · Hinduizm 1.2
  milyar · Budizm 338 milyon · (Pew'ün "bağlantısız" kategorisi listeye alınmadı,
  din değil).
- **Vikipedi derlemesi** (9 satır): Şintoizm 89 milyon · Sihizm 25-30 milyon ·
  Yahudilik 15 milyon · Taoizm 12-173 milyon · Bahailik 7.3 milyon · Konfüçyanizm
  6-7 milyon · Caynizm 4-5 milyon · Cao Dai 1.1-3 milyon · Tenrikyo 1.2 milyon ·
  Zerdüştlük 121.962.
- **"-"** (18 satır): güvenilir küresel rakam bulunamadı; bu satırlar niteliksel
  sütunlarla (kurucu, kutsal metin, ibadet yeri, doğuş bölgesi) doldu.

Aralıklı değerler ("25-30 milyon") **aralık olarak** bırakıldı, ortalaması alınıp
tek sayıya indirilmedi — indirmek kaynakta olmayan bir kesinlik üretirdi.

### 50 · 51 · 53 · 55 · 56 — istikrarlı bilgi tercihi
Bu beş listede sütunlar bilerek **oynak sayı içermeyecek** biçimde seçildi: kurucu,
dönem, temel eser, anahtar kavram, kurum, bulgu. Bunlar ansiklopedik olarak sabit
bilgilerdir. 55'te Nobel yılı yalnız emin olunan 19 iktisatçıya yazıldı, diğerlerinde
"-" (ödül almamış ya da 1969 öncesi).

**Örnekleme yapılmadı; alan alan karar verildi:** sayısal/oynak alanlar ya kaynaktan
alındı (49, 52, 54) ya hiç açılmadı (50, 51, 53, 55, 56).

---

## 3. SENKRON BEKÇİSİ KOŞUMU (gradle kilidi altında)

`./gradlew testDebugUnitTest --tests "*HazirListelerSenkronTest*"` → **10 test, 2 kırmızı.**

🟢 **LOT B'nin sekiz listesi bütün kapıları geçti**: parse, boş ad yok, asset↔kaynak
birebir aynı, katalog öğe sayıları CSV ile aynı, README tablosu ve özet sayıları
tuttu, yetim asset/mükerrer kayıt yok, mükerrer öğe adı yok, en az dört sütun.

🔴 **İki kırmızının ikisi de BAŞKA LOTLARIN** (ölçüldü, dosya adlarıyla):

1. `assetKopyasiKutuphaneKaynagiylaBirebirAyni` — sekiz dosyada kaynak assets'ten
   BÜYÜK: `09_ovalar` (5096/3006 bayt), `29_heykeller` (12476/7333),
   `31_muzik_aletleri` (11799/7602), `35_dunya_kupasi_turnuvalari`,
   `36_nobel_edebiyat_odulleri` (11038/3486), `37_gunes_sistemi` (9394/2092),
   `39_yaz_olimpiyatlari`, `40_programlama_dilleri`.
   ⇒ Bu tam olarak **LOT E'nin görev listesi** (mevcut listeleri büyütme + görsel
   sütunu ekleme). `liste_kutuphanesi` güncellenmiş, **assets kopyası alınmamış**.
   Dörtlü senkronun ikinci ayağı eksik.

2. `mukerrerOgeAdlariYalnizcaBilinenlerdenIbaret` — `68_tv_dizileri.csv`: **[The Office]**
   ⇒ **LOT D'nin** listesi. Muhtemelen meşru (İngiliz ve Amerikan versiyonu); o zaman
   ya ad ayrıştırılmalı ("The Office (BD)" / "The Office (ABD)") ya testteki
   `BILINEN_MUKERRERLER` listesine eklenmeli. Kararı sahibinin vermesi gerekir.

**Bu iki dosya grubuna DOKUNMADIM.** Kural 7 başkasının satırını silmeyi yasaklıyor;
başkasının dosyasını "düzeltmek" de aynı kapıya çıkar — hem onların yarım işini
bozardım hem de rakamlarını uydurmuş olurdum.

ℹ️ Koşum sırasında README tablo testi GEÇTİ: LOT D eksik tablo satırlarını ben
ölçtükten sonra eklemiş. Yani o ayrışma kapandı, kalan iki kırmızı yukarıdakiler.

---

## 4. COMMIT DURUMU

Commit ALINMADI. İki gerekçe üst üste bindi: (1) bu depoda commit yıldızlı komuta
bağlı ve kullanıcımdan onay gelmedi, (2) koordinatör `ranking-71` bu dalgada
işçilerin commit etmediğini, kapanışta toplu alacağını bildirdi. Dosyalar çalışma
ağacında hazır bekliyor:

```
liste_kutuphanesi/49..56_*.csv                 (8 yeni)
app/src/main/assets/hazir_listeler/49..56_*.csv (8 yeni, birebir kopya)
app/src/main/java/com/example/ranking/data/HazirListeler.kt  (8 kayıt + 1 yeni kategori)
liste_kutuphanesi/README.md                     (8 tablo satırı + özet)
```

---

## 5. AÇIK BIRAKILANLAR

- **49 Dünya Dilleri 31 satır** — 50 milyon altı diller için konuşan sayısı kaynağı
  bulunursa liste büyütülebilir (Ethnologue tam sürümü ya da UNESCO verisi).
- **54'te 18 dinin inanan sayısı "-"** — güvenilir küresel rakam bulunamadı.
- **52'de "Öne Çıkan Özelliği"** sütunu tek tek doğrulanmadı; coğrafi/tarihî genel
  bilgi düzeyinde tutuldu (Nemrut, Safranbolu, Pamukkale gibi tartışmasız işaretler).
- Bu listelerin hiçbirinde **görsel/YouTube sütunu yok** — görsel doğrulaması
  (oembed) bu lotun kapsamı dışındaydı; LOT E'nin zenginleştirme işine aday.
