package com.example.ranking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ranking.data.dao.SonTurnuvaSatiri
import com.example.ranking.ui.screens.ranking.methodTitle
import com.example.ranking.ui.viewmodel.IstatistikOzeti
import com.example.ranking.ui.viewmodel.IstatistikViewModel
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * "İstatistiklerim" — kullanıcının bugüne kadarki turnuva emeğinin özeti.
 * Hepsi mevcut tournaments/matches/song_lists verisinden okunur, yeni
 * tablo eklenmedi (bkz. IstatistikViewModel, TournamentDao/MatchDao ekleri).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IstatistikScreen(onNavigateBack: () -> Unit, viewModel: IstatistikViewModel = viewModel()) {
    val ozet by viewModel.ozet.collectAsState()
    val yukleniyor by viewModel.yukleniyor.collectAsState()
    val hata by viewModel.hata.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("İstatistiklerim") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        when {
            yukleniyor -> {
                Box(
                    Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            hata != null -> {
                Box(
                    Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(hata!!, color = MaterialTheme.colorScheme.error)
                }
            }
            ozet.toplamTurnuva == 0 -> {
                Box(
                    Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Henüz hiç turnuva oluşturmadın. İlk turnuvanı bitirdiğinde " +
                            "burada emeğinin özetini görebileceksin.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            else -> IstatistikIcerik(ozet, Modifier.padding(padding))
        }
    }
}

@Composable
private fun IstatistikIcerik(ozet: IstatistikOzeti, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OzetSayaci("Toplam Turnuva", ozet.toplamTurnuva.toString())
                    OzetSayaci("Tamamlanan", ozet.tamamlananTurnuva.toString())
                    OzetSayaci("Devam Eden", ozet.devamEdenTurnuva.toString())
                }
            }
        }

        item {
            Card {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Toplam Verilen Oy", style = MaterialTheme.typography.titleMedium)
                    Text(
                        ozet.toplamOy.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (ozet.yontemDagilimi.isNotEmpty()) {
            item { BolumBasligi("Yöntem Dağılımı") }
            item {
                val maksimum = ozet.yontemDagilimi.maxOf { it.turnuvaSayisi }
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ozet.yontemDagilimi.forEach { satir ->
                            YontemSatiri(
                                ad = methodTitle(satir.yontem),
                                sayi = satir.turnuvaSayisi,
                                oran = satir.turnuvaSayisi.toFloat() / maksimum
                            )
                        }
                    }
                }
            }
        }

        ozet.enUzunTurnuva?.let { enUzun ->
            item { BolumBasligi("En Uzun Turnuva") }
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text(enUzun.turnuvaAdi, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("${enUzun.macSayisi} maç", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        ozet.enCokSiralananListe?.let { enCok ->
            item { BolumBasligi("En Çok Sıralanan Liste") }
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text(enCok.listeAdi, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("${enCok.turnuvaSayisi} kez sıralandı", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (ozet.sonTamamlananTurnuvalar.isNotEmpty()) {
            item { BolumBasligi("Son Tamamlanan Turnuvalar") }
            items(ozet.sonTamamlananTurnuvalar) { turnuva -> SonTurnuvaKarti(turnuva) }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun OzetSayaci(etiket: String, deger: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(deger, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(etiket, style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun BolumBasligi(metin: String) {
    Text(
        metin,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun YontemSatiri(ad: String, sayi: Int, oran: Float) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(ad, style = MaterialTheme.typography.bodyMedium)
            Text(sayi.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { oran.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )
    }
}

@Composable
private fun SonTurnuvaKarti(turnuva: SonTurnuvaSatiri) {
    val tarihFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }
    Card {
        Column(Modifier.padding(16.dp)) {
            Text(turnuva.turnuvaAdi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(methodTitle(turnuva.yontem), style = MaterialTheme.typography.bodySmall)
                Text(
                    turnuva.tamamlanmaTarihi?.let { tarihFormat.format(it) } ?: "-",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text("${turnuva.macSayisi} maç", style = MaterialTheme.typography.bodySmall)
        }
    }
}
