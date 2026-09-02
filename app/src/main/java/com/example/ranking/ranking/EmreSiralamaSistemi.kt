package com.example.ranking.ranking

import com.example.ranking.data.Match
import com.example.ranking.data.RankingResult
import com.example.ranking.data.Song
import java.util.BitSet

/**
 * EMRE SIRALAMA SİSTEMİ (kullanıcı tasarımı, 2026-09-01).
 *
 * Her maç sonucu bir ÜSTÜNLÜK AĞACINA işlenir ve geçişlilik uygulanır:
 * a>b, b>c ⇒ a>c — bu çift bir daha SORULMAZ. Her turda, ilişkisi
 * bilinmeyen çiftler arasından "iki sonucun da GARANTİLEDİĞİ öğrenme"
 * en yüksek olan ayrık eşleşmeler seçilir:
 *
 *   skor(a,b) = min( kazanç(a>b), kazanç(b>a) )
 *   kazanç(a>b) = (a ve üstündekiler) × (b ve altındakiler) içinde
 *                 henüz bilinmeyen çift sayısı
 *
 * Bu, Kahn–Saks (1984) "kısmi bilgiyle sıralama" ilkesinin turnuva
 * uyarlamasıdır. Tasarım ölçümünde (EmreSiralamaSistemiOlcumTest) üç
 * strateji yarıştı; beklenen-değer ("ya tutarsa") 4.570 maç tutarken
 * garantili kazanç n=200'ü 18 turda ~1.364 maçla sıfır hata sıraladı —
 * teorik en iyiye (~1.246) en yakın turnuva formatı.
 *
 * DURUM YÖNETİMİ: replay tabanlı (bkz. PairwiseComparisonSort) — ayrı
 * durum tablosu yok; tamamlanmış maçlardan ağaç yeniden kurulur, sıradaki
 * tur ondan türetilir. Devam etme ve geri alma kayıtların doğal sonucu.
 *
 * Beraberlik: bilgi VERMEZ — çift "soruldu" sayılır ve bir daha sorulmaz,
 * ağaca kenar eklenmez. Çelişkili oy (a>b zaten biliniyorken b>a gelirse)
 * yok sayılır: İLK bilgi geçerlidir (hibritteki kanıt deposu kuralı).
 */
object EmreSiralamaSistemi {

    const val METHOD = "EMRE_SIRALAMA"

    data class Durum(
        val siralama: List<Long>,       // güncel tahmini sıralama (en iyiden kötüye)
        val sonrakiMaclar: List<Match>, // sıradaki turun maçları; boş = bitti
        val sonrakiTur: Int,
        val bitti: Boolean
    )

    /** Üstünlük ağacının replay kurulumu + tur üretimi. */
    private class Agac(val songs: List<Song>) {
        val n = songs.size
        val idx = songs.mapIndexed { i, s -> s.id to i }.toMap()
        val ust = Array(n) { BitSet(n) }   // i'den büyük olduğu BİLİNENLER
        val alt = Array(n) { BitSet(n) }   // i'nin büyük olduğu bilinenler
        val soruldu = HashSet<Long>()      // sorulan çiftler (beraberlik dahil)
        /** Çelişkili oylar: kullanıcı A>B demişken sonra B>A dedi (ya da
         *  geçişli çıkarımla A>B biliniyorken B>A oyu geldi). İlk bilgi
         *  geçerli sayılır ama sayısı kullanıcıya bildirilir. */
        val celiskiler = ArrayList<Pair<Int, Int>>()

        fun anahtar(a: Int, b: Int): Long =
            minOf(a, b).toLong() * n + maxOf(a, b)

        fun biliniyor(a: Int, b: Int) = alt[a].get(b) || ust[a].get(b)

        fun sonucIsle(w: Int, l: Int) {
            if (alt[w].get(l)) return
            if (ust[w].get(l)) {
                // Çelişki: l zaten w'nin ÜSTÜNDE biliniyordu, şimdi w>l oyu geldi.
                // İlk bilgi geçerli kalır (replay determinizmi), ama kaydedilir.
                celiskiler.add(w to l)
                return
            }
            val kazananlar = ust[w].clone() as BitSet; kazananlar.set(w)
            val kaybedenler = alt[l].clone() as BitSet; kaybedenler.set(l)
            var x = kazananlar.nextSetBit(0)
            while (x >= 0) {
                alt[x].or(kaybedenler); alt[x].clear(x)
                x = kazananlar.nextSetBit(x + 1)
            }
            var y = kaybedenler.nextSetBit(0)
            while (y >= 0) {
                ust[y].or(kazananlar); ust[y].clear(y)
                y = kaybedenler.nextSetBit(y + 1)
            }
        }

        /** SIRALI maç listesini ağaca işler (çağıran (round, id) ile sıralar). */
        fun kur(siraliMaclar: List<Match>) {
            siraliMaclar.forEach { m ->
                val a = idx[m.songId1] ?: return@forEach
                val b = idx[m.songId2] ?: return@forEach
                soruldu.add(anahtar(a, b))
                when (m.winnerId) {
                    m.songId1 -> sonucIsle(a, b)
                    m.songId2 -> sonucIsle(b, a)
                    // null (beraberlik) ve yabancı kimlik: bilgi yok
                }
            }
        }

        /** a>b çıkarsa YENİ öğrenilecek çift sayısı (bitset farkıyla tam hesap). */
        fun kazanc(a: Int, b: Int): Int {
            val ustler = ust[a].clone() as BitSet; ustler.set(a)
            val altlar = alt[b].clone() as BitSet; altlar.set(b)
            var toplam = 0
            var x = ustler.nextSetBit(0)
            while (x >= 0) {
                val yeni = altlar.clone() as BitSet
                yeni.andNot(alt[x])
                yeni.clear(x)
                toplam += yeni.cardinality()
                x = ustler.nextSetBit(x + 1)
            }
            return toplam
        }

        /** Tahmini konum (küçük = iyi): bilinen sınırların orta noktası. */
        fun ortaNokta(i: Int): Double =
            ((ust[i].cardinality() + 1) + (n - alt[i].cardinality())) / 2.0

        /**
         * Sıradaki turun ayrık eşleşmeleri (garantili kazanç sırasıyla).
         *
         * @param hedefN 0 ise TAM SIRALAMA hedeflenir (varsayılan). >0 ise
         * yalnız İLK N'i belirlemeye yarayan çiftler sorulur: en iyi ihtimalle
         * ilk N+1 bandına girebilecek öğeler. Alt bölgeyi ayırt etmek için
         * soru harcanmaz.
         */
        fun turEslesmeleri(hedefN: Int = 0): List<Pair<Int, Int>> {
            data class Aday(val a: Int, val b: Int, val skor: Int)
            val adaylar = ArrayList<Aday>()
            // İlk N modunda ilgili öğeler: EN İYİ ihtimalle ilk N+1'e girebilenler.
            // Bir öğenin en iyi olası sırası = üstünde olduğu KESİN bilinenler + 1.
            val ilgili = if (hedefN <= 0) null else BooleanArray(n) { i ->
                ust[i].cardinality() + 1 <= hedefN + 1
            }
            for (i in 0 until n) for (j in i + 1 until n) {
                if (biliniyor(i, j) || anahtar(i, j) in soruldu) continue
                if (ilgili != null && !(ilgili[i] && ilgili[j])) continue
                adaylar.add(Aday(i, j, minOf(kazanc(i, j), kazanc(j, i))))
            }
            if (adaylar.isEmpty()) return emptyList()
            adaylar.sortWith(
                compareByDescending<Aday> { it.skor }.thenBy { it.a }.thenBy { it.b }
            )
            val kullanildi = BooleanArray(n)
            val secilen = ArrayList<Pair<Int, Int>>()
            for (aday in adaylar) {
                if (kullanildi[aday.a] || kullanildi[aday.b]) continue
                kullanildi[aday.a] = true; kullanildi[aday.b] = true
                secilen.add(aday.a to aday.b)
            }
            return secilen
        }

        /** Güncel sıralama: bilinen alt sayısı çok → üst sırada; eşitlikte
         *  bilinen üst sayısı az, sonra giriş sırası (deterministik). */
        fun siralama(): List<Int> = (0 until n).sortedWith(
            compareByDescending<Int> { alt[it].cardinality() }
                .thenBy { ust[it].cardinality() }
                .thenBy { it }
        )
    }

    /**
     * ARTIMLI AĞAÇ ÖNBELLEĞİ — davranışı DEĞİŞTİRMEZ, tekrarı önler.
     *
     * Ölçüldü (HibritDarbogazOlcumTest.emreSiralama_darbogazNerede): tur
     * üretiminin süresi neredeyse tamamen AĞAÇ KURULUMUNDA geçiyor (n=350'de
     * 681 ms'in 651'i), eşleştirme analizi yalnız 30 ms. Oysa ağaç artımlıdır:
     * yeni maçlar öncekilerin ÜSTÜNE eklenir, baştan kurmak gerekmez.
     *
     * Anahtar: öğe kimlikleri aynı VE işlenmiş maç kimlikleri yeni listenin
     * ÖN EKİ ise ağaç devam ettirilir; en küçük sapmada baştan kurulur
     * (geri alma, sonuç değiştirme, başka turnuvaya geçiş bu yolla güvenli).
     */
    private class AgacOnbellek(
        val ogeKimlikleri: List<Long>,
        val macKimlikleri: List<Long>,
        val agac: Agac
    )

    @Volatile
    private var agacOnbellek: AgacOnbellek? = null

    /** Test/teşhis için: önbelleği boşaltır. */
    fun onbellegiTemizle() {
        agacOnbellek = null
    }

    /**
     * Tamamlanmış maçları baştan oynatarak güncel durumu kurar.
     * completedMatches: bu listenin EMRE_SIRALAMA yöntemine ait TAMAMLANMIŞ maçları.
     */
    fun computeState(songs: List<Song>, completedMatches: List<Match>, hedefN: Int = 0): Durum {
        if (songs.isEmpty()) return Durum(emptyList(), emptyList(), 1, true)
        if (songs.size == 1) return Durum(listOf(songs[0].id), emptyList(), 1, true)

        val tamamlanan = completedMatches.filter { it.isCompleted }
        // Kayıt sırası = oy sırası; determinizm için tur + id ile sıralanır
        val sirali = tamamlanan.sortedWith(compareBy({ it.round }, { it.id }))
        val ogeKimlikleri = songs.map { it.id }
        val macKimlikleri = sirali.map { it.id }

        val onbellek = agacOnbellek
        val devamEdilebilir = onbellek != null &&
            onbellek.ogeKimlikleri == ogeKimlikleri &&
            macKimlikleri.size >= onbellek.macKimlikleri.size &&
            macKimlikleri.subList(0, onbellek.macKimlikleri.size) == onbellek.macKimlikleri

        val agac: Agac
        if (devamEdilebilir && onbellek != null) {
            agac = onbellek.agac
            agac.kur(sirali.subList(onbellek.macKimlikleri.size, sirali.size))
        } else {
            agac = Agac(songs)
            agac.kur(sirali)
        }
        agacOnbellek = AgacOnbellek(ogeKimlikleri, macKimlikleri, agac)

        val siralama = agac.siralama().map { songs[it].id }
        val sonrakiTur = (tamamlanan.maxOfOrNull { it.round } ?: 0) + 1
        val eslesmeler = agac.turEslesmeleri(hedefN)
        if (eslesmeler.isEmpty()) return Durum(siralama, emptyList(), sonrakiTur, true)

        val listId = songs.first().listId
        val maclar = eslesmeler.mapIndexed { i, (a, b) ->
            // Tahmini iyi olan üste (songId1) yazılır — ekranda üst kart
            val (u, alt2) = if (agac.ortaNokta(a) <= agac.ortaNokta(b)) a to b else b to a
            Match(
                listId = listId,
                rankingMethod = METHOD,
                songId1 = songs[u].id,
                songId2 = songs[alt2].id,
                winnerId = null,
                round = sonrakiTur,
                matchNumber = i + 1,
                isCompleted = false
            )
        }
        return Durum(siralama, maclar, sonrakiTur, false)
    }

    /** Sıradaki turun maçları; boş liste = turnuva tamamlandı. */
    fun createNextRoundMatches(
        songs: List<Song>,
        completedMatches: List<Match>,
        hedefN: Int = 0
    ): List<Match> = computeState(songs, completedMatches, hedefN).sonrakiMaclar

    /**
     * Sıralama keskinliği (erken bitirme dialogu için): güncel sıralamada
     * KOMŞU çiftlerin yüzde kaçının ilişkisi biliniyor — doğrudan maç YA DA
     * geçişli çıkarım (a>b>c zinciri) kanıt sayılır; sistemin doğası bu.
     */
    fun kesinlikYuzdesi(songs: List<Song>, completedMatches: List<Match>): Int {
        if (songs.size < 2) return 100
        val agac = Agac(songs)
        // kur() SIRALI liste bekler (bkz. kur sözleşmesi)
        agac.kur(
            completedMatches.filter { it.isCompleted }
                .sortedWith(compareBy({ it.round }, { it.id }))
        )
        val sira = agac.siralama()
        val kanitli = (0 until sira.size - 1).count { i ->
            agac.biliniyor(sira[i], sira[i + 1])
        }
        return kanitli * 100 / (sira.size - 1)
    }


    /**
     * İLK N MODU — kısmi sıralama kesinliği (2026-09-02).
     *
     * Kullanıcıların çoğu tam sıralama istemez: "en sevdiğim 10 şarkı" yeter.
     * Tam sıralama 100 öğede 605 oy isterken ilk 10'un KESİNLEŞMESİ çok daha
     * erken gerçekleşir. Bu fonksiyon "ilk N kesinleşti mi" sorusunu cevaplar.
     *
     * İlk N kesinleşmiştir ancak ve ancak:
     *  ① İlk N'in kendi iç sırası tamamen bilinir (her komşuluk kanıtlı) VE
     *  ② N. sıradaki öğenin, dışarıda kalan HER öğeden üstünlüğü bilinir.
     * İkisi de sağlanınca kalan oylar ilk N'i değiştiremez.
     *
     * @return kesinleşen ön ek uzunluğu (0 = hiçbir sıra kesin değil)
     */
    fun kesinlesenOnEkUzunlugu(songs: List<Song>, completedMatches: List<Match>): Int {
        if (songs.size < 2) return songs.size
        val agac = Agac(songs)
        agac.kur(
            completedMatches.filter { it.isCompleted }
                .sortedWith(compareBy({ it.round }, { it.id }))
        )
        val sira = agac.siralama()
        var n = 0
        while (n < sira.size) {
            // n. öğe (0 tabanlı) bir öncekiyle kanıtlı komşu olmalı
            if (n > 0 && !agac.biliniyor(sira[n - 1], sira[n])) break
            // ve kalan HER öğeden üstün olduğu bilinmeli
            val kalanlaraUstun = (n + 1 until sira.size).all { j -> agac.alt[sira[n]].get(sira[j]) }
            if (!kalanlaraUstun) break
            n++
        }
        return n
    }


    /** Tespit edilen çelişkili oy sayısı ve son çelişkinin tarafları. */
    data class CeliskiRaporu(val sayi: Int, val sonCiftAdlari: Pair<String, String>?)

    /**
     * ÇELİŞKİ RAPORU (2026-09-03).
     *
     * Öznel listelerde kullanıcı A>B, B>C derken C>A diyebilir; bu bir hata
     * değil, insan tercihinin doğal geçişsizliğidir. Motor bunu zaten
     * sessizce yok sayıyordu (ilk bilgi geçerli). Artık SAYILIYOR: kullanıcı
     * "verdiğim oylar birbiriyle tutarlı mı" sorusunu görebilsin.
     *
     * Not: çelişki turnuvayı bozmaz — sıralama yine üretilir. Yalnız çok
     * sayıda çelişki, sıralamanın öznel dayanağının zayıf olduğunu gösterir.
     */
    fun celiskiRaporu(songs: List<Song>, completedMatches: List<Match>): CeliskiRaporu {
        if (songs.size < 3) return CeliskiRaporu(0, null)
        val agac = Agac(songs)
        agac.kur(
            completedMatches.filter { it.isCompleted }
                .sortedWith(compareBy({ it.round }, { it.id }))
        )
        val son = agac.celiskiler.lastOrNull()?.let { (a, b) ->
            songs[a].name to songs[b].name
        }
        return CeliskiRaporu(agac.celiskiler.size, son)
    }

    /** İlk N kesinleşti mi (UI kısayolu). */
    fun ilkNKesinlestiMi(songs: List<Song>, completedMatches: List<Match>, n: Int): Boolean =
        kesinlesenOnEkUzunlugu(songs, completedMatches) >= n

    /**
     * Final sonuçları. Turnuva bitmeden çağrılırsa (erken durum) ağacın o
     * ana kadarki bilgisine göre en iyi tahmini sıralamayı verir.
     */
    fun calculateResults(songs: List<Song>, completedMatches: List<Match>): List<RankingResult> {
        val durum = computeState(songs, completedMatches)
        val n = durum.siralama.size
        val listId = songs.firstOrNull()?.listId ?: 0L
        return durum.siralama.mapIndexed { index, songId ->
            RankingResult(
                songId = songId,
                listId = listId,
                rankingMethod = METHOD,
                score = (n - index).toDouble(),
                position = index + 1
            )
        }
    }
}
