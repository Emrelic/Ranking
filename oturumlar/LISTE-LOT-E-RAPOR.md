# LİSTE LOT E — RAPOR (ranking-f0)

Görev: `oturumlar/LISTE-GENISLETME-PLANI.md` LOT E. Koordinatör: `ranking-71`
(kendini `ranking-0c` diye de tanıtıyordu bir ara). **COMMIT EDİLMEDİ** —
koordinatörün açık isteği üzerine ("toplu alacağım"); tüm değişiklikler
çalışma ağacında bekliyor.

## Rakamlarla özet

| ölçü | değer |
|---|---|
| Görsel/YouTube sütunu eklenen liste | 6 (35, 36, 37, 38, 39, 40) |
| Genişletilen liste | 3 (09: 30→45, 29: 27→40, 31: 35→50) — 37 hem genişledi hem görsel aldı |
| Toplam yeni öğe | 58 (09:+15, 29:+13, 31:+15, 37:+15) |
| Yeni doğrulanmış görsel adresi | 289 (35:23, 36:51, 37:50, 38:52, 39:29, 40:34, +13 yeni heykel, +14 yeni müzik aleti — 31'in eski 35'i zaten vardı) |
| Senkron testi | **10/10 GEÇTİ** (`HazirListelerSenkronTest`, kilitli koşum, `BUILD SUCCESSFUL` 53s) |
| Dört ayak | ① kaynak ✅ ② assets (hash ile doğrulandı) ✅ ③ katalog (`ogeSayisi`+`gorselli`) ✅ ④ README (tablo+özet) ✅ |

## İş 1 — 35-40 numaralı listelere Görsel/YouTube sütunu

Kaynak: `oturumlar/HAZIR-LISTELER-RAPOR.md`'nin açık bıraktığı madde ("Görsel
sütunu yok... süre yetmedi"). YouTube sütunu bu altı liste için anlamlı bir
medya içeriği taşımadığından (müzik/video öğesi değiller) eklenmedi — yalnız
Görsel eklendi. Beş paralel araştırma ajanı kullanıldı (Wikipedia REST API
`page/summary` uç noktası + WebSearch/WebFetch ile Commons doğrulaması),
sonuçlar bu oturum tarafından CSV'lere entegre edildi ve RFC-4180 tırnaklama
elle denetlendi (agent çıktılarında **2 kaçmış virgül bulundu ve düzeltildi**:
29 numaralı listede "Meksika (San Lorenzo, La Venta vb.)", 31 numaralı listede
Tuba'nın "Üflenerek, valflerle" alanı — ikisi de tırnaksız virgül içeriyordu,
sütun kaymasına yol açardı).

| # | liste | görsel türü | kapsam | gorselli bayrağı |
|---|---|---|---|---|
| 35 | Dünya Kupası Turnuvaları | Şampiyon ülke bayrağı (flagcdn.com) | 23/23 | true |
| 36 | Nobel Edebiyat Ödülleri | Yazar portresi (Commons) | 51/51 | true |
| 37 | Güneş Sistemi | Gök cismi fotoğrafı (NASA/Commons) | 50/50 | true |
| 38 | Klasik Besteciler | Besteci portresi (Commons) | 52/52 | true |
| 39 | Yaz Olimpiyatları | Ev sahibi ülke bayrağı (flagcdn.com) | 29/30 | **false** (bkz. alttaki not) |
| 40 | Programlama Dilleri | Tasarımcı portresi (Commons, logo DEĞİL) | 34/50 | **false** (bkz. alttaki not) |

### 🔴 Bilinçli tasarım kararı: `gorselli` bayrağı yalnız %100 kapsamda `true`
Mevcut kütüphanede `gorselli=true` işaretli HER listenin (03, 16, 18, 20, 24,
25, 26, 27, 28, 29, 30, 31) görsel sütunu **istisnasız doludur** — kontrol
ettim (`,-$` deseniyle grep, 0 eşleşme). Bu örtük ama gerçek bir kalite
çizgisi. Bu yüzden:
- **39 (29/30)**: SSCB'nin (1980 Moskova) bugün geçerli bir ISO ülke kodu/
  flagcdn bayrağı yok (dağılmış devlet) — uydurmadım, `-` bıraktım.
  `gorselli=false` bıraktım ki README'nin "946 görselli" sayısı yalan
  söylemesin.
- **40 (34/50)**: 7 tasarımcı kurum/komite (ALGOL, COBOL, PL/I, Haskell,
  Visual Basic, Kotlin, Dart) — kurum LOGOSU aranmadı (görev tanımı "logo
  değil tasarımcı portresi" diyordu). 9 kişi için Commons'ta doğrulanmış
  portre yok (araştırma ajanının gerekçeleri raporun sonunda). 16/50 boş
  olduğu için `gorselli=false` bıraktım.

Bu iki liste için Görsel sütunu VAR ve KULLANIŞLI (uygulama `-` olmayan
hücrelerde görseli zaten gösterir) — yalnız kataloğun "tam görselli liste"
sayacına dahil edilmedi. Koordinatör isterse eşiği gevşetip `true` yapabilir;
ben mevcut %100 hassasiyetini bozmamayı tercih ettim.

## İş 2 — Kısa listeleri büyütme

| # | liste | önce→sonra | yöntem |
|---|---|---|---|
| 09 | Ovalar | 30→45 | 15 gerçek Türkiye ovası (WebSearch doğrulamalı); Görsel sütunu yok (listede hiç olmadı, dokunulmadı) |
| 29 | Heykeller | 27→40 | 13 gerçek/ünlü heykel, hepsi Commons görselli |
| 31 | Müzik Aletleri | 35→50 | 15 gerçek çalgı, hepsi Commons görselli (Tambur için ajanın bulduğu görsel alakasız çıktı — ben ayrıca WebFetch ile `Tambur_in_AKM.jpg` bularak düzelttim) |
| 37 | Güneş Sistemi | 35→50 | 15 gerçek gök cismi (3 asteroit, 4 cüce gezegen adayı, 8 uydu), hepsi görselli |

Ceyhan Ovası **bilerek dışlandı** (Çukurova'nın bir parçası, ayrı ova değil —
araştırma ajanı kaynak gösterdi). Sedna'nın çapı kaynakta belirsiz olduğu
için tek sayı yerine "906-1025" aralığı yazıldı (uydurmamak için).

## Ölçüm — sayılar NASIL doğrulandı
- Görsel boşluk sayıları `Grep ",-$"` (satır sonu deseni) ile ÖLÇÜLDÜ, tahmin
  edilmedi (B11: veri dosyaları grep ile sayılmaz kuralına uyarak yalnız
  "boş mu dolu mu" ikili sayımı için kullanıldı, öğe sayımı için değil).
- Öğe sayıları ve README/katalog tutarlılığı `HazirListelerSenkronTest`
  (RFC-4180 parser tabanlı) ile ÖLÇÜLDÜ: 10/10 geçti.
- Asset↔kaynak birebirliği `Get-FileHash` (MD5) ile 9/9 dosyada doğrulandı.
- README özet cümlesi (öğe/görselli) mevcut GLOBAL değerin (3618/742 —
  diğer lotların o anki commit'lerini içeriyordu) üzerine KENDİ deltamı
  (+58 öğe, +204 görselli) ekleyerek güncellendi → 3676/946. ⚠️ Bu, başka
  bir lot benimle AYNI ANDA özet satırını değiştirdiyse bayatlamış olabilir
  — kapanış koşumunu koordinatörün yapacağını biliyorum, o son sözü söyler.

## Kapsanamayan / açık kalanlar (dürüst liste)
- 40 numaralı listede 16/50 tasarımcı portresi hâlâ eksik (7 kurum + 9
  bulunamayan) — yukarıda gerekçeli.
- 39 numaralı listede SSCB (1980) görselsiz — tarihsel devlet, güvenilir
  bayrak kaynağı yok.
- Tam paket testi (560+ test) AYRICA koşulmadı; yalnız
  `HazirListelerSenkronTest` çalıştırıldı (üretim koduna dokunulmadığı için
  risk yapısal olarak düşük, ama ÖLÇMEDİM).
- 5 araştırma ajanının bulduğu veriler kaynak gösterdi ama BEN kendim
  tek tek tekrar doğrulamadım (istisna: Tambur görseli ve 2 CSV kaçak virgül
  düzeltmesi kendi ölçümüm). Ajan çıktıları rapor gövdesinde ayrı işaretli.

## Gradle kilidi
Bu görev boyunca 2 koşum yapıldı, ikisi de `oturumlar/GRADLE-KURALI.md`
protokolüne (bekle → kilitle → koş → hemen bırak) tam uyularak alındı.
