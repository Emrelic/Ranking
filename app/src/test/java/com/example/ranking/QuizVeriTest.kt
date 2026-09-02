package com.example.ranking

import com.example.ranking.data.HazirListe
import com.example.ranking.data.QuizVeri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * QUIZ MODU — veri katmanı testleri (oturumlar/QUIZ-MODU-GOREV.md § 5).
 *
 * `QuizVeri`'nin Context'e bağımlı fonksiyonları (assets okuma) burada test
 * EDİLEMEZ (JVM birim testi, Android Context'i yok) — bu yüzden `QuizVeri`
 * çekirdek mantığı Context'siz `...FromRows` fonksiyonlarına ayrıldı; bu
 * dosya onları hem GERÇEK kütüphane CSV'leriyle (dosyadan okunup
 * `CsvReader` ile ayrıştırılarak) hem SENTETİK uç durumlarla sınar.
 */
class QuizVeriTest {

    // ------------------------------------------------------------- yollar (HazirListelerIcerikBekcisiTest ile aynı desen)

    private val depoKoku: File by lazy {
        var dizin: File? = File("").absoluteFile
        while (dizin != null) {
            val assets = File(dizin, ASSET_YOLU)
            if (assets.isDirectory) return@lazy dizin
            dizin = dizin.parentFile
        }
        error("Depo kökü bulunamadı: '$ASSET_YOLU' içeren üst dizin yok.")
    }

    private fun listeyiOku(dosyaAdi: String): Pair<List<String>, List<Map<String, String>>> {
        val dosya = File(depoKoku, "$ASSET_YOLU/$dosyaAdi")
        val text = dosya.readText(Charsets.UTF_8).removePrefix("﻿")
        return QuizVeri.satirlariOkuMetinden(text)
    }

    companion object {
        const val ASSET_YOLU = "app/src/main/assets/hazir_listeler"
    }

    // ------------------------------------------------------------- sayısal sütun tespiti — GERÇEK listeler

    @Test
    fun sayisalSutun_gercekListelerdeBeklenenSutunuBulur() {
        // dosya adı -> içinde GEÇMESİ beklenen sayısal sütunlardan biri
        val beklenen = mapOf(
            "05_daglar.csv" to "Yükseklik (m)",
            "03_ulkeler.csv" to "Nüfus (milyon)",
            "13_elementler.csv" to "Atom Ağırlığı",
            "08_nehirler.csv" to null, // ölçüt: en az bir sayısal sütun bulunmalı (isim serbest)
            "57_en_iyi_klasik_muzik_eserleri.csv" to "Yıl"
        )
        for ((dosya, beklenenSutun) in beklenen) {
            val (basliklar, satirlar) = listeyiOku(dosya)
            val sayisalSutunlar = QuizVeri.sayisalSutunlariBulFromRows(basliklar, satirlar)
            assertTrue("$dosya: en az bir sayısal sütun bulunmalı, hiç bulunamadı (başlıklar: $basliklar)", sayisalSutunlar.isNotEmpty())
            if (beklenenSutun != null) {
                assertTrue("$dosya: '$beklenenSutun' sayısal sütunlar arasında olmalıydı, bulunanlar: $sayisalSutunlar", sayisalSutunlar.contains(beklenenSutun))
            }
        }
    }

    @Test
    fun sayisalSutun_adSutunuVeNoHaricTutulur() {
        val (basliklar, satirlar) = listeyiOku("05_daglar.csv")
        val sayisalSutunlar = QuizVeri.sayisalSutunlariBulFromRows(basliklar, satirlar)
        assertTrue("'No' sayısal sütun listesine sızmamalı", "No" !in sayisalSutunlar)
        assertTrue("'Dağ' (öğe adı) sayısal sütun listesine sızmamalı", "Dağ" !in sayisalSutunlar)
    }

    @Test
    fun sayisalSutun_metinAgirlikliListedeBosDoner_cokmez() {
        // Şarkı sözü listesi: HazirListelerIcerikBekcisiTest.SAYISAL_SUTUN_MUAFI'de de
        // muaf tutuluyor — kıyas ölçütü metindir, sayısal sütun anlamsız.
        val (basliklar, satirlar) = listeyiOku("32_sebnem_ferah_sozleriyle.csv")
        val sayisalSutunlar = QuizVeri.sayisalSutunlariBulFromRows(basliklar, satirlar)
        assertTrue("Metin ağırlıklı listede sayısal sütun bulunmamalı ama çökmemeli", sayisalSutunlar.isEmpty())
    }

    @Test
    fun sayisalSutun_testAmacliSayiListeleriTeknikOlarakSayisalSutunBulur_amaQuizIcerikDisiTutulur() {
        // 33/34: sıralama motorlarını sınamak için "karışık sayılar" listeleri
        // (öğe adının kendisi sayı). "Beklenen Sıra" sütunu teknik olarak %80
        // eşiğini geçer — bu yüzden `oynanabilirListeler()` bunları isimle
        // FİLTRELER (QUIZ_ICERIK_DISI); bu test filtrenin GERÇEKTEN gerekli
        // olduğunu (yani filtre olmasa sızacaklarını) kanıtlar.
        for (dosya in listOf("33_sayilar_1_100_test.csv", "34_sayilar_1_200_test.csv")) {
            assertTrue("$dosya QUIZ_ICERIK_DISI'nde olmalı", dosya in QuizVeri.QUIZ_ICERIK_DISI)
            val (basliklar, satirlar) = listeyiOku(dosya)
            val sayisalSutunlar = QuizVeri.sayisalSutunlariBulFromRows(basliklar, satirlar)
            assertTrue("$dosya: filtre olmasaydı 'Beklenen Sıra' sayısal sütun sayılırdı (bu satır filtrenin gerekliliğini kanıtlar)", sayisalSutunlar.isNotEmpty())
        }
    }

    // ------------------------------------------------------------- sayısal sütun tespiti — SENTETİK uç durumlar

    @Test
    fun sayisalSutun_bosSatirListesindeBosDoner() {
        assertTrue(QuizVeri.sayisalSutunlariBulFromRows(listOf("No", "A", "B", "Ad"), emptyList()).isEmpty())
    }

    @Test
    fun sayisalSutun_tekBaslikliListedeBosDoner() {
        assertTrue(QuizVeri.sayisalSutunlariBulFromRows(listOf("No"), listOf(mapOf("No" to "1"))).isEmpty())
    }

    // ------------------------------------------------------------- soru üretimi — GERÇEK listeler, 200 soru

    @Test
    fun soruUret_200SoruUretilir_hepsiFarkliVeDogruYonlu() {
        val liste = HazirListe("05_daglar.csv", "Dağlar", 55, false, "")
        val (basliklar, satirlar) = listeyiOku(liste.dosya)
        val sutun = "Yükseklik (m)"

        repeat(200) { i ->
            val soru = QuizVeri.soruUretFromRows(liste, basliklar, satirlar, sutun)
            assertNotNull("Soru #$i üretilemedi", soru)
            soru!!
            assertTrue("Soru #$i: A ve B aynı öğe olamaz ('${soru.a.ad}')", soru.a.ad != soru.b.ad)
            assertTrue("Soru #$i: A ve B değerleri EŞİT olamaz (${soru.a.sayisalDeger})", soru.a.sayisalDeger != soru.b.sayisalDeger)
            // dogruCevapA gerçekten büyük olan tarafı işaret etmeli
            val gercekBuyukA = soru.a.sayisalDeger > soru.b.sayisalDeger
            assertEquals("Soru #$i: dogruCevapA yanlış yönü işaret ediyor", gercekBuyukA, soru.dogruCevapA)
        }
    }

    @Test
    fun soruUret_gercekVeriEsitYilliOlaylaraRagmenHicEsitCiftUretmez() {
        // 100_turk_sinema_sanatcilari.csv "Doğum Yılı" sütununda GERÇEKTEN aynı
        // yıla denk gelen 25+ satır var (ölçüldü) — "değerleri eşit çiftleri
        // ele" kuralının SENTETİK değil GERÇEK çakışan veride de tuttuğunu kanıtlar
        // (koordinatör sorusu ②: 05_daglar'da eşit yükseklik yok ama burada var).
        val liste = HazirListe("100_turk_sinema_sanatcilari.csv", "Türk Sinema Sanatçıları", 81, false, "")
        val (basliklar, satirlar) = listeyiOku(liste.dosya)
        val sutun = "Doğum Yılı"
        assertTrue("'$sutun' sayısal sütun olarak bulunmalı", QuizVeri.sayisalSutunlariBulFromRows(basliklar, satirlar).contains(sutun))

        repeat(200) { i ->
            val soru = QuizVeri.soruUretFromRows(liste, basliklar, satirlar, sutun)
            assertNotNull("Soru #$i üretilemedi", soru)
            assertTrue("Soru #$i: eşit doğum yıllı çift üretilmemeli (${soru!!.a.sayisalDeger})", soru.a.sayisalDeger != soru.b.sayisalDeger)
        }
    }

    // ------------------------------------------------------------- soru üretimi — SENTETİK uç durumlar

    @Test
    fun soruUret_sayisalSutunuOlmayanListeVerilinceCokmezBosDoner() {
        val liste = HazirListe("test.csv", "Test", 3, false, "")
        val basliklar = listOf("No", "X", "Y", "Ad")
        val satirlar = listOf(
            mapOf("No" to "1", "X" to "a", "Y" to "b", "Ad" to "Öğe 1"),
            mapOf("No" to "2", "X" to "c", "Y" to "d", "Ad" to "Öğe 2")
        )
        val soru = QuizVeri.soruUretFromRows(liste, basliklar, satirlar, "X")
        assertNull("Sayısal olmayan sütunda soru üretilmemeli", soru)
    }

    @Test
    fun soruUret_tekOgeVarsaBosDoner() {
        val liste = HazirListe("test.csv", "Test", 1, false, "")
        val basliklar = listOf("No", "Deger", "Ad")
        val satirlar = listOf(mapOf("No" to "1", "Deger" to "10", "Ad" to "Tek Öğe"))
        assertNull(QuizVeri.soruUretFromRows(liste, basliklar, satirlar, "Deger"))
    }

    @Test
    fun soruUret_hepsiEsitDegerliyseBosDoner_cokmez() {
        val liste = HazirListe("test.csv", "Test", 3, false, "")
        val basliklar = listOf("No", "Deger", "Ad")
        val satirlar = listOf(
            mapOf("No" to "1", "Deger" to "10", "Ad" to "Öğe 1"),
            mapOf("No" to "2", "Deger" to "10", "Ad" to "Öğe 2"),
            mapOf("No" to "3", "Deger" to "10", "Ad" to "Öğe 3")
        )
        assertNull(QuizVeri.soruUretFromRows(liste, basliklar, satirlar, "Deger"))
    }

    @Test
    fun soruUret_bosListeVerilinceCokmezBosDoner() {
        val liste = HazirListe("test.csv", "Test", 0, false, "")
        assertNull(QuizVeri.soruUretFromRows(liste, listOf("No", "Deger", "Ad"), emptyList(), "Deger"))
    }

    // ------------------------------------------------------------- sayısalDegerCikar

    @Test
    fun sayisalDegerCikar_birimliVeSuslemeliMetinlerdenSayiCikarir() {
        assertEquals(8849.0, QuizVeri.sayisalDegerCikar("8849 m"))
        assertEquals(8.849, QuizVeri.sayisalDegerCikar("8.849 m")) // notasyon tutarlılığı, bkz. fonksiyon dokümanı
        assertEquals(1200.0, QuizVeri.sayisalDegerCikar("1200"))
    }

    @Test
    fun sayisalDegerCikar_moOnekindeNegatifDoner() {
        val moDegeri = QuizVeri.sayisalDegerCikar("MÖ 776")
        assertNotNull(moDegeri)
        assertTrue("MÖ öneki negatif değer üretmeli", moDegeri!! < 0)
    }

    @Test
    fun sayisalDegerCikar_bosVeyaTireNullDoner() {
        assertNull(QuizVeri.sayisalDegerCikar(""))
        assertNull(QuizVeri.sayisalDegerCikar("-"))
        assertNull(QuizVeri.sayisalDegerCikar("bilinmiyor"))
    }
}
