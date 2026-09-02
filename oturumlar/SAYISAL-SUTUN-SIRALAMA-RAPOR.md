# SAYISAL SÜTUN — SAKLAMA VE SIRALAMA ÖLÇÜMÜ — RAPOR

**İşçi:** OPUS HAZIR KITA 102 (`ranking-8e`) · **Görevi veren:** koordinatör `ranking-71`
**Test:** `app/src/test/java/com/example/ranking/SayisalSutunSiralamaTest.kt` — **8 test, 8'i geçti**
(kilit altında 05:48:53 → 05:51:37, `BUILD SUCCESSFUL in 2m 38s`)
**Ana koda DOKUNULMADI.** `CsvReader.kt`, `ListViewScreen.kt`, `RankingRepository.kt`,
`SongListViewModel.kt` yalnız OKUNDU.

---

## ÖZET — üç sorunun cevabı

| Soru | Cevap |
|---|---|
| (a) `CsvReader` negatif sayıyı nasıl saklıyor? | **METİN olarak.** `-624` → JSON'da `"-624"` |
| (b) Liste görünümü sayısal sütunu metin olarak mı sıralıyor? | **Hiç sıralamıyor — sütuna göre sıralama özelliği YOK** |
| (c) Kullanıcı MÖ tarihli listede ne görür? | **Bugün doğru sırayı** (CSV sırası). Sütun sıralaması eklendiği gün METİN sıralaması yapılırsa **tam tersini** |

**Yani bu canlı bir kusur değil, gizli bir mayın.** Rapor bunu olduğundan
büyük göstermiyor: bugün kullanıcı yanlış bir şey görmüyor.

---

## (a) csvData'da TİP KORUNMUYOR

`CsvReader.mapRowToSong` (`CsvReader.kt:165-175`) her hücreyi şöyle yazıyor:

```kotlin
val json = JSONObject()
for (i in headers.indices) {
    if (i < parts.size && headers[i].isNotBlank()) {
        json.put(headers[i], parts[i])   // parts[i] : String
    }
}
```

`parts[i]` bir `String` olduğu için **JSON'daki her değer metindir**; sayısal
tip hiç oluşmaz. Ölçüldü: `-624` girdisi JSON metninde `"-624"` (tırnaklı)
olarak geçiyor (`csvData_herHucreyiMETIN_olarakSakliyor_belgelenmisDavranis`).

**Tip kaybı tamamen geri döndürülemez değil:** `org.json` sayısal görünen bir
metni istendiğinde zorluyor — `json.getInt("Yıl")` `-624` döndürüyor. Yani
okuyan taraf sayısal okumayı BİLEREK isterse alabiliyor; sorun okuyan tarafın
`optString` kullanıp metin karşılaştırması yapması.

Yan ölçümler:
* Ondalık basamak ve çok küçük sayılar bozulmadan taşınıyor (`23.14069263`,
  `0.00000001` — bilimsel gösterime çevrilmiyor).
* Kütüphanenin "bilinmiyor" işareti `-`, `toDoubleOrNull()` ile `null` dönüyor
  ve uygulamadaki desen (`ListViewScreen.extractPointsFromCsvLocal`) bunu
  `?: 0.0` ile **0 sayıyor**. Sonuç: *"bilinmiyor"* ile *"sıfır"* aynı değere
  düşüyor. Negatif değer içeren bir sütunda (örn. erime noktası) bu, bilinmeyen
  öğeyi eksi değerlilerin ÜSTÜNE çıkarır.

## (b) SÜTUNA GÖRE SIRALAMA ÖZELLİĞİ YOK

Kaynak okuması (02.09.2026):

| Yer | Davranış |
|---|---|
| `ListViewScreen` kart sekmesi | `itemsIndexed(songs)` — songs ne sırada gelirse |
| `ListViewScreen` tablo sekmesi | `FullScreenTableDisplay(allSongs = songs)` — başlığa tıklanabilir sıralama **yok** |
| `SongListViewModel._songs` | Depodan geldiği gibi tutuluyor, sıralanmıyor |
| `extractPointsFromCsvLocal` | Yalnız `Puan/Point/Score/Skor` adlı sütunu arıyor; **genel sütun sıralaması değil** |

Yani kullanıcının bir sütuna dokunup listeyi ona göre sıralayabileceği bir yol
yok. Öğeler CSV'deki (`No` sütunu) sırasında görünüyor — bu kilitlendi
(`listeGorunumu_ogeSirasiCsvSirasiniKoruyor`).

## (c) 🔴 ASIL ÖLÇÜM — sıralama eklendiği gün ne olur

`42_unlu_matematikciler` `Doğum Yılı` sütunu, aynı veriyle iki ayrı biçimde
sıralandı:

```
metin sıralı ilk 6 : [Apollonius, Arşimet, Öklid, Eudoxus, Pythagoras, Thales]
sayısal sıralı ilk 6: [Thales, Pythagoras, Eudoxus, Öklid, Arşimet, Apollonius]
```

**Metin sıralaması, sayısal sıralamanın TAM TERSİNİ veriyor.** Sebep: `'-'`
karakteri rakamlardan küçük olduğu için bütün MÖ tarihleri pozitiflerin önüne
düşüyor, ve kendi aralarında `"-262" < "-287" < "-325" < "-408" < "-570" <
"-624"` diye karakter karakter sıralandıkları için en eski matematikçi en sona
gidiyor. Kullanıcı "en eskiden en yeniye" beklerken **en yeniden en eskiye**
görür.

### İkinci tuzak: sayıya çevrilemeyen değerler

`43_fizik_yasalari` `Bulunuş Yılı` sütununda `MÖ 250` gibi metin değerler var
(ölçüldü: bu sütunda sayıya çevrilemeyen tek değer `MÖ 250`). Sayısal sıralama
`toDoubleOrNull() ?: Double.MAX_VALUE` kalıbıyla yazılırsa bu satır **en sona**
düşer — oysa kronolojik olarak **en başa** gitmesi gerekir. Ters yönde
(`?: Double.MIN_VALUE`) yazılırsa bu kez boş/bozuk hücreler başa toplanır.
Yani "sayısal sırala" demek tek başına yetmiyor; MÖ/boş değerlerin nereye
gideceği ayrıca kararlaştırılmalı.

## 🗺️ RİSKLİ SÜTUN HARİTASI — 17 liste

Kütüphane tarandı (`kutuphaneTaramasi_riskliSutunHaritasi_olculuyor`); negatif
sayı ya da `MÖ` metni içeren sütunu olan listeler:

| Liste | Riskli sütun(lar) |
|---|---|
| `03_ulkeler.csv` | Bağımsızlık Yılı |
| `07_goller.csv` | Yükseklik (m) |
| `10_bilim_insanlari.csv` | Yaşadığı Yıllar |
| `12_filozoflar.csv` | Yaşadığı Yıllar |
| `22_imparatorluklar.csv` | Yıkılış Yılı, Kuruluş Yılı |
| `23_savaslar.csv` | Yıl |
| `24_kumandanlar.csv` | Yaşadığı Yıllar |
| `25_devlet_adamlari.csv` | Dönem, Yaşadığı Yıllar |
| `29_heykeller.csv` | Yıl |
| `30_yapilar.csv` | Yapım Yılı |
| `42_unlu_matematikciler.csv` | **Doğum Yılı**, Yaşadığı Yıllar |
| `43_fizik_yasalari.csv` | Bulunuş Yılı |
| `44_kimyasal_bilesikler.csv` | **Erime Noktası (°C)** |
| `47_unlu_bilimsel_deneyler.csv` | Yıl |
| `48_matematik_teoremleri.csv` | Kanıt Yılı |
| `53_antik_uygarliklar.csv` | Dönem |
| `54_dunya_dinleri.csv` | Doğuş Dönemi |

**Sorun benim iki listemden çok daha geniş.** İki şey öne çıkıyor:

1. **Risk yalnız tarih sütunlarında değil.** `44_kimyasal_bilesikler` erime
   noktası (`-182`, `-114`…) ve `07_goller` yükseklik (deniz seviyesi altı)
   sütunlarında da negatif sayı var. Yani "MÖ tarihi sorunu" diye
   dar tanımlanırsa bu ikisi gözden kaçar.
2. **Çoğu listede yıl sütunu zaten metin.** `Yaşadığı Yıllar` (`1777-1855`),
   `Dönem` (`MÖ 3000-MÖ 30`) gibi sütunlar hiçbir zaman sayıya çevrilemez;
   bunlarda sayısal sıralama zaten anlamsızdır, metin sıralaması ise
   "1777-1855" < "624-546" gibi sonuçlar verir.

## ÖNERİ (karar koordinatörde — düzeltme YAPILMADI)

Sütun sıralaması eklenecekse üç kararın önceden verilmesi gerekiyor:

1. **Sayısal mı metin mi?** Sütundaki değerlerin çoğu `toDoubleOrNull()` ile
   çevrilebiliyorsa sayısal, değilse metin — sütun başına otomatik seçim.
2. **Çevrilemeyen hücreler nereye?** `-`, boş ve `MÖ 250` gibi değerler için
   tek bir kural: öneri **her zaman en sona** (artan/azalan fark etmeksizin),
   çünkü "bilinmiyor"un başa gelmesi sıralamayı yanıltır. Bugünkü
   `?: 0.0` deseni bunu YAPMIYOR — bilinmeyeni sıfır sayıyor.
3. **MÖ tarihleri nasıl tutulacak?** İki seçenek var ve karışık kullanmak en
   kötüsü: ya *her* listede negatif sayı (`-624`), ya *her* listede metin
   (`MÖ 624`). Şu an kütüphanede **ikisi birden** var — `42` negatif sayı
   kullanıyor, `43`/`53`/`54` `MÖ` metni. Bu tutarsızlık bu ölçümle belgelendi.

Bu üç karar verilene kadar sıralama eklenmemesi, eklendiyse de yukarıdaki
17 listenin gözden geçirilmesi gerekir.

## KAPSANMAYANLAR (dürüstlük bölümü)

* **Cihazda hiçbir şey denenmedi.** Bütün ölçüm JVM birim testinde, gerçek
  CSV dosyaları okunarak yapıldı. Uygulamanın kendisi çalıştırılmadı.
* **Room'dan okunan sıra ölçülmedi.** `SongListViewModel` deposundan geleni
  olduğu gibi tutuyor ama `songDao`'nun hangi sırayla döndürdüğü (ORDER BY var
  mı) bu ölçümün dışında kaldı — testte CSV sırası doğrulandı, veritabanı
  sırası değil.
* **`org.json` davranışı JVM'de ölçüldü, Android'de değil.** Android'in kendi
  `org.json` uygulaması (`JSONObject`) ile masaüstü `org.json:json:20240303`
  arasında anahtar sırası gibi konularda fark olabilir; bu fark **ölçülmedi**.
  Tablo görünümü sütun başlıklarını `jsonObject.keys()` ile aldığı için, eğer
  iki uygulama anahtar sırasını farklı veriyorsa **sütun sırası cihazda CSV
  sırasından farklı çıkabilir** — bu ayrı bir ölçüm konusu, bu raporda
  kanıtlanmadı, yalnız risk olarak not düşülüyor.
* **`extractPointsFromCsvLocal` gerçek kullanımı izlenmedi** — yalnız kaynak
  okundu; hangi ekranda ne zaman çağrıldığı ölçülmedi.
