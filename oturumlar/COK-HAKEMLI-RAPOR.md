# ÇOK HAKEMLİ TURNUVA RAPORU (SONNET HAZIR KITA 104.4)

Görev: koordinatörün mesajı — aynı listenin birden çok tamamlanmış
turnuvasını Borda sayımıyla birleştirip ortak sıra + ayrışma haritası
üretme, izole uygulama geliştirme işi.

## 🔴 Mimari keşif — göreve başlamadan önce (rapora yazılması istendi)

Görevin varsayımı şuydu: "aynı listeyi iki kez sıralamışsa... bunlar zaten
ayrı turnuva kayıtları [ve kolayca karşılaştırılabilir]". Kod incelendiğinde
bu KISMEN doğru çıktı:

- `tournaments` tablosundaki her satır kalıcı — turnuva silinmedikçe durur.
- AMA nihai sıralama (`ranking_results`) ve ham maçlar (`matches`) **liste+
  yöntem** ikilisine göre anahtarlanıyor, turnuva kimliğine göre DEĞİL.
- `RankingViewModel.initializeRanking(forceNew=true)` — yani AYNI liste +
  AYNI yöntemle yeni bir turnuva başlatmak — eski turnuvanın TÜM maçlarını
  `repository.clearMatches(listId, method)` ile **koşulsuz siliyor**
  (tournamentId'ye bakmadan). Eski turnuva kaydı `isCompleted=true` olarak
  kalır ama arkasında hiçbir maç/sonuç kalmaz — "hayalet turnuva".
- `DIRECT_SCORING` yönteminde hiç `matches` satırı oluşmuyor (skorlar
  doğrudan `ranking_results`'a yazılıyor) — bu yüzden bir DIRECT_SCORING
  turnuvasının sonucunun hâlâ ONA mı ait olduğu, yoksa aynı liste+yöntemle
  sonradan çalıştırılmış BAŞKA bir turnuvanın mı üzerine yazdığı hiçbir
  şekilde ayırt edilemiyor.

**Sonuç — V1 kapsamı buna göre daraltıldı (basitleştirme değil, doğruluk
kararı):**
1. `DIRECT_SCORING` turnuvaları karşılaştırmaya hiç ALINMIYOR.
2. Diğer yöntemlerde bir turnuva yalnız `matches WHERE tournamentId=t.id
   AND isCompleted=1` sayısı > 0 ise "hâlâ canlı" sayılıp seçilebilir
   listeye giriyor — bu, o turnuvanın verisinin DAHA SONRA aynı liste+
   yöntemle başlatılan bir turnuva tarafından silinmediğinin kanıtı.
   (Mimari gereği aynı liste+yöntem için aynı anda en fazla 1 "canlı"
   turnuva var olabiliyor — iki AYRI yöntemle aynı listeyi sıralamak ise
   hiç çakışmıyor, en yaygın gerçek kullanım da bu.)
3. Bu filtreden geçen turnuvaların nihai sırası **kendi mantığımla yeniden
   hesaplanmadı** — `ranking_results` (uygulamanın KENDİ, gerçek motor
   çıktısı) `position ASC` okunarak alındı. Böylece SWISS/EMRE_CORRECT gibi
   karmaşık tie-break mantığını yeniden yazmaya (motorlara dokunmaya)
   gerek kalmadı.

## Yapılan dosyalar

**Yeni:**
- `ranking/SiralamaBirlestirici.kt` — SAF Kotlin, Borda birleştirme +
  ayrışma haritası. Android bağımlılığı yok.
- `app/src/test/.../SiralamaBirlestiriciTest.kt` — 9 test (aşağıda).
- `ui/viewmodel/SiralamaKarsilastirmaViewModel.kt`
- `ui/screens/SiralamaKarsilastirmaScreen.kt` — 3 adımlı akış: liste seç →
  2-5 turnuva seç → ortak sıra + en çok ayrışan 10 öğe.

**Değişen (yalnız EKLEME):**
- `data/dao/TournamentDao.kt`: `getKarsilastirilabilirListeler()` (en az 2
  tamamlanmış turnuvası olan listeler), `getCompletedTournamentsForList()`
- `data/dao/MatchDao.kt`: `getTamamlananMacSayisiTurnuvaIcin(tournamentId)`
  — "hayalet turnuva" filtresinin temeli
- `data/dao/IstatistikSonuclari.kt`: `KarsilastirilabilirListeSatiri` eklendi
- `ui/screens/MainMenuScreen.kt`: kart + `onNavigateToKarsilastirma` parametresi
- `navigation/RankingNavigation.kt`: `siralama_karsilastirma` rotası
- `res/values/strings.xml`: 2 yeni string

## Borda birleştirme tasarımı

Kondorse ve diğer oy birleştirme yöntemleri incelendi, V1 için Borda seçildi
— tek cümlede açıklanabilir: "her sıralamadaki pozisyonu topla/ortala,
küçük olan üstte çıkar." Eksik öğe kuralı: **ORTALAMA yalnızca öğenin
GÖRÜNDÜĞÜ sıralamalar üzerinden** alınıyor (liste iki oylama arasında
düzenlenmiş olabilir — yokluk ceza/ödül getirmiyor). Ayrışma yalnız ≥2
sıralamada görünen öğeler için hesaplanıyor (tek sıralamada "ayrışma"
tanımsız). Eşitlikte sıralama `ogeId` ile KARARLI (rastgele Map sırası
motorlar için yasak olan aynı deseni burada da bozardı).

## Testler — 9/9 GEÇTİ (XML ile doğrulandı, stdout'a güvenilmedi)

`app/build/test-results/testDebugUnitTest/TEST-com.example.ranking.SiralamaBirlestiriciTest.xml`:
`tests="9" skipped="0" failures="0" errors="0"`.

Kapsanan senaryolar: aynı sıralamalar (ayrışma 0) · tam ters sıralamalar
(maksimum ayrışma) · eksik öğe (yalnız göründüğü sıralamalarla ortalanır) ·
farklı uzunluk · tek sıralamada görünen öğe (ayrışma listesinde YOK) · tek
sıralama/boş girdi (savunma amaçlı boş sonuç) · boş sıralamalar filtrelenir ·
en çok ayrışan sayısı sınırlandırılır · 5 sıralama birlikte (gerçekçi
senaryo, Borda ortalaması elle doğrulandı).

## 🔴 Zombi daemon olayı — doğrulama sürecinde yakalandı

İlk `compileDebugKotlin + testDebugUnitTest` koşumunda gradle "BUILD
SUCCESSFUL" dedi ama **kabul etmedim**: `app/build/test-results/` klasörüne
benim testim değil `QuizVeriTest.xml` düşmüştü (başka bir oturumun zombi
Kotlin daemon'ı, kilidim altındayken ortak dizine yazmış), kendi testimin
XML'i hiç oluşmamıştı. Kotlin daemon ayrıca `StandingsDialog.kt`/
`ScoreInputDialog.kt` için "Unresolved reference" hatalarıyla çökmüş,
gradle "fallback: daemon'sız derleme" ile kurtarmıştı — GRADLE-KURALI.md'de
tarif edilen tam o sorun. Koordinatöre anında bildirdim, `--rerun-tasks`
ile TEMİZ bir koşum daha yaptım (25/25 görev gerçekten çalıştı, fallback
YOK) ve bu kez sonucu **XML dosyasını doğrudan okuyarak** doğruladım
(yukarıdaki `tests="9"... failures="0"` satırı). Kilit 01:04:58'de
bırakıldı; koordinatör kendi zombi temizliği (`--stop` + test-results
silme) için kilidi şimdi devralabilir.

## Sınır
`RankingViewModel`, puanlama ekranı, turnuva motorları DEĞİŞTİRİLMEDİ
(yalnız `ranking_results`/`matches` okundu). `MainMenuScreen` ve
`RankingNavigation` ortak dosyalardı — her ikisini de düzenlemeden hemen
önce taze okudum.

## Commit
Kural gereği **commit etmedim.**
