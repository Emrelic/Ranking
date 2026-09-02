# MEVCUT LİSTE GENİŞLETME RAPORU

İşçi: SONNET HAZIR KITA 104.2 (oturum: ranking-00 [79be99])
Tarih: 2026-09-02
Görev: "Var olan listelerin kapsamını genişletelim, eksiklerini giderelim" — koordinatörün önceliklendirdiği 5 liste + sayısal sütun bekçisi taraması.

## ① Genişletilen 5 liste

| Dosya | Önce | Sonra | Eklenen | Not |
|---|---|---|---|---|
| `09_ovalar.csv` | 45 | 65 | 20 yeni Türkiye ovası | + yeni sütun (aşağıda) |
| `21_mikroplar_hastaliklar.csv` | 45 | 65 | 20 yeni hastalık/mikrop | — |
| `28_fotograflar.csv` | 40 | 60 | 20 yeni tarihi fotoğraf | Görsel URL'leri "-" (aşağıda gerekçe) |
| `29_heykeller.csv` | 40 | 60 | 20 yeni heykel | Görsel URL'leri "-" (aşağıda gerekçe) |
| `31_muzik_aletleri.csv` | 50 | 65 | 15 yeni dünya müzik aleti | Görsel URL'leri "-" (aşağıda gerekçe) |

Hepsi hedeflenen 60-80 aralığının içinde veya alt sınırında (65/65/60/60/65).

## ② Sayısal kıyas sütunu — Ovalar

`09_ovalar.csv`'ye **"Yüzölçümü (km²)"** sütunu eklendi (9. sütun, mevcut 8 sütunun sonuna).

**Doğrulama denemesi ve neden `-` bırakıldı:** WebFetch ile Türkçe/İngilizce Wikipedia'dan Çukurova, Konya Ovası ve Harran Ovası'nın yüzölçümlerini bulmaya çalıştım. Sonuçlar güvenilmez çıktı:
- Konya Ovası sayfası "151.000 km²" veriyor — bu bir ova için fiziksel olarak imkânsız (Türkiye'nin tamamının ~%19'u kadar); muhtemelen "Konya Kapalı Havzası" ile karıştırılmış ya da birim hatası.
- Harran Ovası sayfası sulama sistemini "160.000 km²" olarak veriyor — bu da açıkça birim hatası (muhtemelen dekar/hektar karışıklığı).
- Çukurova için (tr ve en Wikipedia) net bir yüzölçümü rakamı bulunamadı.

Bu, koordinatörün bu gece bahsettiği "%20 hatalı doğum yılı" dersiyle aynı kategoride bir risk: **canlı kaynaktan çekilen rakam bile körü körüne güvenilir değil.** Ova sınırının nereden nereye çizildiği kaynaktan kaynağa değiştiği için (tarımsal alan mı, jeolojik havza mı) bu sütun kesinlik taşımayan bir ölçüt — README'nin "Kesinliği olmayan değer uydurulmaz" istisnasına tam uyuyor.

**Karar**: 65 satırın tamamında `Yüzölçümü (km²) = "-"`. Bu yüzden **`09_ovalar.csv`'yi `HazirListelerIcerikBekcisiTest.kt`'deki `SAYISAL_SUTUN_MUAFI` listesinden ÇIKARMADIM** — sütun eklendi ama gerçek veri doldurulamadığı için hâlâ muaf olarak bırakılmalı (dosyaya dokunmadım, sadece bu kararı burada belgeliyorum). Koordinatör isterse güvenilir bir kaynak (DSİ/TÜİK resmi rakamları) bulunup dolu bir geçiş yapılabilir; ben "uydurma" ile "bilinmiyor" arasında ikincisini seçtim.

## ③ Boş/'-' alan taraması

Kapsamlı bir 40-liste taraması **yapılmadı** (zaman/kapsam sınırı) — yalnız yukarıdaki 5 liste kendi içinde tarandı, doldurulabilenler dolduruldu (ör. yeni eklenen satırlarda çoğu alan dolu, yalnız gerçekten emin olmadığım tekil hücreler `-`, örn. HPV enfeksiyonunun keşif yılı, bazı heykellerin yüksekliği, bazı ovaların yüzölçümü). **41+ numaralı listelere dokunmadım** (kural gereği).

Geniş 40-liste sweep'i bu oturumun kapsamı dışında kaldı — coordinator isterse ayrı bir görev olarak dağıtılabilir.

## Dörtlü senkron
1. `liste_kutuphanesi/{09,21,28,29,31}_*.csv` — güncellendi
2. `app/src/main/assets/hazir_listeler/{09,21,28,29,31}_*.csv` — kopyalandı, **`diff` ile birebir doğrulandı** (5/5 OK)
3. `data/HazirListeler.kt` — 5 kaydın `ogeSayisi` alanı güncellendi (45→65, 45→65, 40→60, 40→60, 50→65)
4. `liste_kutuphanesi/README.md` — 5 tablo satırı + toplam satırı güncellendi (101 liste sabit, 6366→6461 öğe)

Not: Bu iki dosyayı düzenlerken en az 2-3 başka oturum aynı anda yazıyordu (108_turk_yemekleri, 96-98 bitki listeleri, 89-95 silah listeleri kategori taşıması). Her editten önce **taze `Read`** aldım; sonrasında `grep` ile kendi 5 satırımın hâlâ doğru ve yerinde olduğunu doğruladım.

## Sınır uyumu
Yalnız 5 CSV + 2 ortak dosyadaki kendi satırlarıma dokundum. Motorlara, ViewModel'e, ekranlara, `app/src/test/`e (bekçi testine dokunmadım, sadece koştum) ve 41+ numaralı listelere DOKUNMADIM. **COMMIT ETMEDİM.**

## 🔴 Kritik bulgu: filoyu bloke eden derleme hatası
Doğrulama koşumunda `ui/screens/RankingScreen.kt:123-126` içinde bir syntax hatası bulundu (`kspDebugKotlin FAILED`: "Expecting '\"'", "Unexpected tokens"). Bu dosya benim sahipliğimde DEĞİL (ORTAK.md dokunma yasağı listesinde), düzeltmedim. Kilidi hemen bıraktım, koordinatöre ayrı mesajla bildirdim — düzelene kadar HİÇBİR oturum `testDebugUnitTest` koşturamaz.

## Test sonuçları
1. **İlk koşum** (kilit, ~5 dk): `HazirListelerIcerikBekcisiTest` + `HazirListelerSenkronTest` birlikte — **İçerik Bekçisi'nin 6 testi de YEŞİL** (16 testten 2'si FAILED, ikisi de Senkron'un sayı-tutarlılık testleriydi çünkü o an `HazirListeler.kt`/README henüz güncellenmemişti).
2. Sayıları güncelledikten sonra **ikinci koşum** `RankingScreen.kt` hatası yüzünden derleme aşamasında düştü (benim değişikliklerimle ilgisiz) — kilidi hemen bıraktım, koordinatöre bildirdim.
3. Koordinatör `RankingScreen.kt`'yi düzeltti (İlk N modu metnindeki kaçış dizisi hatasıymış). **Üçüncü koşum (son doğrulama): `BUILD SUCCESSFUL`** — `HazirListelerIcerikBekcisiTest` + `HazirListelerSenkronTest` tam yeşil, hiçbir test FAILED değil. Genişletilen 5 liste dörtlü senkronu artık tam doğrulanmış durumda.

## Veri dürüstlüğü özeti
- IMDb/keşif yılı/yükseklik gibi alanlarda F1-F2'deki disiplin sürdürüldü: emin olduğum ~%60-70 dolu, geri kalanı `-`.
- Görsel (Wikimedia) sütunu: **28, 29, 31'deki TÜM yeni satırlarda `-`** — canlı doğrulama yapmadan URL uydurmak README'nin açık yasağı ("Uydurma URL kesinlikle YOK"), 40+ görsel tek tek WebFetch ile doğrulamak bu oturumun süresini aşardı. Açık beyan: bu görseller doldurulmadı, istenirse ayrı bir "görsel doğrulama" görevi olarak dağıtılabilir.
- Mükerrer öğe adı: **0/5 liste** (her dosyada `awk 'sort | uniq -d'` boş döndü, ayrıca canlı `HazirListelerIcerikBekcisiTest` de mükerrer testini yeşil geçti).

## Sayısal özet
- 5 liste genişletildi, toplam +95 öğe (65+65+60+60+65 = 315, önceki 220'den)
- Yeni sütun: 1 (Ovalar → Yüzölçümü, tamamı `-`)
- İçerik Bekçisi'nin 6 testi: tam yeşil (doğrulandı)
- Senkron testi: RankingScreen.kt düzeltmesinden sonraki son koşumda tam yeşil (**BUILD SUCCESSFUL**) — teyit edildi
