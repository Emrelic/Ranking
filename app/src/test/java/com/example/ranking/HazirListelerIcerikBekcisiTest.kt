package com.example.ranking

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * HAZIR LİSTE İÇERİK BEKÇİSİ
 *
 * `HazirListelerSenkronTest` dört kaynağın (kaynak/assets/katalog/README)
 * YAPISINI (dosya var mı, sayılar tutarlı mı) denetler ama tek tek hücrenin
 * İÇERİĞİNİ denetlemez. Bu dosya o boşluğu kapatır — görev: koordinatör
 * `ranking-9e` (kendini `ranking-0c`/`ranking-71` diye de tanıtmıştı).
 *
 * Altı kural, her biri assets altındaki HER `.csv` için (73 liste, bu
 * oturumun kapsamı DIŞINDaki lotların dosyaları dahil):
 *   ① 4. sütun (öğe adı) boş / "-" / salt sayı OLAMAZ
 *   ② aynı listede iki öğe aynı ada sahip OLAMAZ (BILINEN_MUKERRERLER hariç)
 *   ③ her listede en az bir SAYISAL kıyas sütunu OLMALI
 *   ④ hiçbir hücre 500 karakteri GEÇEMEZ (kart taşması)
 *   ⑤ başlık sütun sayısı == her veri satırının alan sayısı
 *   ⑥ "Görsel" / "YouTube" sütunu: boş, "-", http... veya 11 karakterlik id
 *
 * KENDİ OWNERLIĞIMDE OLMAYAN dosyalarda kusur bulunursa DÜZELTİLMEZ —
 * BILINEN_* listelerine eklenip rapora yazılır (bkz.
 * oturumlar/ICERIK-BEKCISI-RAPORU.md); bekçi bu şekilde YEŞİL bırakılır,
 * dağıtım kararı koordinatörde.
 *
 * `CsvReader` (üretim kodu) kasıtlı olarak TOLERANSLI: bozuk satırı sessizce
 * kısaltıp/uzatıp kabul eder (belgelenmiş davranış, `CsvReaderDeepTest`).
 * Bu bekçi TAM TERSİNİ yapmak için VAR — bu yüzden üretim parser'ını
 * KULLANMAZ, kendi KATI RFC-4180 ayrıştırıcısını kullanır (bkz. [KatiCsv]).
 */
class HazirListelerIcerikBekcisiTest {

    // ------------------------------------------------------------- yollar

    private val depoKoku: File by lazy {
        var dizin: File? = File("").absoluteFile
        while (dizin != null) {
            val kutuphane = File(dizin, KUTUPHANE_YOLU)
            val assets = File(dizin, ASSET_YOLU)
            if (kutuphane.isDirectory && assets.isDirectory) return@lazy dizin
            dizin = dizin.parentFile
        }
        error("Depo kökü bulunamadı: '$KUTUPHANE_YOLU' ve '$ASSET_YOLU' içeren üst dizin yok.")
    }

    private val assetDizini: File get() = File(depoKoku, ASSET_YOLU)

    private fun assetDosyalari(): List<File> =
        assetDizini.listFiles { f -> f.isFile && f.name.endsWith(".csv") }
            ?.sortedBy { it.name }
            ?: emptyList()

    /** dosya adı -> (başlık, veri satırları) — HER dosya için bir kez ayrıştırılır. */
    private val tablo: Map<String, Pair<List<String>, List<List<String>>>> by lazy {
        assetDosyalari().associate { dosya ->
            val satirlar = KatiCsv.parse(dosya.readText(Charsets.UTF_8).removePrefix("﻿"))
            val baslik = satirlar.firstOrNull().orEmpty()
            val veri = satirlar.drop(1)
            dosya.name to (baslik to veri)
        }
    }

    // ------------------------------------------------------------- ① öğe adı

    @Test
    fun ogeAdi_bosTireVeyaSaltSayiOlamaz() {
        val hatalar = mutableListOf<String>()
        for ((dosya, iceirk) in tablo) {
            val (baslik, veri) = iceirk
            if (baslik.size < 4) continue // ayrı testte (herCsvEnAzDortSutunlu) yakalanıyor
            val saltSayiSerbest = dosya in SALT_SAYI_ISIMLI_BILINEN
            veri.forEachIndexed { i, satir ->
                if (satir.size < 4) return@forEachIndexed // ⑤ testinde ayrıca yakalanır
                val ad = satir[3].trim()
                val satirNo = i + 2 // 1: başlık
                when {
                    ad.isEmpty() -> hatalar += "$dosya:$satirNo — öğe adı boş"
                    ad == "-" -> hatalar += "$dosya:$satirNo — öğe adı '-'"
                    !saltSayiSerbest && ad.toDoubleOrNull() != null ->
                        if (ad !in SALT_SAYI_ISIMLI_MESRU_ADLAR) {
                            hatalar += "$dosya:$satirNo — öğe adı salt sayı: '$ad' (kasıtlıysa SALT_SAYI_ISIMLI_BILINEN'e ekle)"
                        }
                }
            }
        }
        assertTrue("Geçersiz öğe adı:\n" + hatalar.joinToString("\n"), hatalar.isEmpty())
    }

    // ------------------------------------------------------------- ② mükerrer ad

    @Test
    fun ogeAdi_mukerrerYalnizBilinenlerdenIbaret() {
        val hatalar = mutableListOf<String>()
        for ((dosya, icerik) in tablo) {
            val (baslik, veri) = icerik
            if (baslik.size < 4) continue
            val adlar = veri.mapNotNull { it.getOrNull(3)?.trim() }.filter { it.isNotEmpty() && it != "-" }
            val tekrar = adlar.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
            val beklenen = BILINEN_MUKERRERLER[dosya].orEmpty()
            val beklenmeyen = tekrar - beklenen
            if (beklenmeyen.isNotEmpty()) {
                hatalar += "$dosya: $beklenmeyen (kasıtlıysa BILINEN_MUKERRERLER'e ekle)"
            }
        }
        assertTrue("Beklenmeyen mükerrer öğe adı:\n" + hatalar.joinToString("\n"), hatalar.isEmpty())
    }

    // ------------------------------------------------------------- ③ sayısal kıyas sütunu

    /** Değer, süsleme (MÖ/MS, birim, parantez) temizlenince en az bir sayı içeriyor mu. */
    private fun sayisalIcerikVarMi(deger: String): Boolean =
        deger.isNotBlank() && deger != "-" && SAYI_DESENI.containsMatchIn(deger)

    @Test
    fun herListedeEnAzBirSayisalKiyasSutunuVar() {
        val hatalar = mutableListOf<String>()
        for ((dosya, icerik) in tablo) {
            val (baslik, veri) = icerik
            if (baslik.size < 2 || veri.isEmpty()) continue
            if (dosya in SAYISAL_SUTUN_MUAFI) continue

            val herhangiBirSutunSayisal = (1 until baslik.size).any { sutunIdx ->
                val degerler = veri.mapNotNull { it.getOrNull(sutunIdx) }
                    .filter { it.isNotBlank() && it != "-" }
                degerler.isNotEmpty() &&
                    degerler.count { sayisalIcerikVarMi(it) }.toDouble() / degerler.size >= 0.8
            }
            if (!herhangiBirSutunSayisal) {
                hatalar += "$dosya: hiçbir sütun %80+ sayısal içerik taşımıyor (Sütunlar: ${baslik.joinToString()})"
            }
        }
        assertTrue(
            "Sayısal kıyas sütunu eksik (kasıtlıysa SAYISAL_SUTUN_MUAFI'ye ekle):\n" + hatalar.joinToString("\n"),
            hatalar.isEmpty()
        )
    }

    // ------------------------------------------------------------- ④ hücre uzunluğu

    @Test
    fun hicbirHucre500KarakteriGecmiyor() {
        val hatalar = mutableListOf<String>()
        for ((dosya, icerik) in tablo) {
            val (_, veri) = icerik
            val basliklar = icerik.first
            veri.forEachIndexed { i, satir ->
                satir.forEachIndexed { sutunIdx, deger ->
                    // URL sütunları muaf: kartta URL değil GÖRSEL gösteriliyor,
                    // taşma riski yok. Wikimedia adresleri Kiril karakterlerin
                    // yüzde-kodlanmasıyla 500 karakteri aşabiliyor (ölçüldü:
                    // 38_klasik_besteciler'de 523 karakterlik geçerli URL).
                    val urlSutunu = deger.startsWith("http") ||
                        basliklar.getOrNull(sutunIdx)?.contains("Görsel") == true
                    if (deger.length > 500 && !urlSutunu && dosya !in UZUN_HUCRE_MUAFI) {
                        hatalar += "$dosya:${i + 2} sütun $sutunIdx — ${deger.length} karakter (>500)"
                    }
                }
            }
        }
        assertTrue("Kart taşmasına yol açacak uzun hücre:\n" + hatalar.joinToString("\n"), hatalar.isEmpty())
    }

    // ------------------------------------------------------------- ⑤ sütun sayısı tutarlılığı

    @Test
    fun herVeriSatiriBaslikIleAyniSutunSayisinaSahip() {
        val hatalar = mutableListOf<String>()
        for ((dosya, icerik) in tablo) {
            val (baslik, veri) = icerik
            val beklenen = baslik.size
            veri.forEachIndexed { i, satir ->
                if (satir.size != beklenen) {
                    hatalar += "$dosya:${i + 2} — başlıkta $beklenen sütun, bu satırda ${satir.size}"
                }
            }
        }
        assertTrue(
            "Sütun sayısı uyuşmazlığı (CsvReader bunu SESSİZCE tolere eder, kullanıcı görmez):\n" +
                hatalar.joinToString("\n"),
            hatalar.isEmpty()
        )
    }

    // ------------------------------------------------------------- ⑥ Görsel / YouTube biçimi

    @Test
    fun gorselVeYoutubeSutunlariBicimceGecerli() {
        val hatalar = mutableListOf<String>()
        for ((dosya, icerik) in tablo) {
            val (baslik, veri) = icerik
            val gorselIdx = baslik.indexOfFirst { it.trim() == "Görsel" }
            val youtubeIdx = baslik.indexOfFirst { it.trim() == "YouTube" }

            if (gorselIdx >= 0) {
                veri.forEachIndexed { i, satir ->
                    val deger = satir.getOrNull(gorselIdx)?.trim().orEmpty()
                    if (deger.isNotEmpty() && deger != "-" && !deger.startsWith("http")) {
                        hatalar += "$dosya:${i + 2} Görsel — geçersiz biçim: '$deger'"
                    }
                }
            }
            if (youtubeIdx >= 0) {
                veri.forEachIndexed { i, satir ->
                    val deger = satir.getOrNull(youtubeIdx)?.trim().orEmpty()
                    val geçerliId = YOUTUBE_ID_DESENI.matches(deger)
                    if (deger.isNotEmpty() && deger != "-" && !deger.startsWith("http") && !geçerliId) {
                        hatalar += "$dosya:${i + 2} YouTube — geçersiz biçim: '$deger'"
                    }
                }
            }
        }
        assertTrue("Görsel/YouTube biçim ihlali:\n" + hatalar.joinToString("\n"), hatalar.isEmpty())
    }

    private companion object {
        const val ASSET_YOLU = "app/src/main/assets/hazir_listeler"
        const val KUTUPHANE_YOLU = "liste_kutuphanesi"

        val SAYI_DESENI = Regex("-?\\d+([.,]\\d+)?")
        val YOUTUBE_ID_DESENI = Regex("^[A-Za-z0-9_-]{11}$")

        /** Öğe adı KASITLI olarak salt sayı olan listeler (sıralama sınavı listeleri). */
        val SALT_SAYI_ISIMLI_BILINEN: Set<String> = setOf(
            "33_sayilar_1_100_test.csv",
            "34_sayilar_1_200_test.csv"
        )

        /**
         * Öğe adı salt sayı olan MEŞRU tekil kayıtlar (gerçek ad böyle).
         * Koordinatör kararı 2026-09-02: "24" gerçek bir dizi adıdır.
         * Kütüphane kalite denetimi 2026-09-02 (SONNET 104.4): "300" (Zack Snyder,
         * 2006), "1917" (Sam Mendes, 2019) ve "9" (Ümit Ünal, 2001, Türk sineması)
         * gerçek film adlarıdır — doğrulandı (bkz. oturumlar/KUTUPHANE-KALITE-DENETIMI.md).
         */
        val SALT_SAYI_ISIMLI_MESRU_ADLAR: Set<String> = setOf("24", "300", "1917", "9")

        /** Dosya → o dosyada MEŞRU sayılan mükerrer öğe adları (HazirListelerSenkronTest ile aynı desen). */
        val BILINEN_MUKERRERLER: Map<String, Set<String>> = emptyMap()

        /**
         * 500 karakterden uzun hücre taşıması MEŞRU olan listeler.
         * Şarkı sözü sütunu puanlama ekranında KAYDIRILABİLİR panelde
         * gösteriliyor (kart taşması yok) — koordinatör kararı 2026-09-02.
         */
        val UZUN_HUCRE_MUAFI: Set<String> = setOf(
            "02_sebnem_ferah_sarkilari.csv",
            "32_sebnem_ferah_sozleriyle.csv"
        )

        /** Yapısı gereği sayısal kıyas sütunu taşımayan/taşımasına gerek olmayan listeler. */
        val SAYISAL_SUTUN_MUAFI: Set<String> = setOf(
            // Şarkı sözü listesi: kıyas ölçütü metindir, sayısal sütun anlamsız
            "32_sebnem_ferah_sozleriyle.csv",
            // Ova listesi: yüzölçümü sütunu YAPILACAKLAR'da (eklenince muafiyet kalkar)
            "09_ovalar.csv",
            // Şifalı bitkiler: kıyas ölçütü metindir (aile, kullanılan kısım,
            // geleneksel kullanım, etken madde, hazırlanış) — sayısal sütun
            // anlamsız, tıbbi tavsiye riski nedeniyle doz/miktar sütunu kasıtlı
            // olarak eklenmedi (koordinatör talimatı, LOT B). Kalite denetimi
            // 2026-09-02 (SONNET 104.4) — bkz. oturumlar/KUTUPHANE-KALITE-DENETIMI.md.
            "98_sifali_bitkiler.csv"
        )
    }
}

/**
 * Bağımsız, KATI RFC-4180 ayrıştırıcı (üretim `CsvReader`'dan bilerek AYRI —
 * onun tolere ettiği bozuklukları bu bekçi YAKALAMALI). `CsvReader.parseRows`
 * ile aynı durum makinesi deseni, ama başlık/normalize mantığı YOK — ham
 * satırları döndürür. Tırnak içi satır sonlarını doğru işler (02/32 numaralı
 * listelerdeki çok satırlı şarkı sözü hücreleri için gerekli).
 */
private object KatiCsv {
    fun parse(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0

        fun endField() {
            currentRow.add(field.toString())
            field.clear()
        }
        fun endRow() {
            endField()
            rows.add(currentRow.toList())
            currentRow.clear()
        }

        while (i < text.length) {
            val ch = text[i]
            when {
                inQuotes -> when {
                    ch == '"' && i + 1 < text.length && text[i + 1] == '"' -> { field.append('"'); i++ }
                    ch == '"' -> inQuotes = false
                    else -> field.append(ch)
                }
                ch == '"' && field.isBlank() -> { field.clear(); inQuotes = true }
                ch == ',' -> endField()
                ch == '\r' -> { if (i + 1 < text.length && text[i + 1] == '\n') i++; endRow() }
                ch == '\n' -> endRow()
                else -> field.append(ch)
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) endRow()

        return rows.filter { row -> row.any { it.isNotBlank() } }
    }
}
