package com.example.ranking.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Turnuva sonucunu WhatsApp/Instagram'da paylaşılabilir bir PNG karta çevirir.
 *
 * BİLİNÇLİ TERCİH: Compose içeriğini (ComposeView + drawToBitmap) yakalamak
 * yerine doğrudan android.graphics.Canvas'a elle çiziyoruz. Sebep: ComposeView
 * yakalama, ölçüm/composition zamanlamasına bağlı ve ekran boyutuna göre
 * değişken; kaçış dizisi gibi küçük bir hata bile RankingScreen.kt'de olduğu
 * gibi TÜM filoyu bloke edebiliyor. Canvas çizimi state'siz, deterministik ve
 * JVM biriminde bile test edilebilir (Android çerçevesi mock'lanırsa).
 *
 * ⚠️ CİHAZDA DENENMEDİ — bu oturum yalnızca JVM birim testi koşturabiliyor,
 * gerçek bir Android cihaz/emülatörde paylaşım akışı (FileProvider + Intent
 * chooser) manuel olarak doğrulanmadı. bkz. oturumlar/SONUC-KARTI-RAPOR.md.
 */
object SonucKartiUretici {

    data class SonucSatiri(val sira: Int, val ad: String, val altBilgi: String? = null)

    data class SonucKartiVerisi(
        val listeAdi: String,
        val yontemBasligi: String,
        val satirlar: List<SonucSatiri>,
        val toplamOge: Int,
        val toplamOy: Int,
        val uygulamaAdi: String
    )

    private const val GENISLIK = 1080
    private const val KENAR_BOSLUGU = 64f
    private const val MAKS_SATIR = 10

    /** Kartı oluşturup sistem paylaşım seçicisini (chooser) açar. */
    fun paylas(context: Context, veri: SonucKartiVerisi) {
        val bitmap = kartCiz(veri)
        val uri = cacheYeDosyaYaz(context, bitmap) ?: return
        val paylasimNiyeti = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val secici = Intent.createChooser(paylasimNiyeti, null).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(secici)
    }

    /** Yalnızca çizim — test edilebilirlik için `paylas`'tan ayrı tutuldu. */
    fun kartCiz(veri: SonucKartiVerisi): Bitmap {
        val gosterilecekSatirlar = veri.satirlar.take(MAKS_SATIR)
        val fazlaOgeSayisi = veri.satirlar.size - gosterilecekSatirlar.size

        val baslikBoyu = 56f
        val altBaslikBoyu = 34f
        val satirBoyu = 40f
        val altSatirBoyu = 26f
        val altBilgiBoyu = 30f
        val markaBoyu = 24f

        val satirYuksekligi = 72f
        var yukseklik = KENAR_BOSLUGU * 2 +
            baslikBoyu + 16f +
            altBaslikBoyu + 40f +
            (gosterilecekSatirlar.size * satirYuksekligi) +
            (if (fazlaOgeSayisi > 0) satirYuksekligi else 0f) +
            48f + altBilgiBoyu +
            48f + markaBoyu
        if (yukseklik < 600f) yukseklik = 600f

        val bitmap = Bitmap.createBitmap(GENISLIK, yukseklik.toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val baslikPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B1B1F")
            textSize = baslikBoyu
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val altBaslikPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6750A4")
            textSize = altBaslikBoyu
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val siraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6750A4")
            textSize = satirBoyu
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val adPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B1B1F")
            textSize = satirBoyu
            typeface = Typeface.DEFAULT
        }
        val altSatirPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#79747E")
            textSize = altSatirBoyu
        }
        val fazlaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#79747E")
            textSize = satirBoyu
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val altBilgiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#49454F")
            textSize = altBilgiBoyu
        }
        val markaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B0AAB8")
            textSize = markaBoyu
            textAlign = Paint.Align.RIGHT
        }
        val cizgiPaint = Paint().apply {
            color = Color.parseColor("#E7E0EC")
            strokeWidth = 2f
        }

        var y = KENAR_BOSLUGU + baslikBoyu
        canvas.drawText(kisalt(veri.listeAdi, baslikPaint, GENISLIK - 2 * KENAR_BOSLUGU), KENAR_BOSLUGU, y, baslikPaint)

        y += altBaslikBoyu + 16f
        canvas.drawText(veri.yontemBasligi, KENAR_BOSLUGU, y, altBaslikPaint)

        y += 24f
        canvas.drawLine(KENAR_BOSLUGU, y, GENISLIK - KENAR_BOSLUGU, y, cizgiPaint)
        y += 40f

        val siraSutunGenisligi = 90f
        val adSutunSol = KENAR_BOSLUGU + siraSutunGenisligi

        gosterilecekSatirlar.forEach { satir ->
            canvas.drawText("${satir.sira}.", KENAR_BOSLUGU, y, siraPaint)
            val maksAdGenisligi = GENISLIK - adSutunSol - KENAR_BOSLUGU
            canvas.drawText(kisalt(satir.ad, adPaint, maksAdGenisligi), adSutunSol, y, adPaint)
            if (!satir.altBilgi.isNullOrBlank()) {
                y += altSatirBoyu + 4f
                canvas.drawText(kisalt(satir.altBilgi, altSatirPaint, maksAdGenisligi), adSutunSol, y, altSatirPaint)
                y += satirYuksekligi - altSatirBoyu - 4f
            } else {
                y += satirYuksekligi
            }
        }

        if (fazlaOgeSayisi > 0) {
            canvas.drawText("ve $fazlaOgeSayisi öğe daha", adSutunSol, y, fazlaPaint)
            y += satirYuksekligi
        }

        y += 8f
        canvas.drawLine(KENAR_BOSLUGU, y, GENISLIK - KENAR_BOSLUGU, y, cizgiPaint)
        y += 48f

        val tarih = SimpleDateFormat("d MMMM yyyy", Locale("tr", "TR")).format(Date())
        val altBilgiMetni = if (veri.toplamOy > 0) {
            "${veri.toplamOge} öğe • ${veri.toplamOy} oy • $tarih"
        } else {
            "${veri.toplamOge} öğe • $tarih"
        }
        canvas.drawText(altBilgiMetni, KENAR_BOSLUGU, y, altBilgiPaint)

        y += 48f
        canvas.drawText(veri.uygulamaAdi, GENISLIK - KENAR_BOSLUGU, y, markaPaint)

        return bitmap
    }

    /** Paint genişliğine göre metni kısaltıp "…" ekler; sığıyorsa dokunmaz. */
    private fun kisalt(metin: String, paint: Paint, maksGenislik: Float): String {
        if (paint.measureText(metin) <= maksGenislik) return metin
        var sonuc = metin
        while (sonuc.isNotEmpty() && paint.measureText("$sonuc…") > maksGenislik) {
            sonuc = sonuc.dropLast(1)
        }
        return "$sonuc…"
    }

    /** Bitmap'i cache/paylasim altına PNG yazar, FileProvider URI'si döner. */
    private fun cacheYeDosyaYaz(context: Context, bitmap: Bitmap): android.net.Uri? {
        return try {
            val klasor = File(context.cacheDir, "paylasim").apply { mkdirs() }
            val dosya = File(klasor, "sonuc_karti.png")
            FileOutputStream(dosya).use { akis ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, akis)
            }
            // Authority manifest'teki "${applicationId}.fileprovider" ile BİREBİR
            // aynı olmalı; applicationId değişse bile eşleşmesi için sabit metin
            // yerine çalışma anındaki packageName kullanılıyor.
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", dosya)
        } catch (e: Exception) {
            null
        }
    }
}
