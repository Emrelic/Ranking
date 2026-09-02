package com.example.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.Song
import com.example.ranking.ranking.EliminationSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ELEME BAĞLAMA SÖZLEŞMESİ (2026-09-02).
 *
 * `EskiElemeSozlesmeKirmiziTest` eski motorun karşılayamadığı şartnameyi
 * yazmıştı ve @Ignore'a alınmıştı ("EliminationSystem bağlanınca kalkacak").
 * Üç eleme yöntemi bugün o motora bağlandı — bu dosya AYNI şartnameyi yeni
 * motora soruyor, uygulamanın kullandığı akışla (createNextRound → oyna →
 * tekrar) uçtan uca.
 *
 * Sınanan sözleşme:
 *  R1 her kadroda turnuva tamamlanır ve tek şampiyon çıkar
 *  R2 hiçbir öğe maçsız kalmaz (eski motorun 29/93 kadroda düştüğü yer)
 *  R3 sonuçta her öğe TAM BİR KEZ, 1..n aralığında pozisyon alır
 *  R4 bir öğe aynı turda birden çok maç oynamaz
 *  R5 turnuva sonlanır (sonsuz döngü yok)
 */
class ElemeBaglamaSozlesmeTest {

    private fun ogeler(n: Int): List<Song> =
        (1..n).map { i -> Song(id = i.toLong(), name = "Takim $i", listId = 1L) }

    /** Uygulama akışı: tur üret → hepsini oyna → tekrar. Büyük id kazanır. */
    private fun turnuvaOynat(songs: List<Song>, kip: EliminationSystem.Mode): List<Match> {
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
        assertTrue("Tur sınırına çarpıldı — turnuva bitmiyor (R5)", tur < 500)
        return db
    }

    private fun sozlesmeyiDenetle(n: Int, kip: EliminationSystem.Mode) {
        val songs = ogeler(n)
        val db = turnuvaOynat(songs, kip)
        val etiket = "$kip n=$n"

        // R1 — şampiyon var
        val durum = EliminationSystem.computeState(songs, db, kip)
        assertTrue("$etiket: turnuva tamamlanmadı (R1)", durum.isComplete)
        assertTrue("$etiket: şampiyon yok (R1)", durum.championId != null)

        // R2 — hiçbir öğe maçsız kalmadı (bye'lar öz-eşleşme olarak sayılır)
        val gorunen = db.flatMap { listOf(it.songId1, it.songId2) }.toSet()
        val eksik = songs.map { it.id }.filter { it !in gorunen }
        assertTrue("$etiket: maçsız kalan öğe(ler) var (R2): $eksik", eksik.isEmpty())

        // R3 — sonuçta her öğe tam bir kez, 1..n
        val sonuc = EliminationSystem.calculateResults(songs, db, kip)
        assertEquals("$etiket: sonuç sayısı (R3)", n, sonuc.size)
        assertEquals("$etiket: öğe kümesi (R3)", songs.map { it.id }.toSet(), sonuc.map { it.songId }.toSet())
        assertEquals("$etiket: pozisyonlar 1..n tekrarsız (R3)",
            (1..n).toList(), sonuc.map { it.position }.sorted())

        // R4 — tur içi takım tekrarı yok.
        // GRUP AŞAMASI HARİÇ (round=0): orası tek bir "tur" değil, grup içi
        // lig maçlarının havuzudur — bir takım grubunda elbette birden çok
        // maç oynar. Kural eleme TURLARI için geçerlidir.
        db.filter { it.songId1 != it.songId2 && it.round != 0 }.groupBy { it.round }.forEach { (tur, maclar) ->
            val takimlar = maclar.flatMap { listOf(it.songId1, it.songId2) }
            assertEquals("$etiket: tur $tur içinde takım tekrarı (R4)",
                takimlar.toSet().size, takimlar.size)
        }
    }

    // ---------- TEK ELEME ----------

    @Test
    fun tekEleme_eskiMotorunDustuguKadrolarDaDahil() {
        // Eski motorun bracket kuramadığı kadrolardan örneklem (elenecek sayı TEK):
        // 7, 9, 13, 15, 17, 19, 25, 33, 65 — hepsi artık geçmeli
        listOf(2, 3, 4, 7, 8, 9, 12, 13, 15, 16, 17, 19, 25, 33, 40, 65).forEach {
            sozlesmeyiDenetle(it, EliminationSystem.Mode.SINGLE)
        }
    }

    // ---------- ÇİFT ELEME ----------

    @Test
    fun ciftEleme_sozlesme() {
        listOf(2, 3, 4, 6, 8, 9, 12, 16, 20, 33).forEach {
            sozlesmeyiDenetle(it, EliminationSystem.Mode.DOUBLE)
        }
    }

    // ---------- GRUPLU ELEME ----------

    // Gruplu eleme n bazında AYRI testler: düşen kadro FAILED satırından
    // doğrudan okunsun (tanı için tek koşum yeter)
    @Test fun grupluEleme_n4() = sozlesmeyiDenetle(4, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n6() = sozlesmeyiDenetle(6, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n8() = sozlesmeyiDenetle(8, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n9() = sozlesmeyiDenetle(9, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n12() = sozlesmeyiDenetle(12, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n16() = sozlesmeyiDenetle(16, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n20() = sozlesmeyiDenetle(20, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n33() = sozlesmeyiDenetle(33, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n50() = sozlesmeyiDenetle(50, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
    @Test fun grupluEleme_n65() = sozlesmeyiDenetle(65, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)

    // ---------- MAÇ MALİYETİ ÖLÇÜMÜ ----------

    @Test
    fun macMaliyetiOlcumu_ucKipKarsilastirmasi() {
        println("n   | tek eleme | çift eleme | gruplu eleme")
        listOf(8, 16, 32, 50, 100).forEach { n ->
            val songs = ogeler(n)
            val tek = turnuvaOynat(songs, EliminationSystem.Mode.SINGLE).count { it.songId1 != it.songId2 }
            val cift = turnuvaOynat(songs, EliminationSystem.Mode.DOUBLE).count { it.songId1 != it.songId2 }
            val grup = turnuvaOynat(songs, EliminationSystem.Mode.GROUP_THEN_KNOCKOUT)
                .count { it.songId1 != it.songId2 }
            println("%-3d | %9d | %10d | %12d".format(n, tek, cift, grup))
            // Tek eleme n-1 maçtan fazlasını yapmamalı (bye'lar maç değil)
            assertTrue("n=$n tek eleme $tek maç — n-1'den fazla", tek <= n - 1)
            // Çift eleme tek elemeden pahalı ama ligden (n(n-1)/2) ucuz olmalı
            assertTrue("n=$n çift eleme $cift maç — lig kadar pahalı", cift < n * (n - 1) / 2)
        }
    }

    // ---------- BOZUK VERİ ----------

    @Test
    fun bozukVeri_yetimMacVeYabanciKazanan_cokmez() {
        val songs = ogeler(8)
        val bozuk = listOf(
            Match(id = 1, listId = 1L, rankingMethod = "ELIMINATION",
                songId1 = 1, songId2 = 999, winnerId = 999, round = 1, matchNumber = 1, isCompleted = true),
            Match(id = 2, listId = 1L, rankingMethod = "ELIMINATION",
                songId1 = 2, songId2 = 3, winnerId = 777, round = 1, matchNumber = 2, isCompleted = true)
        )
        EliminationSystem.Mode.entries.forEach { kip ->
            EliminationSystem.computeState(songs, bozuk, kip)
            EliminationSystem.createNextRound(songs, bozuk, kip)
            val sonuc = EliminationSystem.calculateResults(songs, bozuk, kip)
            assertEquals("$kip: bozuk veride öğe kümesi korunmalı",
                songs.map { it.id }.toSet(), sonuc.map { it.songId }.toSet())
        }
    }
}
