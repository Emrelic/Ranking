package com.example.ranking.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * SİSTEM REHBERİ — ölçülmüş sonuçların kullanıcıya anlatıldığı ekran.
 *
 * Buradaki HER SAYI gerçek bir test koşumundan gelir; tahmin ya da yuvarlama
 * yoktur. Kaynaklar:
 *  · 100 öğe → hazır liste 33 (Sayılar 1-100), her eşleşmede büyük sayı kazanır
 *    Testler: EmreSiralamaSayiListesiTest · CiftElemeSayiListesiTest ·
 *             GrupluElemeSayiListesiTest · TekElemeSayiListesiTest
 *  · 200 öğe → tohum 777 karışık diziliş
 *    Testler: AltiSistemVeriUretimiTest · HibritDarbogazOlcumTest
 *
 * ⚠️ Sayılar değişirse ilgili testler de değişmiş demektir; ikisi BİRLİKTE
 * güncellenir — yoksa ekran kodun gerisinde kalır (projenin klasik tuzağı).
 */
data class SistemKarnesi(
    val ad: String,
    val ozet: String,
    val maliyet: String,
    val sonuc: String,
    val neZaman: String,
    val renk: Color
)

private val KARNELER = listOf(
    SistemKarnesi(
        ad = "İkili Karşılaştırma",
        ozet = "Soruları teker teker sorar, her cevabı listedeki yerine yerleştirir. Tur kavramı yoktur.",
        maliyet = "532 oylama · tur yok",
        sonuc = "TAM SIRALAMA — sıfır hata",
        neZaman = "En az soruyla kusursuz liste isteyen herkes. Teorik alt sınıra en yakın sistem.",
        renk = Color(0xFF2C5F8A)
    ),
    SistemKarnesi(
        ad = "Emre Sıralama Sistemi",
        ozet = "Her sonucu üstünlük ağacına işler: A>B ve B>C ise A>C bir daha sorulmaz. Her turda en çok bilgi garantileyen eşleşmeleri seçer.",
        maliyet = "605 oylama · 15 tur",
        sonuc = "TAM SIRALAMA — sıfır hata",
        neZaman = "Turnuva havası isteyip yine de kusursuz liste isteyenler. 4.950 olası karşılaştırmanın 4.345'ini hiç sormaz (%87 tasarruf).",
        renk = Color(0xFFB0356B)
    ),
    SistemKarnesi(
        ad = "Hibrit İsviçre (Kanıt Turlu)",
        ozet = "Önce 4 tur İsviçre ile kaba yerleşim, sonra kanıt turları: sıralamada yan yana durup hiç eşleşmemiş çiftler karşılaşır.",
        maliyet = "722 oylama · 100 tur",
        sonuc = "TAM SIRALAMA — sıfır hata",
        neZaman = "Sıralamadaki her adımın gerçek bir maça dayanmasını isteyenler; bitişte her komşuluk kanıtlıdır.",
        renk = Color(0xFF5B4B8A)
    ),
    SistemKarnesi(
        ad = "Geliştirilmiş İsviçre",
        ozet = "İki öğe yalnız bir kez eşleşir, her tur puanı yakın olanlar karşılaşır. İstediğiniz turda bitirebilirsiniz.",
        maliyet = "200 öğede 10.200 oylama · 102 tur",
        sonuc = "Uçlar kusursuz, orta bölge ~5 sıra sapma",
        neZaman = "Uzun soluklu klasik turnuva. BİTİR butonu, o ana kadarki sıralamanın ne kadar kesinleştiğini rapor eder.",
        renk = Color(0xFF0E7A6F)
    ),
    SistemKarnesi(
        ad = "Düz İsviçre",
        ozet = "Klasik İsviçre: her tur puanı benzer olanlar eşleşir, tur sayısı sabittir.",
        maliyet = "200 öğede 800 oylama · 8 tur",
        sonuc = "Şampiyonu bulur, tam liste çıkaramaz (~41 sıra sapma)",
        neZaman = "Kısa sürede kabaca bir sıralama yeterliyse.",
        renk = Color(0xFF8A5A2B)
    ),
    SistemKarnesi(
        ad = "Lig (herkes herkesle)",
        ozet = "Her öğe diğer tüm öğelerle bir kez oynar; puan, averaj ve galibiyet sayısıyla sıralanır.",
        maliyet = "4.950 oylama · 99 tur",
        sonuc = "TAM SIRALAMA — sıfır hata",
        neZaman = "Az öğe (10-15) varsa ve her eşleşme ayrı ayrı önemliyse. 100 öğede 4.950 maç eder.",
        renk = Color(0xFFA3452F)
    ),
    SistemKarnesi(
        ad = "Tek Eleme",
        ozet = "Kaybeden elenir. Kadro ikinin kuvveti değilse ön tur oynanır.",
        maliyet = "99 oylama · 6 tur",
        sonuc = "Şampiyon doğru, alt sıralar kaba (~24 sıra sapma)",
        neZaman = "En ucuza şampiyon. Öğelerin üçte ikisi yalnız 1-2 maç oynar.",
        renk = Color(0xFF6B6B23)
    ),
    SistemKarnesi(
        ad = "Çift Eleme",
        ozet = "Kaybeden alt kolda devam eder; elenmek için iki kez yenilmek gerekir. Alt kol galibi finali kazanırsa rövanş finali oynanır.",
        maliyet = "198 oylama · üst + alt kol",
        sonuc = "Podyum kusursuz (1-2-3 doğru), ~13 sıra sapma",
        neZaman = "Şampiyonu adil bulmak isteyenler: tek elemenin iki katı maçla sapma yarıya iner.",
        renk = Color(0xFF1F6F5C)
    ),
    SistemKarnesi(
        ad = "Gruplu Eleme",
        ozet = "Önce gruplarda lig (5'erli gruplar), sonra çapraz eleme.",
        maliyet = "239 oylama · 6 tur",
        sonuc = "İlk 25 kusursuz, ~13 sıra sapma",
        neZaman = "Herkesin garantili maç oynaması gereken turnuvalar: her öğe en az 4 maç yapar, kimse tek maçta elenmez.",
        renk = Color(0xFF7A5C1E)
    ),
    SistemKarnesi(
        ad = "Direkt Puanlama",
        ozet = "Her öğeye 0-100 arası puan verirsiniz; sıralama puanlardan çıkar, karşılaştırma yapılmaz.",
        maliyet = "100 giriş · karşılaştırma yok",
        sonuc = "Verdiğiniz puanlar kadar doğru",
        neZaman = "Öğeler birbiriyle kıyaslanmadan tek tek değerlendirilebiliyorsa.",
        renk = Color(0xFF4A4A6A)
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SistemRehberiScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sistem Rehberi") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Hangi sistemi seçmeliyim?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Aşağıdaki bütün sayılar gerçek ölçümdür: hazır listedeki 1-100 " +
                                "sayıları her sisteme sıralatıldı ve her eşleşmede büyük sayı " +
                                "kazandı. Doğru cevap bilindiği için her sistemin ne kadarını " +
                                "doğru bulduğu sayılabildi.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item { BolumBasligi("Kısa cevap") }

            item {
                Card {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OneriSatiri("Kusursuz liste, en az soru", "İkili Karşılaştırma", "532 oylama")
                        OneriSatiri("Kusursuz liste + turnuva hissi", "Emre Sıralama Sistemi", "605 oylama · 15 tur")
                        OneriSatiri("Sadece şampiyon lazım", "Tek Eleme", "99 oylama")
                        OneriSatiri("Adil şampiyon + net podyum", "Çift Eleme", "198 oylama")
                        OneriSatiri("Herkes maç oynasın", "Gruplu Eleme", "239 oylama · öğe başına 4+ maç")
                        OneriSatiri("Klasik uzun turnuva", "Geliştirilmiş İsviçre", "istenen turda bitirilebilir")
                    }
                }
            }

            item { BolumBasligi("100 öğelik listede ölçülen maliyet") }

            item { MaliyetTablosu() }

            item { BolumBasligi("Sistemler tek tek") }

            items(KARNELER) { karne -> SistemKarti(karne) }

            item { BolumBasligi("Bu sayılar nereden geliyor?") }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Ölçüm yöntemi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Hazır listelerdeki Sayılar 1-100 listesi kullanıldı. Her " +
                                "karşılaştırmada büyük sayı kazandırıldı; doğru sonuç bellidir " +
                                "(100, 99, 98 ... 1). Her sistemin ürettiği sıralama bu doğru " +
                                "sonuçla karşılaştırıldı.\n\n" +
                                "Sapma: bir öğenin olması gereken sıradan ortalama kaç basamak " +
                                "uzakta bittiği. Sıfır sapma, kusursuz sıralama demektir.\n\n" +
                                "200 öğelik ölçümler ayrı bir karışık dizilişle yapıldı. O " +
                                "boyutta Geliştirilmiş İsviçre 10.200 oylamaya çıkarken Emre " +
                                "Sıralama 1.365 oylamada kusursuz bitiriyor.\n\n" +
                                "Eleme sistemlerinin alt sıraları ayırt edememesi kusur değildir: " +
                                "bir kez elenen öğe hakkında sistemin bildiği tek şey kaçıncı " +
                                "turda elendiğidir.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun BolumBasligi(metin: String) {
    Text(
        metin,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun OneriSatiri(amac: String, sistem: String, maliyet: String) {
    Column {
        Text(
            amac,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("→ ", fontWeight = FontWeight.Bold)
            Text(sistem, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Text(
            maliyet,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun MaliyetTablosu() {
    val satirlar = listOf(
        Triple("Tek Eleme", "99", "şampiyon doğru"),
        Triple("Çift Eleme", "198", "podyum kusursuz"),
        Triple("Gruplu Eleme", "239", "ilk 25 kusursuz"),
        Triple("İkili Karşılaştırma", "532", "TAM SIRALAMA"),
        Triple("Emre Sıralama", "605", "TAM SIRALAMA"),
        Triple("Hibrit İsviçre", "722", "TAM SIRALAMA"),
        Triple("Lig", "4.950", "TAM SIRALAMA")
    )
    Card {
        Column(Modifier.padding(vertical = 8.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    "SİSTEM", Modifier.weight(2.2f), fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "OYLAMA", Modifier.weight(1f), fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "SONUÇ", Modifier.weight(1.8f), fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalDivider()
            satirlar.forEach { satir ->
                val sistem = satir.first
                val oylama = satir.second
                val sonuc = satir.third
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(sistem, Modifier.weight(2.2f), style = MaterialTheme.typography.bodySmall)
                    Text(
                        oylama, Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        sonuc, Modifier.weight(1.8f),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (sonuc == "TAM SIRALAMA") MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (sonuc == "TAM SIRALAMA") FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            Text(
                "Teorik alt sınır: 100 öğeyi hiçbir yöntem yaklaşık 525 sorudan azıyla tam sıralayamaz.",
                Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SistemKarti(karne: SistemKarnesi) {
    Card {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(karne.renk)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    karne.ad,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(karne.ozet, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
            EtiketSatiri("Maliyet", karne.maliyet)
            EtiketSatiri("Sonuç", karne.sonuc)
            Spacer(Modifier.height(6.dp))
            Text(
                karne.neZaman,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EtiketSatiri(etiket: String, deger: String) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text(
            etiket + ": ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(deger, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
