# Liste Kütüphanesi

Bu klasör, Ranking uygulaması için hazırlanmış **eğitici CSV liste kütüphanesidir**. Her dosya, uygulamaya doğrudan içe aktarılabilecek şekilde biçimlendirilmiş, sıralama/kıyaslama/turnuva çalışmalarında kullanılabilecek gerçek verilere dayalı listeler içerir.

## CSV Biçim Kuralları

- İlk satır **başlık satırıdır**.
- **1. sütun**: No (tam sayı)
- **2. ve 3. sütunlar**: En önemli iki özellik (öğe kartında alt satır olarak görünür)
- **4. sütun**: **Sıralanacak öğenin adı** (padişah, şarkı, ülke vb.)
- **5. sütun ve sonrası**: Ek özellikler (tablo görünümünde gösterilir)
- Kodlama: UTF-8, ayraç: virgül, satır sonu: LF
- Değerler yaygın kabul gören yaklaşık değerlerdir; eğitim amaçlıdır.

### 🔴 MÖ tarihleri — sıralanabilir sütunlarda NEGATİF SAYI

**Sıralanabilir tek değerli tarih sütununda** (Yıl, Kuruluş Yılı, Doğum Yılı,
Kanıt Yılı, Yapım Yılı, Bağımsızlık Yılı…) MÖ tarihleri **negatif sayı** ile
yazılır: `MÖ 340` DEĞİL, **`-340`**.

Sebep ölçüldü (`oturumlar/SAYISAL-SUTUN-SIRALAMA-RAPOR.md`): `CsvReader` her
hücreyi metin olarak saklar. Sütun metin olarak sıralanırsa `'-'` karakteri
rakamlardan küçük olduğu için MÖ tarihleri sayısal sıranın **tam tersine**
dizilir; `MÖ 250` gibi metin değerler ise sayıya hiç çevrilemeyip sıralamanın
sonuna düşer (kronolojik olarak başa gitmeleri gerekirken).

**İstisna — aralık ve serbest metin sütunları:** `Yaşadığı Yıllar`
(`1777-1855`), `Dönem` (`MÖ 3000-MÖ 30`), `Doğuş Dönemi` (`MÖ 1. binyıl`) gibi
sütunlar okuma içindir, sıralama için değildir; bunlarda serbest metin
kullanılabilir ve `MÖ` yazılabilir.

**Kesinliği olmayan değer uydurulmaz:** `MÖ 447-432` (aralık),
`MÖ 1264 civarı`, `MÖ 900 ve öncesi` gibi hücreler tek bir sayıya
indirgenemez — oldukları gibi bırakılır. Bekçi testi bunları bilinen istisna
olarak tanır (`SayisalSutunSiralamaTest`).

## Dosyalar

| # | Dosya | Satır | Sütunlar |
|---|-------|-------|----------|
| 1 | 01_osmanli_padisahlari.csv | 36 | No, Tahta Çıkış, Saltanat Süresi, **Padişah**, Tahttan İniş, Yaşadığı Yıllar, Lakabı/Ünvanı, Dönemin Önemli Olayı, Ölüm Şekli |
| 2 | 02_sebnem_ferah_sarkilari.csv | 85 | No, Albüm, Yıl, **Şarkı**, Tür, Konu, Duygu Tonu, Süre, Söz-Müzik, Sanatçı |
| 3 | 03_ulkeler.csv | 195 | No, Kıta, Nüfus (milyon), **Ülke**, Yüzölçümü (bin km²), GSYH (milyar $), Kişi Başı Gelir ($), Bağımsızlık Yılı, Bayrak Kabul Yılı, Başkent, Para Birimi, Resmi Dil, Görsel 🖼 |
| 4 | 04_denizler.csv | 44 | No, Bağlı Okyanus, Yüzölçümü (bin km²), **Deniz**, Ortalama Derinlik (m), Kıyı Bölgesi, En Derin Nokta (m), Kıyıdaş Ülke Sayısı, Tuzluluk (binde) |
| 5 | 05_daglar.csv | 55 | No, Ülke, Yükseklik (m), **Dağ**, Sıradağ/Bölge, Kıta, Dağ Tipi, İlk Tırmanış Yılı, Kalıcı Kar/Buzul |
| 6 | 06_sehirler.csv | 90 | No, Ülke, Nüfus (milyon), **Şehir**, Kıta, Bilinen Özelliği, Ülkenin Başkenti mi, Öne Çıkan Sektör |
| 7 | 07_goller.csv | 45 | No, Ülke/Bölge, Yüzölçümü (km²), **Göl**, Tür, Maks Derinlik (m), Yükseklik (m), Beslenme Kaynağı |
| 8 | 08_nehirler.csv | 55 | No, Kıta, Uzunluk (km), **Nehir**, Döküldüğü Yer, Geçtiği Ülkeler, Kaynağı, Havza Alanı (bin km²) |
| 9 | 09_ovalar.csv | 65 | No, Bölge, İl, **Ova**, Sulayan Akarsu, Başlıca Ürünler, İklim, Tarım Tipi, Yüzölçümü (km²) |
| 10 | 10_bilim_insanlari.csv | 65 | No, Alan, Yaşadığı Yıllar, **Bilim İnsanı**, Ülke, Önemli Katkısı, Önemli Ödül, Çalıştığı Kurum |
| 11 | 11_ressamlar.csv | 56 | No, Akım, Yaşadığı Yıllar, **Ressam**, Ülke, Ünlü Eseri, Doğum Yeri, Tarz Özelliği |
| 12 | 12_filozoflar.csv | 56 | No, Akım, Yaşadığı Yıllar, **Filozof**, Ülke/Şehir, Önemli Eseri, Dönem, Temel Kavram |
| 13 | 13_elementler.csv | 118 | No (atom numarası), Sembol, Grup, **Element**, Atom Ağırlığı, Oda Sıcaklığındaki Hali, Keşif Yılı, Periyot, Kullanım Alanı, Ad Kökeni |
| 14 | 14_hayvanlar.csv | 65 | No, Sınıf, Takım, **Hayvan**, Anavatan/Yaşam Alanı, Beslenme, Ortalama Ömür (yıl), Bilimsel Adı, Ortalama Ağırlık, Koruma Durumu |
| 15 | 15_yiyecekler.csv | 60 | No, Kalori (100g), Protein (g), **Yiyecek**, Lif (g), Kategori, Karbonhidrat (g), Yağ (g) |
| 16 | 16_avrupa_futbol_kulupleri.csv | 55 | No, Ülke, Kuruluş Yılı, **Kulüp**, Şehir, Şampiyonlar Ligi Kupası, Lig, Stadyum, Lakap, Görsel 🖼 |
| 17 | 17_otomobil_markalari.csv | 50 | No, Ülke, Kuruluş Yılı, **Marka**, Ana Şirket/Grup, Segment, Merkez Şehir, Ünlü Modeli |
| 18 | 18_kuslar.csv | 60 | No, Takım, Yaşam Alanı, **Kuş**, Familya, Kanat Açıklığı (cm), Ağırlık (g), Beslenme, Göçmen mi, Anavatan, Bilimsel Adı, Yumurta Sayısı, Görsel 🖼 |
| 19 | 19_baliklar.csv | 50 | No, Sınıf, Su Tipi, **Balık**, Familya, Ortalama Boy (cm), Ağırlık (kg), Beslenme, Yaşam Bölgesi, Bilimsel Adı, Ortalama Ömür (yıl), Ticari Değeri |
| 20 | 20_bitkiler.csv | 55 | No, Familya, Tip, **Bitki**, Anavatan, Ortalama Boy, Çiçeklenme Mevsimi, Başlıca Kullanım, Ömür, Bilimsel Adı, Yetişme İklimi, Görsel 🖼 |
| 21 | 21_mikroplar_hastaliklar.csv | 65 | No, Mikrop Tipi, Bulaşma Yolu, **Hastalık**, Etken Mikroorganizma, Etkilediği Sistem, Başlıca Belirtiler, Korunma/Tedavi, Keşif/İlk Tanım Yılı, Kuluçka Süresi, Aşı Var mı |
| 22 | 22_imparatorluklar.csv | 52 | No, Kuruluş Yılı, Süre (yıl), **İmparatorluk**, Yıkılış Yılı, Başkent, En Geniş Sınır (milyon km²), Kurucu, Bölge, Hanedan/Yönetim, Din, En Ünlü Hükümdarı |
| 23 | 23_savaslar.csv | 55 | No, Yıl, Taraflar, **Savaş**, Kazanan, Yer, Süre, Sonuç/Önemi, Savaş Türü, Komutanlar |
| 24 | 24_kumandanlar.csv | 50 | No, Yaşadığı Yıllar, Ülke/Devlet, **Kumandan**, Ünlü Zaferi, Askeri Alanı, Önemli Özelliği, Rütbe/Ünvanı, Katıldığı Önemli Savaşlar, Görsel 🖼 |
| 25 | 25_devlet_adamlari.csv | 50 | No, Yaşadığı Yıllar, Ülke, **Devlet Adamı**, Görevi, Dönem, Başlıca İcraatı, Bağlı Olduğu Yönetim/Partisi, En Bilinen İlkesi/Sözü, Görsel 🖼 |
| 26 | 26_filmler.csv | 55 | No, Yıl, Yönetmen, **Film**, Ülke, Tür, Süre (dk), Önemi, IMDb, Başrol, Görsel 🖼 |
| 27 | 27_resimler.csv | 200 | No, Ressam, Yıl, **Tablo**, Akım, Bulunduğu Müze, Teknik, Konusu, İlginç Bilgi, Görsel 🖼 |
| 28 | 28_fotograflar.csv | 60 | No, Fotoğrafçı, Yıl, **Fotoğraf**, Konu/Olay, Önemi, Çekim Yeri, Renk, Görsel 🖼 |
| 29 | 29_heykeller.csv | 60 | No, Heykeltıraş, Yıl, **Heykel**, Ülke/Şehir, Malzeme, Yükseklik (m), Dönem, İlginç Bilgi, Görsel 🖼 |
| 30 | 30_yapilar.csv | 70 | No, Yapım Yılı, Şehir, **Yapı**, Ülke, Mimar, Mimari Üslup, Kullanım Amacı, Yükseklik/Ölçü, UNESCO Mirası, İlginç Bilgi, Görsel 🖼 |
| 31 | 31_muzik_aletleri.csv | 65 | No, Tür, Çalınış Şekli, **Müzik Aleti**, Anavatan/Kültür, Tel/Perde Sayısı, Malzeme, Kullanıldığı Müzik, Ünlü İcracı, Ses Karakteri, Görsel 🖼 |
| 32 | 32_sebnem_ferah_sozleriyle.csv | 80 | No, Sanatçı, Albüm, **Şarkı Adı**, Şarkı Sözleri |
| 33 | 33_sayilar_1_100_test.csv | 100 | No, Grup, Beklenen Sıra, **Sayı**, Basamak — *sıralama sınavı için* |
| 34 | 34_sayilar_1_200_test.csv | 200 | No, Grup, Beklenen Sıra, **Sayı**, Basamak — *İsviçre varyantı kıyası* |
| 35 | 35_dunya_kupasi_turnuvalari.csv | 23 | No, Şampiyon, Yıl, **Turnuva**, Ev Sahibi, Finalist, Final Skoru, Takım Sayısı, Gol Kralı, Kıta, Görsel 🖼 |
| 36 | 36_nobel_edebiyat_odulleri.csv | 51 | No, Ülke, Yıl, **Yazar**, Yazdığı Dil, Öne Çıkan Eseri, Başlıca Türü, Görsel 🖼 |
| 37 | 37_gunes_sistemi.csv | 50 | No, Tür, Çap (km), **Gök Cismi**, Yörüngesinde Olduğu, Keşif Yılı, Bilinen Uydu Sayısı, Güneş'e Ortalama Uzaklık (milyon km), Kâşifi, Görsel 🖼 |
| 38 | 38_klasik_besteciler.csv | 52 | No, Dönem, Yaşadığı Yıllar, **Besteci**, Ülke, Ünlü Eseri, Başlıca Türü, Doğum Yeri, Görsel 🖼 |
| 39 | 39_yaz_olimpiyatlari.csv | 30 | No, Ev Sahibi Ülke, Yıl, **Olimpiyat**, Şehir, Katılan Ülke Sayısı, Madalya Sıralaması Lideri, Kıta, Öne Çıkan Özelliği, Görsel (29/30 — bkz. rapor) |
| 40 | 40_programlama_dilleri.csv | 50 | No, Paradigma, Çıkış Yılı, **Dil**, Tasarımcı, Tipleme, Başlıca Kullanım Alanı, Çalışma Biçimi, Görsel (34/50 — bkz. rapor) |
| 41 | 41_matematik_sabitleri.csv | 40 | No, Alan, Yaklaşık Değer, **Sabit**, Simge, Sayı Türü, Bilinen/Adlandırma Yılı, Adını Aldığı Kişi, Başlıca Kullanım Alanı |
| 42 | 42_unlu_matematikciler.csv | 50 | No, Ülke, Yaşadığı Yıllar, **Matematikçi**, Doğum Yılı, Başlıca Katkısı, Çalışma Alanı, Öne Çıkan Eseri |
| 43 | 43_fizik_yasalari.csv | 42 | No, Alan, Bulunuş Yılı, **Yasa/Denklem**, Bulan, Formül, Ölçek, Günlük Hayattaki Karşılığı |
| 44 | 44_kimyasal_bilesikler.csv | 45 | No, Bileşik Türü, Molekül Ağırlığı (g/mol), **Bileşik**, Formül, Hâli (oda sıcaklığı), Erime Noktası (°C), Başlıca Kullanım Alanı, Tehlike Sınıfı |
| 45 | 45_insan_vucudu.csv | 40 | No, Sistem, Ortalama Ağırlık (g), **Organ/Yapı**, Bulunduğu Bölge, Başlıca Görevi, Hayati mi, Yenilenme Yeteneği |
| 46 | 46_hucre_ve_biyomolekuller.csv | 40 | No, Tür, Keşif/Tanımlanma Yılı, **Yapı**, Bulunduğu Hücre, Başlıca Görevi, Zar Yapısı, Yaklaşık Boyut |
| 47 | 47_unlu_bilimsel_deneyler.csv | 42 | No, Alan, Yıl, **Deney**, Bilim İnsanı, Ne Gösterdi, Ülke, Sonucun Etkisi |
| 48 | 48_matematik_teoremleri.csv | 40 | No, Alan, Kanıt Yılı, **Teorem**, Kanıtlayan, Ne Söyler, Kanıt Zorluğu, Önemi |
| 49 | 49_dunya_dilleri.csv | 31 | No, Dil Ailesi, Ana Dili Konuşan (milyon), **Dil**, Kol, Toplam Konuşan (milyon), Yazı Sistemi, Başlıca Konuşulduğu Ülkeler |
| 50 | 50_psikoloji_akimlari.csv | 34 | No, Öncüsü, Doğuş Dönemi, **Akım**, Temel Kavramı, Yöntemi, Öne Çıkan Eseri, Etkilediği Alan |
| 51 | 51_sosyoloji_kuramcilari.csv | 38 | No, Ülkesi, Yaşadığı Dönem, **Kuramcı**, Başlıca Kuramı, Temel Eseri, Anahtar Kavramı, Etkilediği Alan |
| 52 | 52_turkiye_illeri.csv | 81 | No, Coğrafi Bölge, Plaka Kodu, **İl**, Nüfus (2025), Yüzölçümü (km²), Nüfus Yoğunluğu (kişi/km²), Öne Çıkan Özelliği |
| 53 | 53_antik_uygarliklar.csv | 40 | No, Bölge, Dönem, **Uygarlık**, Merkez Kenti, Yazı Sistemi, Öne Çıkan Katkısı, Sona Erişi |
| 54 | 54_dunya_dinleri.csv | 32 | No, Doğduğu Bölge, Doğuş Dönemi, **Din veya İnanç Sistemi**, Kurucusu ya da Öncüsü, Kutsal Metni, Tahmini İnanan Sayısı, İbadet Yeri, Rakam Kaynağı |
| 55 | 55_ekonomi_kuramcilari.csv | 36 | No, Ülkesi, Yaşadığı Dönem, **İktisatçı**, Ekolü, Temel Eseri, Anahtar Katkısı, Nobel Yılı |
| 56 | 56_unlu_psikoloji_deneyleri.csv | 34 | No, Araştırmacısı, Yılı, **Deney**, Yürütüldüğü Kurum, Temel Bulgusu, Etik Tartışma, Alanı |
| 57 | 57_en_iyi_klasik_muzik_eserleri.csv | 305 | No, Besteci, Dönem, **Eser**, Yıl, Tür, Süre, Ünlü Kayıt/Orkestra, YouTube, YouTube Music Arama |
| 65 | 65_olimpik_spor_dallari.csv | 55 | No, Tür, Olimpiyata Giriş Yılı, **Spor Dalı**, Kategori, Katılım Biçimi, Kazanan Nasıl Belirlenir, Yarışma Ortamı |
| 66 | 66_efsane_sporcular.csv | 55 | No, Branş, Zirve Dönemi, **Sporcu**, Ülke, Öne Çıkan Başarısı, Başlıca Ünvan Sayısı, Stil veya Mevki |
| 67 | 67_bilgisayar_oyunlari.csv | 61 | No, Tür, Çıkış Yılı, **Oyun**, Geliştirici, İlk Platform, Geliştirici Ülkesi, Öne Çıkan Özelliği |
| 68 | 68_tv_dizileri.csv | 64 | No, Ülke, Başlangıç Yılı, **Dizi**, Tür, Sezon Sayısı, Bitiş Yılı, Kanal veya Platform |
| 69 | 69_animasyon_filmleri.csv | 68 | No, Stüdyo, Yıl, **Film**, Ülke, Yönetmen, Teknik, Öne Çıkan Özelliği |
| 70 | 70_teknoloji_sirketleri.csv | 59 | No, Ülke, Kuruluş Yılı, **Şirket**, Kurucular, Ana Faaliyet Alanı, Merkez, Öne Çıkan Ürünü |
| 71 | 71_icatlar_ve_mucitleri.csv | 58 | No, Alan, Yıl, **İcat**, Mucit, Ülke, Kullanım Alanı, Etkisi |
| 72 | 72_uzay_gorevleri.csv | 58 | No, Ajans, Fırlatma Yılı, **Görev**, Ülke, Görev Tipi, Hedef, Öne Çıkan Başarısı |
| 73 | 73_dram_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 74 | 74_komedi_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 75 | 75_korku_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 76 | 76_bilim_kurgu_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 77 | 77_aksiyon_macera_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 78 | 78_romantik_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 79 | 79_savas_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 80 | 80_gerilim_suc_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 81 | 81_animasyon_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 82 | 82_western_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 88 | 88_araba_modelleri.csv | 213 | No, Marka, Üretim Yılları, **Model**, Ülke, Segment, Gövde Tipi, Motor Tipi, Toplam Satış (milyon), Neden Ünlü |
| 108 | 108_turk_yemekleri.csv | 60 | No, Kategori, Bölge, **Yemek**, Pişirme Süresi (dk), Zorluk, Porsiyon, Malzemeler, Yapılışı, Görsel 🖼 |
| 99 | 99_turk_sarkicilari.csv | 85 | No, Tarz, Doğum Yılı, **Şarkıcı**, Doğum Yeri, Ünlü Şarkısı/Albümü, Aktif Dönem, İlginç Bilgi |
| 100 | 100_turk_sinema_sanatcilari.csv | 81 | No, Alan, Doğum Yılı, **Sanatçı**, Doğum Yeri, Öne Çıkan Filmi/Rolü, Aktif Dönem, İlginç Bilgi |
| 101 | 101_turk_ressamlari.csv | 60 | No, Akım, Doğum Yılı, **Ressam**, Doğum Yeri, Öne Çıkan Eseri, Dönem, İlginç Bilgi |
| 102 | 102_turk_yonetmenleri.csv | 74 | No, Tür/Tarz, Doğum Yılı, **Yönetmen**, Doğum Yeri, Öne Çıkan Filmi, Dönem, İlginç Bilgi |
| 103 | 103_turk_bestekarlari.csv | 50 | No, Tür, Doğum Yılı, **Bestekâr**, Doğum Yeri, Ünlü Eseri, Dönem, İlginç Bilgi |
| 104 | 104_turk_futbolculari.csv | 50 | No, Mevki, Doğum Yılı, **Futbolcu**, Doğum Yeri, Kulüpler, Milli Maç Sayısı, İlginç Bilgi |
| 105 | 105_turk_bilim_insanlari.csv | 55 | No, Alan, Doğum Yılı, **Bilim İnsanı**, Doğum Yeri, Öne Çıkan Katkısı/Buluşu, Dönem, İlginç Bilgi |
| 106 | 106_turk_siyasetcileri.csv | 72 | No, Görev, Doğum Yılı, **Siyasetçi**, Doğum Yeri, Parti, Dönem, Künye |
| 107 | 107_turk_devlet_adamlari.csv | 52 | No, Görevi, Yaşadığı Yıllar, **Devlet Adamı**, Doğum Yeri, Öne Çıkan İcraatı, Dönem, İlginç Bilgi |
| 89 | 89_tabancalar.csv | 30 | No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip, Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği |
| 90 | 90_tufekler.csv | 30 | No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip, Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği |
| 91 | 91_tanklar.csv | 30 | No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip, Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği |
| 92 | 92_savas_ucaklari.csv | 50 | No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip, Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği |
| 93 | 93_savas_gemileri.csv | 30 | No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip, Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği |
| 94 | 94_helikopterler.csv | 30 | No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip, Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği |
| 95 | 95_toplar.csv | 30 | No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip, Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği |
| 96 | 96_cicekler.csv | 200 | No, Familya, Çiçeklenme Mevsimi, **Çiçek**, Bilimsel Adı, Anavatan, Renk, Boy (cm), Işık İhtiyacı, Anlamı/Sembolü |
| 97 | 97_agaclar.csv | 100 | No, Familya, Ortalama Ömür (yıl), **Ağaç**, Bilimsel Adı, Anavatan, Maksimum Boy (m), Yaprak Tipi, Kullanım Alanı |
| 98 | 98_sifali_bitkiler.csv | 100 | No, Familya, Kullanılan Kısım, **Bitki**, Bilimsel Adı, Anavatan, Geleneksel Kullanım, Etken Madde, Hazırlanış |
| 83 | 83_festival_filmleri.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 84 | 84_absurd_komedi_filmleri.csv | 51 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 85 | 85_belgeseller.csv | 50 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 86 | 86_muzikal_filmler.csv | 51 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |
| 87 | 87_turk_sinemasi.csv | 51 | No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli |

Toplam **101 liste**, **6461 öğe** — bunların **1151 tanesi görselli** (🖼 işaretli listeler).

## Senkron Kuralı ve Bekçi Testi

Bir listenin **dört** ayrı kaydı vardır ve dördü **tek commit'te** değişir:

1. `liste_kutuphanesi/NN_ad.csv` — kaynak
2. `app/src/main/assets/hazir_listeler/NN_ad.csv` — uygulamaya gömülen birebir kopya
3. `app/src/main/java/com/example/ranking/data/HazirListeler.kt` — katalog kaydı (ad + öğe sayısı)
4. Bu README'nin tablosu ve özet satırı

Bu dördü bir kez ayrıştı ve ortada üç farklı öğe sayısı dolaştı. Artık
`app/src/test/java/com/example/ranking/HazirListelerSenkronTest.kt` dördünü
birbirinden bağımsız okuyup karşılaştırıyor; ayrışma derlemede değil **testte**
patlar:

```
./gradlew :app:testDebugUnitTest --tests "*HazirListelerSenkronTest*"
```

Test ayrıca her CSV'nin parser'dan geçtiğini, boş öğe adı olmadığını, en az
dört sütunlu olduğunu ve beklenmeyen mükerrer öğe adı bulunmadığını denetler.

## Görsel Desteği

🖼 işaretli listelerde son sütun `Görsel` adresidir:
- **Ülkeler ve futbol kulüpleri**: ülke bayrağı (flagcdn.com)
- **Diğerleri**: Wikimedia fotoğrafı (mümkün olduğunca 330px küçük boy/thumbnail adresi kullanılır)

Uygulama bu sütunu otomatik tanır ve öğe kartında resmi gösterir; görsel yüklemek için internet bağlantısı gerekir. Adres yoksa veya `-` ise kart eskisi gibi sadece metinle görünür. `Görsel` sütunu özellik satırı olarak listelenmez.

Not: Veri sütunlarında da `-` görülebilir; "bilinmiyor / uygulanamaz" anlamındadır (örn. bazı dağların İlk Tırmanış Yılı, bazı müzik aletlerinin Tel/Perde Sayısı).

Kalın yazılı sütun (4. sütun) her listede **sıralanacak öğedir**.

## İçe Aktarma

Uygulamada: **Listeler → Yeni Liste → CSV Dosyasından Yükle → dosyayı seç**

Dosyayı seçtikten sonra uygulama başlık satırını okur; 4. sütundaki öğe adları sıralama öğeleri olarak, diğer sütunlar ise öğe özellikleri olarak yüklenir. Ardından istediğiniz sıralama yöntemini (ikili karşılaştırma, İsviçre sistemi, lig, eleme vb.) seçerek çalışmaya başlayabilirsiniz.
