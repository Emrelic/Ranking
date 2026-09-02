package com.example.ranking.data.dao

/**
 * "İstatistiklerim" ekranı için @Query projeksiyon sınıfları.
 * Entity DEĞİL — yeni tablo yok, mevcut tournaments/matches/song_lists
 * tablolarından JOIN/GROUP BY ile üretilen salt okunur satırlar.
 */
data class YontemDagilimSatiri(
    val yontem: String,
    val turnuvaSayisi: Int
)

data class EnCokSiralananListeSatiri(
    val listeAdi: String,
    val turnuvaSayisi: Int
)

data class EnUzunTurnuvaSatiri(
    val turnuvaId: Long,
    val turnuvaAdi: String,
    val macSayisi: Int
)

data class SonTurnuvaSatiri(
    val turnuvaId: Long,
    val turnuvaAdi: String,
    val yontem: String,
    val tamamlanmaTarihi: Long?,
    val macSayisi: Int
)

/** Çok Hakemli Turnuva — liste seçim adımı: en az 2 tamamlanmış turnuvası olan listeler. */
data class KarsilastirilabilirListeSatiri(
    val songListId: Long,
    val listeAdi: String,
    val turnuvaSayisi: Int
)
