# LOT B RAPORU — Bitki Dünyası 96-98 (SONNET HAZIR KITA 104.4)

Şartname: koordinatörün mesajı (LOT R sonrası verilen görev).

## Yapılan
- `liste_kutuphanesi/96_cicekler.csv` — **200 çiçek** (yeni liste)
  Sütunlar: `No, Familya, Çiçeklenme Mevsimi, Çiçek, Bilimsel Adı, Anavatan, Renk, Boy (cm), Işık İhtiyacı, Anlamı/Sembolü`
- `liste_kutuphanesi/97_agaclar.csv` — **100 ağaç** (yeni liste)
  Sütunlar: `No, Familya, Ortalama Ömür (yıl), Ağaç, Bilimsel Adı, Anavatan, Maksimum Boy (m), Yaprak Tipi, Kullanım Alanı`
- `liste_kutuphanesi/98_sifali_bitkiler.csv` — **100 şifalı bitki** (yeni liste)
  Sütunlar: `No, Familya, Kullanılan Kısım, Bitki, Bilimsel Adı, Anavatan, Geleneksel Kullanım, Etken Madde, Hazırlanış`
- Üç dosyanın `app/src/main/assets/hazir_listeler/` kopyaları — birebir aynı (`diff` ile doğrulandı).
- `HazirListeler.kt`: 3 yeni kayıt "Bilim ve Doğa" kategorisine, mevcut `20_bitkiler.csv`
  (55 öğe, DOKUNULMADI) satırının hemen altına eklendi.
- `README.md`: 3 yeni tablo satırı (96/97/98) + özet cümlesi. Özet cümleyi ELLE
  toplamadım — katalogdan (`HazirListeler.kt`) `grep`+`awk` ile gerçek zamanlı hesapladım
  (koordinatörün uyarısı üzerine): **96 liste, 6113 öğe, 1096 görselli** (bu üç yeni liste
  görselsiz olduğu için görselli sayısı değişmedi).

## Biçim doğrulama (script ile, elle değil)
Her üç dosyada da: `awk -F',' 'NF!=<beklenen>'` → boş (tüm satırlar doğru sütun sayısında),
4. sütunda (`Çiçek`/`Ağaç`/`Bitki`) `sort | uniq -d` → boş (mükerrer yok), 5. sütunda
(Bilimsel Adı) da mükerrer yok.

## 🔴 98_sifali_bitkiler.csv — TIBBİ TAVSİYE SINIRI
Talimat: doz, tedavi önerisi, "iyileştirir" ifadesi YOK; yalnızca "geleneksel olarak ...
kullanılmıştır/sayılmıştır/bilinir" biçiminde tarihsel/kültürel atıf.
- Tüm 100 satır bu kalıpla yazıldı (geçmiş zaman + "geleneksel" vurgusu, emir kipi yok).
- `grep -in` ile dosya genelinde "doz", "tedavi", "iyileş", "tavsiye" taraması yapıldı →
  **sıfır eşleşme**.
- Bilinçli olarak DIŞLANAN riskli bitkiler: haşhaş/afyon (kontrollü madde), ökseotu ve
  cehri/sinameki (toksik/laksatif, yanlış kullanımda zarar riski), sedef otu (yüksek
  dozda toksik) — bunlar listeye alınmadı.
- "Hazırlanış" sütunu yalnız geleneksel yöntemi tanımlar (demleme/kaynatma/yağda
  bekletme), miktar/süre/doz VERMEZ.

## VERİ DÜRÜSTLÜĞÜ — doğruladığım / doğrulayamadığım
- Bilimsel adlar (Latince binom) yaygın bilinen, eğitim kaynaklarında standart kabul
  gören türler seçilerek yazıldı; emin olmadığım tekil isimlerden kaçındım (ör. riskli
  aile atıflarını düzelttim: Tectona modern sınıflandırmada Lamiaceae, Aesculus/Acer
  Sapindaceae, Adansonia/Theobroma/Hibiscus Malvaceae — ilk taslakta bazı familya adları
  yanlıştı, yazmadan önce düzelttim).
- 2 alanda ("Ortalama Ömür" — Baobab ve Abanoz) emin olmadığım için `-` bıraktım.
- Web araştırmasıyla TEK TEK doğrulama yapmadım (eğitim verisindeki botanik/tarihsel
  bilgiye dayanır) — ÇAPRAZ oturumu isterse örneklem denetimi önerilir (özellikle Latince
  adlar ve familya eşleşmeleri).

## ⚠️ Yan bulgu — bana ait değil
`HazirListelerSenkronTest` çalıştırıldığında (bkz. aşağı) **benim dosyalarımla ilgisiz**
bir hata çıktı: `09_ovalar.csv` kaynak (7432 bayt) ile assets kopyası (5096 bayt) farklı —
başka bir oturum bu dosyayı liste_kutuphanesi'nde güncelleyip assets'e kopyalamamış
görünüyor. Dokunmadım (dosya sahipliği sınırı), koordinatöre bildiriyorum.

## Test durumu (🔴 gradle kilidi ile ilgili not aşağıda)
`./gradlew :app:testDebugUnitTest --tests "*HazirListelerSenkronTest*"`:
İlk koşum yanıltıcı biçimde tamamı UP-TO-DATE döndü (gerçek yeniden çalıştırma OLMADI —
gradle CSV/README dosyalarını task input olarak izlemiyor). Bunu fark edip
`--rerun-tasks` ile ZORLA yeniden çalıştırdım: **10 testten 9 GEÇTİ, 1 FAIL**
(yukarıdaki `09_ovalar.csv` — benimle ilgisiz).

## 🔴 Aksaklık — Gradle kilit protokolü
`oturumlar/GRADLE-KURALI.md`'yi LOT B'ye kadar bilmiyordum; hem LOT R'de hem LOT B
başında kilitsiz koştum. LOT B'deki kilitsiz koşumu fark eder etmez ANINDA iptal ettim
(`TaskStop`), sonucunu kullanmadım. Sonraki iki koşumu (ilk deneme + `--rerun-tasks`)
doğru protokolle (`mkdir .gradle-kilit` + `sahip.txt` + iş bitince `rm -rf`) yaptım.
Koordinatöre anında bildirdim, kendisi de "zarar görünmüyor" dedi.

## Commit
Kural gereği **commit etmedim** — dosyalar diskte bırakıldı, koordinatör toplu alacak.
