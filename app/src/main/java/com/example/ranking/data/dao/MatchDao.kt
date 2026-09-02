package com.example.ranking.data.dao

import androidx.room.*
import com.example.ranking.data.Match
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches WHERE listId = :listId AND rankingMethod = :method ORDER BY round ASC, matchNumber ASC, id ASC")
    fun getMatchesByListAndMethod(listId: Long, method: String): Flow<List<Match>>
    
    @Query("SELECT * FROM matches WHERE listId = :listId AND rankingMethod = :method ORDER BY round ASC, matchNumber ASC, id ASC")
    suspend fun getMatchesByListAndMethodSync(listId: Long, method: String): List<Match>

    // Oylama sırası maç numarasıyla aynı yönde ilerler (1 -> 2 -> 3 ...):
    // liste görünümü de ASC sıralı olduğundan iki görünüm tutarlıdır
    @Query("SELECT * FROM matches WHERE listId = :listId AND rankingMethod = :method AND isCompleted = 0 ORDER BY round ASC, matchNumber ASC, id ASC LIMIT 1")
    suspend fun getNextUncompletedMatch(listId: Long, method: String): Match?

    @Query("SELECT * FROM matches WHERE listId = :listId AND rankingMethod = :method AND round = :round")
    suspend fun getMatchesByRound(listId: Long, method: String, round: Int): List<Match>
    
    // Tournament-based queries
    @Query("SELECT * FROM matches WHERE tournamentId = :tournamentId ORDER BY round ASC, matchNumber ASC, id ASC")
    suspend fun getMatchesByTournamentId(tournamentId: Long): List<Match>
    
    @Query("SELECT * FROM matches WHERE id = :matchId")
    suspend fun getMatchById(matchId: Long): Match?

    @Insert
    suspend fun insertMatch(match: Match): Long

    // Üretilen id'ler döndürülür: çağıran taraf eklenen maçları UI'da
    // gösterip sonra @Update ile güncelliyor; id=0 kalırsa güncelleme
    // hiçbir satıra düşmez ve verilen sonuç sessizce kaybolur.
    @Insert
    suspend fun insertMatches(matches: List<Match>): List<Long>

    @Update
    suspend fun updateMatch(match: Match)

    @Query("DELETE FROM matches WHERE listId = :listId AND rankingMethod = :method")
    suspend fun deleteMatches(listId: Long, method: String)

    @Query("DELETE FROM matches WHERE listId = :listId")
    suspend fun deleteAllMatchesByListId(listId: Long)

    @Query("DELETE FROM matches WHERE songId1 = :songId OR songId2 = :songId")
    suspend fun deleteMatchesBySongId(songId: Long)

    @Query("DELETE FROM matches WHERE listId = :listId AND rankingMethod = :method AND isCompleted = 0")
    suspend fun deleteUncompletedMatches(listId: Long, method: String)

    @Query("SELECT COUNT(*) FROM matches WHERE listId = :listId AND rankingMethod = :method AND isCompleted = 1")
    suspend fun getCompletedMatchCount(listId: Long, method: String): Int

    @Query("SELECT COUNT(*) FROM matches WHERE listId = :listId AND rankingMethod = :method")
    suspend fun getTotalMatchCount(listId: Long, method: String): Int
    
    @Query("SELECT * FROM matches WHERE listId = :listId AND isCompleted = 1 ORDER BY round ASC, id ASC")
    suspend fun getCompletedMatchesForList(listId: Long): List<Match>

    // ---------------------------------------------------------- İstatistiklerim (SONNET 104.4)
    // Tüm kütüphane genelinde verilen oy sayısı (liste/yöntem sınırı yok).
    @Query("SELECT COUNT(*) FROM matches WHERE isCompleted = 1")
    suspend fun getToplamOySayisi(): Int

    // ---------------------------------------------------------- Çok Hakemli Turnuva (SONNET 104.4)
    // Bir turnuvanın maç verisi hâlâ duruyor mu (RankingViewModel.initializeRanking
    // aynı liste+yöntemle YENİ turnuva başlatınca eski maçları (listId,method)
    // bazında TÜMÜYLE siliyor — tournamentId'ye bakmadan). 0 dönerse o turnuva
    // artık "hayalet": tournaments tablosunda tamamlanmış görünür ama arkasında
    // veri kalmamıştır, karşılaştırmaya alınmaz.
    @Query("SELECT COUNT(*) FROM matches WHERE tournamentId = :tournamentId AND isCompleted = 1")
    suspend fun getTamamlananMacSayisiTurnuvaIcin(tournamentId: Long): Int
}