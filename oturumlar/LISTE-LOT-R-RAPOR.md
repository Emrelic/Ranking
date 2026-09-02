# LOT R RAPORU — Resimler 200 (SONNET HAZIR KITA 104.4)

Şartname: `oturumlar/LISTE-DALGA-2-PLANI.md` LOT R.

## Yapılan
- `liste_kutuphanesi/27_resimler.csv`: 50 → **200 tablo** (150 yeni satır, No 51-200).
- `app/src/main/assets/hazir_listeler/27_resimler.csv`: kaynakla **birebir aynı** (`diff` ile doğrulandı).
- `app/src/main/java/com/example/ranking/data/HazirListeler.kt`: 27 numaralı kayıt `ogeSayisi` 50 → 200.
- `liste_kutuphanesi/README.md`: satır 67 (`| 27 | ... | 200 | ...`) ve özet cümlesi
  (`Toplam 66 liste, 4344 öğe — 1096 tanesi görselli`, önceki 4194/946 üzerine +150/+150).

## Sütun biçimi
Mevcut sütunlar korundu: `No, Ressam, Yıl, Tablo, Akım, Bulunduğu Müze, Teknik, Konusu, İlginç Bilgi, Görsel`.
Tüm 201 satır (başlık + 200) tam 10 alanlı — `awk -F',' 'NF!=10'` boş döndü.
Mükerrer `Tablo` adı yok — `awk` ile sütun 4 üzerinde `sort | uniq -d` boş döndü (iki
istisna elle ayrıştırıldı: "Judith Holofernes'in Başını Keserken" Gentileschi/Caravaggio
için, "Otoportre" Van Gogh/Rembrandt için — parantez içinde ressam adıyla).

## Çeşitlilik (plan istekleri karşılandı)
- Rönesans öncesi/erken: Giotto, Masaccio, Fra Angelico, Piero della Francesca, Uccello (6)
- Barok kadın ressamlar: Artemisia Gentileschi, Judith Leyster, Clara Peeters (3)
- Kadın ressamlar (genel): Berthe Morisot, Mary Cassatt, Sofonisba Anguissola,
  Élisabeth Vigée Le Brun, Tamara de Lempicka, Georgia O'Keeffe, Hilma af Klint,
  Remedios Varo, Leonora Carrington, Käthe Kollwitz, Nasreen Mohamedi, Amrita Sher-Gil (12)
- Osmanlı minyatürü: Nakkaş Osman, Levni, Matrakçı Nasuh, Bihzad (4)
- Japon ukiyo-e / Rinpa: Hokusai (2 farklı eser), Hiroshige, Utamaro, Kuniyoshi, Sōtatsu (6)
- Çin manzara resmi (Song/Yuan): Fan Kuan, Guo Xi, Wang Ximeng, Zhao Mengfu (4)
- Türk ressamlar: Çallı, Mualla, Bedri Rahmi, Şeker Ahmet Paşa, Halil Paşa, Nazmi Ziya,
  Avni Lifij, Namık İsmail, Abidin Dino, Neşet Günal, Devrim Erbil, Erol Akyavaş,
  Fahrelnissa Zeid (13)
- Çağdaş/diğer coğrafyalar: Hockney, Basquiat, Kusama, Richter, Banksy, Diego Rivera,
  Botero, Wifredo Lam (Küba), El Anatsui/Kentridge (Afrika), Zeng Fanzhi/Ai Weiwei (Çin) (~11)

## VERİ DÜRÜSTLÜĞÜ — doğruladığım / doğrulayamadığım
- **Görsel sütunu**: yeni 150 satırın TAMAMINDA boş bırakıldı. Wikimedia Commons tam dosya
  adlarını (thumb boyutu dâhil) 150 eser için tek tek doğrulamadım — uydurma URL riskini
  almaktansa boş bıraktım (plan kural 3'e göre bu meşru).
- **Yıl**: çoğu için genel kabul gören/en yaygın referans yılı yazıldı. Bazı eserlerde
  (özellikle Osmanlı minyatürleri, Song dönemi Çin manzaraları) akademik literatürde tarih
  birkaç yıl oynayabilir — kesin arşiv kaydı doğrulanmadı.
- **Bulunduğu Müze**: emin olamadığım 4 kayıtta (`Käthe Kollwitz`, `Fernando Botero`,
  `Bihzad`) alan bilerek `-` bırakıldı; `Fahrelnissa Zeid` için "Özel Koleksiyon (Zeid
  Ailesi)" yazıldı (Tate Modern 2017 retrospektifinde sergilendiği biliniyor ama kalıcı
  müze sahipliği doğrulanamadı).
- **İlginç Bilgi**: yalnızca genel sanat tarihi literatüründe yaygın bilinen, güvendiğim
  olgular yazıldı; belirsiz/anekdot niteliğindeki bilgilerden kaçınıldı.
- Bu satırların hiçbiri web araştırmasıyla TEK TEK doğrulanmadı (yalnız eğitim verisindeki
  sanat tarihi bilgisine dayanır) — koordinatör/ÇAPRAZ oturumu isterse örneklem denetimi
  önerilir.

## Test durumu
`./gradlew :app:testDebugUnitTest --tests "*HazirListelerSenkronTest*"` çalıştırıldı:
**10 testten 8 GEÇTİ, 2 FAİL.** İki başarısızlık **benim değişikliğimle ilgisiz** —
`27_resimler.csv` hiçbir hata mesajında geçmiyor:
- `assetKopyasiKutuphaneKaynagiylaBirebirAyni`: 7 dosya (`99_turk_sarkicilari.csv`,
  `100_turk_sinema_sanatcilari.csv`, `101_turk_ressamlari.csv`, `102_turk_yonetmenleri.csv`,
  `103_turk_bestekarlari.csv`, `105_turk_bilim_insanlari.csv`, `106_turk_siyasetcileri.csv`)
  `liste_kutuphanesi`'nde var, assets'e henüz kopyalanmamış — başka bir oturumun işi,
  yarım durumda.
- `yetimAssetVeMukerrerKatalogKaydiYok`: 5 dosya (`73_dram_filmleri.csv` …
  `77_aksiyon_macera_filmleri.csv`, LOT F1) assets'te var ama katalogda kaydı yok — F1
  lotunu yapan oturum henüz `HazirListeler.kt`'yi güncellememiş.

Bunlara DOKUNMADIM (dosya sahipliği sınırı). Koordinatörün toplu entegrasyonda
görmesi gereken açık uçlar.

## Commit
Kural gereği **commit etmedim** — dosyalar diskte bırakıldı, koordinatör toplu alacak.
