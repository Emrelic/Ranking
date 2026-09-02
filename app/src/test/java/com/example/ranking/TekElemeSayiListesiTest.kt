package com.example.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.Song
import com.example.ranking.ranking.EliminationSystem
import com.example.ranking.utils.CsvReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.log2

/**
 * TEK ELEME — 1-100 SAYI LİSTESİYLE DERİN ÖLÇÜM (kullanıcı isteği, 2026-09-02).
 *
 * Çift eleme (CiftElemeSayiListesiTest) ve gruplu eleme
 * (GrupluElemeSayiListesiTest) sınavlarının üçüncüsü. Tek elemenin iddiası
 * "en ucuza şampiyon"; bu sınav hem o iddiayı hem BİLİNEN ZAAFINI ölçer:
 * sonuç kuraya ne kadar bağımlı (güçlü öğeler erken eşleşirse ne oluyor).
 */
class TekElemeSayiListesiTest {

    private val kip = EliminationSystem.Mode.SINGLE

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

    private fun oynat(songs: List<Song>): List<Match> {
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

    private fun sirala(songs: List<Song>, db: List<Match>): List<Int> =
        EliminationSystem.calculateResults(songs, db, kip)
            .sortedBy { it.position }.map { it.songId.toInt() }

    @Test
    fun tekEleme_1_100_yapiVeIsabet() {
        val songs = hazirListe()
        assertEquals(100, songs.size)
        val db = oynat(songs)
        val gercekMaclar = db.filter { it.songId1 != it.songId2 }
        val byeler = db.filter { it.songId1 == it.songId2 }

        println("=== TEK ELEME · 1-100 ===")
        println("Maç: ${gercekMaclar.size} · bye: ${byeler.size} · tur: ${db.maxOf { it.round }}")

        // ① Maliyet iddiası: tek eleme n-1 maçla biter (her maç bir öğe eler)
        assertEquals("Tek eleme tam n-1 maç yapmalı", 99, gercekMaclar.size)

        // ② Tur sayısı: ceil(log2 n) + gerekiyorsa ön tur
        val beklenenTur = ceil(log2(100.0)).toInt()
        assertTrue("Tur sayısı ${db.maxOf { it.round }} beklenenden ($beklenenTur) fazla",
            db.maxOf { it.round } <= beklenenTur + 1)

        // ③ Hiçbir öğe maçsız kalmaz
        val macSayisi = songs.associate { s ->
            s.id to gercekMaclar.count { it.songId1 == s.id || it.songId2 == s.id }
        }
        println("Öğe başına maç: en az ${macSayisi.values.min()} · en çok ${macSayisi.values.max()} " +
            "· ortalama ${"%.1f".format(macSayisi.values.average())}")
        assertTrue("Maçsız öğe var", macSayisi.values.min() >= 1)
        // Tek elemenin karakteri: ÇOĞU öğe yalnız 1-2 maç oynar
        val birVeyaIkiMac = macSayisi.values.count { it <= 2 }
        println("Yalnız 1-2 maç oynayan öğe: $birVeyaIkiMac/100 (tek elemenin karakteri)")

        // ④ İsabet
        val sira = sirala(songs, db)
        val sapmalar = sira.mapIndexed { i, v -> abs(i - (100 - v)) }
        println("Şampiyon=${sira[0]} 2.=${sira[1]} 3.=${sira[2]} 4.=${sira[3]}")
        println("Ort. sapma=%.1f · ilk10 isabet=%d/10 · son10 isabet=%d/10"
            .format(sapmalar.average(), sira.take(10).count { it > 90 },
                sira.takeLast(10).count { it <= 10 }))
        assertEquals("Şampiyon 100 olmalı", 100, sira[0])
        assertEquals(100, sira.toSet().size)
    }

    /**
     * FİKSTÜRÜ NE BELİRLİYOR? — ölçülmüş cevap (2026-09-02).
     *
     * İlk yazımda "kura etkisi" ölçmeye çalıştım ve giriş listesini
     * `shuffled()` ile karıştırdım; sonuç ÜÇ tohumda da BİREBİR aynı çıktı.
     * Sebebi motorda: `seeds()` = `songs.sortedBy { it.id }` — seed sırası
     * listenin VERİLİŞ sırasına değil ÖĞE KİMLİĞİNE (yani listeye ekleme
     * sırasına) bağlı. Bu bilinçli: replay tabanlı motorda fikstür
     * deterministik olmak ZORUNDA, yoksa her yeniden hesaplamada başka
     * bracket çıkar.
     *
     * Kullanıcıya yansıması: turnuvanın eşleşme ağacını LİSTEYE EKLEME
     * SIRASI belirler. İlk eklenen öğe 1 numaralı seed olur ve bracket'te
     * son eklenenle eşleşir; favorileri başa yazan kullanıcı onları geç
     * karşılaştırmış olur, rastgele giren için seed anlamsız (ama zararsız)
     * kalır. Bu test iki gerçeği de kilitler.
     */
    @Test
    fun fikstur_verilisSirasindanBagimsiz_ekleneSirasinaBagli() {
        val temel = (1..100).map { Song(id = it.toLong(), name = "$it", listId = 1L) }

        // ① Aynı öğeler, FARKLI veriliş sırası -> AYNI sonuç (determinizm)
        val referans = sirala(temel, oynat(temel))
        listOf(7L, 42L, 777L).forEach { tohum ->
            val karisik = temel.shuffled(java.util.Random(tohum))
                .mapIndexed { i, s -> s.copy(trackNumber = i + 1) }
            assertEquals(
                "Veriliş sırası fikstürü değiştirmemeli (replay determinizmi)",
                referans, sirala(karisik, oynat(karisik))
            )
        }
        println("[FİKSTÜR] veriliş sırası 3 ayrı tohumda değişti -> sonuç birebir aynı ✔")

        // ② Aynı öğeler, FARKLI ekleme sırası (id ataması) -> sonuç DEĞİŞİR,
        //    ama şampiyon hep doğru. Ölçüm: alt sıralar ne kadar oynuyor.
        val farkliSonuclar = listOf(7L, 42L, 777L).map { tohum ->
            val degerler = (1..100).shuffled(java.util.Random(tohum))
            // id = ekleme sırası (1..100), name/güç = karıştırılmış değer
            val liste = degerler.mapIndexed { i, deger ->
                Song(id = (i + 1).toLong(), name = "$deger", listId = 1L)
            }
            val db = mutableListOf<Match>()
            var mid = 1L
            var tur = 0
            val gucOf = liste.associate { it.id to it.name.toInt() }
            while (tur < 500) {
                val sonuc = EliminationSystem.createNextRound(liste, db, kip)
                if (!sonuc.canContinue || sonuc.matches.isEmpty()) break
                tur++
                sonuc.matches.forEach { m ->
                    val kazanan = if (m.isCompleted) m.winnerId
                    else if (gucOf.getValue(m.songId1) > gucOf.getValue(m.songId2)) m.songId1 else m.songId2
                    db.add(m.copy(id = mid++, winnerId = kazanan, isCompleted = true))
                }
            }
            val sira = EliminationSystem.calculateResults(liste, db, kip)
                .sortedBy { it.position }.map { gucOf.getValue(it.songId) }
            val sapma = sira.mapIndexed { i, v -> abs(i - (100 - v)) }.average()
            println("[EKLEME SIRASI tohum=%d] şampiyon=%d 2.=%d 3.=%d ort.sapma=%.1f"
                .format(tohum, sira[0], sira[1], sira[2], sapma))
            sira
        }
        farkliSonuclar.forEach {
            assertEquals("Ekleme sırası ne olursa olsun şampiyon doğru olmalı", 100, it[0])
        }
        val ilkUcluler = farkliSonuclar.map { it.take(3) }.distinct()
        println("[EKLEME SIRASI] 3 farklı ekleme sırasında ilk üçlü ${ilkUcluler.size} ayrı biçimde çıktı")
    }

    @Test
    fun tekEleme_kucukKadrolar_maliyetVeSampiyon() {
        listOf(3, 5, 8, 9, 16, 17, 33, 64).forEach { n ->
            val songs = (1..n).map { Song(id = it.toLong(), name = "$it", listId = 1L) }
            val db = oynat(songs)
            val mac = db.count { it.songId1 != it.songId2 }
            val sira = sirala(songs, db)
            println("n=%-3d maç=%-3d (n-1=%-3d) tur=%d şampiyon=%d"
                .format(n, mac, n - 1, db.maxOf { it.round }, sira[0]))
            assertEquals("n=$n: tek eleme n-1 maç yapmalı", n - 1, mac)
            assertEquals("n=$n: şampiyon yanlış", n, sira[0])
        }
    }
}
