package com.example.ranking

import com.example.ranking.utils.CsvReader
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * SAYISAL SÜTUN — SAKLAMA VE SIRALAMA ÖLÇÜMÜ
 *
 * Soru (koordinatör `ranking-71`): hazır listelerdeki sayısal sütunlar —
 * özellikle MÖ tarihlerini negatif sayı olarak tutan `42_unlu_matematikciler`
 * ve `53_antik_uygarliklar` — uygulamada sayısal mı yoksa metin olarak mı
 * ele alınıyor? Kullanıcı sayısal sıralama beklerse ne görür?
 *
 * Ölçülen üç şey:
 *  ① `CsvReader` hücreyi csvData JSON'una NASIL yazıyor (tip korunuyor mu)
 *  ② Uygulamanın liste/tablo görünümünde sütuna göre sıralama VAR MI
 *  ③ Metin sıralaması ile sayısal sıralama gerçek listelerde ne kadar ayrışıyor
 *
 * ⚠️ Ana koda DOKUNULMADI. `CsvReader.kt`, `ListViewScreen.kt`,
 * `RankingRepository.kt` yalnız OKUNDU.
 */
class SayisalSutunSiralamaTest {

    private val reader = CsvReader()

    private fun projeKoku(): File {
        var dir = File(System.getProperty("user.dir") ?: ".").absoluteFile
        while (!File(dir, "liste_kutuphanesi").isDirectory && dir.parentFile != null) {
            dir = dir.parentFile
        }
        return dir
    }

    private fun kutuphaneCsv(ad: String): File = File(projeKoku(), "liste_kutuphanesi/$ad")

    // ==========================================================
    // ① csvData'da TİP KORUNUYOR MU
    // ==========================================================

    /**
     * ÖLÇÜM (bulgu): `CsvReader.mapRowToSong` her hücreyi
     * `json.put(headers[i], parts[i])` ile yazıyor ve `parts[i]` bir `String`.
     * Yani JSON'da her değer METİNDİR — sayısal tip KORUNMAZ. "-624" JSON'a
     * `"-624"` (tırnaklı) olarak girer, `-624` (sayı) olarak değil.
     */
    @Test
    fun csvData_herHucreyiMETIN_olarakSakliyor_belgelenmisDavranis() {
        val csv = "No,Ülke,Yıl,Ad\n1,Yunanistan,-624,Thales\n"
        val songs = reader.parseText(csv)
        assertEquals(1, songs.size)

        val ham = songs[0].csvData
        assertNotNull("csvData üretilmeli", ham)

        // JSON metninde değer TIRNAK içinde geçiyor -> string olarak yazılmış
        assertTrue(
            "BULGU DEĞİŞMİŞ: negatif sayı artık tırnaksız (sayı) yazılıyor — raporu güncelle. Ham: $ham",
            ham!!.contains("\"-624\"")
        )

        val json = JSONObject(ham)
        // getString çalışır: değer gerçekten string
        assertEquals("-624", json.getString("Yıl"))
        // org.json sayısal metni istendiğinde ZORLAR (coerce) — tip kaybı
        // tamamen geri döndürülemez değil, ama saklama biçimi metindir.
        assertEquals(-624, json.getInt("Yıl"))
    }

    @Test
    fun csvData_ondalikVeBuyukSayilarMetinOlarakBozulmadanTasiniyor() {
        val csv = "No,Alan,Değer,Sabit\n1,Analiz,23.14069263,Gelfond\n2,Analiz,0.00000001,Küçük\n"
        val songs = reader.parseText(csv)

        val j1 = JSONObject(songs[0].csvData ?: "{}")
        val j2 = JSONObject(songs[1].csvData ?: "{}")
        assertEquals("Ondalık basamak kaybolmamalı", "23.14069263", j1.getString("Değer"))
        assertEquals("Çok küçük sayı bilimsel gösterime çevrilmemeli", "0.00000001", j2.getString("Değer"))
    }

    /**
     * ÖLÇÜM: kütüphanenin "bilinmiyor" işareti olan `-` sayısal sütuna
     * girdiğinde `toDoubleOrNull()` null döner. Uygulamadaki desen
     * (`ListViewScreen.extractPointsFromCsvLocal`) bunu `?: 0.0` ile 0 sayıyor.
     * Sonuç: "bilinmiyor" ile "sıfır" AYNI değere düşüyor.
     */
    @Test
    fun bilinmiyorIsareti_sayisalOkumadaSifiraDusuyor_belgelenmisDavranis() {
        val csv = "No,Tür,Ağırlık,Organ\n1,Kas,-,Diyafram\n2,Sinir,1400,Beyin\n"
        val songs = reader.parseText(csv)

        val bilinmiyor = JSONObject(songs[0].csvData ?: "{}").getString("Ağırlık")
        assertEquals("-", bilinmiyor)
        assertNull("'-' sayıya çevrilememeli", bilinmiyor.toDoubleOrNull())
        assertEquals(
            "BULGU DEĞİŞMİŞ: '-' artık 0.0'a düşmüyor — raporu güncelle",
            0.0, bilinmiyor.toDoubleOrNull() ?: 0.0, 0.0001
        )
        assertEquals(1400.0, JSONObject(songs[1].csvData ?: "{}").getString("Ağırlık").toDouble(), 0.0001)
    }

    // ==========================================================
    // ② SÜTUNA GÖRE SIRALAMA VAR MI
    // ==========================================================

    /**
     * ÖLÇÜM (kaynak okumasıyla, 02.09.2026):
     * `ListViewScreen` iki sekme gösteriyor —
     *   · Kart görünümü: `itemsIndexed(songs)` — songs ne sırada gelirse o sırada
     *   · Tablo görünümü: `FullScreenTableDisplay(...)` — satırlar yine `allSongs`
     *     sırasında, sütun başlıklarına tıklanabilir sıralama YOK
     * `SongListViewModel._songs` deposu depodan geldiği gibi tutuyor.
     * Yani **kullanıcının sütuna göre sıralayabileceği bir yol YOK**.
     *
     * Bu test, sıralamanın CSV sırası (yani `No` sütunu) olduğunu kilitliyor:
     * biri sütun sıralaması eklerse bu test kırmızıya dönmez, ama rapordaki
     * "sıralama yok" saptaması bayatlar — o yüzden aşağıdaki ③ bölümü
     * eklendiğinde ne olacağını ölçüyor.
     */
    @Test
    fun listeGorunumu_ogeSirasiCsvSirasiniKoruyor() {
        val dosya = kutuphaneCsv("42_unlu_matematikciler.csv")
        assertTrue("Kütüphane dosyası bulunamadı: $dosya", dosya.isFile)

        val songs = reader.parseText(dosya.readText(Charsets.UTF_8))
        assertTrue("Liste boş", songs.size >= 40)

        // CsvReader 1. sütunu trackNumber'a yazıyor; sıra CSV'deki gibi olmalı
        val noSutunu = songs.map { it.trackNumber }
        assertEquals("Öğe sırası CSV sırasını korumalı", noSutunu.sorted(), noSutunu)
        assertEquals("İlk öğe CSV'nin ilk satırı olmalı", "Thales", songs.first().name)
    }

    // ==========================================================
    // ③ METİN SIRALAMASI vs SAYISAL SIRALAMA — gerçek listelerde
    // ==========================================================

    /** csvData'dan bir sütunun değerlerini (öğe adı → değer) çıkarır. */
    private fun sutun(dosyaAdi: String, sutunAdi: String): List<Pair<String, String>> {
        val dosya = kutuphaneCsv(dosyaAdi)
        assertTrue("Kütüphane dosyası bulunamadı: $dosya", dosya.isFile)
        return reader.parseText(dosya.readText(Charsets.UTF_8)).map { s ->
            s.name to JSONObject(s.csvData ?: "{}").optString(sutunAdi, "")
        }
    }

    /**
     * 🔴 ASIL ÖLÇÜM. `42_unlu_matematikciler` listesinde MÖ tarihleri
     * `Doğum Yılı` sütununda negatif sayı (`-624`) olarak duruyor.
     * Bu sütun METİN olarak sıralanırsa ne olur, SAYI olarak sıralanırsa ne olur?
     *
     * Metin sıralamasında "-624" < "-570" < ... < "1975" değil; eksi işareti
     * ve basamak sayısı karakter karakter karşılaştırıldığı için MÖ tarihleri
     * kendi aralarında TERS, üstelik tüm negatifler pozitiflerin ÖNÜNE düşer
     * (çünkü '-' karakteri rakamlardan küçüktür).
     */
    @Test
    fun metinSiralamasi_MOtarihleriniYanlisSiraliyor_olculuyor() {
        val veri = sutun("42_unlu_matematikciler.csv", "Doğum Yılı")
            .filter { it.second.isNotBlank() && it.second != "-" }

        assertTrue("Ölçüm için yeterli veri yok", veri.size >= 40)

        val metinSirali = veri.sortedBy { it.second }.map { it.first }
        val sayisalSirali = veri.sortedBy { it.second.toDoubleOrNull() ?: Double.MAX_VALUE }.map { it.first }

        println("[SAYISAL SÜTUN] 42 — metin sıralı ilk 6 : ${metinSirali.take(6)}")
        println("[SAYISAL SÜTUN] 42 — sayısal sıralı ilk 6: ${sayisalSirali.take(6)}")

        assertNotEquals(
            "BULGU DEĞİŞMİŞ: metin ve sayısal sıralama artık aynı sonucu veriyor — raporu güncelle",
            metinSirali, sayisalSirali
        )

        // Sayısal sıralamada en eski doğumlu Thales (MÖ 624) başta olmalı
        assertEquals("Sayısal sıralamada Thales ilk olmalı", "Thales", sayisalSirali.first())

        // Metin sıralamasında MÖ tarihleri kendi aralarında BOZUK:
        // "-1000" gibi bir değer olmadığı için '-' sonrası basamak sayısı
        // karşılaştırılıyor -> "-262" < "-287" < "-325" ... alfabetik
        val metinMO = metinSirali.filter { ad ->
            veri.first { it.first == ad }.second.startsWith("-")
        }
        val sayisalMO = sayisalSirali.filter { ad ->
            veri.first { it.first == ad }.second.startsWith("-")
        }
        println("[SAYISAL SÜTUN] 42 — MÖ doğumlular metin sırasıyla : $metinMO")
        println("[SAYISAL SÜTUN] 42 — MÖ doğumlular sayısal sırasıyla: $sayisalMO")
        assertNotEquals(
            "MÖ tarihleri metin ve sayı sıralamasında aynı çıktı — beklenmedik",
            metinMO, sayisalMO
        )
    }

    /**
     * Kıyas: MÖ tarihi OLMAYAN bir sayısal sütunda (43_fizik_yasalari'nın
     * `Bulunuş Yılı`) metin ve sayı sıralaması ne kadar ayrışıyor?
     * Burada da ayrışma var ama sebebi farklı: "MÖ 250" gibi metin değerler
     * ve basamak sayısı.
     */
    /**
     * SÖZLEŞME BEKÇİSİ (koordinatör kararı 2026-09-02): sıralanabilir tek
     * değerli tarih sütunlarında "MÖ 250" gibi METİN kullanılmaz, negatif
     * sayı yazılır (-250). Bu test eskiden metnin VARLIĞINI ölçüyordu; metin
     * negatife çevrildikten sonra beklenti tersine döndü: artık sayıya
     * çevrilemeyen değer KALMAMALI.
     */
    @Test
    fun sozlesme_43teTumBulunusYillariSayisal() {
        val veri = sutun("43_fizik_yasalari.csv", "Bulunuş Yılı")
            .filter { it.second.isNotBlank() && it.second != "-" }
        val sayiyaCevrilemeyen = veri.filter { it.second.toDoubleOrNull() == null }
        assertTrue(
            "MÖ sözleşmesi ihlali — sayıya çevrilemeyen değer(ler): " +
                sayiyaCevrilemeyen.map { it.second }.distinct(),
            sayiyaCevrilemeyen.isEmpty()
        )
    }

    /**
     * Aynı ölçüm `53_antik_uygarliklar` için (LOT B'nin listesi). Dosya yoksa
     * test sessizce geçer — başka bir lotun dosyasına bağımlı kalmamak için.
     */
    @Test
    fun antikUygarliklarListesindeDeAyniRiskVarMi_olculuyor() {
        val dosya = kutuphaneCsv("53_antik_uygarliklar.csv")
        if (!dosya.isFile) {
            println("[SAYISAL SÜTUN] 53 — dosya yok, ölçüm atlandı")
            return
        }
        val songs = reader.parseText(dosya.readText(Charsets.UTF_8))
        val basliklar = JSONObject(songs.first().csvData ?: "{}").keys().asSequence().toList()

        val negatifIcerenSutunlar = basliklar.filter { baslik ->
            songs.any { s ->
                val v = JSONObject(s.csvData ?: "{}").optString(baslik, "")
                v.startsWith("-") && v.drop(1).toDoubleOrNull() != null
            }
        }
        val moMetniIcerenSutunlar = basliklar.filter { baslik ->
            songs.any { s -> JSONObject(s.csvData ?: "{}").optString(baslik, "").contains("MÖ") }
        }
        println("[SAYISAL SÜTUN] 53 — negatif sayı içeren sütunlar: $negatifIcerenSutunlar")
        println("[SAYISAL SÜTUN] 53 — 'MÖ' metni içeren sütunlar   : $moMetniIcerenSutunlar")

        assertTrue("Ölçüm üretilemedi", basliklar.isNotEmpty())
    }

    // ==========================================================
    // ④ SÖZLEŞME BEKÇİSİ — MÖ tarihleri negatif sayı olarak yazılır
    // ==========================================================

    /**
     * Okuma içindir, sıralama için değildir: bu sütunlarda `MÖ` metni SERBEST.
     * (README "MÖ tarihleri" bölümündeki istisna listesiyle aynı.)
     */
    private val serbestMetinSutunlari = setOf(
        "Yaşadığı Yıllar", "Yaşadığı Dönem", "Dönem", "Doğuş Dönemi"
    )

    /**
     * 🔴 SÖZLEŞME BEKÇİSİ (README § "MÖ tarihleri — sıralanabilir sütunlarda
     * NEGATİF SAYI").
     *
     * Sıralanabilir bir sütunda `MÖ 340` biçiminde bir hücre KALMAMALI; bunun
     * yerine `-340` yazılır. Sebep ölçüldü: metin sıralaması sayısal sıralamanın
     * tam tersini veriyor, `MÖ 250` gibi değerler ise sayıya hiç çevrilemiyor.
     *
     * Bekçi yalnız TAM `MÖ <sayı>` biçimini yakalar — çünkü tek sayıya
     * indirgenebilecek olan biçim budur. `MÖ 447-432` (aralık) ya da
     * `MÖ 1264 civarı` gibi hücreler kesinlik uydurmadan çevrilemeyeceği için
     * bilerek dışarıda bırakıldı; onları bir sonraki test GÖRÜNÜR tutuyor.
     */
    @Test
    fun sozlesmeBekcisi_siralanabilirSutundaMOmetniKalmamali() {
        val dizin = File(projeKoku(), "liste_kutuphanesi")
        assertTrue("liste_kutuphanesi bulunamadı", dizin.isDirectory)

        val moBicimi = Regex("^MÖ\\s+\\d+$")
        val ihlaller = mutableListOf<String>()

        dizin.listFiles { f -> f.name.endsWith(".csv") }?.sortedBy { it.name }?.forEach { dosya ->
            val songs = try {
                reader.parseText(dosya.readText(Charsets.UTF_8))
            } catch (e: Exception) {
                return@forEach
            }
            if (songs.isEmpty() || songs.first().csvData == null) return@forEach

            val basliklar = JSONObject(songs.first().csvData!!)
                .keys().asSequence().toList().filter { !it.startsWith("_") }

            basliklar.filterNot { it in serbestMetinSutunlari }.forEach { baslik ->
                songs.forEach { s ->
                    val v = JSONObject(s.csvData ?: "{}").optString(baslik, "")
                    if (moBicimi.matches(v.trim())) {
                        ihlaller.add("${dosya.name} [$baslik] = \"$v\" (öğe: ${s.name})")
                    }
                }
            }
        }

        assertTrue(
            "Sıralanabilir sütunda 'MÖ <sayı>' biçimi kaldı — negatif sayıya çevrilmeli " +
                "(README § MÖ tarihleri):\n" + ihlaller.joinToString("\n"),
            ihlaller.isEmpty()
        )
    }

    /**
     * Sözleşmeye ÇEVRİLEMEYEN hücreler görünür kalsın. Bunlar tek bir sayıya
     * indirgenirse veri UYDURULMUŞ olur (aralığın hangi ucu? "civarı" ne kadar?),
     * o yüzden dönüştürülmediler. Sayıları artarsa haberdar olalım diye ölçülüyor.
     */
    @Test
    fun sozlesmeDisiKalanHucreler_gorunurTutuluyor() {
        val dizin = File(projeKoku(), "liste_kutuphanesi")
        val moBicimi = Regex("^MÖ\\s+\\d+$")
        val disKalanlar = mutableListOf<String>()

        dizin.listFiles { f -> f.name.endsWith(".csv") }?.sortedBy { it.name }?.forEach { dosya ->
            val songs = try {
                reader.parseText(dosya.readText(Charsets.UTF_8))
            } catch (e: Exception) {
                return@forEach
            }
            if (songs.isEmpty() || songs.first().csvData == null) return@forEach

            val basliklar = JSONObject(songs.first().csvData!!)
                .keys().asSequence().toList().filter { !it.startsWith("_") }

            basliklar.filterNot { it in serbestMetinSutunlari }.forEach { baslik ->
                songs.forEach { s ->
                    val v = JSONObject(s.csvData ?: "{}").optString(baslik, "").trim()
                    if (v.contains("MÖ") && !moBicimi.matches(v)) {
                        disKalanlar.add("${dosya.name} [$baslik] = \"$v\"")
                    }
                }
            }
        }

        println("[SÖZLEŞME DIŞI] tek sayıya indirgenemeyen ${disKalanlar.size} hücre:")
        disKalanlar.forEach { println("  $it") }

        // Sayı iddiası YOK — kütüphane büyüdükçe değişir. Ölçüm görünür kalsın diye var.
        assertTrue("Tarama çalışmadı", dizin.listFiles()?.isNotEmpty() == true)
    }

    /**
     * KÜTÜPHANE TARAMASI: hangi hazır listelerde negatif sayı ya da "MÖ"
     * metni içeren sütun var? Sütun sıralaması eklenirse etkilenecek
     * listelerin haritası.
     */
    @Test
    fun kutuphaneTaramasi_riskliSutunHaritasi_olculuyor() {
        val dizin = File(projeKoku(), "liste_kutuphanesi")
        assertTrue("liste_kutuphanesi bulunamadı", dizin.isDirectory)

        val rapor = mutableListOf<String>()
        dizin.listFiles { f -> f.name.endsWith(".csv") }?.sortedBy { it.name }?.forEach { dosya ->
            val songs = try {
                reader.parseText(dosya.readText(Charsets.UTF_8))
            } catch (e: Exception) {
                return@forEach
            }
            if (songs.isEmpty() || songs.first().csvData == null) return@forEach

            val basliklar = JSONObject(songs.first().csvData!!).keys().asSequence().toList()
            val riskli = basliklar.filter { baslik ->
                songs.any { s ->
                    val v = JSONObject(s.csvData ?: "{}").optString(baslik, "")
                    (v.startsWith("-") && v.drop(1).toDoubleOrNull() != null) || v.contains("MÖ")
                }
            }
            if (riskli.isNotEmpty()) rapor.add("${dosya.name}: $riskli")
        }

        println("[SAYISAL SÜTUN] RİSKLİ SÜTUN HARİTASI (${rapor.size} liste):")
        rapor.forEach { println("  $it") }

        // Ölçüm testi: harita üretilebilmeli. Sayı iddiası YOK — kütüphane
        // büyüdükçe değişir.
        assertTrue("Tarama hiç dosya okuyamadı", dizin.listFiles()?.isNotEmpty() == true)
    }
}
