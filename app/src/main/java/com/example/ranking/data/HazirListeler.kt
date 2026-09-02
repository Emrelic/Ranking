package com.example.ranking.data

/**
 * Uygulamaya gömülü hazır liste kütüphanesi.
 * CSV dosyaları app/src/main/assets/hazir_listeler/ altında bulunur.
 * Buradaki katalog, ana menüdeki "Hazır Listeler" ekranında kategorilere
 * göre gruplanmış olarak gösterilir; kullanıcı tek dokunuşla içe aktarır.
 */

data class HazirListe(
    val dosya: String,        // assets/hazir_listeler/ altındaki dosya adı
    val ad: String,           // Kullanıcıya gösterilen ad
    val ogeSayisi: Int,       // Öğe sayısı (bilgi amaçlı)
    val gorselli: Boolean,    // Öğelerde görsel var mı
    val aciklama: String      // Kısa açıklama (kart alt satırı)
)

data class HazirListeKategorisi(
    val ad: String,
    val liste: List<HazirListe>
)

object HazirListeler {

    val kategoriler: List<HazirListeKategorisi> = listOf(
        HazirListeKategorisi(
            "Tarih",
            listOf(
                HazirListe("01_osmanli_padisahlari.csv", "Osmanlı Padişahları", 36, false, "Tahta çıkış ve saltanat süreleriyle 36 padişah"),
                HazirListe("22_imparatorluklar.csv", "İmparatorluklar", 52, false, "Kuruluş, başkent ve sınırlarıyla imparatorluklar"),
                HazirListe("23_savaslar.csv", "Savaşlar", 55, false, "Taraflar ve sonuçlarıyla önemli savaşlar"),
                HazirListe("24_kumandanlar.csv", "Kumandanlar", 50, true, "Ünlü zaferleriyle askeri komutanlar"),
                HazirListe("25_devlet_adamlari.csv", "Devlet Adamları", 50, true, "Görev ve icraatlarıyla devlet adamları"),
                HazirListe("53_antik_uygarliklar.csv", "Antik Uygarlıklar", 40, false, "Merkez, yazı sistemi ve sona erişleriyle uygarlıklar")
            )
        ),
        HazirListeKategorisi(
            // Kalite denetimi 2026-09-02 (SONNET 104.4): 89-95 "Tarih" kategorisinden
            // taşındı — padişah/imparatorluk/savaş gibi tarihsel anlatı listeleriyle
            // aynı rafta durmuyorlardı, silah/araç KATALOĞU niteliğindeler.
            "Askeri Sistemler",
            listOf(
                HazirListe("89_tabancalar.csv", "Tabancalar", 30, false, "Luger'den Canik'e; üretici, kalibre ve tarihsel önemiyle"),
                HazirListe("90_tufekler.csv", "Tüfekler", 30, false, "Mauser'den MPT-76'ya piyade tüfekleri"),
                HazirListe("91_tanklar.csv", "Tanklar ve Zırhlı Araçlar", 30, false, "Mark I'den Altay'a zırhlı araç tarihi"),
                HazirListe("92_savas_ucaklari.csv", "Savaş ve Sivil Uçaklar", 50, false, "Spitfire'dan KAAN'a; avcı, bombardıman, nakliye ve İHA'lar"),
                HazirListe("93_savas_gemileri.csv", "Savaş Gemileri", 30, false, "Dreadnought'tan TCG Anadolu'ya deniz platformları"),
                HazirListe("94_helikopterler.csv", "Helikopterler", 30, false, "İlk seri helikopterden T129 ATAK'a"),
                HazirListe("95_toplar.csv", "Toplar ve Topçu Sistemleri", 30, false, "Şahi Topu'ndan Fırtına'ya topçu tarihi")
            )
        ),
        HazirListeKategorisi(
            "Coğrafya",
            listOf(
                HazirListe("03_ulkeler.csv", "Ülkeler", 195, true, "Bayrak, nüfus, ekonomi ve tarihleriyle ülkeler"),
                HazirListe("04_denizler.csv", "Denizler", 44, false, "Yüzölçümü ve derinlikleriyle denizler"),
                HazirListe("05_daglar.csv", "Dağlar", 55, false, "Yükseklik ve konumlarıyla dağlar"),
                HazirListe("06_sehirler.csv", "Şehirler", 90, false, "Nüfus ve özellikleriyle dünya şehirleri"),
                HazirListe("07_goller.csv", "Göller", 45, false, "Yüzölçümü ve derinlikleriyle göller"),
                HazirListe("08_nehirler.csv", "Nehirler", 55, false, "Uzunluk ve güzergâhlarıyla nehirler"),
                HazirListe("09_ovalar.csv", "Ovalar", 65, false, "Türkiye'nin önemli ovaları"),
                HazirListe("52_turkiye_illeri.csv", "Türkiye İlleri", 81, false, "Plaka, bölge, nüfus ve yüzölçümüyle 81 il")
            )
        ),
        HazirListeKategorisi(
            "Toplum ve İnsan",
            listOf(
                HazirListe("49_dunya_dilleri.csv", "Dünya Dilleri", 31, false, "Konuşan sayısı, dil ailesi ve alfabesiyle diller"),
                HazirListe("50_psikoloji_akimlari.csv", "Psikoloji Akımları", 34, false, "Öncüsü, temel kavramı ve eseriyle akımlar"),
                HazirListe("51_sosyoloji_kuramcilari.csv", "Sosyoloji Kuramcıları", 38, false, "İbn Haldun'dan Castells'e kuram ve kavramlar"),
                HazirListe("54_dunya_dinleri.csv", "Dünya Dinleri", 32, false, "Kurucusu, kutsal metni ve inanan sayısıyla inanç sistemleri"),
                HazirListe("55_ekonomi_kuramcilari.csv", "Ekonomi Kuramcıları", 36, false, "Ekol, temel eser ve Nobel yılıyla iktisatçılar"),
                HazirListe("56_unlu_psikoloji_deneyleri.csv", "Ünlü Psikoloji Deneyleri", 34, false, "Bulgusu ve etik tartışmasıyla klasik deneyler")
            )
        ),
        HazirListeKategorisi(
            "Bilim ve Doğa",
            listOf(
                HazirListe("10_bilim_insanlari.csv", "Bilim İnsanları", 65, false, "Alan ve katkılarıyla bilim insanları"),
                HazirListe("13_elementler.csv", "Elementler", 118, false, "Periyodik tablonun 118 elementi"),
                HazirListe("21_mikroplar_hastaliklar.csv", "Mikroplar ve Hastalıklar", 65, false, "Etken, bulaşma ve belirtileriyle hastalıklar"),
                HazirListe("15_yiyecekler.csv", "Yiyecekler", 60, false, "Kalori, protein ve lif değerleriyle yiyecekler"),
                HazirListe("108_turk_yemekleri.csv", "Türk Yemekleri (Tarifli)", 60, false, "15 kategori, 8 bölge; gramajlı malzeme ve adım adım yapılışıyla"),
                HazirListe("37_gunes_sistemi.csv", "Güneş Sistemi", 50, true, "Çap, keşif yılı ve uzaklıklarıyla gök cisimleri"),
                HazirListe("41_matematik_sabitleri.csv", "Matematik Sabitleri", 40, false, "Değer, tür ve kullanım alanlarıyla ünlü sayılar"),
                HazirListe("42_unlu_matematikciler.csv", "Ünlü Matematikçiler", 50, false, "Thales'ten Tao'ya katkılarıyla matematikçiler"),
                HazirListe("43_fizik_yasalari.csv", "Fizik Yasaları", 42, false, "Formül, bulan ve günlük hayattaki karşılığıyla yasalar"),
                HazirListe("44_kimyasal_bilesikler.csv", "Kimyasal Bileşikler", 45, false, "Formül, molekül ağırlığı ve kullanımıyla bileşikler"),
                HazirListe("45_insan_vucudu.csv", "İnsan Vücudu", 40, false, "Sistem, ağırlık ve görevleriyle organlar"),
                HazirListe("46_hucre_ve_biyomolekuller.csv", "Hücre ve Biyomoleküller", 40, false, "Organeller ve yaşamın yapı taşları"),
                HazirListe("47_unlu_bilimsel_deneyler.csv", "Ünlü Bilimsel Deneyler", 42, false, "Eratosthenes'ten kara delik görüntüsüne deneyler"),
                HazirListe("48_matematik_teoremleri.csv", "Matematik Teoremleri", 40, false, "Kanıt yılı ve zorluğuyla ünlü teoremler"),
                // Sıralama sistemini sınamak için: 1-100 karışık. Büyük sayıyı
                // seçerek oynanır, sonuç 100'den 1'e sıralı çıkmalı.
                HazirListe("33_sayilar_1_100_test.csv", "Sayılar 1-100 (Test)", 100, false, "Sistemi sınamak için karışık 100 sayı"),
                // İki İsviçre varyantını kıyaslamak için: aynı dizilişin
                // simülasyon eşi SiralamaKalitesiKarsilastirmaTest.n200'de
                HazirListe("72_uzay_gorevleri.csv", "Uzay Görevleri", 58, false, "Sputnik'ten Chandrayaan'a ajans, hedef ve başarılarıyla görevler"),
                HazirListe("34_sayilar_1_200_test.csv", "Sayılar 1-200 (Test)", 200, false, "İsviçre varyantlarını kıyaslamak için 200 sayı")
            )
        ),
        HazirListeKategorisi(
            // Kalite denetimi 2026-09-02 (SONNET 104.4): "Bilim ve Doğa"dan ayrıldı
            // — kategori 24 listeye şişmişti (LOT B'nin 3 dev bitki listesi dahil);
            // canlı doğa listeleri kendi rafına taşındı.
            "Doğal Yaşam",
            listOf(
                HazirListe("14_hayvanlar.csv", "Hayvanlar", 65, false, "Sınıf, takım ve yaşam alanlarıyla hayvanlar"),
                HazirListe("18_kuslar.csv", "Kuşlar", 60, true, "Familya, kanat açıklığı ve beslenmeleriyle kuşlar"),
                HazirListe("19_baliklar.csv", "Balıklar", 50, false, "Su tipi, boy ve beslenmeleriyle balıklar"),
                HazirListe("20_bitkiler.csv", "Bitkiler", 55, true, "Familya, tip ve kullanımlarıyla bitkiler"),
                HazirListe("96_cicekler.csv", "Çiçekler", 200, false, "Familya, renk ve anlamlarıyla 200 çiçek"),
                HazirListe("97_agaclar.csv", "Ağaçlar", 100, false, "Familya, ömür ve kullanım alanlarıyla 100 ağaç"),
                HazirListe("98_sifali_bitkiler.csv", "Şifalı Bitkiler", 100, false, "Geleneksel kullanım ve etken maddeleriyle 100 bitki")
            )
        ),
        HazirListeKategorisi(
            "Sanat ve Kültür",
            listOf(
                HazirListe("11_ressamlar.csv", "Ressamlar", 56, false, "Akım ve eserleriyle ressamlar"),
                HazirListe("12_filozoflar.csv", "Filozoflar", 56, false, "Akım ve eserleriyle filozoflar"),
                HazirListe("27_resimler.csv", "Tablolar", 200, true, "Dünyaca ünlü tablolar"),
                HazirListe("28_fotograflar.csv", "Fotoğraflar", 60, true, "Tarihe geçen fotoğraflar"),
                HazirListe("29_heykeller.csv", "Heykeller", 60, true, "Ünlü heykeller ve anıtlar"),
                HazirListe("30_yapilar.csv", "Yapılar", 70, true, "Mimari açıdan önemli yapılar"),
                HazirListe("31_muzik_aletleri.csv", "Müzik Aletleri", 65, true, "Türk ve dünya müzik aletleri"),
                HazirListe("02_sebnem_ferah_sarkilari.csv", "Şebnem Ferah Şarkıları", 85, false, "Albümleriyle Şebnem Ferah şarkıları"),
                HazirListe("32_sebnem_ferah_sozleriyle.csv", "Şebnem Ferah — Sözleriyle", 80, false, "Şarkı sözleri okunabilir 80 şarkı"),
                HazirListe("38_klasik_besteciler.csv", "Klasik Besteciler", 52, true, "Dönem, ülke ve ünlü eserleriyle besteciler"),
                HazirListe("36_nobel_edebiyat_odulleri.csv", "Nobel Edebiyat Ödülleri", 51, true, "1975-2025 arası Nobel Edebiyat ödüllü yazarlar"),
                HazirListe("57_en_iyi_klasik_muzik_eserleri.csv", "En İyi 305 Klasik Müzik Eseri", 305, false, "98 besteciden 305 başyapıt, YouTube Music arama bağlantılı")
            )
        ),
        HazirListeKategorisi(
            // Kalite denetimi 2026-09-02 (SONNET 104.4): "Sanat ve Kültür"den
            // ayrıldı — 18 film/dizi listesiyle kategori aşırı şişmişti (30/101),
            // sinema kendi rafını hak ediyor.
            "Sinema",
            listOf(
                HazirListe("26_filmler.csv", "Filmler", 55, true, "Sinema tarihinin önemli filmleri"),
                HazirListe("83_festival_filmleri.csv", "Festival ve Sanat Sineması", 50, false, "Cannes'dan Berlin'e ödüllü sanat filmleri"),
                HazirListe("84_absurd_komedi_filmleri.csv", "Absürd ve Kara Komedi", 51, false, "Monty Python'dan Yeşilçam'a absürd mizah"),
                HazirListe("85_belgeseller.csv", "Belgeseller", 50, false, "Nanook'tan Kedi'ye belgesel sinema tarihi"),
                HazirListe("86_muzikal_filmler.csv", "Müzikal Filmler", 51, false, "Yağmur Altında'dan La La Land'e müzikaller"),
                HazirListe("87_turk_sinemasi.csv", "Türk Sineması", 51, false, "Susuz Yaz'dan Kuru Otlar Üstüne'ye Türk sineması"),
                HazirListe("68_tv_dizileri.csv", "TV Dizileri", 64, false, "Ülke, yıl ve kanallarıyla dünya ve Türkiye dizileri"),
                HazirListe("69_animasyon_filmleri.csv", "Animasyon Filmleri", 68, false, "Stüdyo, yönetmen ve tekniğiyle animasyon sineması"),
                HazirListe("73_dram_filmleri.csv", "Dram Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 dram filmi"),
                HazirListe("74_komedi_filmleri.csv", "Komedi Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 komedi filmi"),
                HazirListe("75_korku_filmleri.csv", "Korku Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 korku filmi"),
                HazirListe("76_bilim_kurgu_filmleri.csv", "Bilim Kurgu Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 bilim kurgu filmi"),
                HazirListe("77_aksiyon_macera_filmleri.csv", "Aksiyon-Macera Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 aksiyon-macera filmi"),
                HazirListe("78_romantik_filmleri.csv", "Romantik Filmler", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 romantik film"),
                HazirListe("79_savas_filmleri.csv", "Savaş Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 savaş filmi"),
                HazirListe("80_gerilim_suc_filmleri.csv", "Gerilim-Suç Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 gerilim-suç filmi"),
                HazirListe("81_animasyon_filmleri.csv", "Animasyon Filmleri Koleksiyonu", 50, false, "Yönetmen, IMDb ve seslendirmesiyle 50 animasyon filmi"),
                HazirListe("82_western_filmleri.csv", "Western Filmleri", 50, false, "Yönetmen, IMDb ve başrolleriyle 50 western filmi")
            )
        ),
        HazirListeKategorisi(
            "Teknoloji ve Spor",
            listOf(
                HazirListe("17_otomobil_markalari.csv", "Otomobil Markaları", 50, false, "Kuruluş ve grup bilgileriyle markalar"),
                HazirListe("88_araba_modelleri.csv", "Araba Modelleri", 213, false, "Model T'den Togg'a; segment, gövde ve satış rakamlarıyla efsane modeller"),
                HazirListe("16_avrupa_futbol_kulupleri.csv", "Avrupa Futbol Kulüpleri", 55, true, "Kuruluş ve kupalarıyla kulüpler"),
                HazirListe("40_programlama_dilleri.csv", "Programlama Dilleri", 50, false, "Çıkış yılı, tasarımcı ve paradigmalarıyla diller"),
                HazirListe("35_dunya_kupasi_turnuvalari.csv", "Dünya Kupası Turnuvaları", 23, true, "1930-2026 arası bütün Dünya Kupaları"),
                HazirListe("39_yaz_olimpiyatlari.csv", "Yaz Olimpiyatları", 30, false, "1896-2024 arası bütün yaz olimpiyatları"),
                HazirListe("65_olimpik_spor_dallari.csv", "Olimpik Spor Dalları", 55, false, "Olimpiyata giriş yılı ve yarışma biçimleriyle branşlar"),
                HazirListe("66_efsane_sporcular.csv", "Efsane Sporcular", 55, false, "Branş, dönem ve ünvanlarıyla çok branşlı sporcular"),
                HazirListe("67_bilgisayar_oyunlari.csv", "Bilgisayar Oyunları", 61, false, "Çıkış yılı, geliştirici ve platformlarıyla oyunlar"),
                HazirListe("70_teknoloji_sirketleri.csv", "Teknoloji Şirketleri", 59, false, "Kuruluş yılı, kurucu ve ürünleriyle şirketler"),
                HazirListe("71_icatlar_ve_mucitleri.csv", "İcatlar ve Mucitleri", 58, false, "Matbaadan CRISPR'a yıl, mucit ve etkileriyle icatlar")
            )
        ),
        HazirListeKategorisi(
            "Türkiye Panoraması",
            listOf(
                HazirListe("99_turk_sarkicilari.csv", "Türk Şarkıcıları", 85, false, "Tarz, doğum yılı ve ünlü eserleriyle şarkıcılar"),
                HazirListe("100_turk_sinema_sanatcilari.csv", "Türk Sinema Sanatçıları", 81, false, "Alan, doğum yılı ve öne çıkan rolleriyle sinema sanatçıları"),
                HazirListe("101_turk_ressamlari.csv", "Türk Ressamları", 60, false, "Akım, doğum yılı ve öne çıkan eserleriyle ressamlar"),
                HazirListe("102_turk_yonetmenleri.csv", "Türk Yönetmenleri", 74, false, "Tür, doğum yılı ve öne çıkan filmleriyle yönetmenler"),
                HazirListe("103_turk_bestekarlari.csv", "Türk Bestekârları", 50, false, "Klasik, TSM ve THM türlerinden doğum yılı ve ünlü eserleriyle bestekârlar"),
                HazirListe("104_turk_futbolculari.csv", "Türk Futbolcuları", 50, false, "Mevki, doğum yılı ve kulüpleriyle futbolcular"),
                HazirListe("105_turk_bilim_insanlari.csv", "Türk Bilim İnsanları", 55, false, "Alan, doğum yılı ve öne çıkan katkılarıyla bilim insanları"),
                HazirListe("106_turk_siyasetcileri.csv", "Türk Siyasetçileri", 72, false, "Görev, parti ve dönemleriyle siyasetçiler (nesnel künye)"),
                HazirListe("107_turk_devlet_adamlari.csv", "Türk Devlet Adamları (Tarihsel)", 52, false, "Görev, yaşadığı yıllar ve icraatlarıyla tarihsel devlet adamları")
            )
        )
    )

    val toplamListe: Int get() = kategoriler.sumOf { it.liste.size }
    val assetKlasoru = "hazir_listeler"
}
