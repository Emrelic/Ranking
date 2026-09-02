package com.example.ranking.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.RankingResult
import com.example.ranking.data.Song

/**
 * Hibrit İsviçre (Kanıt Turlu) sıralama sistemi.
 *
 * İki fazlı: önce kısa bir Geliştirilmiş İsviçre (kaba yerleşim), sonra
 * "kanıt turları" — sıralamada birbirine yakın duran ama aralarında maç
 * olmayan çiftler, azalan adım mesafeleriyle (20 → 6 → 2 → 1) eşleştirilir.
 * Kaybeden aşağı iner; oynanmış maç asla tekrarlanmaz (bedava kanıt).
 * Son adım 1 olduğu için bitişte her komşuluk en az bir gerçek maçla
 * kanıtlıdır: tutarlı oylamada sonuç TAM sıralıdır.
 *
 * Tasarım ölçümü (HibritKanitSistemiTest): n=200'de ~1.700-1.900 maçla
 * sapma 0 — tam Emre'nin (10.000+ maç) beşte biri emekle daha iyi sonuç.
 *
 * DURUM YÖNETİMİ: PairwiseComparisonSort gibi ayrı durum tablosu yoktur.
 * Tamamlanmış maçlar deterministik olarak baştan oynatılır (replay);
 * sıradaki turun eşleşmeleri bu oynatmadan türetilir. Devam etme ve geri
 * alma böylece maç kayıtlarının doğal sonucudur.
 *
 * Beraberlik: "üstteki korunur" — çift oynanmış sayılır (kanıt), yer
 * değişmez. Öznel listelerde çelişkili oylar döngü yaratabilir diye her
 * adım mesafesinin süpürme sayısı 2n+10 ile sınırlıdır; sınır aşılırsa o
 * adım olduğu gibi bırakılıp inceltmeye geçilir (turnuva her koşulda biter).
 */
object HibritKanitSistemi {

    const val METHOD = "HIBRIT"

    /** Faz 1 uzunluğu. Taramada ölçüldü: 4 tur İsviçre toplam maliyetin
     *  tatlı noktası; daha uzunu faz 2'nin işini ucuzlatmıyor. */
    const val FAZ1_TUR = 4

    /** Faz 2 adım dizisi (Shell tarzı). Son eleman 1 OLMAK ZORUNDA —
     *  komşuluk kanıtı garantisi ondan gelir. */
    val ADIMLAR = listOf(20, 6, 2, 1)

    data class HibritDurum(
        val siralama: List<Long>,       // güncel sıralama (en iyiden en kötüye)
        val sonrakiMaclar: List<Match>, // sıradaki turun maçları; boş = turnuva bitti
        val sonrakiTur: Int,
        val faz: Int,                   // 1 = İsviçre, 2 = kanıt turları
        val bitti: Boolean
    )

    private fun anahtar(a: Long, b: Long) = minOf(a, b) to maxOf(a, b)

    /**
     * FAZ 1 ÖNBELLEĞİ — davranışı DEĞİŞTİRMEZ, yalnız tekrarı önler.
     *
     * Ölçüldü (HibritDarbogazOlcumTest, 2026-09-02): tur üretiminin süresinin
     * %100'ü faz 1 replay'inde geçiyor (n=350'de 423 ms'in 427'si), faz 2
     * neredeyse bedava. Oysa faz 1 YALNIZ ilk FAZ1_TUR turun maçlarına bağlı
     * ve o maçlar turnuva boyunca bir daha değişmiyor — yani her turda aynı
     * sonuç yeniden hesaplanıyordu. n=200'de 176 tur × 100 ms ≈ 18 saniyenin
     * tamamı buradan geliyordu (PERFORMANS-OLCUM-RAPOR.md).
     *
     * Önbellek tek girdiliktir (aynı anda tek turnuva oynanır) ve anahtar
     * TAM eşleşmedir: öğe kimlikleri + faz 1 maçlarının kimlikleri birebir
     * aynıysa sonuç yeniden kullanılır, en küçük farkta yeniden hesaplanır.
     */
    private class Faz1Onbellek(
        val ogeKimlikleri: List<Long>,
        val faz1MacKimlikleri: List<Long>,
        val siralama: List<Long>
    )

    @Volatile
    private var faz1Onbellek: Faz1Onbellek? = null

    /** Test/teşhis için: önbelleği boşaltır. */
    fun onbellegiTemizle() {
        faz1Onbellek = null
    }

    private fun emreSirasi(state: EmreSystemCorrect.EmreState): List<Long> =
        RankingEngine.calculateCorrectEmreResults(state)
            .sortedBy { it.position }.map { it.songId }

    /** Turun bye takımı — yalnız tek sayıda takımda (bkz. RankingViewModel.findByeTeamFromMatches). */
    private fun byeTakimi(
        state: EmreSystemCorrect.EmreState,
        turMaclari: List<Match>,
        songs: List<Song>
    ): EmreSystemCorrect.EmreTeam? {
        if (songs.size % 2 == 0) return null
        val oynayanlar = turMaclari.flatMap { listOf(it.songId1, it.songId2) }.toSet()
        return state.teams.find { it.song.id !in oynayanlar }
    }

    /**
     * Tamamlanmış maçları baştan oynatarak güncel durumu kurar.
     * completedMatches: bu listenin HIBRIT yöntemine ait TAMAMLANMIŞ maçları.
     */
    fun computeState(songs: List<Song>, completedMatches: List<Match>): HibritDurum {
        if (songs.isEmpty()) return HibritDurum(emptyList(), emptyList(), 1, 1, true)
        if (songs.size == 1) return HibritDurum(listOf(songs[0].id), emptyList(), 1, 1, true)

        val tamamlanan = completedMatches.filter { it.isCompleted }
        val turlar = tamamlanan.groupBy { it.round }

        // ---- FAZ 1: Geliştirilmiş İsviçre (kaba yerleşim) ----
        // Önce önbellek: faz 1 girdisi (öğeler + ilk FAZ1_TUR turun maçları)
        // değişmediyse aynı sıralama yeniden üretilmez (bkz. Faz1Onbellek)
        val ogeKimlikleri = songs.map { it.id }
        val faz1Maclari = tamamlanan.filter { it.round <= FAZ1_TUR }.sortedBy { it.id }
        val faz1MacKimlikleri = faz1Maclari.map { it.id }
        val onbellek = faz1Onbellek
        val onbellekliSira = if (onbellek != null &&
            onbellek.ogeKimlikleri == ogeKimlikleri &&
            onbellek.faz1MacKimlikleri == faz1MacKimlikleri
        ) onbellek.siralama else null

        val faz1Sirasi: List<Long>
        if (onbellekliSira != null) {
            faz1Sirasi = onbellekliSira
        } else {
            var state = EmreSystemCorrect.initializeEmreTournament(songs)
            for (r in 1..FAZ1_TUR) {
                val turMaclari = turlar[r].orEmpty()
                if (turMaclari.isEmpty()) {
                    // Bu tur henüz oynanmamış — eşleştirmesi üretilir. Aynı state
                    // aynı eşleştirmeyi verir; replay determinizmi buradan gelir.
                    val pairing = EmreSystemCorrect.createHybridPairingSystem(state)
                    if (!pairing.canContinue || pairing.matches.isEmpty()) break // faz 2'ye geç
                    return HibritDurum(
                        siralama = emreSirasi(state),
                        sonrakiMaclar = pairing.matches.map {
                            it.copy(rankingMethod = METHOD, round = r)
                        },
                        sonrakiTur = r,
                        faz = 1,
                        bitti = false
                    )
                }
                // 🔴 Tiebreaker zincirine yalnız O ANA KADARKİ maçlar verilir.
                // Canlı akışta r. tur işlenirken faz 2 maçları henüz yoktu; replay
                // hepsini verirse eşitlik bozma farklı sonuçlanıp faz 1'in temel
                // sıralaması turnuva ortasında sessizce değişebilir.
                state = RankingEngine.processCorrectEmreResults(
                    state, turMaclari, byeTakimi(state, turMaclari, songs),
                    allCompletedMatches = tamamlanan.filter { it.round <= r }
                )
            }
            faz1Sirasi = emreSirasi(state)
            // Faz 1 tamamlandıysa (dört tur da oynanmışsa) sonucu sakla
            if (turlar.keys.count { it in 1..FAZ1_TUR } >= minOf(FAZ1_TUR, turlar.keys.size)) {
                faz1Onbellek = Faz1Onbellek(ogeKimlikleri, faz1MacKimlikleri, faz1Sirasi)
            }
        }

        // ---- FAZ 2: kanıt turları ----
        val sira = faz1Sirasi.toMutableList()
        val n = sira.size

        // Kanıt deposu: oynanmış her çift (faz 1 dahil). Mükerrer kayıtta ilk
        // sonuç geçerlidir (kayıt sırası = id artan) — determinizm için.
        val kanit = HashMap<Pair<Long, Long>, Long?>()
        tamamlanan.sortedBy { it.id }.forEach { m ->
            val k = anahtar(m.songId1, m.songId2)
            if (!kanit.containsKey(k)) kanit[k] = m.winnerId
        }

        val sonrakiTurNo = (tamamlanan.maxOfOrNull { it.round } ?: 0) + 1

        for (adim in ADIMLAR) {
            if (adim >= n) continue
            var supurme = 0
            var degisti = true
            while (degisti && supurme < 2 * n + 10) {
                degisti = false
                supurme++
                // Ayrık çiftler: i ≡ parite (mod 2·adım) → bir geçişin maçları
                // birbirinden bağımsızdır, tek tur halinde oynanabilir
                for (parite in 0 until 2 * adim) {
                    val bekleyen = mutableListOf<Pair<Long, Long>>()
                    var i = parite
                    while (i + adim < n) {
                        val ust = sira[i]
                        val alt = sira[i + adim]
                        val k = anahtar(ust, alt)
                        if (kanit.containsKey(k)) {
                            // Kanıt var: alt kazanmışsa yer değişir; beraberlik
                            // veya üstün galibiyeti mevcut sırayı korur
                            if (kanit[k] == alt) {
                                sira[i] = alt; sira[i + adim] = ust; degisti = true
                            }
                        } else {
                            bekleyen.add(ust to alt)
                        }
                        i += 2 * adim
                    }
                    if (bekleyen.isNotEmpty()) {
                        // Kanıtsız çiftler bulundu: sıradaki tur bunlardır.
                        // Replay burada durur; bu maçlar oynanınca aynı noktaya
                        // kanıtla gelinir ve süpürme kaldığı yerden sürer.
                        val listId = songs.first().listId
                        val maclar = bekleyen.mapIndexed { idx, (u, a) ->
                            Match(
                                listId = listId,
                                rankingMethod = METHOD,
                                songId1 = u,
                                songId2 = a,
                                winnerId = null,
                                round = sonrakiTurNo,
                                matchNumber = idx + 1,
                                isCompleted = false
                            )
                        }
                        return HibritDurum(sira.toList(), maclar, sonrakiTurNo, 2, false)
                    }
                }
            }
        }

        return HibritDurum(sira.toList(), emptyList(), sonrakiTurNo, 2, true)
    }

    /** Sıradaki turun maçları; boş liste = turnuva tamamlandı. */
    fun createNextRoundMatches(songs: List<Song>, completedMatches: List<Match>): List<Match> =
        computeState(songs, completedMatches).sonrakiMaclar

    /**
     * Sıralama keskinliği (erken bitirme dialogu için): güncel sıralamada
     * KOMŞU çiftlerin yüzde kaçı gerçek bir maçla kanıtlı. %100 = her sıra
     * farkı en az bir oynanmış maça dayanıyor (turnuvanın doğal bitişi).
     */
    fun kesinlikYuzdesi(songs: List<Song>, completedMatches: List<Match>): Int {
        val durum = computeState(songs, completedMatches)
        val sira = durum.siralama
        if (sira.size < 2) return 100
        val oynanmis = completedMatches.filter { it.isCompleted }
            .map { anahtar(it.songId1, it.songId2) }.toHashSet()
        val kanitli = (0 until sira.size - 1).count { i ->
            anahtar(sira[i], sira[i + 1]) in oynanmis
        }
        return kanitli * 100 / (sira.size - 1)
    }

    /**
     * Final sonuçları: güncel sıralamadaki konum → pozisyon; skor = altında
     * kalan öğe sayısı. Turnuva bitmeden çağrılırsa (erken bitirme) o ana
     * kadarki kanıtların kurduğu sıralamayı verir.
     */
    fun calculateResults(songs: List<Song>, completedMatches: List<Match>): List<RankingResult> {
        val durum = computeState(songs, completedMatches)
        val yerlesen = durum.siralama
        val eksikler = songs.map { it.id }.filter { it !in yerlesen.toSet() }
        val tamSira = yerlesen + eksikler
        val n = tamSira.size
        val listId = songs.firstOrNull()?.listId ?: 0L
        return tamSira.mapIndexed { index, songId ->
            RankingResult(
                songId = songId,
                listId = listId,
                rankingMethod = METHOD,
                score = (n - index).toDouble(),
                position = index + 1
            )
        }
    }
}
