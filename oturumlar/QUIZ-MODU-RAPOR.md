# QUIZ MODU RAPORU

İşçi: SONNET HAZIR KITA 104.7 (oturum: ranking-7d)
Tarih: 2026-09-03
Şartname: `oturumlar/QUIZ-MODU-GOREV.md`

## Yapılan

### 1. Veri katmanı — [QuizVeri.kt](../app/src/main/java/com/example/ranking/data/QuizVeri.kt)
- `sayisalDegerCikar(metin)`: metindeki ilk sayıyı çıkarır; "MÖ 776" gibi
  öneki tanıyıp negatif değer üretir. ⚠️ Bilinçli sınırlama: GERÇEK büyüklüğü
  değil, listedeki notasyonla TUTARLI bir sayı üretir ("8.849 m" → 8.849) —
  kıyas için yeterli çünkü aynı sütundaki tüm değerler aynı notasyonla
  yazılmış, sıralama bozulmaz. Ekranda HER ZAMAN ham metin gösterilir.
- Context-bağımlı ve Context-bağımsız (`...FromRows`) fonksiyonlar AYRIŞTIRILDI
  — çekirdek mantık (sütun bulma, soru üretme) JVM biriminde test edilebilir,
  yalnız assets okuma Context ister.
- `sayisalSutunlariBulFromRows`: `HazirListelerIcerikBekcisiTest` ile AYNI ölçüt
  (bir sütun, boş/"-" olmayan değerlerinin ≥%80'i sayıya çevrilebiliyorsa
  "sayısal"). "No" ve öğe adı sütunu (4. sütun) hariç tutulur.
- `soruUretFromRows`: değerleri FARKLI iki öğe seçer (30 rastgele deneme,
  bulamazsa tüm çiftleri tarar); uygun çift yoksa ÇÖKMEDEN null döner.
- `QUIZ_ICERIK_DISI`: 33/34 (sıralama motoru test listeleri — öğe adının
  kendisi sayı) quiz kapsamı dışına alındı, bkz. § Bulgular ③.
- CSV okuma: production `CsvReader.parseText` kullanıldı, yeni ayrıştırıcı
  YAZILMADI (kural gereği).

### 2. ViewModel — [QuizViewModel.kt](../app/src/main/java/com/example/ranking/ui/viewmodel/QuizViewModel.kt)
Durum: oynanabilir listeler, seçili liste/sütun, güncel soru, skor
(doğru/toplam), seri + en uzun seri, son cevap sonucu. Eylemler: liste seç
(tek sayısal sütunu varsa direkt başlar), sütun seç, cevapla (çift sayım
engelli), sonraki soru, yeniden başla, seçime dön.

### 3. Ekran — [QuizScreen.kt](../app/src/main/java/com/example/ranking/ui/screens/QuizScreen.kt)
Üç alt ekran: liste seçimi (arama YOK, 98 liste kısa — gerekirse sonraki
dalgada eklenir) → sütun seçimi (birden fazlaysa) → oyun ekranı (iki kart,
üstte skor/seri, cevaptan sonra doğru/yanlış rozeti + iki öğenin GERÇEK ham
değeri, "Sonraki Soru" / "Yeniden Başla"). Turnuva ekranının bileşenlerine
(`TeamSelectionPanel` vb.) DOKUNULMADI, kendi basit `QuizKart` composable'ı
yazıldı. İkonlar çekirdek setten: `PlayArrow`, `CheckCircle`, `Clear`.

### 4. Navigasyon + giriş noktası
- [RankingNavigation.kt](../app/src/main/java/com/example/ranking/navigation/RankingNavigation.kt): `quiz` rotası.
- [MainMenuScreen.kt](../app/src/main/java/com/example/ranking/ui/screens/MainMenuScreen.kt): "Hangisi Daha Fazla?" kartı (Sistem Rehberi satırındaki boş
  Spacer yerine, `tertiaryContainer` renginde).
- Metinler [strings.xml](../app/src/main/res/values/strings.xml)'e eklendi (`quiz_*`, `main_menu_quiz*`).

### 5. Test — [QuizVeriTest.kt](../app/src/test/java/com/example/ranking/QuizVeriTest.kt)
**15 test, 15 başarılı, 0 hata.** `compileDebugKotlin` + `testDebugUnitTest`
temiz (koordinatör ranking-3a tarafından da doğrulandı).

- Sayısal sütun bulma: 5 GERÇEK liste (05_daglar→Yükseklik (m),
  03_ulkeler→Nüfus (milyon), 13_elementler→Atom Ağırlığı, 08_nehirler,
  57_en_iyi_klasik_muzik_eserleri→Yıl) + No/ad sütunu sızıntı testi + metin
  ağırlıklı listede (32_sebnem_ferah_sozleriyle) boş dönüp çökmediği testi.
- Soru üretici: 05_daglar üzerinde 200 soru — hepsi farklı değerli, hepsinde
  `dogruCevapA` doğru yönü işaret ediyor.
- **Gerçek çakışan veriyle eşit-çift testi** (koordinatör sorusu ②, bkz.
  Bulgular): 100_turk_sinema_sanatcilari "Doğum Yılı" sütununda 200 soru —
  bu listede GERÇEKTEN 25+ satır aynı yıla denk geliyor, yine de hiç
  eşit-değerli çift üretilmedi.
- Sentetik uç durumlar: sayısal sütunu olmayan liste, tek öğe, hepsi eşit
  değerli, boş liste → hepsi ÇÖKMEDEN null/boş döner.
- `sayisalDegerCikar`: birim/süslemeli metin, MÖ öneki, boş/tire.
- 33/34'ün filtre olmasa sızacağını (yani `QUIZ_ICERIK_DISI`'nin gerçekten
  gerekli olduğunu) kanıtlayan test.

## Bulgular (koordinatör ranking-3a'nın 3 sorusu — ölçülerek yanıtlandı)

① **101 listeden 98'i quiz'e uygun** (≥1 sayısal sütun, No/ad sütunu hariç).
Uygun olmayan 3'ü: `09_ovalar.csv`, `32_sebnem_ferah_sozleriyle.csv`,
`98_sifali_bitkiler.csv` — **birebir** `HazirListelerIcerikBekcisiTest.SAYISAL_SUTUN_MUAFI`
ile örtüşüyor (bağımsız python doğrulamasıyla da teyit edildi — aynı %80
eşiği, iki farklı yol aynı sonucu verdi).

② **"Eşit çift ele" kuralı gerçek çakışan veride de tutuyor.** 05_daglar'da
(koordinatörün örneği) ölçüldü: eşit yükseklikli dağ YOK. Ama
100_turk_sinema_sanatcilari.csv "Doğum Yılı" sütununda 81 satırdan 25+'i
başka bir satırla aynı yıla denk geliyor — bu gerçek çakışan veri üzerinde
200 soruluk stres testi hiç eşit-değerli çift üretmedi (bkz. § Test).

③ **Evet, bulundu ve düzeltildi.** 33/34 (`33_sayilar_1_100_test.csv`,
`34_sayilar_1_200_test.csv` — sıralama motorlarını sınamak için "karışık
sayılar" test listeleri) teknik olarak %80 eşiğini geçen bir "Beklenen Sıra"
sütununa sahip, ama öğe ADININ KENDİSİ zaten sayı olduğu için soru
anlamsızlaşıyordu ("47 mi 82 mi daha büyük?" zaten iki öğenin adı). Bunlar
`QUIZ_ICERIK_DISI` ile quiz kapsamı dışına alındı. Sınırda ama MEŞRU bir
sütun da bulundu: `52_turkiye_illeri.csv | Plaka Kodu` — alfabetik atanmış
bir kod olsa da nesnel bir trivia konusu (34 mü 06 mı büyük), DIŞLANMADI.

## Filo blokajları (kendi dosyalarım DEĞİL, protokol gereği bildirildi)
İki kez, ilgisiz dosyalarda (`IstatistikScreen.kt` eksik `@OptIn`,
`TournamentDao.kt`/KSP yarışan-kayıt durumu) derleme kırılmışken kilidi HEMEN
bıraktım, sahiplerine/koordinatöre bildirdim, kuyruğu tıkamadım
(GRADLE-KURALI.md). İkisi de sahipleri tarafından düzeltildi.

## Kalan iş / öneriler
- Liste seçim ekranında arama YOK — 98 liste için şimdilik gerekmiyor,
  kütüphane büyürse (HazirListelerScreen'deki gibi) eklenebilir.
- Oturum sonu özeti (10 soruda bir) basit bir kart olarak var; istenirse
  ayrı bir "sonuç ekranı" + paylaşma gibi genişletilebilir.
- Sayısal sütun taraması (`oynanabilirListeler`) her menü açılışında 98
  dosyayı okuyor; küçük bir process-içi önbellek var (`satirOnbellek`) ama
  uygulama yeniden başlatılınca sıfırlanıyor — performans sorun olursa
  (ölçülmedi, cihazda hızlı olması beklenir, 98 küçük CSV) kalıcı önbellek
  eklenebilir.

## Derleme/test kanıtı
```
BUILD SUCCESSFUL in 1m 26s
25 actionable tasks: 1 executed, 24 up-to-date
TEST-com.example.ranking.QuizVeriTest.xml: tests="15" failures="0" errors="0"
```

COMMIT YAPILMADI — koordinatör toplu alacak.
