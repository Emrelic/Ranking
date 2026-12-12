package com.example.ranking

import com.example.ranking.data.HazirListe
import com.example.ranking.data.QuizVeri
import com.example.ranking.data.SutunSayiBicimi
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

    // ------------------------------------------------------------- BAŞLIK SIRASI (kök neden — QUIZ-AYRAC-RAPOR.md)

    @Test
    fun satirlariOku_baslikSirasiGercekCsvSirasiylaBirebirAyni() {
        // KÖK NEDEN (test↔üretim ayrışması, ÜRÜN hatası DEĞİL — bkz.
        // QUIZ-AYRAC-RAPOR.md): JVM testinde kullanılan `org.json:json` Maven
        // jar'ının JSONObject'i HashMap tabanlı, `.keys()` sırası eklenme
        // sırasını KORUMUYOR (standalone javac testiyle doğrulandı: "Model"
        // 4. sütunken `.keys()` çıktısında 6. sıraya düşüyordu). Cihazda
        // Android çerçevesinin JSONObject'i LinkedHashMap tabanlı olduğundan
        // bu sorun YOKTU (ListViewScreen/ListEditScreen aylardır kanıtlıyor)
        // — ama JVM testinin cihaz davranışını YANLIŞ temsil etmesi başlı
        // başına risklidir. `satirlariOkuMetinden` artık
        // `CsvReader.parseTextWithHeaders`'ın GERÇEK sırasını kullanıyor —
        // bu test o sırayı KİLİTLER, iki ortamda da aynı garantiyi sağlar.
        val (basliklar, _) = listeyiOku("95_toplar.csv")
        assertEquals(
            listOf("No", "Ülke", "Hizmete Giriş", "Model", "Üretici", "Sınıf/Tip", "Kalibre veya Ana Silah", "Üretim Adedi", "Öne Çıkan Özelliği"),
            basliklar
        )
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

    @Test
    fun sayisalSutun_gorselVeYoutubeSutunlariEvrenselOlarakDislanir() {
        // Ölçülen gerçek hata (koordinatör ranking-3a): "Görsel" (resim URL'i,
        // ör. Wikimedia/flagcdn adresi) ve "YouTube" (11 haneli video kimliği,
        // ör. "BRfF7W4El60") rakam İÇERDİĞİ için %80 görünüş eşiğini geçip
        // "sayısal sütun" sayılıyordu — karşılaştırılabilir bir NİCELİK
        // DEĞİLLER. EVRENSEL_SUTUN_DISI ile isim bazında dışlandı.
        val (basliklarR, satirlarR) = listeyiOku("27_resimler.csv")
        val sutunlarR = QuizVeri.sayisalSutunlariBulFromRows(basliklarR, satirlarR)
        assertTrue("'Görsel' sızmamalı, bulunanlar: $sutunlarR", "Görsel" !in sutunlarR)

        val (basliklarM, satirlarM) = listeyiOku("57_en_iyi_klasik_muzik_eserleri.csv")
        val sutunlarM = QuizVeri.sayisalSutunlariBulFromRows(basliklarM, satirlarM)
        assertTrue("'YouTube' sızmamalı, bulunanlar: $sutunlarM", "YouTube" !in sutunlarM)
        assertTrue("'YouTube Music Arama' sızmamalı, bulunanlar: $sutunlarM", "YouTube Music Arama" !in sutunlarM)
        // Ama listenin GERÇEK kıyas sütunu (Yıl) hâlâ duruyor olmalı.
        assertTrue("'Yıl' hâlâ bulunmalı, bulunanlar: $sutunlarM", "Yıl" in sutunlarM)
    }

    @Test
    fun sayisalSutun_serbestMetinIlkSayiylaBaslasaBileDislanir() {
        // Ölçülen gerçek hata: 108_turk_yemekleri.csv "Malzemeler" sütunu tarif
        // metni ("1.5 su bardağı kırmızı mercimek; ...") ama İLK token bir sayı
        // olduğu için görünüş eşiğini geçiyordu (ort. hücre uzunluğu 123
        // karakter — gerçek değer hücreleri hep KISA, bkz. ORTALAMA_HUCRE_UZUNLUK_SINIRI).
        val (basliklar, satirlar) = listeyiOku("108_turk_yemekleri.csv")
        val sutunlar = QuizVeri.sayisalSutunlariBulFromRows(basliklar, satirlar)
        assertTrue("'Malzemeler' sızmamalı, bulunanlar: $sutunlar", "Malzemeler" !in sutunlar)
        // Listenin GERÇEK kıyas sütunu (Pişirme Süresi) hâlâ duruyor olmalı.
        assertTrue("'Pişirme Süresi (dk)' hâlâ bulunmalı, bulunanlar: $sutunlar", "Pişirme Süresi (dk)" in sutunlar)
        // Bu listenin "Görsel" sütunu emoji'li VARYANT ("Görsel 🖼") — tam
        // eşleşme değil ÖNEK kontrolü kullanıldığından bu da yakalanmalı.
        assertTrue("'Görsel 🖼' varyantı da sızmamalı, bulunanlar: $sutunlar", sutunlar.none { it.startsWith("Görsel") })
    }

    // ------------------------------------------------------------- SÜTUN BİÇİMİ (nokta = binlik mi ondalık mı) — QUIZ-AYRAC-RAPOR.md

    @Test
    fun sutunBicimi_gercekListelerdeBeklenenSekildeSiniflandirir() {
        // Ölçülen gerçek hata (koordinatör ranking-3a): "Üretim Adedi" sütununda
        // nokta BİNLİK ayracıdır ("12.731" = 12731) ama eski kod ONDALIK sanıyordu
        // (12.731 = on iki virgül yedi yüz otuz bir) — "744 uçak 12.731'den
        // fazla üretilmiş" gibi YANLIŞ cevaplar üretiyordu. 13_elementler
        // "Atom Ağırlığı" ise GERÇEKTEN ondalık (6.94, 10.81 — kesir hanesi 3
        // DEĞİL, doğrudan kanıt).
        val binlikBeklenen = listOf(
            "91_tanklar.csv", "92_savas_ucaklari.csv", "94_helikopterler.csv", "95_toplar.csv"
        )
        for (dosya in binlikBeklenen) {
            val (_, satirlar) = listeyiOku(dosya)
            val degerler = satirlar.mapNotNull { it["Üretim Adedi"]?.trim() }.filter { it.isNotBlank() && it != "-" }
            assertEquals("$dosya 'Üretim Adedi' BİNLİK olmalı", SutunSayiBicimi.BINLIK, QuizVeri.sutunBicimiBelirle(degerler))
        }

        val (_, elementSatirlar) = listeyiOku("13_elementler.csv")
        val agirlikDegerleri = elementSatirlar.mapNotNull { it["Atom Ağırlığı"]?.trim() }.filter { it.isNotBlank() && it != "-" }
        assertEquals("13_elementler 'Atom Ağırlığı' ONDALIK olmalı", SutunSayiBicimi.ONDALIK, QuizVeri.sutunBicimiBelirle(agirlikDegerleri))
    }

    @Test
    fun soruUret_binlikSutundaGercekBuyuklukDogruYonuUretir() {
        // 95_toplar.csv "Üretim Adedi": "3.000.000" (çok gruplu — kesin binlik
        // kanıtı) tüm listedeki EN BÜYÜK değer olmalı; eski koddaki hata bunu
        // "3.000" (üç bin) sanıp küçük bir değerle karıştırırdı.
        val liste = HazirListe("95_toplar.csv", "Toplar", 30, false, "")
        val (basliklar, satirlar) = listeyiOku(liste.dosya)
        val sutun = "Üretim Adedi"
        assertTrue("'$sutun' sayısal sütun olarak bulunmalı", QuizVeri.sayisalSutunlariBulFromRows(basliklar, satirlar).contains(sutun))

        var enBuyukGorulen: Double? = null
        repeat(100) {
            val soru = QuizVeri.soruUretFromRows(liste, basliklar, satirlar, sutun)
            assertNotNull(soru)
            listOf(soru!!.a, soru.b).forEach { oge ->
                if (enBuyukGorulen == null || oge.sayisalDeger > enBuyukGorulen!!) enBuyukGorulen = oge.sayisalDeger
            }
        }
        // "3.000.000" (binlik ayrıştırılınca 3.000.000) her zaman diğerlerinden
        // büyük çıkmalı — 100 denemede en az bir kez görülmesi beklenir (30 satır,
        // her denemede 2 öğe seçiliyor). İSTATİSTİKSEL olarak güvenli ama
        // DETERMİNİSTİK değil — kesin kanıt için bkz. aşağıdaki test.
        assertTrue("Binlik ayrıştırma çalışmıyor olabilir: görülen en büyük değer $enBuyukGorulen, 1.000.000'dan büyük olmalıydı", (enBuyukGorulen ?: 0.0) > 1_000_000.0)
    }

    @Test
    fun soruUret_m2BrowningDeterministikOlarakDogruAyristirilir() {
        // Rastgeleliğe BAĞLI KALMADAN, doğrudan: "M2 Browning" (Üretim Adedi
        // "3.000.000") satırının GERÇEKTEN 3.000.000 olarak ayrıştığını
        // kanıtlar — sutunBicimiBelirle + sayisalDegerCikarBinlik'in gerçek
        // satırlar üzerinde uçtan uca doğru çalıştığının kesin kanıtı.
        val (basliklar, satirlar) = listeyiOku("95_toplar.csv")
        val sutun = "Üretim Adedi"
        val adSutunu = basliklar[3]
        assertEquals("Öğe adı sütunu 'Model' olmalı (başlık sırası bozuksa bu satır kırılır)", "Model", adSutunu)

        val m2Satiri = satirlar.first { it[adSutunu] == "M2 Browning" }
        val bicim = QuizVeri.sutunBicimiBelirle(satirlar.mapNotNull { it[sutun] }.filter { it.isNotBlank() && it != "-" })
        assertEquals(SutunSayiBicimi.BINLIK, bicim)
        assertEquals(3_000_000.0, QuizVeri.sayisalDegerCikarBinlik(m2Satiri[sutun]!!))
    }

    @Test
    fun sutunBicimi_sentetikRegresyon_744ve12731DogruYondeKiyaslanir() {
        // Koordinatörün RAPORLADIĞI birebir örnek: "744" (noktasız) ile
        // "12.731" (tek nokta, 3 hane) aynı sütunda. Eski kod bunu ONDALIK
        // sanıp 744 > 12.731 derdi (YANLIŞ). Yeni kod BİNLİK'e karar
        // vermeli: 12731 > 744 (DOĞRU).
        val degerler = listOf("744", "12.731", "150", "3.700")
        assertEquals(SutunSayiBicimi.BINLIK, QuizVeri.sutunBicimiBelirle(degerler))
        assertEquals(12731.0, QuizVeri.sayisalDegerCikarBinlik("12.731"))
        assertEquals(744.0, QuizVeri.sayisalDegerCikarBinlik("744"))
        assertTrue("12.731 (binlik) 744'ten BÜYÜK çıkmalı", QuizVeri.sayisalDegerCikarBinlik("12.731")!! > QuizVeri.sayisalDegerCikarBinlik("744")!!)
    }

    @Test
    fun sutunBicimi_sadeceTekNoktaUcHaneKanitYoksaBelirsizKalir() {
        // Ne çok gruplu nokta, ne kesir!=3, ne eşik tutarlılığı (hepsi noktalı,
        // karşılaştıracak noktasız değer yok) — GERÇEKTEN kanıtsız, tahmin
        // ETMEMELİ.
        val degerler = listOf("1.234", "5.678", "9.012")
        assertEquals(SutunSayiBicimi.BELIRSIZ, QuizVeri.sutunBicimiBelirle(degerler))
    }

    @Test
    fun sutunBicimi_celiskiliKanitBelirsizKalir() {
        // Aynı sütunda hem kesin binlik ("1.234.567") hem kesin ondalık
        // ("6.94") kanıtı — kirli/tutarsız veri, tahmin ETMEMELİ.
        val degerler = listOf("1.234.567", "6.94")
        assertEquals(SutunSayiBicimi.BELIRSIZ, QuizVeri.sutunBicimiBelirle(degerler))
    }

    @Test
    fun sutunBicimi_noktaYoksaDuz() {
        assertEquals(SutunSayiBicimi.DUZ, QuizVeri.sutunBicimiBelirle(listOf("100", "250", "3")))
    }

    @Test
    fun sutunBicimi_esikTutarsizsaBelirsizKalir() {
        // Noktasız değer, "binlik yorumlu" değerden BÜYÜK — eşik deseni YOK,
        // kanıt sayılmamalı (binlik ayracının doğal davranışına aykırı).
        val degerler = listOf("5000", "1.234") // 1234 (binlik varsayımı) < 5000 — tutarsız
        assertEquals(SutunSayiBicimi.BELIRSIZ, QuizVeri.sutunBicimiBelirle(degerler))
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
