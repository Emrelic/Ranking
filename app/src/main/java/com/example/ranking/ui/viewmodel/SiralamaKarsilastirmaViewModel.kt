package com.example.ranking.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ranking.data.RankingDatabase
import com.example.ranking.data.dao.KarsilastirilabilirListeSatiri
import com.example.ranking.ranking.SiralamaBirlestirici
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** "Sıralama Karşılaştırma" ekranında seçilebilir bir turnuva satırı. */
data class SecilebilirTurnuva(
    val tournamentId: Long,
    val turnuvaAdi: String,
    val yontem: String,
    val tamamlanmaTarihi: Long?,
    val macSayisi: Int
)

/** Ortak sıradaki bir öğe — isimlendirilmiş, ekranda gösterilecek hâli. */
data class OrtakSiraSatiri(
    val ogeAdi: String,
    val ortalamaPozisyon: Double,
    val gorunduguSiralamaSayisi: Int
)

/** En çok ayrışan bir öğe — isimlendirilmiş. */
data class AyrismaGosterimSatiri(
    val ogeAdi: String,
    val enIyiPozisyon: Int,
    val enKotuPozisyon: Int,
    val fark: Int
)

data class KarsilastirmaSonucu(
    val ortakSira: List<OrtakSiraSatiri>,
    val enCokAyrisanlar: List<AyrismaGosterimSatiri>
)

/**
 * ÇOK HAKEMLİ TURNUVA — aynı listenin birden çok tamamlanmış turnuvasını
 * (Borda sayımıyla) tek bir ortak sıraya birleştirir; ayrışma haritası
 * çıkarır. Birleştirme mantığı [SiralamaBirlestirici]'de saf fonksiyon
 * olarak test edilir — burası yalnız veri okuma/eşleme.
 *
 * VERİ SINIRI (rapora da yazıldı): DIRECT_SCORING turnuvaları kapsam DIŞI
 * bırakıldı — o yöntemde maç kaydı hiç oluşmadığından (skorlar doğrudan
 * ranking_results'a yazılır) bir turnuvanın sonucunun HÂLÂ o turnuvaya mı
 * ait olduğu, yoksa aynı liste+yöntemle sonradan çalıştırılmış başka bir
 * turnuvanın mı üzerine yazdığı güvenilir biçimde ayırt edilemiyor. Diğer
 * yöntemlerde bu ayrım matches.tournamentId üzerinden yapılabiliyor
 * (bkz. getTamamlananMacSayisiTurnuvaIcin).
 */
class SiralamaKarsilastirmaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = RankingDatabase.getDatabase(application)

    private val _karsilastirilabilirListeler = MutableStateFlow<List<KarsilastirilabilirListeSatiri>>(emptyList())
    val karsilastirilabilirListeler: StateFlow<List<KarsilastirilabilirListeSatiri>> = _karsilastirilabilirListeler.asStateFlow()

    private val _secilenListeId = MutableStateFlow<Long?>(null)
    val secilenListeId: StateFlow<Long?> = _secilenListeId.asStateFlow()

    private val _secilebilirTurnuvalar = MutableStateFlow<List<SecilebilirTurnuva>>(emptyList())
    val secilebilirTurnuvalar: StateFlow<List<SecilebilirTurnuva>> = _secilebilirTurnuvalar.asStateFlow()

    private val _secilenTurnuvaIdleri = MutableStateFlow<Set<Long>>(emptySet())
    val secilenTurnuvaIdleri: StateFlow<Set<Long>> = _secilenTurnuvaIdleri.asStateFlow()

    private val _sonuc = MutableStateFlow<KarsilastirmaSonucu?>(null)
    val sonuc: StateFlow<KarsilastirmaSonucu?> = _sonuc.asStateFlow()

    private val _yukleniyor = MutableStateFlow(false)
    val yukleniyor: StateFlow<Boolean> = _yukleniyor.asStateFlow()

    private val _hata = MutableStateFlow<String?>(null)
    val hata: StateFlow<String?> = _hata.asStateFlow()

    init {
        listeleriYukle()
    }

    private fun listeleriYukle() {
        viewModelScope.launch {
            _yukleniyor.value = true
            try {
                _karsilastirilabilirListeler.value = database.tournamentDao().getKarsilastirilabilirListeler()
            } catch (e: Exception) {
                _hata.value = "Listeler yüklenemedi: ${e.message}"
            } finally {
                _yukleniyor.value = false
            }
        }
    }

    /** Kullanıcı bir liste seçince o listenin GERÇEKTEN karşılaştırılabilir turnuvalarını bulur. */
    fun listeSec(songListId: Long) {
        _secilenListeId.value = songListId
        _secilenTurnuvaIdleri.value = emptySet()
        _sonuc.value = null

        viewModelScope.launch {
            _yukleniyor.value = true
            _hata.value = null
            try {
                val tournamentDao = database.tournamentDao()
                val matchDao = database.matchDao()

                val adaylar = tournamentDao.getCompletedTournamentsForList(songListId)
                    // DIRECT_SCORING dışlanır — bkz. sınıf yorumu.
                    .filter { it.systemType != "DIRECT_SCORING" }

                val gecerli = adaylar.mapNotNull { t ->
                    val macSayisi = matchDao.getTamamlananMacSayisiTurnuvaIcin(t.id)
                    if (macSayisi <= 0) return@mapNotNull null
                    SecilebilirTurnuva(
                        tournamentId = t.id,
                        turnuvaAdi = t.name,
                        yontem = t.systemType,
                        tamamlanmaTarihi = t.completedAt,
                        macSayisi = macSayisi
                    )
                }
                _secilebilirTurnuvalar.value = gecerli
            } catch (e: Exception) {
                _hata.value = "Turnuvalar yüklenemedi: ${e.message}"
            } finally {
                _yukleniyor.value = false
            }
        }
    }

    fun turnuvaSeciminiDegistir(tournamentId: Long) {
        val simdiki = _secilenTurnuvaIdleri.value
        _secilenTurnuvaIdleri.value = if (tournamentId in simdiki) {
            simdiki - tournamentId
        } else {
            if (simdiki.size >= 5) return // en fazla 5 (koordinatör şartı)
            simdiki + tournamentId
        }
    }

    fun karsilastir() {
        val secililer = _secilebilirTurnuvalar.value.filter { it.tournamentId in _secilenTurnuvaIdleri.value }
        val listeId = _secilenListeId.value
        if (secililer.size < 2 || listeId == null) {
            _hata.value = "Karşılaştırmak için en az 2 turnuva seçin."
            return
        }

        viewModelScope.launch {
            _yukleniyor.value = true
            _hata.value = null
            try {
                val rankingResultDao = database.rankingResultDao()
                val songDao = database.songDao()

                // Her seçili turnuva için nihai sıra: o turnuvanın yöntemine ait
                // ranking_results (position ASC) — bu satır ancak
                // getTamamlananMacSayisiTurnuvaIcin > 0 doğrulamasından geçen
                // turnuvalar için okunuyor, yani hâlâ bu turnuvaya ait (bkz.
                // listeSec'teki filtre ve sınıf yorumundaki tazelik gerekçesi).
                val siralamalar = secililer.map { t ->
                    rankingResultDao.getRankingResultsSync(listeId, t.yontem)
                        .sortedBy { it.position }
                        .map { it.songId }
                }

                val birlesik = SiralamaBirlestirici.birlestir(siralamalar)

                val songs = songDao.getSongsByListIdSync(listeId).associateBy { it.id }
                fun adi(ogeId: Long) = songs[ogeId]?.name ?: "Silinmiş öğe (#$ogeId)"

                _sonuc.value = KarsilastirmaSonucu(
                    ortakSira = birlesik.ortakSira.map {
                        OrtakSiraSatiri(adi(it.ogeId), it.ortalamaPozisyon, it.gorunduguSiralamaSayisi)
                    },
                    enCokAyrisanlar = birlesik.enCokAyrisanlar.map {
                        AyrismaGosterimSatiri(adi(it.ogeId), it.enIyiPozisyon, it.enKotuPozisyon, it.fark)
                    }
                )
            } catch (e: Exception) {
                _hata.value = "Karşılaştırma başarısız: ${e.message}"
            } finally {
                _yukleniyor.value = false
            }
        }
    }

    fun hataTemizle() {
        _hata.value = null
    }

    /** Sonuç ekranından turnuva seçim ekranına dön (liste/turnuva seçimi korunur). */
    fun sonucuTemizle() {
        _sonuc.value = null
    }

    /** Turnuva seçim ekranından liste seçim ekranına dön. */
    fun listeSecimineDon() {
        _secilenListeId.value = null
        _secilebilirTurnuvalar.value = emptyList()
        _secilenTurnuvaIdleri.value = emptySet()
        _sonuc.value = null
    }
}
