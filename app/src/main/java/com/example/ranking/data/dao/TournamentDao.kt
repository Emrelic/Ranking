package com.example.ranking.data.dao

import androidx.room.*
import com.example.ranking.data.Tournament
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY createdAt DESC")
    fun getAllTournaments(): Flow<List<Tournament>>
    
    @Query("SELECT * FROM tournaments WHERE isCompleted = 0 ORDER BY createdAt DESC")
    fun getActiveTournaments(): Flow<List<Tournament>>
    
    @Query("SELECT * FROM tournaments WHERE isCompleted = 1 ORDER BY completedAt DESC")
    fun getCompletedTournaments(): Flow<List<Tournament>>
    
    @Query("SELECT * FROM tournaments WHERE id = :id")
    suspend fun getTournamentById(id: Long): Tournament?

    @Query("SELECT * FROM tournaments WHERE songListId = :listId AND systemType = :systemType AND isCompleted = 0 ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveTournamentForList(listId: Long, systemType: String): Tournament?
    
    @Query("SELECT * FROM tournaments WHERE criterionListId = :criterionListId")
    suspend fun getTournamentsByCriterionList(criterionListId: Long): List<Tournament>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: Tournament): Long
    
    @Update
    suspend fun updateTournament(tournament: Tournament)
    
    @Delete
    suspend fun deleteTournament(tournament: Tournament)
    
    @Query("UPDATE tournaments SET isCompleted = 1, completedAt = :completedAt WHERE id = :tournamentId")
    suspend fun completeTournament(tournamentId: Long, completedAt: Long = System.currentTimeMillis())

    // ---------------------------------------------------------- İstatistiklerim (SONNET 104.4)
    // Mevcut sorgular yukarıda değiştirilmedi — hepsi yeni ekleme.

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun getToplamTurnuvaSayisi(): Int

    @Query("SELECT COUNT(*) FROM tournaments WHERE isCompleted = 1")
    suspend fun getTamamlananTurnuvaSayisi(): Int

    @Query("SELECT COUNT(*) FROM tournaments WHERE isCompleted = 0")
    suspend fun getDevamEdenTurnuvaSayisi(): Int

    @Query("SELECT systemType AS yontem, COUNT(*) AS turnuvaSayisi FROM tournaments GROUP BY systemType ORDER BY turnuvaSayisi DESC")
    suspend fun getYontemDagilimi(): List<com.example.ranking.data.dao.YontemDagilimSatiri>

    // Turnuva adı ("{liste} - {yöntem} - {tarih}") boşluk/tarih içerdiğinden
    // gruplamak için kullanılamaz; gerçek FK olan songListId'ye göre gruplanır,
    // görünen ad için song_lists'e JOIN edilir.
    @Query(
        """
        SELECT sl.name AS listeAdi, COUNT(*) AS turnuvaSayisi
        FROM tournaments t
        JOIN song_lists sl ON sl.id = t.songListId
        GROUP BY t.songListId
        ORDER BY turnuvaSayisi DESC
        LIMIT 1
        """
    )
    suspend fun getEnCokSiralananListe(): com.example.ranking.data.dao.EnCokSiralananListeSatiri?

    // Not: tournamentId, matches tablosuna SONRADAN eklendi (bkz. Match.kt yorumu).
    // O alan boşken oluşturulmuş çok eski turnuvaların maçları eşleşmeyebilir —
    // bu durumda o turnuva burada eksik sayılır (rapora yazıldı).
    @Query(
        """
        SELECT t.id AS turnuvaId, t.name AS turnuvaAdi, COUNT(m.id) AS macSayisi
        FROM tournaments t
        JOIN matches m ON m.tournamentId = t.id AND m.isCompleted = 1
        GROUP BY t.id
        ORDER BY macSayisi DESC
        LIMIT 1
        """
    )
    suspend fun getEnUzunTurnuva(): com.example.ranking.data.dao.EnUzunTurnuvaSatiri?

    @Query(
        """
        SELECT t.id AS turnuvaId, t.name AS turnuvaAdi, t.systemType AS yontem, t.completedAt AS tamamlanmaTarihi,
               (SELECT COUNT(*) FROM matches m WHERE m.tournamentId = t.id AND m.isCompleted = 1) AS macSayisi
        FROM tournaments t
        WHERE t.isCompleted = 1
        ORDER BY t.completedAt DESC
        LIMIT 5
        """
    )
    suspend fun getSonTamamlananTurnuvalar(): List<com.example.ranking.data.dao.SonTurnuvaSatiri>

    // ---------------------------------------------------------- Çok Hakemli Turnuva (SONNET 104.4)
    // Bir listenin en az 2 tamamlanmış turnuvası varsa "Sıralama Karşılaştırma"
    // ekranının ilk adımında (liste seçimi) gösterilir. Bu SAYI ÜST SINIRDIR —
    // gerçek karşılaştırılabilirlik (maç verisi hâlâ duruyor mu) ikinci adımda
    // tournamentId bazlı ayrıca doğrulanır (bkz. SiralamaKarsilastirmaViewModel).
    @Query(
        """
        SELECT sl.id AS songListId, sl.name AS listeAdi, COUNT(*) AS turnuvaSayisi
        FROM tournaments t
        JOIN song_lists sl ON sl.id = t.songListId
        WHERE t.isCompleted = 1
        GROUP BY t.songListId
        HAVING turnuvaSayisi >= 2
        ORDER BY turnuvaSayisi DESC
        """
    )
    suspend fun getKarsilastirilabilirListeler(): List<com.example.ranking.data.dao.KarsilastirilabilirListeSatiri>

    @Query("SELECT * FROM tournaments WHERE songListId = :songListId AND isCompleted = 1 ORDER BY completedAt DESC")
    suspend fun getCompletedTournamentsForList(songListId: Long): List<Tournament>
}