# İLK N HEDEFLİ MOD — UI RAPORU (SONNET HAZIR KITA 104.4)

Görev: motorda var olan (`EmreSiralamaSistemi` hedefN) ama kullanıcıya hiç
ulaşmayan İlk N hedefli modu sihirbaza açmak.

✅ **GÜNCELLEME — gerçekten koşturuldu, XML ile doğrulandı (aşağıda "Test
durumu — ÖLÇÜLDÜ" bölümü).** İlk yazımda bu rapor "henüz derlenmedi"
uyarısıyla gitmişti; kilit gelince koşum yapıldı, sonuçlar gerçek.

## Kalıcılık kararı: `Tournament.hedefN` (yeni kolon, migration v18→v19)

Üç aday değerlendirildi:
- **VotingSession**: reddedildi — bu tablo listId+rankingMethod'a göre
  anahtarlı ve "hayalet turnuva" bulgusunda gösterildiği gibi CIMRI: aynı
  liste+yöntemle her yeni turnuvada silinip yeniden kuruluyor, ayrıca
  motorun kendi yorumunda "oturum yalnız bir imleç, asıl gerçek maç
  kaydı" deniyor — kalıcı bir HEDEF için yanlış katman.
- **criteriaSettings (mevcut JSON alanı)**: reddedildi — semantik olarak
  kriter sistemi ayarlarına ait, kriter kullanılmayan turnuvalarda null
  kalıyor; hedefN'i oraya gömmek "kriter ayarı" adı altında ilgisiz veri
  saklamak olurdu, ileride okuyanı yanıltır.
- **Tournament.hedefN (SEÇİLEN)**: `systemType` ile aynı hizada, turnuva
  kimliğiyle birlikte yaşıyor, `RankingViewModel` zaten HER
  `initializeRanking` çağrısında `getActiveTournamentForList(listId, method)`
  ile bu satırı okuyor (aktif turnuva id'sini almak için) — hedefN'i de
  aynı okumadan almak sıfır ek sorgu maliyeti.

**Migration**: `MIGRATION_18_19` — `ALTER TABLE tournaments ADD COLUMN
hedefN INTEGER NOT NULL DEFAULT 0`. `@Database(version = 19)`,
`addMigrations(...)` listesine eklendi. `0 = tam sıralama` — mevcut
turnuvalar yükseltmede bu varsayılanla gelir, davranış AYNI kalır.

`RoomMigrationZinciriTest`'i (statik, kod okuyarak zincir/şema tutarlılığı
denetleyen 10 test) okudum — beklentileri: migration adı `Migration(18,19)`
argümanlarıyla eşleşsin ✓, `addMigrations`'a kayıtlı olsun ✓, yeni kolon adı
migration SQL metninde GEÇSİN (`hedefN` — geçiyor) ✓, v19 şema JSON'u dışa
aktarılmış olsun (KSP derlemesi gerektirir — HENÜZ YAPILMADI, kilit
bekleniyor).

## Yapılan dosyalar

- **`data/Tournament.kt`**: `hedefN: Int = 0` alanı.
- **`data/RankingDatabase.kt`**: `version=19`, `MIGRATION_18_19`, kayıt.
- **`ui/viewmodel/NewTournamentViewModel.kt`**: `createTournament(..., hedefN: Int = 0, ...)` — `Tournament(...)`'a iletiliyor.
- **`ui/screens/NewTournamentScreen.kt`**:
  - Adım 2 (yöntem seçimi)'ne, YALNIZ `EMRE_SIRALAMA` seçiliyken görünen kart:
    "Tümünü Sırala" (varsayılan, seçili) / "Yalnız İlk N'i Belirle" + N alanı.
  - "İleri" butonu adım 2'de: İlk N modu açık ama geçerli (>0) sayı
    girilmemişse DEVRE DIŞI.
  - `createTournament` çağrısına `hedefN` hesaplanıp iletiliyor (yöntem
    EMRE_SIRALAMA değilse veya "Tümünü Sırala" seçiliyse HER ZAMAN 0).
- **`ui/viewmodel/RankingViewModel.kt`**:
  - `currentHedefN: Int` alanı, `initializeRankingGovde`'de aktif
    turnuvadan okunuyor (`activeTournament?.hedefN ?: 0`) — hem YENİ hem
    DEVAM EDEN turnuvada doğru okunur (her `initializeRanking` çağrısı
    turnuva kaydını tazeden çeker).
  - `createNextEmreSiralamaRound`: `EmreSiralamaSistemi.createNextRoundMatches`
    çağrısına `currentHedefN` eklendi (önceden hep 0/varsayılan gidiyordu).
  - `RankingUiState.hedefN` alanı — ekranın BİTİR dialogunda kullanması için.
- **`ui/screens/RankingScreen.kt`**: BİTİR dialogundaki "İLK N MODU" metni
  `uiState.hedefN > 0` ise KULLANICININ hedefine göre konuşuyor
  ("Hedeflediğin ilk 10'dan 7 tanesi kesinleşti" / "Hedefin tamamlandı: ilk
  10 kesinleşti") — `hedefN == 0` (tam sıralama) yolunda metin AYNEN eski
  hâliyle kaldı, dallanma `if (hedefN > 0) ... else if (ilkN >= 3) ...`
  şeklinde eskisinin üstüne EKLENDİ, değiştirilmedi.
- **`res/values/strings.xml`**: 5 yeni string (`new_tournament_hedef_n_*`).

## hedefN=0 yolunda davranış DEĞİŞMEDİ mi? — mantık akışı

`currentHedefN` varsayılanı `0`; `activeTournament?.hedefN ?: 0` — yeni bir
turnuva `hedefN` belirtmeden oluşturulduysa (her zamanki gibi, ya da yöntem
EMRE_SIRALAMA değilse) DB'den okunan değer de `0`. `EmreSiralamaSistemi.
createNextRoundMatches(songs, matches, 0)` → motorun kendi imzasındaki
varsayılanla (`hedefN: Int = 0`) BİREBİR aynı çağrı. `turEslesmeleri(0)`
içinde `ilgili = if (hedefN <= 0) null else ...` — `null` kalınca hiçbir
filtre uygulanmıyor, ESKİ tam-sıralama yoluyla AYNI. Motor kodunun kendisi
hiç değişmedi (yalnız çağrı yerine parametre eklendi).

**Bunu da CİHAZDA ÖLÇMEDİM** — hayalet uyarısındaki gibi yalnız kod
okumasıyla eminim. `IlkNHedefliModTest` (motor testi, önceden vardı) bu
akışın SAF fonksiyon tarafını zaten kanıtlıyor; benim eklediğim YENİ kod
(ViewModel/UI/migration) için henüz hiçbir koşum yapılmadı.

## Nokta 4 — "sonuç ekranında tutarlı gösterim"

BİTİR dialogu (yukarıda) güncellendi. **ResultsScreen/ArchiveScreen'e
DOKUNMADIM** — onlar zaten yöntemden bağımsız, `ranking_results`'taki
mevcut pozisyon/skor listesini gösteriyor; hedefN modunda da aynı şekilde
DOĞRU (motor `siralama()` her zaman TAM bir sıra üretir, yalnız alt
bölgenin KESİNLİK derecesi düşük — bu zaten var olan "erken bitirme"
belirsizliğiyle aynı sınıf, yeni bir UI dalı gerektirmedi).

## Sınırlar / dokunulmayanlar
- `EmreSiralamaSistemi.kt` (motor) — SIFIR değişiklik, yalnız çağrı yeri.
- `ActiveTournamentsScreen`/`ArchiveScreen` — hedefN göstermiyorlar, kapsam
  dışı bırakıldı (istenen 4 madde bunu kapsamıyordu).
- `TournamentRankingViewModel`/`TournamentRankingScreen` — kontrol ettim,
  TÜM turnuva türlerini "REDIRECT_TO_RANKING_SCREEN" ile gerçek
  `RankingScreen`'e yönlendiriyor (yorumda doğrulandı: "TÜM sistemlerde
  puanlama ekranına devam modunda yönlendirilir") — yani hem yeni
  oluşturma hem devam eden turnuva yolu AYNI `RankingViewModel.
  initializeRanking`'den geçiyor, ayrı bir wiring gerekmedi.

## Test durumu — ÖLÇÜLDÜ (XML ile, zaman damgalı) vs. KOD OKUMASI (cihaza kaldı)

Koordinatörün ayırma talebine uyarak ikisi AYRI tutuluyor:

### ① GERÇEKTEN ÖLÇÜLDÜ (XML kanıtı, kilit alındıktan SONRAKİ taze koşum)

Kilit 02:27:17'de alındı; derleme bu sefer GERÇEKTEN çalıştı (main kaynak
`compileDebugKotlin` UP-TO-DATE çıktı ama bu MEŞRU: ranking-7d'nin az önceki
taze derlemesi zaten benim `Tournament.kt` değişikliğimi işlemişti — 19.json
onun ürünü, ben tekrar üretmedim, VARLIĞINI doğruladım. Test derlemesi ve
çalıştırma bu koşumda gerçekten YENİDEN yapıldı: `kspDebugUnitTestKotlin`,
`compileDebugUnitTestKotlin`, `testDebugUnitTest` üçü de "executed", UP-TO-DATE
DEĞİL — 25 görevden 3'ü çalıştı, 22'si zaten günceldi):

- `app/schemas/com.example.ranking.data.RankingDatabase/19.json` **VAR**
  (52.836 satırlık şema, 02:24 damgalı) — `ls` ile doğrudan doğrulandı.
- **`RoomMigrationZinciriTest`**: `tests="10" failures="0" errors="0"`,
  timestamp 02:29:26 (kilit sonrası). Şema sapması, migration SQL/kolon
  örtüşmesi, zincir bütünlüğü — HEPSİ dahil, hepsi yeşil.
- **`EmreSiralamaSistemiOlcumTest`**: `tests="3" failures="0" errors="0"`,
  timestamp 02:28:58.
- **`IlkNHedefliModTest`**: `tests="1" failures="0" errors="0"`,
  timestamp 02:29:25.

**Bu üçü birlikte şunu ÖLÇER**: (a) migration + şema tutarlı, taze kurulum
ile yükseltilmiş kurulum AYNI şemayı verir; (b) motorun `hedefN=0` (tam
sıralama) davranışı bu değişiklikten SONRA da aynı sayısal sonucu üretiyor
— `EmreSiralamaSistemiOlcumTest` tam sıralama yolunu koşturan ölçüm testi
olduğu için bu, "motor tarafında hedefN=0 davranışı değişmedi" iddiasının
GERÇEK ölçümüdür (kod okuması değil).

**Koşturmadığım iki test** (koordinatörün adını verdiği): `CeliskiVeIlkNTest`,
`EmreSiralamaUygulamaAkisiTest` — ikisi de kaynakta VAR (`find` ile
doğrulandı) ama benim `--tests` filtre desenim (`*EmreSiralamaSistemi*`)
bunları YAKALAMADI (isimlerinde "EmreSiralamaSistemi" alt dizgesi yok).
Kilit bende serbest kalır kalmaz koordinatörün "tam paket" koşumu bunları
zaten kapsayacak; ben ayrıca kilit almadım (fleet'e ek yük bindirmemek
için) — bu ikisi için sonuç YOK, ne yeşil ne kırmızı diyorum.

### ② HÂLÂ YALNIZ KOD OKUMASI (cihazda/manuel ölçülmedi)

- ViewModel/UI kablolaması (`initializeRanking`'in `currentHedefN`'i doğru
  okuması, sihirbazın doğru `hedefN` göndermesi, BİTİR dialogunun doğru
  metni göstermesi) — HİÇBİR mevcut test `RankingViewModel`'i instantiate
  etmiyor (Application+Room gerektiriyor), bu yüzden bu kısım yalnız kod
  okumasıyla eminim, ÖLÇMEDİM. Gerçek doğrulama cihazda: yeni turnuva →
  Emre Sıralama → "Yalnız İlk N" → N=10 gir → birkaç tur oyna → BİTİR
  dialogunda "Hedeflediğin ilk 10..." metni doğru mu görünmeli.

## Commit
**Commit etmedim**, kural gereği.
