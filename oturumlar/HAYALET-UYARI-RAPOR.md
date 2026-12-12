# HAYALET TURNUVA UYARISI RAPORU (SONNET HAZIR KITA 104.4)

Görev: kendi bulduğum "hayalet turnuva" açığının ucuz ara önlemi — silmeden
önce kullanıcıya sor.

## Yapılan (koda göre TAM — aşağıdaki "ölçmedim" notuyla birlikte okunmalı)

**`RankingViewModel.kt`:**
- `RankingUiState.hayaletTurnuvaUyarisi: HayaletTurnuvaUyarisi?` alanı eklendi.
- `HayaletTurnuvaUyarisi(listId, method, pairingMethodName, tamamlananMacSayisi)`
  data class'ı eklendi.
- `initializeRanking(...)` fonksiyonu ikiye bölündü:
  - Public `initializeRanking`: `forceNew=true` ise, `initializeRankingGovde`
    çağrılmadan ÖNCE `repository.getMatchProgress(listId, method)` (tamamlanmış
    maç sayısı) ve `repository.getRankingResultsSync(listId, method)` (eski
    nihai sonuç) kontrol edilir. İkisi de boşsa **hiçbir ek adım görünmeden**
    `initializeRankingGovde` doğrudan çağrılır — orijinal davranışla BİREBİR
    aynı çağrı zinciri. Biri doluysa `hayaletTurnuvaUyarisi` state'i set edilip
    fonksiyon `return@launch` ile durur; silme YAPILMAZ.
  - `private suspend fun initializeRankingGovde(...)`: eski `initializeRanking`
    gövdesinin DEĞİŞTİRİLMEMİŞ hâli (yalnız `try`/`catch` kapanışı bir seviye
    sadeleşti çünkü artık kendi `launch` bloğunu açmıyor, çağıran taraf açıyor).
  - `hayaletUyarisiOnayla()`: state'i temizler, `initializeRankingGovde`'yi
    `forceNew=true` ile çağırır (kullanıcı "Devam Et, Sil" dedi).
  - `hayaletUyarisiVazgec()`: state'i temizler, HİÇBİR ŞEY silinmez/başlatılmaz.

**`RankingScreen.kt`:** `uiState.hayaletTurnuvaUyarisi` doluyken çıkan
`AlertDialog` — dışa tıklayarak kapatılamaz (açık karar zorunlu). "Devam Et,
Sil" → `viewModel.hayaletUyarisiOnayla()`. "Vazgeç" → `viewModel.hayaletUyarisiVazgec()`
+ `onNavigateBack()` (kullanıcı ana menüye döner, oradan "Sıralama
Karşılaştırma" ya da "İstatistiklerim" ile eski veriyi görebilir).

**`strings.xml`:** `ranking_hayalet_uyari_title/_text/_devam` — mevcut
`ranking_reset_confirm_*` desenine birebir uyularak eklendi, `ranking_cancel`
("Vazgeç") tekrar kullanıldı.

**Motor kodu, eşleştirme, puanlama mantığı DEĞİŞMEDİ** — yalnızca
`clearMatches`'e giden yolun BAŞINA bir kontrol/durdurma katmanı eklendi.

## 🔴 "Veri yokken dialog çıkmıyor mu?" — DÜRÜST CEVAP: KOD OKUMASIYLA EMİNİM, CİHAZDA ÖLÇMEDİM

Koşul: `if (tamamlananMac > 0 || eskiSonuclar.isNotEmpty())`. İlk kez
sıralanan bir liste+yöntemde ikisi de sıfır/boş olduğundan koşul `false`
olur ve kod doğrudan `initializeRankingGovde(listId, method, pairingMethodName, forceNew)`
satırına düşer — bu, DEĞİŞİKLİK ÖNCESİ kodun aynı noktada yaptığı çağrının
BİREBİR aynısı (parametre sırası, değerler, hiçbir ek state ataması yok).
Mantık akışını satır satır okudum ve eminim.

AMA bunu **cihazda/emülatörde çalıştırıp ölçmedim.** `RankingViewModel`
`AndroidViewModel` — `Application` context ve gerçek `RankingDatabase`
(Room) gerektiriyor; bu projede onu instantiate eden HİÇBİR mevcut unit
testi yok (grep ile doğrulandı — `RankingViewModel`'e değinen 5 test dosyası
yalnız YORUM SATIRINDA satır numarası referans veriyor, hiçbiri sınıfı
çağırmıyor). Gerçek ölçüm ya (a) Robolectric + in-memory Room ile yeni bir
test yazmayı, ya da (b) cihazda/emülatörde manuel deneme yapmayı gerektirir
— ikisini de YAPMADIM, kapsam dışı bıraktım. Bunu "ölçtüm" diye yazmak
YAPILACAKLAR.md'nin "bayat sayıyı taze sanmak" hatasının aynısı olurdu;
yapmıyorum. Koordinatör isterse APK'sında manuel test edebilir (yeni liste
seç → sırala → bitir → AYNI liste+yöntemle tekrar başlat = dialog GÖRÜNMELİ;
farklı bir liste seç → sırala = dialog GÖRÜNMEMELİ).

## Bilinen yan etkiler (kapsam dışı bırakıldı, sebebiyle)

1. **Öksüz Tournament satırı**: "Vazgeç" denince, `NewTournamentViewModel`
   RankingScreen'e gelmeden ÖNCE zaten `isCompleted=false` bir Tournament
   satırı oluşturmuş olabilir. Vazgeçilince o satır silinmiyor — boş/aktif
   kalıyor. Düzeltmesi `ActiveTournamentsViewModel.deleteTournament` benzeri
   bir temizlik gerektirir, bu görevin "yalnız silmeden-önce-sor katmanı"
   sınırının dışında; motor/ekran değişikliği sayılabilir, dokunmadım.
2. **Yorum satır numarası kayması**: `RankingViewModel.kt`'nin başına ~60
   satır eklendi. `EmreCorrectYenidenHesaplamaYoluTest.kt`, `EskiMotorCaprazTutarlilikTest.kt`,
   `EskiMotorSwissSinaviTest.kt` içindeki "RankingViewModel.kt:NNN" yorum
   referansları artık ESKİ satırları gösteriyor olabilir — KOD değil yalnız
   belgeleme etkisi, derlemeyi bozmaz, düzeltmedim (dosya sahipliğim değil,
   ve tam güncel satır numaralarını çıkarmak ayrı bir doğrulama turu ister).

## Test durumu — TAM PAKET DEĞİL, dürüstçe

- `compileDebugKotlin`: TEMİZ geçti (0 `e:` hatası).
- `compileDebugUnitTestKotlin`: `testDebugUnitTest` görevine ulaşılmış
  olması bunun başarılı olduğunun kanıtı (aksi hâlde görev hiç başlamazdı).
- **`testDebugUnitTest` (tam paket) ÇÖKTÜ** — kod hatası değil, "Gradle Test
  Executor 1... Connection reset by peer" (test ÇALIŞTIRMA süreci öldü, 26
  dakika sonra). Koordinatörün ölçtüğü zaman çizelgesine göre bu muhtemelen
  benimle koordinatörün AYNI ANDA gradle koşturmasından kaynaklandı (kilit
  ihlali, GRADLE-KURALI.md'nin tarif ettiği tam o çakışma) — sistem yükü
  değil.
- Hedefli bir alt-küme koşumu (`RankingViewModel`'i yorumda referans alan 5
  test + kendi `SiralamaBirlestiriciTest`'im) BAŞLATILDI ama koordinatörün
  "şu an gradle koşturma" talimatı üzerine **kilit alınmadan** (hâlâ
  "Kilit bekleniyor" aşamasındaydı — `ranking-7d` başka bir işle kilidi
  tutuyordu) İPTAL EDİLDİ. Yani bu alt-küme için de sonuç YOK.

**Net durum: kod derleniyor (ölçüldü), ama HİÇBİR test bu değişiklikle
birlikte ÇALIŞTIRILMADI (ölçülmedi).** Koordinatörün kilidi alıp baştan
derleyip test edeceğini söylediği koşum, bu değişikliğin İLK gerçek test
koşumu olacak — sonucunu bekliyorum, kendim gradle koşturmuyorum.

## Commit
Koordinatörün `git add -A` ile aldığını bildirdiği commit (a67745d) —
ayrıca commit ETMEDİM, zaten gerek yoktu.
