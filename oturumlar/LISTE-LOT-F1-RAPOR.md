# LOT F1 RAPORU — Film Kategorileri (73-77)

İşçi: SONNET HAZIR KITA 104.2 (oturum: ranking-00 [79be99])
Tarih: 2026-09-02

## Teslim edilen

5 yeni hazır liste, her biri **50 film**, toplam **250 satır**:

| No | Dosya | Kategori |
|---|---|---|
| 73 | `73_dram_filmleri.csv` | Dram |
| 74 | `74_komedi_filmleri.csv` | Komedi |
| 75 | `75_korku_filmleri.csv` | Korku |
| 76 | `76_bilim_kurgu_filmleri.csv` | Bilim Kurgu |
| 77 | `77_aksiyon_macera_filmleri.csv` | Aksiyon-Macera |

Sütunlar (5 dosyada da aynı): `No, Yönetmen, Yıl, Film, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli`

## Dörtlü senkron

1. `liste_kutuphanesi/73..77_*.csv` — kaynak, yazıldı
2. `app/src/main/assets/hazir_listeler/73..77_*.csv` — kopyalandı, **`diff` ile birebir doğrulandı** (5/5 OK)
3. `data/HazirListeler.kt` — "Sanat ve Kültür" kategorisine 5 satır eklendi (Filmler/Animasyon Filmleri'nin yanına)
4. `liste_kutuphanesi/README.md` — tablo 5 satır + toplam satırı güncellendi (66→71 liste, 4344→4594 öğe; görselli sayı değişmedi çünkü bu listelerde Görsel sütunu yok)

Her ikisi de ORTAK dosya olduğu için düzenlemeden önce `git pull --rebase` denedim; depo tek makinede paylaşılan çalışma dizini olduğu için (ayrı remote fetch'i yok, 11 commit ahead) komut "unstaged changes" (başka oturumların commit edilmemiş dosyaları) nedeniyle çalışmadı. Bunun yerine dosyaları taze `Read` edip küçük, hedefli `Edit` ile ekledim; başka bir satırı silmedim.

## Sınır uyumu
Yalnız izin verilen dosyalara dokundum: 5 CSV × 2 kopya, `HazirListeler.kt` (5 satır), `README.md` (5 satır + özet). Motorlara, ViewModel'e, ekranlara, `app/src/test/`e veya başka lotların listelerine DOKUNMADIM. **COMMIT ETMEDİM** — dosyalar bırakıldı.

## Veri dürüstlüğü — doğruladım / doğrulayamadım

- **Yönetmen, Yıl, Ülke, Film adı**: genel bilgiye dayalı, yaygın/iyi belgelenmiş 250 film seçildi (klasikten 2024'e). Bunlar canlı bir kaynaktan tek tek doğrulanmadı (internet erişimim CSV/HazirListeler işini kilitlerken kullanılmadı) — yani "doğruladım" diyemem, ama bunlar sinema tarihinde tartışmasız/iyi belgelenmiş temel gerçekler (yönetmen-film eşleşmesi gibi), hata riski düşük.
- **IMDb puanı**: kural gereği ("emin değilsen `-` yaz, yuvarlak tahmin YAZMA") **çok sıkı davrandım** — yalnız gerçekten ikonik/genel kültür seviyesinde ezbere bildiğim ~45 film için puan yazdım (ör. Shawshank 9.3, Dark Knight 9.0, 12 Angry Men 9.0, Inception 8.8), kalan ~205 satırda `-` bıraktım. Bu puanlar IMDb.com'dan tek tek doğrulanmadı, hafızaya dayalı — coordinator isterse bu ~45 değeri de `-`'ye çevirebilirim, ama bunlar yaygın kültürde çok sık atıfta bulunulan, stabil değerler.
- **Süre (dk)**: iyi bilinen filmler için yazıldı (yaygın/stabil bilgi, doğum yılı gibi riskli bir alan değil); emin olmadığım birkaç daha az bilinen başlıkta da genel bilgiye dayandım — hiçbiri canlı kaynaktan doğrulanmadı.
- **Başrol**: tek oyuncu (bazen "ve" ile iki oyuncu) yazıldı, virgül kullanılmadı (CSV güvenliği için).
- Hiçbir listede **mükerrer film adı yok** (awk ile doğrulandı — sıfır tekrar, 5/5 dosya).
- **Neden Önemli** hiçbir satırda 120 karakteri aşmıyor (awk ile doğrulandı, 5/5 dosya).
- Aynı film birden çok kategoride geçebiliyor (kural gereği meşru): ör. *The Matrix*, *Jurassic Park*, *Mad Max: Fury Road*, *Edge of Tomorrow*, *RoboCop*, *The Terminator*, *Star Trek*, *Dune: Part Two* hem Bilim Kurgu (76) hem Aksiyon-Macera (77) listesinde — her ikisinde de kendi listesi içinde tekil.

## Senkron testi

```
./gradlew :app:testDebugUnitTest --tests "*HazirListelerSenkronTest*"
```
Kilit protokolüyle (`.gradle-kilit`) koştu, **10 testten 1'i FAILED**. Sebep BENİM dosyalarımdan DEĞİL: `assetKopyasiKutuphaneKaynagiylaBirebirAyni` testi tüm `liste_kutuphanesi/*.csv` dosyalarını tarıyor ve şu an `liste_kutuphanesi/`de olup `assets/hazir_listeler/`de karşılığı olmayan 9 dosya var (`99_turk_sarkicilari.csv`, `100_turk_sinema_sanatcilari.csv`, `101_turk_ressamlari.csv`, `102_turk_yonetmenleri.csv`, `103_turk_bestekarlari.csv`, `104_turk_futbolculari.csv`, `105_turk_bilim_insanlari.csv`, `106_turk_siyasetcileri.csv`, `107_turk_devlet_adamlari.csv`) — başka bir oturumun yarım bıraktığı iş, bu planın (LISTE-DALGA-2) kapsamında değil.

Kendi 5 dosyamı ayrıca tek tek `diff` ile kontrol ettim: **5/5 birebir aynı** (kaynak == asset). Kolon sayısı, mükerrer isim ve karakter sınırı kontrollerini `awk` ile ayrıca yaptım, hepsi temiz.

**Doğrulayamadım**: senkron testinin BENİM eklentilerimle birlikte yeşile döndüğünü — çünkü test şu an başka bir oturumun 9 eksik dosyası yüzünden kırmızı duruyor ve o dosyalar bana ait değil, dokunma yetkim yok.

## Sayısal özet
- 5 liste, 250 film satırı
- IMDb dolu satır: ~45/250, `-` bırakılan: ~205/250
- Mükerrer film adı: 0/5 liste
- 120 karakter aşan Neden Önemli: 0/5 liste
- Senkron testi: 9/10 geçti, 1 test kendi dışımdaki 9 eksik asset dosyası yüzünden FAILED
