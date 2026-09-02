# İŞÇİ GÖREVİ — QUIZ MODU (eğitici oyun ekranı)

Depo: `C:\Users\emrem\OneDrive\Belgeler\Projeler\Ranking` (dal:
`ileri-tusu-asagida-crash-fix`). Başka projedeysen bu görevi ALMA.

## FİKİR

Kütüphanede 101 liste var ve çoğunda **sayısal sütun** bulunuyor (nüfus,
yükseklik, yıl, satış, uzunluk, atom ağırlığı...). Sıralama turnuvalarında
doğru cevap ÖZNELDİR — ama bu sayısal sütunlarda doğru cevap **nesneldir**.
Aynı kart yapısından bir eğitim oyunu çıkar:

> "Hangisi daha yüksek?  **Everest** mi  **K2** mi?"
> → kullanıcı seçer → doğru/yanlış + gerçek değerler gösterilir → puan artar

Turnuva motorlarına DOKUNULMAZ; bu ayrı, bağımsız bir ekrandır.

## YAPILACAKLAR

### 1. Veri katmanı — `data/QuizVeri.kt` (yeni dosya)
- Bir hazır listeyi (assets CSV) okuyup **sayısal sütunlarını** bulan yardımcı:
  bir sütun, satırların en az %80'inde sayıya çevrilebiliyorsa "sayısal"dır.
  (`HazirListelerIcerikBekcisiTest` içinde aynı ölçüt var, oradan bak.)
- Sayısal sütunu olan listeleri ve sütun adlarını döndüren fonksiyon.
- Soru üretici: aynı listeden **değerleri farklı** iki rastgele öğe seç,
  soruyu `(öğe A, öğe B, sütun adı, doğru cevap)` olarak üret.
  ⚠️ Değerleri EŞİT olan çiftleri ELE — doğru cevabı olmayan soru sorulmaz.
- CSV okuma için `utils/CsvReader` kullan, yeni ayrıştırıcı YAZMA.

### 2. ViewModel — `ui/viewmodel/QuizViewModel.kt` (yeni dosya)
Durum: seçili liste, seçili sütun, güncel soru, skor (doğru/toplam), seri
(üst üste doğru), son cevabın sonucu (doğru mu + iki gerçek değer).
Eylemler: liste seç, cevapla, sonraki soru, yeniden başla.

### 3. Ekran — `ui/screens/QuizScreen.kt` (yeni dosya)
- Liste seçimi: yalnız sayısal sütunu OLAN listeler listelenir; sütun birden
  çoksa kullanıcı hangisiyle oynayacağını seçer ("Yükseklik", "Nüfus"...).
- Soru ekranı: iki kart (turnuva ekranındaki `TeamSelectionPanel` görünümüne
  benzesin ama ONA DOKUNMA, kendi basit kartını yaz), üstte skor ve seri.
- Cevaptan sonra: doğru/yanlış rozeti + **iki öğenin gerçek değeri**
  ("Everest 8.849 m — K2 8.611 m"). Sonraki soru butonu.
- Oturum sonu: 10 soruda bir özet ("8/10 doğru, en uzun seri 5").

### 4. Navigasyon + giriş noktası
- `navigation/RankingNavigation.kt`: `quiz` rotası.
- `MainMenuScreen`: yeni kart ("Bilgi Yarışması" / "Hangisi Daha Fazla?").
  Kart deseni mevcut `MenuCard` çağrılarıyla aynı olsun; ikon ÇEKİRDEK
  ikon setinden seçilmeli (Icons.Default.* — `Assessment`/`Analytics` gibi
  genişletilmiş ikonlar bu projede DERLENMİYOR, denendi).
- Metinler `strings.xml`'e (mevcut desen).

### 5. Test — `app/src/test/.../QuizVeriTest.kt`
- Sayısal sütun bulma: en az 5 gerçek liste üzerinde ölç, beklenen sütunları
  doğrula (ör. 05_daglar → Yükseklik, 03_ulkeler → Nüfus).
- Soru üretici: 200 soru üret, hepsinde iki öğenin değeri FARKLI olmalı ve
  doğru cevap gerçekten büyük olan olmalı.
- Sayısal sütunu olmayan liste verilince çökmemeli (boş dönmeli).

## KURALLAR
- Turnuva motorlarına (`ranking/`), `RankingViewModel`'e, mevcut puanlama
  ekranına DOKUNMA. Yeni dosyalar + navigasyon/menü bağlantısı yeter.
- Gradle: `oturumlar/GRADLE-KURALI.md` — kilitsiz koşum YOK.
- Derlemeyi kırık bırakma: dosyayı yazınca `compileDebugKotlin` ile doğrula
  (bu gece bir syntax hatası tüm filoyu 20 dakika kilitledi).
- COMMIT ETME — koordinatör toplu alacak.
- Rapor: `oturumlar/QUIZ-MODU-RAPOR.md` (ne yapıldı, test sayısı, kalan iş).
