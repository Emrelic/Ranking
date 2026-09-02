package com.example.ranking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ranking.R
import com.example.ranking.ui.viewmodel.QuizListeSecenegi
import com.example.ranking.ui.viewmodel.QuizViewModel

/**
 * QUIZ MODU ekranı: "Hangisi daha X?" — hazır listelerin sayısal sütunlarından
 * nesnel bilgi yarışması. Turnuva puanlama ekranına (RankingScreen) ve onun
 * bileşenlerine DOKUNULMADI; bu tamamen ayrı, basit bir kart karşılaştırması.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    onNavigateBack: () -> Unit,
    viewModel: QuizViewModel = viewModel()
) {
    val oynanabilirListeler by viewModel.oynanabilirListeler.collectAsState()
    val listelerYukleniyor by viewModel.listelerYukleniyor.collectAsState()
    val seciliSecenek by viewModel.seciliSecenek.collectAsState()
    val seciliSutun by viewModel.seciliSutun.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.quiz_title)) },
            navigationIcon = {
                IconButton(onClick = {
                    if (seciliSecenek != null) viewModel.secimeDon() else onNavigateBack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                }
            }
        )

        when {
            seciliSecenek == null -> ListeSecimEkrani(
                oynanabilirListeler = oynanabilirListeler,
                yukleniyor = listelerYukleniyor,
                onListeSecildi = viewModel::listeSec
            )
            seciliSutun == null -> SutunSecimEkrani(
                secenek = seciliSecenek!!,
                onSutunSecildi = viewModel::sutunSec
            )
            else -> OyunEkrani(viewModel = viewModel)
        }
    }
}

@Composable
private fun ListeSecimEkrani(
    oynanabilirListeler: List<QuizListeSecenegi>,
    yukleniyor: Boolean,
    onListeSecildi: (QuizListeSecenegi) -> Unit
) {
    if (yukleniyor) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (oynanabilirListeler.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.quiz_bos_kutuphane),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.quiz_liste_sec_baslik),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.quiz_liste_sec_bilgi, oynanabilirListeler.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(oynanabilirListeler, key = { it.liste.dosya }) { secenek ->
            Card(
                onClick = { onListeSecildi(secenek) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(secenek.liste.ad, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = secenek.sutunlar.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SutunSecimEkrani(
    secenek: QuizListeSecenegi,
    onSutunSecildi: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(secenek.liste.ad, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.quiz_sutun_sec_baslik),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        secenek.sutunlar.forEach { sutun ->
            Card(
                onClick = { onSutunSecildi(sutun) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = sutun,
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun OyunEkrani(viewModel: QuizViewModel) {
    val soru by viewModel.guncelSoru.collectAsState()
    val soruYukleniyor by viewModel.soruYukleniyor.collectAsState()
    val sonCevap by viewModel.sonCevap.collectAsState()
    val dogruSayisi by viewModel.dogruSayisi.collectAsState()
    val toplamSayisi by viewModel.toplamSayisi.collectAsState()
    val seri by viewModel.seri.collectAsState()
    val enUzunSeri by viewModel.enUzunSeri.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Skor / seri şeridi
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.quiz_skor, dogruSayisi, toplamSayisi), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.quiz_seri, seri), style = MaterialTheme.typography.titleMedium)
        }

        // Oturum sonu özeti: her 10 soruda bir
        if (toplamSayisi > 0 && toplamSayisi % 10 == 0 && sonCevap != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Text(
                    text = stringResource(R.string.quiz_en_uzun_seri, enUzunSeri),
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            soruYukleniyor || soru == null && sonCevap == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (soruYukleniyor) CircularProgressIndicator()
                    else Text(
                        text = stringResource(R.string.quiz_soru_uretilemedi),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
            soru != null -> {
                val s = soru!!
                Text(
                    text = stringResource(R.string.quiz_soru_baslik, s.sutunAdi),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuizKart(
                        baslik = s.a.ad,
                        deger = s.a.hamDeger,
                        gercekDegerGoster = sonCevap != null,
                        dogruMu = sonCevap?.dogruCevapA,
                        secildi = sonCevap != null,
                        enabled = sonCevap == null,
                        onClick = { viewModel.cevapla(true) },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    QuizKart(
                        baslik = s.b.ad,
                        deger = s.b.hamDeger,
                        gercekDegerGoster = sonCevap != null,
                        dogruMu = sonCevap?.let { !it.dogruCevapA },
                        secildi = sonCevap != null,
                        enabled = sonCevap == null,
                        onClick = { viewModel.cevapla(false) },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val cevap = sonCevap
                if (cevap != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (cevap.dogruMu) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.quiz_dogru), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.quiz_yanlis), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.sonrakiSoru() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.quiz_sonraki_soru))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = { viewModel.yenidenBasla() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.quiz_yeniden_basla))
        }
    }
}

@Composable
private fun QuizKart(
    baslik: String,
    deger: String,
    gercekDegerGoster: Boolean,
    dogruMu: Boolean?,
    secildi: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val arkaPlan = when {
        !secildi -> MaterialTheme.colorScheme.surface
        dogruMu == true -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = arkaPlan)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = baslik,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            if (gercekDegerGoster) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = deger,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = if (dogruMu == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
