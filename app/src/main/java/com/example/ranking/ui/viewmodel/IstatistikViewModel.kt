package com.example.ranking.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ranking.data.RankingDatabase
import com.example.ranking.data.dao.EnCokSiralananListeSatiri
import com.example.ranking.data.dao.EnUzunTurnuvaSatiri
import com.example.ranking.data.dao.SonTurnuvaSatiri
import com.example.ranking.data.dao.YontemDagilimSatiri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * "İstatistiklerim" ekranının salt-okunur özet verisi.
 * Hepsi mevcut tournaments/matches/song_lists tablolarından — yeni tablo yok.
 */
data class IstatistikOzeti(
    val toplamTurnuva: Int = 0,
    val tamamlananTurnuva: Int = 0,
    val devamEdenTurnuva: Int = 0,
    val toplamOy: Int = 0,
    val yontemDagilimi: List<YontemDagilimSatiri> = emptyList(),
    val enUzunTurnuva: EnUzunTurnuvaSatiri? = null,
    val enCokSiralananListe: EnCokSiralananListeSatiri? = null,
    val sonTamamlananTurnuvalar: List<SonTurnuvaSatiri> = emptyList()
)

class IstatistikViewModel(application: Application) : AndroidViewModel(application) {
    private val database = RankingDatabase.getDatabase(application)

    private val _ozet = MutableStateFlow(IstatistikOzeti())
    val ozet: StateFlow<IstatistikOzeti> = _ozet.asStateFlow()

    private val _yukleniyor = MutableStateFlow(true)
    val yukleniyor: StateFlow<Boolean> = _yukleniyor.asStateFlow()

    private val _hata = MutableStateFlow<String?>(null)
    val hata: StateFlow<String?> = _hata.asStateFlow()

    init {
        yukle()
    }

    fun yukle() {
        viewModelScope.launch {
            _yukleniyor.value = true
            _hata.value = null
            try {
                val tournamentDao = database.tournamentDao()
                val matchDao = database.matchDao()

                _ozet.value = IstatistikOzeti(
                    toplamTurnuva = tournamentDao.getToplamTurnuvaSayisi(),
                    tamamlananTurnuva = tournamentDao.getTamamlananTurnuvaSayisi(),
                    devamEdenTurnuva = tournamentDao.getDevamEdenTurnuvaSayisi(),
                    toplamOy = matchDao.getToplamOySayisi(),
                    yontemDagilimi = tournamentDao.getYontemDagilimi(),
                    enUzunTurnuva = tournamentDao.getEnUzunTurnuva(),
                    enCokSiralananListe = tournamentDao.getEnCokSiralananListe(),
                    sonTamamlananTurnuvalar = tournamentDao.getSonTamamlananTurnuvalar()
                )
            } catch (e: Exception) {
                _hata.value = "İstatistikler yüklenemedi: ${e.message}"
            } finally {
                _yukleniyor.value = false
            }
        }
    }
}
