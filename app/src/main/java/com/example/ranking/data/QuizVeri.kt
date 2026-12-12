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

/**
 * Bir sütundaki NOKTA'nın anlamı — bkz. `QuizVeri.sutunBicimiBelirle`.
 * DUZ: sütunda nokta hiç yok (belirsizlik yok). BINLIK: nokta binlik ayracı
 * ("12.731" → 12731). ONDALIK: nokta ondalık ayracı ("6.94" → 6,94).
 * BELIRSIZ: veriden kanıt çıkarılamıyor — sütun quiz'den ÇIKARILIR.
 */
internal enum class SutunSayiBicimi { DUZ, BINLIK, ONDALIK, BELIRSIZ }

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

    // HazirListelerIcerikBekcisiTest.SAYI_DESENI ile aynı desen (yalnız İLK nokta grubunu
    // yakalar — bu yüzden "3.000.000" gibi ÇOK GRUPLU binlik değerlerde SÜTUN BİÇİMİ
    // tespiti için kullanılmaz, bkz. BINLIK_TOKEN_DESENI ve sutunBicimiBelirle).
    private val SAYI_DESENI = Regex("-?\\d+(?:[.,]\\d+)?")

    // Çok gruplu binlik değer: "3.000.000" gibi İKİ+ nokta grubu — nokta binlik ayracı
    // olduğuna dair TEK BAŞINA yeterli kanıttır (ondalık sayı asla iki nokta içermez).
    private val BINLIK_TOKEN_DESENI = Regex("-?\\d{1,3}(?:\\.\\d{3}){2,}(?:,\\d+)?")
    // Tek gruplu binlik (yalnız BİLİNEN bir BINLIK sütununda kullanılır): "12.731" → 12731.
    private val BINLIK_TEK_GRUP_DESENI = Regex("-?\\d{1,3}(?:\\.\\d{3})+(?:,\\d+)?")

    // "MÖ 776" gibi ifadeleri negatif yıla çevirmek için: sayıdan ÖNCE geçen "MÖ"/"M.Ö." öneki.
    // ⚠️ \b KULLANILMADI: Java regex'inde \w varsayılan olarak ASCII'dir, 'Ö' kelime
    // karakteri sayılmaz — \b bu yüzden 'Ö'den hemen sonra sınır TANIMAZ ve eşleşme
    // sessizce başarısız olurdu (ölçüldü). Onun yerine harf komşuluğu elle kontrol edilir.
    private val MO_DESENI = Regex("(?i)m\\.?[öÖ]\\.?")

    private fun moOnekiVarMi(oncesi: String): Boolean =
        MO_DESENI.findAll(oncesi).any { esl ->
            val ardindaHarf = oncesi.getOrNull(esl.range.last + 1)?.isLetter() == true
            val oncesindeHarf = esl.range.first > 0 && oncesi[esl.range.first - 1].isLetter()
            !ardindaHarf && !oncesindeHarf
        }

    /**
     * Bir sütunun NOKTA biçimi: aynı "12.731" görünümü listeye göre BİNLİK
     * ayracı (12731) ya da ONDALIK nokta (12.731) olabilir — DEĞER bazında
     * ayırt edilemez, SÜTUN bazında ayırt edilmeli (bkz. oturumlar/QUIZ-AYRAC-RAPOR.md).
     *
     * Kanıt kuralları (veriden ölçüldü, varsayılmadı):
     * - ÇOK gruplu nokta ("1.234.567") → kesin BİNLİK (ondalık sayı asla 2 nokta içermez).
     * - TEK nokta ama kesir hanesi 3 DEĞİL (ör. "6.94", "10.81") → kesin ONDALIK
     *   (binlik ayracı her zaman TAM 3 haneli gruplar üretir).
     * - Sütunda nokta hiç yoksa → DUZ (belirsizlik yok, doğrudan ayrıştırılır).
     * - ÜÇÜNCÜ (dolaylı) kanıt — EŞİK TUTARLILIĞI: yukarıdakilerin hiçbiri
     *   yokken sütunda hem NOKTASIZ (ör. "744") hem tek-nokta-3-hane (ör.
     *   "12.731") değerler BİR ARADA varsa VE noktasızların TÜMÜ, noktalıları
     *   binlik varsayarak (nokta silinmiş) elde edilen değerlerin TÜMÜNDEN
     *   küçükse → BİNLİK. Gerekçe: bu tam olarak binlik ayracının DOĞAL
     *   davranışı — sayı 1000'i geçtiği an ayraç belirir, altındakiler
     *   ayraçsız kalır. Gerçek kütüphanede 4/4 doğrulandı (91/92/94/95
     *   "Üretim Adedi", bkz. QUIZ-AYRAC-RAPOR.md). Bu eşik hiçbir noktasız
     *   değeri AŞMIYORSA (ya da noktasız/noktalı değerlerden biri hiç yoksa)
     *   kanıt sayılmaz, BELİRSİZ kalır.
     * - Yukarıdakilerin HİÇBİRİ yoksa YA DA hem binlik hem ondalık kanıtı BİR
     *   ARADA varsa (çelişkili/kirli veri) → BELİRSİZ: tahmin ETME.
     */
    internal fun sutunBicimiBelirle(degerler: List<String>): SutunSayiBicimi {
        var binlikKaniti = false
        var ondalikKaniti = false
        var noktaVarMi = false
        val noktasizDegerler = mutableListOf<Double>()
        val tekNoktaUcHaneBinlikYorumlu = mutableListOf<Double>()

        for (deger in degerler) {
            val eslesme = SAYI_DESENI.find(deger) ?: continue
            // SAYI_DESENI ilk nokta grubunda durur; çok gruplu değeri ayrıca ara.
            if (BINLIK_TOKEN_DESENI.containsMatchIn(deger)) {
                binlikKaniti = true
                noktaVarMi = true
                continue
            }
            val token = eslesme.value
            val noktaIdx = token.indexOf('.')
            if (noktaIdx < 0) {
                token.toDoubleOrNull()?.let { noktasizDegerler.add(it) }
                continue
            }
            noktaVarMi = true
            val kesirHanesi = token.length - noktaIdx - 1
            if (kesirHanesi != 3) {
                ondalikKaniti = true
            } else {
                token.replace(".", "").toDoubleOrNull()?.let { tekNoktaUcHaneBinlikYorumlu.add(it) }
            }
        }
        if (!noktaVarMi) return SutunSayiBicimi.DUZ
        if (binlikKaniti && ondalikKaniti) return SutunSayiBicimi.BELIRSIZ // çelişkili
        if (binlikKaniti) return SutunSayiBicimi.BINLIK
        if (ondalikKaniti) return SutunSayiBicimi.ONDALIK

        // Doğrudan kanıt yok — eşik tutarlılığını dene.
        if (noktasizDegerler.isNotEmpty() && tekNoktaUcHaneBinlikYorumlu.isNotEmpty() &&
            tekNoktaUcHaneBinlikYorumlu.min() > noktasizDegerler.max()
        ) {
            return SutunSayiBicimi.BINLIK
        }
        return SutunSayiBicimi.BELIRSIZ
    }

    /**
     * Metindeki İLK sayıyı ONDALIK/DÜZ varsayımıyla çıkarır (MÖ öneki varsa
     * negatifler). Bulunamazsa null. BİNLİK sütunlarında KULLANILMAZ — onun
     * yerine [sayisalDegerCikarSutun] ile [sutunBicimiBelirle] sonucu geçilmeli.
     *
     * ⚠️ Bilinçli sınırlama: ONDALIK/DÜZ için bile bu, GERÇEK büyüklüğü değil,
     * notasyonla TUTARLI bir sayı üretir. Kıyas için yeterlidir çünkü aynı
     * sütundaki tüm değerler aynı notasyonla yazılmıştır — SIRALAMA bozulmaz.
     * Ekranda HER ZAMAN ham metin gösterilir, hesaplanan sayı asla kullanıcıya
     * sunulmaz.
     */
    fun sayisalDegerCikar(metin: String): Double? {
        if (metin.isBlank() || metin == "-") return null
        val eslesme = SAYI_DESENI.find(metin) ?: return null
        val ham = eslesme.value.replace(',', '.').toDoubleOrNull() ?: return null
        val oncesi = metin.substring(0, eslesme.range.first)
        return if (moOnekiVarMi(oncesi)) -ham else ham
    }

    /** BİNLİK biçimli sütun için: noktalar binlik ayracı (silinir), virgül (varsa) ondalık. */
    internal fun sayisalDegerCikarBinlik(metin: String): Double? {
        if (metin.isBlank() || metin == "-") return null
        val eslesme = BINLIK_TEK_GRUP_DESENI.find(metin)
            ?: return sayisalDegerCikar(metin) // nokta yoksa (ör. "744") düz sayı
        val ham = eslesme.value.replace(".", "").replace(',', '.').toDoubleOrNull() ?: return null
        val oncesi = metin.substring(0, eslesme.range.first)
        return if (moOnekiVarMi(oncesi)) -ham else ham
    }

    /** Sütunun önceden belirlenmiş biçimine göre doğru ayrıştırıcıyı seçer. BELİRSİZ ise HER ZAMAN null (tahmin etmez). */
    private fun sayisalDegerCikarSutun(metin: String, bicim: SutunSayiBicimi): Double? = when (bicim) {
        SutunSayiBicimi.BELIRSIZ -> null
        SutunSayiBicimi.BINLIK -> sayisalDegerCikarBinlik(metin)
        SutunSayiBicimi.DUZ, SutunSayiBicimi.ONDALIK -> sayisalDegerCikar(metin)
    }

    /** dosya adı bazında hafif önbellek — aynı liste birden çok kez taranmasın (100+ liste var). */
    private val satirOnbellek = mutableMapOf<String, Pair<List<String>, List<Map<String, String>>>>()

    /**
     * Ham CSV metnini (headers, satır->değer haritaları) çevirir. Android'e
     * BAĞIMSIZ — CsvReader.parseText zaten Context istemiyor — bu yüzden JVM
     * birim testinden doğrudan çağrılabilir (bkz. QuizVeriTest).
     *
     * ⚠️ Başlık SIRASI `CsvReader.parseTextWithHeaders`'ın döndürdüğü GERÇEK
     * sıradan alınır — `csvData` JSON'unu geri okuyup `JSONObject.keys()` ile
     * sıra kurmaya ÇALIŞILMAZ. Bu bir ÜRÜN hatası değil (cihazda Android
     * çerçevesinin `JSONObject`'i LinkedHashMap tabanlı, sıra korunuyor —
     * ListViewScreen/ListEditScreen aylardır buna dayanıyor, sorunsuz) ama
     * bir TEST↔ÜRETİM AYRIŞMASI: JVM birim testinde `org.json:json` Maven
     * jar'ı (HashMap tabanlı) kullanılıyor, orada `.keys()` sırası eklenme
     * sırasını KORUMUYOR (ör. "Model" 4. sütunken `.keys()` çıktısında 6.
     * sıraya düşüyordu — standalone javac testiyle doğrulandı). "4. sütun =
     * öğe adı" gibi SIRAYA dayalı kararları iki ortamda da AYNI (ve doğru)
     * tutmak için `.keys()`e hiç güvenilmiyor (bkz. oturumlar/QUIZ-AYRAC-RAPOR.md).
     */
    fun satirlariOkuMetinden(rawText: String): Pair<List<String>, List<Map<String, String>>> {
        val (headers, csvSongs) = CsvReader().parseTextWithHeaders(rawText)
        val satirlar = csvSongs.mapNotNull { song ->
            song.csvData?.let { json ->
                val obj = JSONObject(json)
                val harita = LinkedHashMap<String, String>()
                obj.keys().forEach { key -> harita[key] = obj.getString(key) }
                harita
            }
        }
        return (headers ?: emptyList()) to satirlar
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
     * Sütun ADI bazında EVRENSEL dışlama: bu adlarda bir sütun HİÇBİR listede
     * kıyas sütunu OLAMAZ — içeriği referans/kimlik değeridir, rakam
     * TAŞIYABİLİR ama karşılaştırılabilir bir NİCELİK DEĞİLDİR. Ölçülerek
     * bulundu (oturumlar/QUIZ-AYRAC-RAPOR.md): "Görsel" (resim URL'i — bazısı
     * 100+ karakter Wikimedia adresi, bazısı "flagcdn.com/w320/tr.png" gibi
     * kısa ama yine anlamsız bayrak URL'i), "YouTube" (11 haneli video
     * kimliği, ör. "BRfF7W4El60" — rastgele rakam içerir), "YouTube Music
     * Arama" (arama URL'i). ⚠️ "Görsel" TAM EŞLEŞME değil ÖNEK kontrolüyle
     * yakalanır — kütüphanede "Görsel" VE "Görsel 🖼" (emoji'li) iki farklı
     * başlık VARYANTI ölçüldü (108_turk_yemekleri.csv); tam eşleşme ikinciyi
     * kaçırırdı.
     */
    private val EVRENSEL_SUTUN_DISI_TAM: Set<String> = setOf("YouTube", "YouTube Music Arama")
    private const val EVRENSEL_SUTUN_DISI_ONEKI = "Görsel"

    // Serbest metin ama İÇİNDE rastgele bir sayıyla BAŞLAYAN sütunlar (ör.
    // "1.5 su bardağı mercimek; ...") görünüş eşiğini geçebiliyor — ölçülerek
    // bulundu: 108_turk_yemekleri.csv "Malzemeler" (tarif metni, ort. 123
    // karakter). Gerçek sayısal DEĞER hücreleri ("8849 m", "45 dk", "6.94")
    // hep KISADIR; bu yüzden ortalama hücre uzunluğu bir GÜVENLİK ağı olarak
    // kullanılır. Eşik, ölçülen en uzun MEŞRU sütunun (17 karakter, "Gol
    // Kralı") çok üstünde, en kısa SPÜRYÖZ sütunün (99 karakter, film
    // "Görsel") altında seçildi — geniş bir boşlukta, keyfi değil.
    private const val ORTALAMA_HUCRE_UZUNLUK_SINIRI = 60.0

    /**
     * Bir sütunun quiz'e UYGUN olup olmadığına ve (uygunsa) sayı BİÇİMİNE
     * karar veren TEK yer — hem `sayisalSutunlariBulFromRows` hem
     * `soruUretFromRows` BURAYA yönlenir, böylece iki fonksiyon arasında
     * ASLA tutarsız karar (biri "sütun var" derken öbürü farklı biçim
     * kullanması) oluşmaz. Uygun değilse null.
     */
    private fun sutunGecerliBicimi(sutunAdi: String, degerler: List<String>): SutunSayiBicimi? {
        if (sutunAdi in EVRENSEL_SUTUN_DISI_TAM || sutunAdi.startsWith(EVRENSEL_SUTUN_DISI_ONEKI)) return null
        if (degerler.isEmpty()) return null
        // ① görünüş eşiği: değerlerin en az %80'i sayı İÇERİYOR mu
        // (HazirListelerIcerikBekcisiTest ile aynı ölçüt; nokta binlik/ondalık
        // ayrımından BAĞIMSIZ — yalnız "bu bir sayı gibi görünüyor mu").
        val gorunusOrani = degerler.count { SAYI_DESENI.containsMatchIn(it) }.toDouble() / degerler.size
        if (gorunusOrani < 0.8) return null
        // ② uzunluk eşiği: serbest metin sütunlarını ele (bkz. yorum).
        val ortalamaUzunluk = degerler.sumOf { it.length }.toDouble() / degerler.size
        if (ortalamaUzunluk > ORTALAMA_HUCRE_UZUNLUK_SINIRI) return null
        // ③ biçim eşiği: nokta biçimi BELİRSİZse (bkz. sutunBicimiBelirle)
        // tahmin etmeden ÇIKAR — yanlış cevap vermektense soru sormamak iyidir.
        val bicim = sutunBicimiBelirle(degerler)
        return if (bicim == SutunSayiBicimi.BELIRSIZ) null else bicim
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
                sutunGecerliBicimi(sutun, degerler) != null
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

        // Uygunluk + biçim, `sayisalSutunlariBulFromRows` ile AYNI tek yerden
        // (sutunGecerliBicimi) belirlenir — uygun değilse tahmin etmeden vazgeç.
        val tumHamDegerler = satirlar.mapNotNull { it[sutunAdi]?.trim() }.filter { it.isNotBlank() && it != "-" }
        val bicim = sutunGecerliBicimi(sutunAdi, tumHamDegerler) ?: return null

        val ogeler = satirlar.mapNotNull { satir ->
            val ad = satir[adSutunu]?.trim().orEmpty()
            val ham = satir[sutunAdi]?.trim().orEmpty()
            val sayisal = sayisalDegerCikarSutun(ham, bicim)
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
