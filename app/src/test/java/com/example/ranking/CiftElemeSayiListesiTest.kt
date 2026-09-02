package com.example.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.Song
import com.example.ranking.ranking.EliminationSystem
import com.example.ranking.utils.CsvReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * ÇİFT ELEME — 1-100 SAYI LİSTESİYLE NESNEL ÖLÇÜM (kullanıcı isteği, 2026-09-02).
 *
 * Hazır liste 33 (Sayılar 1-100) gerçek CSV'den okunur; her eşleşmede BÜYÜK
 * SAYI kazanır. Gerçek sıra bilindiği için sistemin ne kadarını doğru
 * bulduğu ölçülebilir.
 *
 * ⚠️ BEKLENTİ: eleme sistemleri TAM sıralama üretmez, üretemez de — bir kez
 * (çift elemede iki kez) kaybeden hakkında sistemin bildiği tek şey KAÇINCI
 * kademede elendiğidir. Ölçülen şey "kusursuz mu" değil, "hangi bölgede ne
 * kadar isabetli".
 */
class CiftElemeSayiListesiTest {

    /** Hazır listeyi gerçek CSV dosyasından okur (uygulamanın kullandığı parser ile). */
    private fun hazirListe(): List<Song> {
        val dosya = listOf(
            File("app/src/main/assets/hazir_listeler/33_sayilar_1_100_test.csv"),
            File("../app/src/main/assets/hazir_listeler/33_sayilar_1_100_test.csv")
        ).first { it.exists() }
        val csvSongs = CsvReader().parseText(dosya.readText(Charsets.UTF_8))
        // Öğe adı = sayı; id olarak sayının kendisini kullan ki "büyük kazanır"
        // hakemi gerçek değere göre işlesin
        return csvSongs.mapIndexed { i, s ->
            Song(id = s.name.trim().toLong(), name = s.name.trim(), artist = "", album = "",
                trackNumber = i + 1, listId = 1L)
        }
    }

    private fun oynat(songs: List<Song>, kip: EliminationSystem.Mode): List<Match> {
        val db = mutableListOf<Match>()
        var id = 1L
        var tur = 0
        while (tur < 500) {
            val sonuc = EliminationSystem.createNextRound(songs, db, kip)
            if (!sonuc.canContinue || sonuc.matches.isEmpty()) break
            tur++
            sonuc.matches.forEach { m ->
                db.add(
                    if (m.isCompleted) m.copy(id = id++)
                    else m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true)
                )
            }
        }
        return db
    }

    private fun olc(etiket: String, songs: List<Song>, kip: EliminationSystem.Mode): List<Int> {
        val db = oynat(songs, kip)
        val sira = EliminationSystem.calculateResults(songs, db, kip)
            .sortedBy { it.position }.map { it.songId.toInt() }
        val n = sira.size
        val sapmalar = sira.mapIndexed { i, deger -> kotlin.math.abs(i - (n - deger)) }
        val gercekMac = db.count { it.songId1 != it.songId2 }
        println(
            "[%s] tur=%d maç=%d | şampiyon=%d (doğru mu: %s) | 2.=%d 3.=%d | ort.sapma=%.1f | ilk10 isabet=%d/10 | son10 isabet=%d/10"
                .format(
                    etiket, db.maxOf { it.round }, gercekMac,
                    sira[0], sira[0] == 100,
                    sira[1], sira[2],
                    sapmalar.sum() / n.toDouble(),
                    sira.take(10).count { it > n - 10 },
                    sira.takeLast(10).count { it <= 10 }
                )
        )
        return sira
    }

    @Test
    fun ciftEleme_1_100_hazirListesiyle() {
        val songs = hazirListe()
        assertEquals("Hazır liste 100 öğe olmalı", 100, songs.size)
        assertEquals("Liste 1..100 sayılarını içermeli",
            (1..100).toList(), songs.map { it.id.toInt() }.sorted())

        println("=== 1-100 SAYI LİSTESİ · ELEME SİSTEMLERİ (büyük sayı kazanır) ===")
        val cift = olc("ÇİFT ELEME  ", songs, EliminationSystem.Mode.DOUBLE)
        val tek = olc("TEK ELEME   ", songs, EliminationSystem.Mode.SINGLE)
        val grup = olc("GRUPLU ELEME", songs, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)

        // Çift elemenin ASIL İDDİASI: şampiyon kesin doğru, ikincilik de güvenilir
        assertEquals("Çift elemede şampiyon 100 olmalı", 100, cift[0])
        assertEquals("Çift elemede ikinci 99 olmalı (alt kol finali bunu sağlar)", 99, cift[1])
        assertEquals("Tek elemede şampiyon 100 olmalı", 100, tek[0])
        assertEquals("Gruplu elemede şampiyon 100 olmalı", 100, grup[0])

        // Bütünlük: her sistemde 100 öğe tam bir kez
        listOf(cift, tek, grup).forEach { assertEquals(100, it.toSet().size) }

        // Çift eleme tek elemeden DAHA İSABETLİ olmalı (iki şans = daha çok bilgi)
        fun sapma(s: List<Int>) = s.mapIndexed { i, v -> kotlin.math.abs(i - (100 - v)) }.average()
        assertTrue(
            "Çift eleme (%.1f) tek elemeden (%.1f) daha isabetli olmalı".format(sapma(cift), sapma(tek)),
            sapma(cift) < sapma(tek)
        )
    }
}
