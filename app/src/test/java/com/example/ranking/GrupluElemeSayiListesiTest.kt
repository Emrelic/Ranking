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
 * GRUPLU ELEME — 1-100 SAYI LİSTESİYLE DERİN ÖLÇÜM (kullanıcı isteği, 2026-09-02).
 *
 * Çift eleme sınavının (CiftElemeSayiListesiTest) gruplu eleme karşılığı, ama
 * bu sistemin KENDİ yapısını da açar: kaç grup kuruluyor, grup büyüklükleri
 * dengeli mi, her öğe kaç maç garantiliyor, gruptan çıkanlar gerçekten en
 * güçlüler mi, bracket kaç kişiyle kuruluyor.
 *
 * Eski motorun bu bölgedeki kusuru ölçülmüştü (ELEME-DENETIM-RAPOR.md):
 * n=9'da TEK grup kurup 36 maç yaptırıyordu ve 93 kadronun 29'unda bracket
 * hiç kurulamıyordu. Yeni motor bağlandıktan sonraki gerçek davranış budur.
 */
class GrupluElemeSayiListesiTest {

    private val kip = EliminationSystem.Mode.GROUP_THEN_KNOCKOUT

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

    @Test
    fun grupluEleme_1_100_yapiVeIsabet() {
        val songs = hazirListe()
        assertEquals(100, songs.size)
        val db = oynat(songs)

        val grupMaclari = db.filter { it.round == 0 }
        val elemeMaclari = db.filter { it.round != 0 && it.songId1 != it.songId2 }
        val gruplar = grupMaclari.groupBy { it.groupId }

        // --- YAPI ---
        val grupUyeleri = gruplar.mapValues { (_, maclar) ->
            maclar.flatMap { listOf(it.songId1, it.songId2) }.toSet()
        }
        val boyutlar = grupUyeleri.values.map { it.size }.sorted()
        println("=== GRUPLU ELEME · 1-100 ===")
        println("Grup sayısı: ${gruplar.size} · grup büyüklükleri: ${boyutlar.distinct()} " +
            "(en küçük ${boyutlar.first()}, en büyük ${boyutlar.last()})")
        println("Grup maçı: ${grupMaclari.size} · eleme maçı: ${elemeMaclari.size} · " +
            "TOPLAM: ${grupMaclari.size + elemeMaclari.size}")

        // Her öğe tam bir gruba ait ve gruplar örtüşmüyor
        val tumUyeler = grupUyeleri.values.flatten()
        assertEquals("Bir öğe birden çok grupta", tumUyeler.size, tumUyeler.toSet().size)
        assertEquals("Gruplara dağıtılmayan öğe var", 100, tumUyeler.toSet().size)

        // Grup büyüklükleri dengeli olmalı (eski motorun n=9'da TEK grup kurma kusuru)
        assertTrue("Grup büyüklükleri dengesiz: $boyutlar", boyutlar.last() - boyutlar.first() <= 1)
        assertTrue("Grup büyüklüğü 3-6 aralığında olmalı: ${boyutlar.distinct()}",
            boyutlar.all { it in 3..6 })

        // Her öğe GARANTİLİ en az 2 maç oynar (grup içi lig) — elemenin aksine
        val macSayisi = songs.associate { s ->
            s.id to db.count { (it.songId1 == s.id || it.songId2 == s.id) && it.songId1 != it.songId2 }
        }
        println("Öğe başına maç: en az ${macSayisi.values.min()} · en çok ${macSayisi.values.max()} " +
            "· ortalama ${"%.1f".format(macSayisi.values.average())}")
        assertTrue("Bazı öğeler garantili maç sayısının altında: ${macSayisi.values.min()}",
            macSayisi.values.min() >= 2)

        // --- İSABET ---
        val sira = EliminationSystem.calculateResults(songs, db, kip)
            .sortedBy { it.position }.map { it.songId.toInt() }
        val sapmalar = sira.mapIndexed { i, v -> kotlin.math.abs(i - (100 - v)) }
        println("Şampiyon=${sira[0]} 2.=${sira[1]} 3.=${sira[2]} 4.=${sira[3]}")
        println("Ort. sapma=%.1f · ilk10 isabet=%d/10 · ilk25 isabet=%d/25"
            .format(sapmalar.average(),
                sira.take(10).count { it > 90 }, sira.take(25).count { it > 75 }))

        assertEquals("Şampiyon 100 olmalı", 100, sira[0])
        assertEquals("İkinci 99 olmalı", 99, sira[1])
        assertEquals(100, sira.toSet().size)

        // Gruptan çıkanlar: en güçlü 100-x aralığındakiler ağırlıkta olmalı.
        // Grup başına 2 çıktığı için toplam çıkan sayısı grup sayısının 2 katı.
        val cikanSayisi = gruplar.size * 2
        val ilkCikanlar = sira.take(cikanSayisi)
        val gercektenGuclu = ilkCikanlar.count { it > 100 - cikanSayisi }
        println("Bracket'e çıkan $cikanSayisi öğenin $gercektenGuclu tanesi gerçekten en güçlü $cikanSayisi içinde")
        assertTrue("Gruptan çıkanların çoğu gerçekten güçlü olmalı ($gercektenGuclu/$cikanSayisi)",
            gercektenGuclu >= cikanSayisi / 2)
    }

    @Test
    fun grupluEleme_kucukKadrolardaDaMakul() {
        // Eski motorun tek grup kurup 36 maça çıkardığı n=9 dahil
        listOf(9, 12, 20, 33).forEach { n ->
            val songs = (1..n).map { Song(id = it.toLong(), name = "$it", listId = 1L) }
            val db = oynat(songs)
            val grupMac = db.count { it.round == 0 }
            val gruplar = db.filter { it.round == 0 }.groupBy { it.groupId }.size
            val toplam = db.count { it.songId1 != it.songId2 }
            val sira = EliminationSystem.calculateResults(songs, db, kip)
                .sortedBy { it.position }.map { it.songId.toInt() }
            println("n=%-3d grup=%d grupMaçı=%-3d toplam=%-3d şampiyon=%d"
                .format(n, gruplar, grupMac, toplam, sira[0]))
            assertEquals("n=$n şampiyon yanlış", n, sira[0])
            // n=9'da eski motor 36 maç yapıyordu; yeni motorun bunun ÇOK altında kalması gerek
            assertTrue("n=$n toplam maç ($toplam) tam ligden (${n * (n - 1) / 2}) az olmalı",
                toplam < n * (n - 1) / 2)
        }
    }
}
