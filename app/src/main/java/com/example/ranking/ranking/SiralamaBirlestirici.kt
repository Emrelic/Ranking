package com.example.ranking.ranking

/**
 * ÇOK HAKEMLİ TURNUVA — birden çok tamamlanmış turnuvanın sıralamasını
 * tek bir ortak sıraya birleştirir ve en çok ayrışan öğeleri bulur.
 *
 * SAF KOTLIN — Android bağımlılığı yok, JVM biriminde koşar (bkz.
 * oturumlar/ORTAK.md "SAF KOTLIN" kuralı). Girdi/çıktı yalnızca öğe
 * kimlikleri (Long) üzerinden çalışır; hangi turnuva motorunun bu sırayı
 * ürettiğiyle ilgilenmez — çağıran taraf (ViewModel) her turnuvanın kendi
 * nihai sırasını (en iyiden en kötüye `List<Long>`) hazırlayıp verir.
 *
 * Yöntem: BORDA SAYIMI. Her sıralamada bir öğenin pozisyonu (1 = en iyi)
 * toplanır; küçük toplam/ortalama üstte çıkar. Basit, açıklanabilir ve
 * eksik öğeye karşı dayanıklı — bir sonraki bölümdeki "eksik öğe" kuralına
 * bakın. Kondorse/diğer oy birleştirme yöntemleri incelendi ama V1 için
 * gerekçesiz karmaşıklık: Borda, üç kaynağın (kullanıcı/rapor/test) hepsinde
 * "her turdaki pozisyonu topla" diye tek cümleyle açıklanabiliyor.
 */
object SiralamaBirlestirici {

    /** Bir öğenin birleştirilmiş sonucu: ortalama pozisyon + kaç sıralamada göründüğü. */
    data class OgeOzeti(
        val ogeId: Long,
        val ortalamaPozisyon: Double,
        val gorunduguSiralamaSayisi: Int
    )

    /** En çok ayrışan öğeler için: en iyi/en kötü pozisyon ve aradaki fark. */
    data class AyrismaSatiri(
        val ogeId: Long,
        val enIyiPozisyon: Int,
        val enKotuPozisyon: Int,
        val fark: Int
    )

    data class BirlesikSonuc(
        /** Ortak sıra, en iyiden en kötüye — ortalama pozisyona göre artan. */
        val ortakSira: List<OgeOzeti>,
        /** Fark büyükten küçüğe, en fazla 10 satır. Yalnız >=2 sıralamada görünen öğeler. */
        val enCokAyrisanlar: List<AyrismaSatiri>
    )

    /**
     * @param siralamalar Her biri bir turnuvanın nihai sırası: en iyiden en
     *   kötüye öğe kimlikleri. 1'den az sıralama ya da tamamı boşsa sonuç
     *   boş döner (çağıran taraf zaten en az 2 seçim şartını UI'da uygular;
     *   burada da savunma amaçlı kontrol edilir).
     * @param enCokAyrisanSayisi "en çok ayrışan" listesinin uzunluğu.
     *
     * EKSİK ÖĞE KURALI: bir öğe her sıralamada bulunmak ZORUNDA değil (liste
     * iki oylama arasında düzenlenmiş olabilir). Pozisyon toplamı yerine
     * ORTALAMA kullanılır — yalnızca öğenin GÖRÜNDÜĞÜ sıralamalar sayılır.
     * Böylece 5 sıralamanın 2'sinde olan bir öğe, o 2 sıralamadaki
     * performansıyla değerlendirilir; yokluğu cezalandırılmaz ya da
     * ödüllendirilmez.
     */
    fun birlestir(siralamalar: List<List<Long>>, enCokAyrisanSayisi: Int = 10): BirlesikSonuc {
        val gecerliSiralamalar = siralamalar.filter { it.isNotEmpty() }
        if (gecerliSiralamalar.size < 2) {
            return BirlesikSonuc(ortakSira = emptyList(), enCokAyrisanlar = emptyList())
        }

        // ogeId -> o öğenin göründüğü her sıralamadaki pozisyonu (1 = en iyi)
        val pozisyonlar = mutableMapOf<Long, MutableList<Int>>()
        for (siralama in gecerliSiralamalar) {
            siralama.forEachIndexed { index, ogeId ->
                pozisyonlar.getOrPut(ogeId) { mutableListOf() }.add(index + 1)
            }
        }

        val ozetler = pozisyonlar.map { (ogeId, pozlar) ->
            OgeOzeti(
                ogeId = ogeId,
                ortalamaPozisyon = pozlar.average(),
                gorunduguSiralamaSayisi = pozlar.size
            )
        }
        // Eşitlikte sonuç KARARLI olsun diye ikincil anahtar ogeId (rastgele
        // Map sırası motorlar için yasak olan aynı deseni burada da bozar —
        // bkz. ORTAK.md "DURUM YÖNETİMİ").
        val ortakSira = ozetler.sortedWith(
            compareBy<OgeOzeti> { it.ortalamaPozisyon }.thenBy { it.ogeId }
        )

        val ayrisanlar = pozisyonlar
            .filter { (_, pozlar) -> pozlar.size >= 2 }
            .map { (ogeId, pozlar) ->
                AyrismaSatiri(
                    ogeId = ogeId,
                    enIyiPozisyon = pozlar.min(),
                    enKotuPozisyon = pozlar.max(),
                    fark = pozlar.max() - pozlar.min()
                )
            }
            .sortedWith(compareByDescending<AyrismaSatiri> { it.fark }.thenBy { it.ogeId })
            .take(enCokAyrisanSayisi)

        return BirlesikSonuc(ortakSira = ortakSira, enCokAyrisanlar = ayrisanlar)
    }
}
