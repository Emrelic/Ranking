package com.example.ranking

import com.example.ranking.ranking.SiralamaBirlestirici
import org.junit.Assert.*
import org.junit.Test

/**
 * SiralamaBirlestirici (Çok Hakemli Turnuva birleştirme mantığı) testleri.
 *
 * Test edilen kırmızı çizgiler:
 * - Aynı sıralamalar → ayrışma sıfır, ortak sıra girdiyle birebir aynı
 * - Tam ters sıralamalar → maksimum ayrışma (n-1)
 * - Eksik öğe: yalnızca göründüğü sıralamalarla ortalanır, ceza/ödül yok
 * - Farklı uzunluk: kısa sıralamadaki öğeler için de doğru ortalama
 * - 1 sıralama / boş girdi → savunma amaçlı boş sonuç (UI zaten 2 şartını uygular)
 * - Kararlılık: eşit ortalamada ogeId ile ikincil sıralama (rastgele değil)
 */
class SiralamaBirlestiriciTest {

    @Test
    fun ayniSiralamalar_ayrismaSifir() {
        val siralama = listOf(1L, 2L, 3L, 4L, 5L)
        val sonuc = SiralamaBirlestirici.birlestir(listOf(siralama, siralama, siralama))

        assertEquals(siralama, sonuc.ortakSira.map { it.ogeId })
        assertTrue(
            "Aynı sıralamalarda ayrışma olmamalı: ${sonuc.enCokAyrisanlar}",
            sonuc.enCokAyrisanlar.all { it.fark == 0 }
        )
    }

    @Test
    fun tamTersSiralamalar_maksimumAyrisma() {
        val siralama1 = listOf(1L, 2L, 3L, 4L, 5L)
        val siralama2 = siralama1.reversed()
        val sonuc = SiralamaBirlestirici.birlestir(listOf(siralama1, siralama2))

        // Ortalama pozisyon her öğe için (1+5)/2=3, (2+4)/2=3, 3, (4+2)/2=3, (5+1)/2=3
        // hepsi eşit — sıralama ikincil anahtar ogeId'ye göre kararlı olmalı
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L), sonuc.ortakSira.map { it.ogeId })

        // Öğe 1: pozisyon 1 ve 5 → fark 4 (n-1, n=5)
        val oge1 = sonuc.enCokAyrisanlar.first { it.ogeId == 1L }
        assertEquals(4, oge1.fark)
        assertEquals(1, oge1.enIyiPozisyon)
        assertEquals(5, oge1.enKotuPozisyon)

        // En çok ayrışanlar fark azalan sırada olmalı
        val farklar = sonuc.enCokAyrisanlar.map { it.fark }
        assertEquals(farklar.sortedDescending(), farklar)
    }

    @Test
    fun eksikOge_yalnizGorunduguSiralamalarlaOrtalanir() {
        // 3. sıralamada öğe 4 yok (liste düzenlenmiş olabilir)
        val s1 = listOf(1L, 2L, 3L, 4L)
        val s2 = listOf(1L, 2L, 4L, 3L)
        val s3 = listOf(2L, 1L, 3L) // 4 yok

        val sonuc = SiralamaBirlestirici.birlestir(listOf(s1, s2, s3))

        val oge4 = sonuc.ortakSira.first { it.ogeId == 4L }
        // Öğe 4 yalnız s1 (poz 4) ve s2'de (poz 3) var → ortalama 3.5, 2 sıralamada göründü
        assertEquals(3.5, oge4.ortalamaPozisyon, 0.0001)
        assertEquals(2, oge4.gorunduguSiralamaSayisi)

        // Öğe 4 s3'te YOK ama en çok ayrışanlar listesinde >=2 sıralamada
        // göründüğü için (s1, s2) yine de değerlendirilebilir olmalı
        val ayrisanOge4 = sonuc.enCokAyrisanlar.find { it.ogeId == 4L }
        assertNotNull(ayrisanOge4)
        assertEquals(1, ayrisanOge4!!.fark) // poz 4 ve 3 arası fark 1
    }

    @Test
    fun tekSiralamadaGorunenOge_ayrismaListesindeYerAlmaz() {
        val s1 = listOf(1L, 2L, 3L)
        val s2 = listOf(1L, 2L) // öğe 3 yalnız s1'de

        val sonuc = SiralamaBirlestirici.birlestir(listOf(s1, s2))

        assertNull(
            "Tek sıralamada görünen öğe için ayrışma hesaplanamaz",
            sonuc.enCokAyrisanlar.find { it.ogeId == 3L }
        )
        // Ama ortak sırada yer almalı (o sıralamadaki tek pozisyonuyla)
        val oge3 = sonuc.ortakSira.first { it.ogeId == 3L }
        assertEquals(3.0, oge3.ortalamaPozisyon, 0.0001)
        assertEquals(1, oge3.gorunduguSiralamaSayisi)
    }

    @Test
    fun tekSiralama_savunmaAmacliBosSonuc() {
        val sonuc = SiralamaBirlestirici.birlestir(listOf(listOf(1L, 2L, 3L)))
        assertTrue(sonuc.ortakSira.isEmpty())
        assertTrue(sonuc.enCokAyrisanlar.isEmpty())
    }

    @Test
    fun bosGirdi_bosSonuc() {
        val sonuc = SiralamaBirlestirici.birlestir(emptyList())
        assertTrue(sonuc.ortakSira.isEmpty())
        assertTrue(sonuc.enCokAyrisanlar.isEmpty())
    }

    @Test
    fun bosSiralamalarFiltrelenir() {
        // Boş liste (ör. o turnuvanın hiç maçı okunamadı) 2 geçerli sıralama
        // varmış gibi görünmesin diye elenmeli
        val sonuc = SiralamaBirlestirici.birlestir(listOf(listOf(1L, 2L), emptyList(), emptyList()))
        assertTrue(
            "Yalnız 1 geçerli sıralama kalınca sonuç boş olmalı",
            sonuc.ortakSira.isEmpty()
        )
    }

    @Test
    fun enCokAyrisanSayisiSinirlandirilir() {
        val buyukListe = (1L..20L).toList()
        val s1 = buyukListe
        val s2 = buyukListe.reversed()

        val sonuc = SiralamaBirlestirici.birlestir(listOf(s1, s2), enCokAyrisanSayisi = 5)
        assertEquals(5, sonuc.enCokAyrisanlar.size)
    }

    @Test
    fun besSiralamaBirlikte() {
        // 5 hakem, aynı 4 öğe, farklı görüşler — Borda ortalaması makul mü?
        val s1 = listOf(1L, 2L, 3L, 4L)
        val s2 = listOf(1L, 3L, 2L, 4L)
        val s3 = listOf(2L, 1L, 3L, 4L)
        val s4 = listOf(1L, 2L, 4L, 3L)
        val s5 = listOf(1L, 2L, 3L, 4L)

        val sonuc = SiralamaBirlestirici.birlestir(listOf(s1, s2, s3, s4, s5))

        // Öğe 1: pozisyonlar 1,1,2,1,1 → ortalama 1.2 — en iyisi olmalı
        assertEquals(1L, sonuc.ortakSira.first().ogeId)
        // Öğe 4: pozisyonlar 4,4,4,3,4 → en kötüsü olmalı
        assertEquals(4L, sonuc.ortakSira.last().ogeId)
    }
}
