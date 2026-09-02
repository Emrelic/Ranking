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
