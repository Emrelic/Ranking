package com.example.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.Song
import com.example.ranking.ranking.EmreSiralamaSistemi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * İLK N MODU ve ÇELİŞKİ RAPORU sınavı (2026-09-03).
 *
 * İkisi de kullanıcı isteğiyle eklendi: "en iyi 10 bana yeter" diyen
 * turnuvanın tamamını oynamasın, ve tutarsız oy veren bunu görsün.
 */
class CeliskiVeIlkNTest {

    private fun ogeler(n: Int) = (1..n).map {
        Song(id = it.toLong(), name = "$it", listId = 1L)
    }

    private var mid = 1L
    private fun mac(a: Long, b: Long, kazanan: Long, tur: Int = 1) = Match(
        id = mid++, listId = 1L, rankingMethod = "EMRE_SIRALAMA",
        songId1 = a, songId2 = b, winnerId = kazanan,
        round = tur, matchNumber = 1, isCompleted = true
    )

    private fun tamTurnuva(songs: List<Song>): MutableList<Match> {
        EmreSiralamaSistemi.onbellegiTemizle()
        val db = mutableListOf<Match>()
        var id = 1L
        var tur = 0
        while (tur < 500) {
            val yeni = EmreSiralamaSistemi.createNextRoundMatches(songs, db)
            if (yeni.isEmpty()) break
            tur++
            yeni.forEach { m ->
                db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
        }
        return db
    }

    // ---------- İLK N MODU ----------

    @Test
    fun ilkN_turnuvaBitinceTumSiraKesinlesir() {
        val songs = ogeler(30)
        val db = tamTurnuva(songs)
        assertEquals("Tam sıralamada tüm öğeler kesinleşmeli",
            30, EmreSiralamaSistemi.kesinlesenOnEkUzunlugu(songs, db))
    }

    @Test
    fun ilkN_hicOyYokkenSifir() {
        val songs = ogeler(20)
        assertEquals(0, EmreSiralamaSistemi.kesinlesenOnEkUzunlugu(songs, emptyList()))
    }

    @Test
    fun ilkN_erkenAsamadaBirimKesinlesirVeAsilmaz() {
        // Turnuvayı tur tur oynayıp kesinleşen ön ekin MONOTON büyüdüğünü ve
        // hiçbir zaman gerçek sıralamayı aşmadığını ölç.
        val songs = ogeler(40)
        EmreSiralamaSistemi.onbellegiTemizle()
        val db = mutableListOf<Match>()
        var id = 1L
        var oncekiN = 0
        var tur = 0
        val olcumler = mutableListOf<Pair<Int, Int>>()
        while (tur < 500) {
            val yeni = EmreSiralamaSistemi.createNextRoundMatches(songs, db)
            if (yeni.isEmpty()) break
            tur++
            yeni.forEach { m ->
                db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
            val n = EmreSiralamaSistemi.kesinlesenOnEkUzunlugu(songs, db)
            assertTrue("Kesinleşen ön ek GERİLEDİ: $oncekiN -> $n (tur $tur)", n >= oncekiN)
            oncekiN = n
            olcumler.add(tur to n)

            // Kesinleşen ön ek DOĞRU olmalı: gerçek sıralamanın ilk n öğesi
            val sira = EmreSiralamaSistemi.calculateResults(songs, db)
                .sortedBy { it.position }.map { it.songId.toInt() }
            val beklenen = (40 downTo 41 - n).toList()
            assertEquals("Kesinleştiği söylenen ilk $n yanlış (tur $tur)",
                beklenen, sira.take(n))
        }
        println("[İLK N] tur -> kesinleşen: " + olcumler.filter { it.second > 0 }.take(12))
        assertEquals(40, oncekiN)
    }

    @Test
    fun ilkN_kullaniciKazanci_olcum() {
        // "En iyi 10 bana yeter" diyen kaç oyda durabilir?
        val songs = ogeler(100)
        EmreSiralamaSistemi.onbellegiTemizle()
        val db = mutableListOf<Match>()
        var id = 1L
        var ilk10Oy = -1
        var tur = 0
        while (tur < 500) {
            val yeni = EmreSiralamaSistemi.createNextRoundMatches(songs, db)
            if (yeni.isEmpty()) break
            tur++
            yeni.forEach { m ->
                db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
            if (ilk10Oy < 0 && EmreSiralamaSistemi.kesinlesenOnEkUzunlugu(songs, db) >= 10) {
                ilk10Oy = db.size
            }
        }
        println("[İLK N KAZANCI] n=100: ilk 10 kesinleşti=%d oy · tam sıralama=%d oy (kazanç %%%d)"
            .format(ilk10Oy, db.size, 100 - ilk10Oy * 100 / db.size))
        assertTrue("İlk 10 hiç kesinleşmedi", ilk10Oy > 0)
        assertTrue("İlk 10, tam sıralamadan ucuz olmalı", ilk10Oy < db.size)
    }

    // ---------- ÇELİŞKİ RAPORU ----------

    @Test
    fun celiski_tutarliOylamadaSifir() {
        val songs = ogeler(20)
        val db = tamTurnuva(songs)
        assertEquals("Tutarlı oylamada çelişki olmamalı",
            0, EmreSiralamaSistemi.celiskiRaporu(songs, db).sayi)
    }

    @Test
    fun celiski_dogrudanTersOyYakalanir() {
        val songs = ogeler(5)
        // 3>2 dedik, sonra 2>3 dedik
        val db = listOf(mac(3, 2, 3), mac(2, 3, 2, tur = 2))
        val rapor = EmreSiralamaSistemi.celiskiRaporu(songs, db)
        assertEquals("Doğrudan ters oy çelişki sayılmalı", 1, rapor.sayi)
    }

    @Test
    fun celiski_gecisliCikarimlaYakalanir() {
        // A>B, B>C oylandı; sonra C>A oyu geldi — geçişlilikle A>C biliniyordu
        val songs = ogeler(5)
        val db = listOf(
            mac(1, 2, 1),          // 1 > 2
            mac(2, 3, 2, tur = 2), // 2 > 3  => geçişli: 1 > 3
            mac(3, 1, 3, tur = 3)  // 3 > 1  => ÇELİŞKİ
        )
        val rapor = EmreSiralamaSistemi.celiskiRaporu(songs, db)
        assertEquals("Geçişli çıkarımla oluşan çelişki yakalanmalı", 1, rapor.sayi)
        assertTrue("Çelişkinin tarafları raporlanmalı", rapor.sonCiftAdlari != null)
    }

    @Test
    fun celiski_siralamayiBozmaz() {
        // Çelişkili oy verilse de sonuç yine tüm öğeleri kapsar
        val songs = ogeler(10)
        val db = mutableListOf(mac(1, 2, 1), mac(2, 3, 2, tur = 2), mac(3, 1, 3, tur = 3))
        val sonuc = EmreSiralamaSistemi.calculateResults(songs, db)
        assertEquals(10, sonuc.size)
        assertEquals((1..10).toList(), sonuc.map { it.position }.sorted())
    }
}

/**
 * İLK N HEDEFLİ MOD ölçümü (2026-09-03).
 *
 * İlk ölçüm iddiayı ÇÜRÜTMÜŞTÜ: tam sıralama hedefleyen motorda ilk 10'un
 * kesinleşmesi 690 oy, tam sıralama 695 oy — kazanç %1. Sebep açıktı: motor
 * soruları tam sıralama için seçiyor. Bu sınav, motor İLK N'i hedeflediğinde
 * kazancın gerçekleşip gerçekleşmediğini ölçer.
 */
class IlkNHedefliModTest {

    private fun ogeler(n: Int) = (1..n).map {
        com.example.ranking.data.Song(id = it.toLong(), name = "$it", listId = 1L)
    }

    /** hedefN ile oynat; ilk N kesinleşince dur. Döner: (oy sayısı, ilk N doğru mu) */
    private fun ilkNIcinOyna(n: Int, hedefN: Int): Pair<Int, Boolean> {
        val songs = ogeler(n)
        com.example.ranking.ranking.EmreSiralamaSistemi.onbellegiTemizle()
        val db = mutableListOf<com.example.ranking.data.Match>()
        var id = 1L
        var tur = 0
        while (tur < 1000) {
            val yeni = com.example.ranking.ranking.EmreSiralamaSistemi
                .createNextRoundMatches(songs, db, hedefN)
            if (yeni.isEmpty()) break
            tur++
            yeni.forEach { m ->
                db.add(m.copy(id = id++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
            if (com.example.ranking.ranking.EmreSiralamaSistemi
                    .kesinlesenOnEkUzunlugu(songs, db) >= hedefN) break
        }
        val sira = com.example.ranking.ranking.EmreSiralamaSistemi.calculateResults(songs, db)
            .sortedBy { it.position }.map { it.songId.toInt() }
        val dogru = sira.take(hedefN) == (n downTo n - hedefN + 1).toList()
        return db.size to dogru
    }

    @org.junit.Test
    fun ilkNHedefliMod_gercekKazanciOlc() {
        println("=== İLK N HEDEFLİ MOD (n=100) ===")
        println("hedef | oy   | ilk N doğru | tam sıralamaya göre kazanç")
        // Kıyas: tam sıralama maliyeti
        val songs = ogeler(100)
        com.example.ranking.ranking.EmreSiralamaSistemi.onbellegiTemizle()
        val tamDb = mutableListOf<com.example.ranking.data.Match>()
        var tid = 1L
        var t = 0
        while (t < 1000) {
            val yeni = com.example.ranking.ranking.EmreSiralamaSistemi
                .createNextRoundMatches(songs, tamDb)
            if (yeni.isEmpty()) break
            t++
            yeni.forEach { m ->
                tamDb.add(m.copy(id = tid++, winnerId = maxOf(m.songId1, m.songId2), isCompleted = true))
            }
        }
        val tam = tamDb.size
        listOf(3, 5, 10, 20).forEach { hedef ->
            val (oy, dogru) = ilkNIcinOyna(100, hedef)
            println("%5d | %4d | %11s | %%%d".format(hedef, oy, dogru, 100 - oy * 100 / tam))
            org.junit.Assert.assertTrue("hedef=$hedef: ilk $hedef YANLIŞ çıktı", dogru)
            org.junit.Assert.assertTrue("hedef=$hedef: tam sıralamadan ($tam) pahalı ($oy)", oy < tam)
        }
        println("tam sıralama = $tam oy")
    }
}
