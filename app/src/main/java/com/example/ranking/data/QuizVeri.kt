package com.example.ranking.data

import android.content.Context
import com.example.ranking.utils.CsvReader
import org.json.JSONObject

/**
 * QUIZ MODU veri katmanı.
 *
 * Fikir: kütüphanedeki hazır listelerin çoğunda SAYISAL bir kıyas sütunu var
 * (yükseklik, nüfus, yıl, satış...). Sıralama turnuvasında doğru cevap
 * ÖZNELDİR ama bu sütunlarda NESNELDİR — aynı kart yapısından "Hangisi daha
 * X?" tipi eğitici bir oyun çıkar. Bu dosya, o soruları üretir.
 *
 * Turnuva motorlarına (ranking/) VE RankingViewModel'e bağımsızdır; yalnız
 * CsvReader (üretim parser'ı, yeni ayrıştırıcı YAZILMADI) ve HazirListeler
 * kataloğunu kullanır.
 *
 * Sayısal sütun ölçütü `HazirListelerIcerikBekcisiTest.herListedeEnAzBirSayisalKiyasSutunuVar`
 * ile AYNIDIR: bir sütun, boş/"-" olmayan değerlerinin en az %80'i sayıya
 * çevrilebiliyorsa "sayısal" sayılır.
 */

/** Tek bir kart: öğe adı + kıyaslanan sütunun HAM (ekranda gösterilecek) metni + ayrıştırılmış sayısal değeri. */
data class QuizOge(val ad: String, val hamDeger: String, val sayisalDeger: Double)

data class QuizSoru(
    val liste: HazirListe,
    val sutunAdi: String,
    val a: QuizOge,
    val b: QuizOge
) {
    /** true ise A, false ise B daha büyük. Eşitlik soruUret() tarafından zaten elenir. */
    val dogruCevapA: Boolean get() = a.sayisalDeger > b.sayisalDeger
}

object QuizVeri {

    /**
     * Quiz için ANLAMSIZ listeler: öğe ADININ KENDİSİ sayı (33/34 — sıralama
     * motorlarını sınamak için "karışık sayılar" listeleri, bkz. HazirListeler.kt
     * yorumları). Bu listelerde "Beklenen Sıra" gibi sütunlar %80 eşiğini
     * geçip teknik olarak "sayısal" sayılıyor, ama soru öğe adının kendisiyle
     * neredeyse birebir aynı oluyor ("47 mi 82 mi daha büyük?" zaten iki
     * öğenin adı) — içerik olarak quiz'e uygun değil, test/tanı listesi.
     */
    internal val QUIZ_ICERIK_DISI: Set<String> = setOf(
        "33_sayilar_1_100_test.csv",
        "34_sayilar_1_200_test.csv"
    )

    // HazirListelerIcerikBekcisiTest.SAYI_DESENI ile aynı desen.
    private val SAYI_DESENI = Regex("-?\\d+(?:[.,]\\d+)?")

    // "MÖ 776" gibi ifadeleri negatif yıla çevirmek için: sayıdan ÖNCE geçen "MÖ"/"M.Ö." öneki.
    // ⚠️ \b KULLANILMADI: Java regex'inde \w varsayılan olarak ASCII'dir, 'Ö' kelime
    // karakteri sayılmaz — \b bu yüzden 'Ö'den hemen sonra sınır TANIMAZ ve eşleşme
    // sessizce başarısız olurdu (ölçüldü). Onun yerine harf komşuluğu elle kontrol edilir.
    private val MO_DESENI = Regex("(?i)m\\.?[öÖ]\\.?")

    /**
     * Metindeki İLK sayıyı çıkarır (MÖ öneki varsa negatifler). Bulunamazsa null.
     *
     * ⚠️ Bilinçli sınırlama: bu, GERÇEK büyüklüğü değil, listedeki notasyonla
     * TUTARLI bir sayı üretir (ör. "8.849 m" → 8.849, binlik ayracı mı ondalık
     * mı ayırt edilmez). Kıyas için yeterlidir çünkü aynı sütundaki tüm
     * değerler aynı notasyonla yazılmıştır — SIRALAMA bozulmaz. Ekranda HER
     * ZAMAN ham metin gösterilir, hesaplanan sayı asla kullanıcıya sunulmaz.
     */
    fun sayisalDegerCikar(metin: String): Double? {
        if (metin.isBlank() || metin == "-") return null
        val eslesme = SAYI_DESENI.find(metin) ?: return null
        val ham = eslesme.value.replace(',', '.').toDoubleOrNull() ?: return null
        val oncesi = metin.substring(0, eslesme.range.first)
        val moOnekiVar = MO_DESENI.findAll(oncesi).any { esl ->
            val ardindaHarf = oncesi.getOrNull(esl.range.last + 1)?.isLetter() == true
            val oncesindeHarf = esl.range.first > 0 && oncesi[esl.range.first - 1].isLetter()
            !ardindaHarf && !oncesindeHarf
        }
        return if (moOnekiVar) -ham else ham
    }

    /** dosya adı bazında hafif önbellek — aynı liste birden çok kez taranmasın (100+ liste var). */
    private val satirOnbellek = mutableMapOf<String, Pair<List<String>, List<Map<String, String>>>>()

    /**
     * Ham CSV metnini (headers, satır->değer haritaları) çevirir. Android'e
     * BAĞIMSIZ — CsvReader.parseText zaten Context istemiyor — bu yüzden JVM
     * birim testinden doğrudan çağrılabilir (bkz. QuizVeriTest).
     */
    fun satirlariOkuMetinden(rawText: String): Pair<List<String>, List<Map<String, String>>> {
        val csvSongs = CsvReader().parseText(rawText)
        val satirlar = csvSongs.mapNotNull { song ->
            song.csvData?.let { json ->
                val obj = JSONObject(json)
                val harita = LinkedHashMap<String, String>()
                obj.keys().forEach { key -> harita[key] = obj.getString(key) }
                harita
            }
        }
        // Başlık sırası: tüm satırlardaki anahtarların İLK GÖRÜLDÜKLERİ sıra (CsvReader her
        // satırda aynı sırayla yazar, ama garanti altına almak için birleştiriyoruz).
        val basliklarSirali = LinkedHashSet<String>()
        satirlar.forEach { basliklarSirali.addAll(it.keys) }
        return basliklarSirali.toList() to satirlar
    }

    /** Bir hazır listeyi assets'ten okuyup (başlıklar, satır->değer haritaları) döner. IO thread'de çağrılmalı. */
    private fun satirlariOku(context: Context, liste: HazirListe): Pair<List<String>, List<Map<String, String>>> {
        satirOnbellek[liste.dosya]?.let { return it }
        val text = context.assets.open("${HazirListeler.assetKlasoru}/${liste.dosya}").use { input ->
            input.readBytes().toString(Charsets.UTF_8)
        }
        val sonuc = satirlariOkuMetinden(text)
        satirOnbellek[liste.dosya] = sonuc
        return sonuc
    }

    /**
     * (basliklar, satirlar) çiftinden sayısal kıyas sütunlarını bulur — ÇEKİRDEK,
     * Context'siz, test edilebilir mantık. "No" (1. sütun) ve öğe adı sütunu
     * (proje kuralı gereği 4. sütun) hariç tutulur.
     */
    fun sayisalSutunlariBulFromRows(basliklar: List<String>, satirlar: List<Map<String, String>>): List<String> {
        if (satirlar.isEmpty() || basliklar.size < 2) return emptyList()
        val adSutunu = basliklar.getOrNull(3)

        return basliklar.filterIndexed { idx, baslik -> idx != 0 && baslik != adSutunu && baslik.isNotBlank() }
            .filter { sutun ->
                val degerler = satirlar.mapNotNull { it[sutun] }.filter { it.isNotBlank() && it != "-" }
                degerler.isNotEmpty() &&
                    degerler.count { sayisalDegerCikar(it) != null }.toDouble() / degerler.size >= 0.8
            }
    }

    /** Bir listenin sayısal kıyas sütunlarını bulur (assets'ten okur). IO thread'de çağrılmalı. */
    fun sayisalSutunlariBul(context: Context, liste: HazirListe): List<String> {
        val (basliklar, satirlar) = satirlariOku(context, liste)
        return sayisalSutunlariBulFromRows(basliklar, satirlar)
    }

    /**
     * Sayısal sütunu OLAN tüm hazır listeleri, o listenin sayısal sütun
     * adlarıyla birlikte döner. Kütüphanenin tamamını tarar (101 liste) —
     * IO thread'de, seyrek çağrılmalı (menü açılışında bir kez).
     */
    fun oynanabilirListeler(context: Context): List<Pair<HazirListe, List<String>>> =
        HazirListeler.kategoriler.flatMap { it.liste }
            .filter { it.dosya !in QUIZ_ICERIK_DISI }
            .mapNotNull { liste ->
                val sutunlar = sayisalSutunlariBul(context, liste)
                if (sutunlar.isEmpty()) null else liste to sutunlar
            }

    /**
     * (basliklar, satirlar) çiftinden verilen sütun için rastgele bir soru
     * üretir — ÇEKİRDEK, Context'siz, test edilebilir mantık. Değerleri
     * FARKLI iki öğe seçer; uygun çift yoksa (sayısal sütunu olmayan liste,
     * tek öğe, hepsi eşit değerli...) ÇÖKMEDEN null döner.
     */
    fun soruUretFromRows(liste: HazirListe, basliklar: List<String>, satirlar: List<Map<String, String>>, sutunAdi: String): QuizSoru? {
        val adSutunu = basliklar.getOrNull(3) ?: return null

        val ogeler = satirlar.mapNotNull { satir ->
            val ad = satir[adSutunu]?.trim().orEmpty()
            val ham = satir[sutunAdi]?.trim().orEmpty()
            val sayisal = sayisalDegerCikar(ham)
            if (ad.isBlank() || sayisal == null) null else QuizOge(ad, ham, sayisal)
        }.distinctBy { it.ad }

        if (ogeler.size < 2) return null

        // Hızlı yol: birkaç rastgele denemeyle farklı değerli bir çift bul.
        repeat(30) {
            val a = ogeler.random()
            val b = ogeler.random()
            if (a.ad != b.ad && a.sayisalDeger != b.sayisalDeger) {
                return QuizSoru(liste, sutunAdi, a, b)
            }
        }
        // Şansa bırakma: hepsi (neredeyse) eşit değerliyse tüm çiftler arasından tara.
        val ciftler = ogeler.indices.flatMap { i ->
            (i + 1 until ogeler.size).map { j -> ogeler[i] to ogeler[j] }
        }.filter { (x, y) -> x.sayisalDeger != y.sayisalDeger }

        return ciftler.randomOrNull()?.let { (a, b) -> QuizSoru(liste, sutunAdi, a, b) }
    }

    /**
     * Verilen liste + sütun için rastgele bir soru üretir (assets'ten okur).
     * IO thread'de çağrılmalı.
     */
    fun soruUret(context: Context, liste: HazirListe, sutunAdi: String): QuizSoru? {
        val (basliklar, satirlar) = satirlariOku(context, liste)
        return soruUretFromRows(liste, basliklar, satirlar, sutunAdi)
    }
}
