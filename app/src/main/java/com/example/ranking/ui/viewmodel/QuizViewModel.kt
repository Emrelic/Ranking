package com.example.ranking.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ranking.data.HazirListe
import com.example.ranking.data.QuizOge
import com.example.ranking.data.QuizSoru
import com.example.ranking.data.QuizVeri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Menüde seçilebilecek bir liste + o listenin sayısal sütunları. */
data class QuizListeSecenegi(val liste: HazirListe, val sutunlar: List<String>)

/** Son cevabın sonucu: doğru mu + iki öğenin gerçek (ham) değerleri. */
data class QuizCevapSonucu(val dogruMu: Boolean, val a: QuizOge, val b: QuizOge, val dogruCevapA: Boolean)

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val _oynanabilirListeler = MutableStateFlow<List<QuizListeSecenegi>>(emptyList())
    val oynanabilirListeler: StateFlow<List<QuizListeSecenegi>> = _oynanabilirListeler.asStateFlow()

    private val _listelerYukleniyor = MutableStateFlow(true)
    val listelerYukleniyor: StateFlow<Boolean> = _listelerYukleniyor.asStateFlow()

    private val _seciliSecenek = MutableStateFlow<QuizListeSecenegi?>(null)
    val seciliSecenek: StateFlow<QuizListeSecenegi?> = _seciliSecenek.asStateFlow()

    private val _seciliSutun = MutableStateFlow<String?>(null)
    val seciliSutun: StateFlow<String?> = _seciliSutun.asStateFlow()

    private val _guncelSoru = MutableStateFlow<QuizSoru?>(null)
    val guncelSoru: StateFlow<QuizSoru?> = _guncelSoru.asStateFlow()

    private val _soruYukleniyor = MutableStateFlow(false)
    val soruYukleniyor: StateFlow<Boolean> = _soruYukleniyor.asStateFlow()

    private val _sonCevap = MutableStateFlow<QuizCevapSonucu?>(null)
    val sonCevap: StateFlow<QuizCevapSonucu?> = _sonCevap.asStateFlow()

    private val _dogruSayisi = MutableStateFlow(0)
    val dogruSayisi: StateFlow<Int> = _dogruSayisi.asStateFlow()

    private val _toplamSayisi = MutableStateFlow(0)
    val toplamSayisi: StateFlow<Int> = _toplamSayisi.asStateFlow()

    private val _seri = MutableStateFlow(0)
    val seri: StateFlow<Int> = _seri.asStateFlow()

    private val _enUzunSeri = MutableStateFlow(0)
    val enUzunSeri: StateFlow<Int> = _enUzunSeri.asStateFlow()

    init {
        listeleriYukle()
    }

    fun listeleriYukle() {
        viewModelScope.launch {
            _listelerYukleniyor.value = true
            val sonuc = withContext(Dispatchers.IO) {
                QuizVeri.oynanabilirListeler(getApplication())
                    .map { (liste, sutunlar) -> QuizListeSecenegi(liste, sutunlar) }
            }
            _oynanabilirListeler.value = sonuc
            _listelerYukleniyor.value = false
        }
    }

    /** Liste seçilir; tek sayısal sütunu varsa direkt oyuna başlar, birden çoksa sütun seçimi beklenir. */
    fun listeSec(secenek: QuizListeSecenegi) {
        _seciliSecenek.value = secenek
        if (secenek.sutunlar.size == 1) {
            sutunSec(secenek.sutunlar.first())
        } else {
            _seciliSutun.value = null
            _guncelSoru.value = null
        }
    }

    fun sutunSec(sutun: String) {
        _seciliSutun.value = sutun
        yenidenBasla()
    }

    /** Liste/sütun seçimine geri döner (oyun ekranından menüye). */
    fun secimeDon() {
        _seciliSecenek.value = null
        _seciliSutun.value = null
        _guncelSoru.value = null
        _sonCevap.value = null
    }

    fun cevapla(aSecildi: Boolean) {
        val soru = _guncelSoru.value ?: return
        if (_sonCevap.value != null) return // zaten cevaplandı — çift sayım engeli
        val dogru = aSecildi == soru.dogruCevapA
        _sonCevap.value = QuizCevapSonucu(dogru, soru.a, soru.b, soru.dogruCevapA)
        _toplamSayisi.value += 1
        if (dogru) {
            _dogruSayisi.value += 1
            _seri.value += 1
            if (_seri.value > _enUzunSeri.value) _enUzunSeri.value = _seri.value
        } else {
            _seri.value = 0
        }
    }

    fun sonrakiSoru() {
        _sonCevap.value = null
        soruUret()
    }

    fun yenidenBasla() {
        _dogruSayisi.value = 0
        _toplamSayisi.value = 0
        _seri.value = 0
        _enUzunSeri.value = 0
        _sonCevap.value = null
        soruUret()
    }

    private fun soruUret() {
        val liste = _seciliSecenek.value?.liste ?: return
        val sutun = _seciliSutun.value ?: return
        viewModelScope.launch {
            _soruYukleniyor.value = true
            val soru = withContext(Dispatchers.IO) {
                QuizVeri.soruUret(getApplication(), liste, sutun)
            }
            _guncelSoru.value = soru
            _soruYukleniyor.value = false
        }
    }
}
