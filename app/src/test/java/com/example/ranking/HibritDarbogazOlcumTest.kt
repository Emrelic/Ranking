package com.example.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.Song
import com.example.ranking.ranking.EmreSystemCorrect
import com.example.ranking.ranking.HibritKanitSistemi
import com.example.ranking.ranking.RankingEngine
import org.junit.Test

/**
 * DARBOĞAZ ÖLÇÜMÜ (koordinatör, 2026-09-02) — optimizasyon öncesi.
 *
 * PERFORMANS-OLCUM-RAPOR.md HIBRIT'in n≥350'de pratik dışı olduğunu ölçtü
 * (tek tur 7,3 sn / toplam 207 sn) ve kök nedeni "çağrı sayısı" diye
 * işaretledi. Bu test bir adım daha ileri gidiyor: TEK çağrının içinde
 * zamanın nereye gittiğini ayırıyor — faz 1 replay mi, kanıt haritası mı,
 * süpürmeler mi? Optimizasyon buna göre hedeflenecek.
 */
class HibritDarbogazOlcumTest {

    private fun ogeler(n: Int, tohum: Long): List<Song> =
        (1..n).shuffled(java.util.Random(tohum)).mapIndexed { i, s ->
            Song(id = s.toLong(), name = "$s", artist = "", album = "",
                trackNumber = i + 1, listId = 1L)
        }

    /** Turnuvayı verilen tur sayısına kadar oynatır (maç arşivi biriktirir). */
    private fun arsivKur(songs: List<Song>, turSayisi: Int): MutableList<Match> {
        val db = mutableListOf<Match>()
        var id = 1L
        var tur = 0
        while (tur < turSayisi) {
            val yeni = HibritKanitSistemi.createNextRoundMatches(songs, db)
            if (yeni.isEmpty()) break
            tur++
            yeni.forEach { m ->
                db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
        }
        return db
    }

    /**
     * OPTİMİZASYON SONRASI: aynı arşivle tam turnuva ne kadar sürüyor?
     * Optimizasyon öncesi ölçüm (PERFORMANS-OLCUM-RAPOR.md): n=200 ~18 sn,
     * n=350 207 sn. Bu test yeni süreleri basar ve n=350'de bir üst sınır
     * dayatır — önbellek bir gün bozulursa (anahtar hep ıskalarsa) kırılır.
     */
    @Test
    fun optimizasyonSonrasi_tamTurnuvaSuresi() {
        for (n in listOf(200, 350)) {
            val songs = ogeler(n, 777L)
            HibritKanitSistemi.onbellegiTemizle()
            val t = System.nanoTime()
            val db = arsivKur(songs, 5000)
            val sn = (System.nanoTime() - t) / 1_000_000_000.0
            val sira = HibritKanitSistemi.calculateResults(songs, db)
                .sortedBy { it.position }.map { it.songId.toInt() }
            println("[HIBRIT TAM TURNUVA] n=%d  süre=%.1f sn  maç=%d  doğru=%s"
                .format(n, sn, db.size, sira == (n downTo 1).toList()))
            org.junit.Assert.assertEquals("n=$n sıralama bozuldu",
                (n downTo 1).toList(), sira)
            if (n == 350) {
                org.junit.Assert.assertTrue(
                    "n=350 tam turnuva %.1f sn sürdü — optimizasyon geriledi (önce 207 sn, hedef <30)".format(sn),
                    sn < 30.0
                )
            }
        }
    }

    /**
     * EMRE_SIRALAMA optimizasyon sonrası tam turnuva. Önce (ölçüm raporu):
     * n=500'de tek tur 3,5 sn / toplam 19,9 sn. Sıralamanın kusursuz ve maç
     * sayısının SABİT kalması, önbelleğin davranışı değiştirmediğinin kanıtı.
     */
    @Test
    fun emreSiralama_optimizasyonSonrasi_tamTurnuva() {
        for (n in listOf(200, 350)) {
            val songs = ogeler(n, 777L)
            com.example.ranking.ranking.EmreSiralamaSistemi.onbellegiTemizle()
            val db = mutableListOf<Match>()
            var id = 1L
            val t = System.nanoTime()
            while (true) {
                val yeni = com.example.ranking.ranking.EmreSiralamaSistemi
                    .createNextRoundMatches(songs, db)
                if (yeni.isEmpty()) break
                yeni.forEach { m ->
                    db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
                }
            }
            val sn = (System.nanoTime() - t) / 1_000_000_000.0
            val sira = com.example.ranking.ranking.EmreSiralamaSistemi.calculateResults(songs, db)
                .sortedBy { it.position }.map { it.songId.toInt() }
            println("[EMRE_SIRALAMA TAM TURNUVA] n=%d süre=%.1f sn maç=%d tur=%d doğru=%s"
                .format(n, sn, db.size, db.maxOf { it.round }, sira == (n downTo 1).toList()))
            org.junit.Assert.assertEquals("n=$n sıralama bozuldu",
                (n downTo 1).toList(), sira)
            if (n == 200) org.junit.Assert.assertEquals(
                "n=200 maç sayısı mührü kaydı (önbellek davranışı değiştirmiş olabilir)",
                1365, db.size
            )
        }
    }

    /** EMRE_SIRALAMA darboğazı: ağaç kurulumu mu, eşleştirme analizi mi? */
    @Test
    fun emreSiralama_darbogazNerede() {
        for (n in listOf(200, 350)) {
            val songs = ogeler(n, 777L)
            // 8 tur oynat (eşleştirme analizinin en pahalı olduğu erken bölge)
            val db = mutableListOf<Match>()
            var id = 1L
            repeat(8) {
                val yeni = com.example.ranking.ranking.EmreSiralamaSistemi
                    .createNextRoundMatches(songs, db)
                if (yeni.isEmpty()) return@repeat
                yeni.forEach { m ->
                    db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
                }
            }
            var t = System.nanoTime()
            repeat(3) {
                com.example.ranking.ranking.EmreSiralamaSistemi.calculateResults(songs, db)
            }
            val agacVeSira = (System.nanoTime() - t) / 3_000_000.0
            t = System.nanoTime()
            repeat(3) {
                com.example.ranking.ranking.EmreSiralamaSistemi.createNextRoundMatches(songs, db)
            }
            val tam = (System.nanoTime() - t) / 3_000_000.0
            println("[EMRE_SIRALAMA n=%d arşiv=%d] ağaç+sıra=%.1f ms · tam çağrı=%.1f ms · eşleştirme analizi=%.1f ms"
                .format(n, db.size, agacVeSira, tam, tam - agacVeSira))
        }
    }

    @Test
    fun tekCagrinInIcindeZamanNereyeGidiyor() {
        for (n in listOf(200, 350)) {
            val songs = ogeler(n, 777L)
            // Faz 2'nin ortasına kadar oynat (asıl yavaşlığın olduğu bölge)
            val db = arsivKur(songs, 30)
            println("--- n=$n · arşiv ${db.size} maç ---")

            // ① Sadece FAZ 1 replay (4 tur Emre işleme)
            var t = System.nanoTime()
            repeat(3) {
                var state = EmreSystemCorrect.initializeEmreTournament(songs)
                val tamamlanan = db.filter { it.isCompleted }
                for (r in 1..HibritKanitSistemi.FAZ1_TUR) {
                    val turMaclari = tamamlanan.filter { it.round == r }
                    if (turMaclari.isEmpty()) break
                    state = RankingEngine.processCorrectEmreResults(
                        state, turMaclari, null,
                        allCompletedMatches = tamamlanan.filter { it.round <= r }
                    )
                }
                RankingEngine.calculateCorrectEmreResults(state)
            }
            val faz1 = (System.nanoTime() - t) / 3_000_000.0

            // ② Tam computeState (faz 1 + kanıt haritası + süpürmeler)
            t = System.nanoTime()
            repeat(3) { HibritKanitSistemi.createNextRoundMatches(songs, db) }
            val tam = (System.nanoTime() - t) / 3_000_000.0

            println("  FAZ1 replay : %.1f ms".format(faz1))
            println("  TAM çağrı   : %.1f ms".format(tam))
            println("  FAZ2 payı   : %.1f ms  (%%%.0f faz1)".format(tam - faz1, faz1 * 100 / tam))
        }
    }
}
