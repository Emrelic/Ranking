package com.example.ranking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ranking.data.dao.KarsilastirilabilirListeSatiri
import com.example.ranking.ui.screens.ranking.methodTitle
import com.example.ranking.ui.viewmodel.AyrismaGosterimSatiri
import com.example.ranking.ui.viewmodel.KarsilastirmaSonucu
import com.example.ranking.ui.viewmodel.OrtakSiraSatiri
import com.example.ranking.ui.viewmodel.SecilebilirTurnuva
import com.example.ranking.ui.viewmodel.SiralamaKarsilastirmaViewModel
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * ÇOK HAKEMLİ TURNUVA — "Sıralama Karşılaştırma" ekranı.
 * Akış: liste seç → o listenin karşılaştırılabilir turnuvalarından 2-5 seç
 * → Borda birleştirmesiyle ortak sıra + en çok ayrışan öğeler.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiralamaKarsilastirmaScreen(
    onNavigateBack: () -> Unit,
    viewModel: SiralamaKarsilastirmaViewModel = viewModel()
) {
    val listeler by viewModel.karsilastirilabilirListeler.collectAsState()
    val secilenListeId by viewModel.secilenListeId.collectAsState()
    val turnuvalar by viewModel.secilebilirTurnuvalar.collectAsState()
    val secilenTurnuvaIdleri by viewModel.secilenTurnuvaIdleri.collectAsState()
    val sonuc by viewModel.sonuc.collectAsState()
    val yukleniyor by viewModel.yukleniyor.collectAsState()
    val hata by viewModel.hata.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sıralama Karşılaştırma") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            hata?.let { mesaj ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(mesaj, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            when {
                sonuc != null -> SonucIcerik(sonuc!!, onGeri = viewModel::sonucuTemizle)
                secilenListeId != null -> TurnuvaSecimIcerik(
                    turnuvalar = turnuvalar,
                    secilenIdler = secilenTurnuvaIdleri,
                    yukleniyor = yukleniyor,
                    onSecimDegistir = viewModel::turnuvaSeciminiDegistir,
                    onKarsilastir = viewModel::karsilastir,
                    onGeri = viewModel::listeSecimineDon
                )
                else -> ListeSecimIcerik(listeler = listeler, yukleniyor = yukleniyor, onListeSec = viewModel::listeSec)
            }
        }
    }
}

@Composable
private fun ListeSecimIcerik(
    listeler: List<KarsilastirilabilirListeSatiri>,
    yukleniyor: Boolean,
    onListeSec: (Long) -> Unit
) {
    if (yukleniyor) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (listeler.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                "Karşılaştırma için bir listenin en az 2 tamamlanmış turnuvası olması gerekir. " +
                    "Aynı listeyi tekrar sıraladığında burada görünecek.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            Text(
                "Bir liste seç",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(listeler) { liste ->
            Card(onClick = { onListeSec(liste.songListId) }) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(liste.listeAdi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${liste.turnuvaSayisi} turnuva", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun TurnuvaSecimIcerik(
    turnuvalar: List<SecilebilirTurnuva>,
    secilenIdler: Set<Long>,
    yukleniyor: Boolean,
    onSecimDegistir: (Long) -> Unit,
    onKarsilastir: () -> Unit,
    onGeri: () -> Unit
) {
    val tarihFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onGeri, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text("← Liste seçimine dön")
        }
        if (yukleniyor) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (turnuvalar.size < 2) {
            Box(Modifier.weight(1f).fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Bu listenin karşılaştırılabilir en az 2 turnuvası bulunamadı. " +
                        "(Direkt Puanlama yöntemiyle yapılan turnuvalar ve verisi " +
                        "sonradan silinmiş çok eski turnuvalar bu listede görünmez.)",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                item {
                    Text(
                        "2-5 turnuva seç (${secilenIdler.size} seçili)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(turnuvalar) { t ->
                    Card(onClick = { onSecimDegistir(t.tournamentId) }) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = t.tournamentId in secilenIdler, onCheckedChange = { onSecimDegistir(t.tournamentId) })
                            Column(Modifier.weight(1f)) {
                                Text(t.turnuvaAdi, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(methodTitle(t.yontem), style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        t.tamamlanmaTarihi?.let { tarihFormat.format(it) } ?: "-",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text("${t.macSayisi} maç", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
            Button(
                onClick = onKarsilastir,
                enabled = secilenIdler.size in 2..5,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("Karşılaştır")
            }
        }
    }
}

@Composable
private fun SonucIcerik(sonuc: KarsilastirmaSonucu, onGeri: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            TextButton(onClick = onGeri) { Text("← Turnuva seçimine dön") }
        }
        item { Text("Ortak Sıra", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        itemsIndexed(sonuc.ortakSira) { index, satir -> OrtakSiraKarti(index, satir) }

        if (sonuc.enCokAyrisanlar.isNotEmpty()) {
            item { Spacer(Modifier.height(8.dp)) }
            item { Text("En Çok Ayrışanlar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(sonuc.enCokAyrisanlar) { AyrismaKarti(it) }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun OrtakSiraKarti(index: Int, satir: OrtakSiraSatiri) {
    Card {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${index + 1}. ${satir.ogeAdi}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(
                "ort. %.1f — %d sıralamada".format(satir.ortalamaPozisyon, satir.gorunduguSiralamaSayisi),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AyrismaKarti(satir: AyrismaGosterimSatiri) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Column(Modifier.padding(12.dp)) {
            Text(satir.ogeAdi, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(
                "${satir.enIyiPozisyon}. ve ${satir.enKotuPozisyon}. sıra — fark: ${satir.fark}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
