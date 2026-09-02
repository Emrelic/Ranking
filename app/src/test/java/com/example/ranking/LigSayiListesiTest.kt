package com.example.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.Song
import com.example.ranking.ranking.RankingEngine
import com.example.ranking.utils.CsvReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * LİG SİSTEMİ — 1-100 SAYI LİSTESİYLE ÖLÇÜM (kullanıcı isteği, 2026-09-02).
 *
 * Sistem sınavlarının beşincisi (tek/çift/gruplu eleme + Emre Sıralama'nın
 * ardından). Ligin iddiası en yalın olanı: HERKES HERKESLE oynar, dolayısıyla
 * sonuç tartışmasızdır. Bu sınav o iddiayı ölçer ve bedelini sayıyla koyar.
 *
 * Ölçülenler: fikstür bütünlüğü (her çift tam bir kez), tur yapısı, herkesin
 * eşit maç sayısı, sonucun doğruluğu, maliyet eğrisi ve puan/averaj
 * zincirinin gerçekten çalıştığı.
 */
class LigSayiListesiTest {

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

    /** Fikstürü üretip büyük sayıyı kazandırarak oynatır. */
    private fun oynat(songs: List<Song>, ciftDevre: Boolean = false): List<Match> {
        var id = 1L
        return RankingEngine.createLeagueMatches(songs, ciftDevre).map {
            it.copy(id = id++, winnerId = maxOf(it.songId1, it.songId2), isCompleted = true)
        }
    }

    @Test
    fun lig_1_100_fiksturVeSonuc() {
        val songs = hazirListe()
        assertEquals(100, songs.size)
        val db = oynat(songs)

        val turlar = db.groupBy { it.round }
        val macSayisi = songs.associate { s ->
            s.id to db.count { it.songId1 == s.id || it.songId2 == s.id }
        }

        println("=== LİG · 1-100 ===")
        println("Maç: ${db.size} · tur: ${turlar.size} · tur başına maç: ${turlar.values.first().size}")
        println("Öğe başına maç: en az ${macSayisi.values.min()} · en çok ${macSayisi.values.max()}")

        // ① Maliyet: n(n-1)/2 — pazarlıksız
        assertEquals("Lig tam n(n-1)/2 maç yapmalı", 100 * 99 / 2, db.size)

        // ② Fikstür bütünlüğü: her çift TAM BİR KEZ
        val ciftler = db.map { minOf(it.songId1, it.songId2) to maxOf(it.songId1, it.songId2) }
        assertEquals("Bir çift birden çok kez eşleşti", ciftler.toSet().size, ciftler.size)
        assertEquals("Bazı çiftler hiç eşleşmedi", 100 * 99 / 2, ciftler.toSet().size)

        // ③ Adalet: herkes eşit sayıda maç oynar (ligin ayırt edici özelliği)
        assertEquals("Herkes n-1 maç oynamalı", 99, macSayisi.values.min())
        assertEquals("Herkes n-1 maç oynamalı", 99, macSayisi.values.max())

        // ④ Tur yapısı: circle-method, tur içinde takım tekrarı yok
        turlar.forEach { (tur, maclar) ->
            val takimlar = maclar.flatMap { listOf(it.songId1, it.songId2) }
            assertEquals("Tur $tur içinde takım tekrarı", takimlar.toSet().size, takimlar.size)
        }
        assertEquals("Çift kadroda tur sayısı n-1 olmalı", 99, turlar.size)

        // ⑤ Sonuç: tartışmasız doğru
        val sira = RankingEngine.calculateLeagueResults(songs, db)
            .sortedBy { it.position }.map { it.songId.toInt() }
        println("İlk 5: ${sira.take(5)} · Son 5: ${sira.takeLast(5)}")
        assertEquals("Lig sonucu 100'den 1'e kusursuz olmalı", (100 downTo 1).toList(), sira)

        // ⑥ Puanlar: 3/1/0 ölçeği — beraberliksiz koşumda k galibiyet = 3k puan
        val sonuclar = RankingEngine.calculateLeagueResults(songs, db)
        val sampiyon = sonuclar.first { it.position == 1 }
        val sonuncu = sonuclar.first { it.position == 100 }
        println("Şampiyon puanı: ${sampiyon.score.toInt()} (99 galibiyet x 3) · " +
            "sonuncu: ${sonuncu.score.toInt()}")
        assertEquals("Şampiyon 99 galibiyetle 297 puan almalı", 297.0, sampiyon.score, 0.01)
        assertEquals("Sonuncu hiç kazanamamalı", 0.0, sonuncu.score, 0.01)
    }

    @Test
    fun lig_maliyetEgrisi() {
        println("=== LİG MALİYET EĞRİSİ ===")
        println("öğe | maç   | tur | kıyas: Emre Sıralama")
        val emreKiyas = mapOf(10 to "~25", 20 to "~70", 50 to "~250", 100 to "605")
        listOf(10, 20, 50, 100).forEach { n ->
            val songs = (1..n).map { Song(id = it.toLong(), name = "$it", listId = 1L) }
            val db = oynat(songs)
            val turlar = db.groupBy { it.round }.size
            println("%-3d | %5d | %3d | %s".format(n, db.size, turlar, emreKiyas[n]))
            assertEquals("n=$n maç sayısı", n * (n - 1) / 2, db.size)
            val sira = RankingEngine.calculateLeagueResults(songs, db)
                .sortedBy { it.position }.map { it.songId.toInt() }
            assertEquals("n=$n sonuç kusursuz olmalı", (n downTo 1).toList(), sira)
        }
    }

    @Test
    fun lig_tekKadroVeCiftDevre() {
        // Tek kadro: BYE ile fikstür kurulur, gerçek maça sızmamalı
        val tek = (1..9).map { Song(id = it.toLong(), name = "$it", listId = 1L) }
        val tekDb = oynat(tek)
        assertEquals("n=9 lig 36 maç", 36, tekDb.size)
        assertTrue("BYE takımı gerçek maça sızmış",
            tekDb.none { it.songId1 == -1L || it.songId2 == -1L })
        val tekSira = RankingEngine.calculateLeagueResults(tek, tekDb)
            .sortedBy { it.position }.map { it.songId.toInt() }
        assertEquals((9 downTo 1).toList(), tekSira)

        // Çift devre (rövanşlı): her çift TAM İKİ KEZ, ev-deplasman yer değişir
        val ciftDevre = oynat((1..6).map { Song(id = it.toLong(), name = "$it", listId = 1L) },
            ciftDevre = true)
        assertEquals("n=6 çift devre 30 maç", 30, ciftDevre.size)
        val ciftSayaci = ciftDevre.groupingBy {
            minOf(it.songId1, it.songId2) to maxOf(it.songId1, it.songId2)
        }.eachCount()
        assertTrue("Çift devrede her ikili tam iki kez oynamalı",
            ciftSayaci.values.all { it == 2 })
        println("Çift devre n=6: ${ciftDevre.size} maç · her ikili 2 kez ✔")
    }
}
