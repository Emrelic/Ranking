# LİSTE DALGASI 2 — Klasik Müzik 300 · Resimler 200 · Film Kategorileri

Koordinatör: Ranking oturumu (bu depo: `C:\Users\emrem\OneDrive\Belgeler\Projeler\Ranking`,
dal `ileri-tusu-asagida-crash-fix`). Bu dosyayı okuyup KENDİ LOTUNU yap.

⚠️ **DİZİN KONTROLÜ**: Bu görev YALNIZ yukarıdaki Ranking deposu içindir.
Başka bir projede çalışıyorsan (EczAsist vb.) görevi ALMA, koordinatöre yaz.

## 🔴 HERKESE GEÇERLİ KURALLAR

1. **CSV BİÇİMİ**: 1. sütun `No`, 2-3. sütun en önemli iki özellik (kartta
   görünür), **4. sütun sıralanacak öğenin ADI**, 5+ ek özellikler.
   UTF-8, virgül ayraç, LF. Hücrede virgül varsa çift tırnak.
2. **DÖRTLÜ SENKRON — TEK COMMIT** (yoksa `HazirListelerSenkronTest` kırılır):
   `liste_kutuphanesi/NN_ad.csv` + `app/src/main/assets/hazir_listeler/NN_ad.csv`
   (birebir kopya, `diff` ile doğrula) + `data/HazirListeler.kt` kaydı +
   `liste_kutuphanesi/README.md` tablo satırı **ve** dosya sonundaki özet cümlesi.
3. **VERİ DÜRÜSTLÜĞÜ — bu dalganın en önemli kuralı**:
   - Uydurma YOK. Emin olmadığın alanı `-` bırak.
   - Riskli alan sınıfları ölçüldü: **kişi doğum yılları %20'ye varan hata**
     verebiliyor (LOT D ölçümü), **açık uçlu ömürler bayatlıyor** (kişi ölmüş,
     liste yaşıyor gösteriyor). Bu alanlarda ya kaynağa bak ya boş bırak.
   - Raporda "şunu doğruladım, şunu doğrulayamadım" diye AÇIKÇA yaz.
4. **TELİF**: şarkı sözü / şiir / senaryo tam metni KOYMA. Kısa künye bilgisi
   (yıl, yönetmen, tür) serbesttir.
5. **YouTube Music arama bağlantısı** (klasik müzik lotu): video kimliği
   doğrulaman gerekmez — ARAMA URL'i üret:
   `https://music.youtube.com/search?q=<besteci+eser, boşluklar + ile>`
   Bu deterministiktir, uydurma sayılmaz ve her zaman çalışır.
6. **GRADLE**: `oturumlar/GRADLE-KURALI.md` — kilitsiz koşum YOK.
7. **COMMIT ETME**: dosyalarını bırak, koordinatör toplu alacak.
8. **SINIR**: yalnız `liste_kutuphanesi/`, `app/src/main/assets/`,
   `data/HazirListeler.kt`, README. Motorlara/ekranlara DOKUNMA.
9. `HazirListeler.kt` ve `README.md` ORTAK dosyalar — düzenlemeden önce
   `git pull --rebase`, başkasının satırını SİLME.

---

## LOT M — KLASİK MÜZİK 300 (mevcut 57 numaralı listeyi genişlet)

Bugün: 200 eser, 66 besteci, YouTube video kimliği sütunu dolu.
Hedef: **300 esere çıkar** + **YouTube Music Arama** sütunu ekle.

- Yeni 100 eser eklerken **besteci çeşitliliğini artır**: bugün 66 besteci var,
  90+ olsun. Az temsil edilen dönemler öncelikli: Rönesans, Barok öncesi,
  20. yüzyıl (Şostakoviç, Prokofyev, Bartók, Ligeti, Pärt, Glass), Türk
  bestecileri (A. Adnan Saygun, Ulvi Cemal Erkin, Ahmed Adnan Saygun,
  Nevit Kodallı — emin olduklarını yaz), kadın besteciler (Clara Schumann,
  Fanny Mendelssohn, Hildegard von Bingen, Lili Boulanger).
- **Mükerrer eser adı YASAK**: aynı ad birden çok bestecide varsa besteciyle
  ayrıştır — "Requiem (Mozart)" gibi (mevcut listede bu düzeltme yapıldı,
  aynı deseni sürdür).
- Yeni sütun: `YouTube Music Arama` (kural 5'teki biçim). MEVCUT 200 satır için
  de doldur — betikle üret, elle yazma.
- YouTube video kimliği (mevcut sütun) yeni eserlerde doğrulayamıyorsan BOŞ
  bırak; arama bağlantısı zaten çalışır.

## LOT R — RESİMLER 200 (mevcut 27 numaralı listeyi genişlet)

Bugün: 50 tablo. Hedef: **200 tablo**.
- Sütunlar korunur: No, Ressam, Yıl, **Tablo**, Akım, Bulunduğu Müze, Teknik,
  Konusu, İlginç Bilgi, Görsel 🖼
- Çeşitlilik: Rönesans'tan çağdaşa, Batı dışı gelenekler (Osmanlı minyatürü,
  Japon ukiyo-e, Çin manzara resmi), kadın ressamlar (Frida Kahlo, Artemisia
  Gentileschi, Berthe Morisot, Mary Cassatt), Türk ressamlar (Osman Hamdi Bey,
  İbrahim Çallı, Fikret Mualla, Bedri Rahmi Eyüboğlu).
- **Görsel sütunu**: yalnız EMİN olduğun Wikimedia Commons adresini yaz,
  bulamadığını boş bırak. Uydurma URL kesinlikle YOK.
- Mükerrer tablo adı olmasın (aynı ad varsa ressamla ayrıştır).

## LOT F1 / F2 / F3 — FİLM KATEGORİLERİ (yeni listeler, 73'ten devam)

15 kategori, her biri **50 film**, ayrı ayrı liste. Numaralar:
- **F1** (73-77): 73 Dram · 74 Komedi · 75 Korku · 76 Bilim Kurgu · 77 Aksiyon-Macera
- **F2** (78-82): 78 Romantik · 79 Savaş · 80 Gerilim-Suç · 81 Animasyon · 82 Western
- **F3** (83-87): 83 Festival-Sanat Sineması · 84 Absürd Komedi · 85 Belgesel ·
  86 Müzikal · 87 Türk Sineması

Her liste için sütunlar (sabit, hepsinde aynı):
`No, Yönetmen, Yıl, **Film**, Ülke, Alt Tür, Süre (dk), IMDb, Başrol, Neden Önemli`

- `IMDb` puanı emin değilsen `-` yaz — yuvarlak tahmin YAZMA.
- Aynı film birden çok kategoride olabilir (Yıldız Savaşları hem bilim kurgu
  hem macera) — bu meşrudur, ayrı listeler ayrı turnuvalar.
- Bir listenin İÇİNDE mükerrer film adı olmasın.
- `Neden Önemli` sütunu kısa olsun (en fazla 120 karakter) — kart taşmasın.

## LOT A — ARABA MODELLERİ 200 (yeni liste, numara 88)

`88_araba_modelleri.csv` — en çok bilinen / sevilen / satılan 200 otomobil MODELİ
(marka listesi 17 numarada zaten var, bu MODEL listesi).

Sütunlar: `No, Marka, Üretim Yılları, **Model**, Ülke, Segment, Gövde Tipi,
Motor Tipi, Toplam Satış (milyon), Neden Ünlü`

- Çeşitlilik: efsane modeller (VW Beetle, Ford Model T, Mini, Fiat 500),
  en çok satanlar (Toyota Corolla, Ford F-150, VW Golf), Türkiye'de sevilenler
  (Tofaş Şahin/Doğan, Renault 12, Anadol), spor/klasik (Porsche 911, Mustang,
  Ferrari 250 GTO), modern elektrikliler (Tesla Model 3, BYD), SUV'lar.
- `Toplam Satış (milyon)`: yalnız EMİN olduğun rakamı yaz (Corolla ~50, Golf ~35,
  Beetle ~21 gibi bilinenler); emin değilsen `-`. Bu sütun turnuvanın sayısal
  kıyas ölçütü olacak, uydurma rakam listeyi bozar.
- `Üretim Yılları` biçimi: `1966-` (hâlâ üretimde) ya da `1938-2003`.
  ⚠️ Açık uçlu kayıtlar BAYATLAR — üretimi bitmiş modeli "hâlâ üretimde"
  göstermemeye dikkat et.
- Mükerrer model adı olmasın; aynı ad farklı markadaysa markayla ayrıştır.

## LOT S — SİLAHLAR (yeni listeler, 89-95)

7 liste: 89 Tabancalar (50) · 90 Tüfekler (50) · 91 Tanklar (50) ·
92 Savaş Uçakları (100) · 93 Savaş Gemileri (50) · 94 Helikopterler (30) ·
95 Toplar ve Obüsler (30)

Sütunlar: `No, Ülke, Hizmete Giriş, **Model**, Üretici, Sınıf/Tip,
Kalibre veya Ana Silah, Üretim Adedi, Öne Çıkan Özelliği`

- Tarihsel derinlik: II. Dünya Savaşı klasiklerinden (Mauser, T-34, Spitfire,
  Bismarck) bugüne (F-35, Leopard 2, Altay, Bayraktar TB2, MİLGEM).
- Türk sistemleri ayrıca temsil edilsin (Altay, Kirpi, Atmaca, Hürkuş, TB2).
- `Üretim Adedi` sayısal kıyas sütunu — emin değilsen `-`.
- ⚠️ Bu liste EĞİTİM/KIYAS amaçlıdır: teknik künye (yıl, üretici, kalibre)
  yazılır; kullanım talimatı, yapım tarifi, etkinlik/öldürücülük övgüsü YAZILMAZ.

## LOT B — BİTKİ DÜNYASI (89'dan sonraki numaralar: 96-98)

96 Çiçekler (200) · 97 Ağaçlar (100) · 98 Şifalı Bitkiler (100)
- 96 sütunlar: `No, Familya, Çiçeklenme Mevsimi, **Çiçek**, Bilimsel Adı,
  Anavatan, Renk, Boy (cm), Işık İhtiyacı, Anlamı/Sembolü`
- 97 sütunlar: `No, Familya, Ortalama Ömür (yıl), **Ağaç**, Bilimsel Adı,
  Anavatan, Maksimum Boy (m), Yaprak Tipi, Kullanım Alanı`
- 98 sütunlar: `No, Familya, Kullanılan Kısım, **Bitki**, Bilimsel Adı,
  Anavatan, Geleneksel Kullanım, Etken Madde, Hazırlanış`
- ⚠️ 98'de TIBBİ TAVSİYE YOK: "geleneksel olarak şu amaçla kullanılır" biçimi
  kullanılır, doz/tedavi önerisi yazılmaz.
- Mevcut 20_bitkiler.csv (55 öğe) DURUYOR; bu üç liste onun yanına gelir.

## LOT T — TÜRKİYE PANORAMASI (yeni listeler, 99-107)

9 liste, her biri 100 öğe (bulunamıyorsa 50'nin altına düşme, raporda yaz):
99 Türk Şarkıcıları · 100 Türk Sinema Sanatçıları · 101 Türk Ressamları ·
102 Türk Yönetmenleri · 103 Türk Bestekârları (klasik + TSM/THM) ·
104 Türk Futbolcuları · 105 Türk Bilim İnsanları ·
106 Türk Siyasetçileri · 107 Türk Devlet Adamları (tarihsel)

Ortak sütun deseni: `No, Alan/Tür, Yaşadığı Yıllar veya Doğum Yılı, **Ad**,
Doğum Yeri, Öne Çıkan Eseri/Başarısı, Dönem, İlginç Bilgi`
(alan başına uyarlanabilir: futbolcuda "Kulüpler, Milli Maç"; şarkıcıda
"Tarz, Ünlü Şarkısı"; siyasetçide "Görev, Parti")

🔴 BU LOTTA EN YÜKSEK RİSK — KİŞİ TARİHLERİ:
- Bu gece ölçüldü: kişi doğum yılı sütunlarında %20'ye varan hata çıkabiliyor
  ve AÇIK UÇLU ömürler (`1929-`) bayatlıyor (kişi ölmüş, liste yaşıyor
  gösteriyor — üç vaka bulundu: Watson, Habermas, Lucas).
- Kural: yaşayan kişide `1955-` yazacaksan EMİN OL; emin değilsen yalnız
  doğum yılını ayrı sütunda ver ya da `-` bırak.
- 106/107 canlı siyaset içerir: NİTELEME YAPMA. Yalnız künye (görev, dönem,
  parti) yazılır; "en başarılı", "en kötü" gibi değer yargısı LİSTEYE
  GİRMEZ — sıralamayı zaten kullanıcı turnuvada kendi yapacak.


## LOT Y — TÜRK YEMEKLERİ + TARİFLER (yeni liste, numara 108)

`108_turk_yemekleri.csv` — 150 Türk yemeği, TARİFLİ.

Sütunlar: `No, Kategori, Bölge, **Yemek**, Pişirme Süresi (dk), Zorluk,
Porsiyon, Malzemeler, Yapılışı, Görsel 🖼`

- `Malzemeler`: gramajlı, noktalı virgülle ayrılmış tek hücre. Örnek:
  "500 g kıyma; 2 su bardağı bulgur; 1 adet soğan; 2 yemek kaşığı salça;
  1 tatlı kaşığı tuz". Hücrede virgül varsa CSV çift tırnağı ŞART.
- `Yapılışı`: adım adım, 400-900 karakter arası tek hücre. Bu sütun uzun
  olacağı için içerik bekçisinin uzun-hücre kuralına takılır — RAPORUNDA
  belirt, koordinatör muafiyet ekleyecek (şarkı sözü listelerinde olduğu gibi).
- Kategori örnekleri: Çorba, Kebap, Sulu Yemek, Zeytinyağlı, Pilav, Börek,
  Tatlı, Meze, Kahvaltılık, Deniz Ürünü, Hamur İşi.
- Bölge dağılımı önemli: Güneydoğu, Ege, Karadeniz, İç Anadolu, Akdeniz,
  Marmara, Doğu Anadolu — her bölgeden en az 15 yemek.
- `Görsel 🖼`: yalnız EMİN olduğun Wikimedia Commons adresi; bulamadığını
  BOŞ bırak (uydurma URL kesinlikle yok).
- ⚠️ TELİF: tarifler KENDİ CÜMLELERİNLE yazılacak; bir yemek kitabından ya da
  siteden kopyalanmayacak. Yemek tarifleri olgu bilgisidir, ifade biçimi
  telifli olabilir — malzeme listesi + kendi anlatımın güvenli yoldur.


---

## TESLİM
Her lot: `oturumlar/LISTE-LOT-<M|R|F1|F2|F3>-RAPOR.md` — kaç liste/öğe, hangi
alanlar doğrulandı, hangileri doğrulanamadı (açık beyan), senkron testi sonucu.
Koordinatöre tek satır mesaj. Commit ETME.
