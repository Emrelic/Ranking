package com.example.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.Song
import com.example.ranking.ranking.EmreSiralamaSistemi
import com.example.ranking.ranking.HibritKanitSistemi
import com.example.ranking.ranking.PairwiseComparisonSort
import com.example.ranking.utils.CsvReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * EMRE SIRALAMA SİSTEMİ — 1-100 SAYI LİSTESİYLE ÖLÇÜM (kullanıcı isteği, 2026-09-02).
 *
 * Eleme üçlüsünün (tek/çift/gruplu) sınavlarının dördüncüsü, ama ÇITA FARKLI:
 * eleme sistemlerinden yalnız "şampiyon doğru mu" beklenir; Emre Sıralama
 * TAM SIRALAMA iddia eder — 100'den 1'e kusursuz. Bu sınav o iddiayı gerçek
 * hazır liste üzerinde ölçer ve sistemin asıl marifetini sayıyla gösterir:
 * geçişli çıkarım sayesinde SORULMAYAN karşılaştırmalar.
 */
class EmreSiralamaSayiListesiTest {

    private fun hazirListe(): List<Song> {
        val dosya = listOf(
            File("app/src/main/assets/hazir_listeler/33_sayilar_1_100_test.csv"),
            File("../app/src/main/assets/hazir_listeler/33_sayilar_1_100_test.csv")
        ).first { it.exists() }
        return CsvReader().parseText(dosya.readText(Charsets.UTF_8)).mapIndexed { i, s ->
            Song(id = s.name.trim().toLong(), name = s.name.trim(), artist = "", album = "",
                trackNumber = i + 1, listId = 1L)
        }
    }

    private fun oynat(songs: List<Song>): MutableList<Match> {
        EmreSiralamaSistemi.onbellegiTemizle()
        val db = mutableListOf<Match>()
        var id = 1L
        var tur = 0
        while (tur < 2000) {
            val yeni = EmreSiralamaSistemi.createNextRoundMatches(songs, db)
            if (yeni.isEmpty()) break
            tur++
            yeni.sortedBy { it.matchNumber }.forEach { m ->
                db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
        }
        assertTrue("Turnuva bitmedi", tur < 2000)
        return db
    }

    @Test
    fun emreSiralama_1_100_tamSiralamaVeCikarimKazanci() {
        val songs = hazirListe()
        assertEquals(100, songs.size)
        val db = oynat(songs)
        val sira = EmreSiralamaSistemi.calculateResults(songs, db)
            .sortedBy { it.position }.map { it.songId.toInt() }

        val tur = db.maxOf { it.round }
        val toplamCift = 100 * 99 / 2
        val macSayisi = songs.associate { s ->
            s.id to db.count { it.songId1 == s.id || it.songId2 == s.id }
        }

        println("=== EMRE SIRALAMA · 1-100 ===")
        println("Tur: $tur · oylama: ${db.size}")
        println("Öğe başına maç: en az ${macSayisi.values.min()} · en çok ${macSayisi.values.max()} " +
            "· ortalama ${"%.1f".format(macSayisi.values.average())}")
        println("Toplam olası çift: $toplamCift · SORULAN: ${db.size} · " +
            "geçişli çıkarımla bilinen: ${toplamCift - db.size} " +
            "(%%${(toplamCift - db.size) * 100 / toplamCift} tasarruf)")
        println("İlk 5: ${sira.take(5)} · Son 5: ${sira.takeLast(5)}")

        // ① ASIL İDDİA: tam sıralama, sıfır hata
        assertEquals("Sonuç 100'den 1'e kusursuz olmalı", (100 downTo 1).toList(), sira)

        // ② Hiçbir çift iki kez sorulmamış (geçişli çıkarımın kırmızı çizgisi)
        val ciftler = db.map { minOf(it.songId1, it.songId2) to maxOf(it.songId1, it.songId2) }
        assertEquals("Aynı çift iki kez soruldu", ciftler.toSet().size, ciftler.size)

        // ③ Tur içi ayrıklık: bir öğe aynı turda birden çok maç oynamaz
        db.groupBy { it.round }.forEach { (r, maclar) ->
            val takimlar = maclar.flatMap { listOf(it.songId1, it.songId2) }
            assertEquals("Tur $r içinde takım tekrarı", takimlar.toSet().size, takimlar.size)
        }

        // ④ Maliyet mührü: teorik alt sınır log2(100!) ≈ 525 soru.
        //    Sistem bunun %30 üstünü aşmamalı (ölçülen değer commit'te sabit).
        assertTrue("Maliyet patladı: ${db.size} oylama", db.size < 700)
    }

    @Test
    fun ayniListedeSistemKiyasi() {
        val songs = hazirListe()

        // Emre Sıralama
        val emreDb = oynat(songs)
        val emreSira = EmreSiralamaSistemi.calculateResults(songs, emreDb)
            .sortedBy { it.position }.map { it.songId.toInt() }

        // Hibrit
        HibritKanitSistemi.onbellegiTemizle()
        val hibritDb = mutableListOf<Match>()
        var hid = 1L
        var htur = 0
        while (htur < 5000) {
            val yeni = HibritKanitSistemi.createNextRoundMatches(songs, hibritDb)
            if (yeni.isEmpty()) break
            htur++
            yeni.forEach { m ->
                hibritDb.add(m.copy(id = hid++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
        }
        val hibritSira = HibritKanitSistemi.calculateResults(songs, hibritDb)
            .sortedBy { it.position }.map { it.songId.toInt() }

        // İkili Karşılaştırma
        val ikiliDb = mutableListOf<Match>()
        var iid = 1L
        while (true) {
            val m = PairwiseComparisonSort.createNextComparisonMatch(songs, ikiliDb) ?: break
            ikiliDb.add(m.copy(id = iid++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
        }
        val ikiliSira = PairwiseComparisonSort.calculateResults(songs, ikiliDb)
            .sortedBy { it.position }.map { it.songId.toInt() }

        val dogru = (100 downTo 1).toList()
        println("=== 1-100 · TAM SIRALAMA ÜRETEN SİSTEMLER ===")
        println("Emre Sıralama : %4d oylama · %3d tur · doğru=%s"
            .format(emreDb.size, emreDb.maxOf { it.round }, emreSira == dogru))
        println("Hibrit İsviçre: %4d oylama · %3d tur · doğru=%s"
            .format(hibritDb.size, hibritDb.maxOf { it.round }, hibritSira == dogru))
        println("İkili Karş.   : %4d oylama · tur yok   · doğru=%s"
            .format(ikiliDb.size, ikiliSira == dogru))
        println("Teorik alt sınır (log2 100!) ≈ 525 oylama")

        listOf(emreSira, hibritSira, ikiliSira).forEach { assertEquals(dogru, it) }
        assertTrue("Emre Sıralama Hibrit'ten ucuz olmalı", emreDb.size < hibritDb.size)
    }
}
