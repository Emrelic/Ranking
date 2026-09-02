# HAZIR LİSTE GENİŞLETME DALGASI — Master Plan (2026-09-02)

Koordinatör: ranking-71. Hedef: 40 listeden **70+ listeye**, eğitim değeri
yüksek, çok alanlı bir kütüphane. Kullanıcı isteği: "biyoloji fizik kimya
matematik tarih coğrafya felsefe sosyoloji psikoloji diller… çok çeşitli
konularda eğitici öğretici listeler; mesela gelmiş geçmiş en iyi 200 klasik
müzik eseri, YouTube linkleriyle."

## 🔴 HERKESE GEÇERLİ KURALLAR

1. **CSV BİÇİMİ** (liste_kutuphanesi/README.md'deki sözleşme):
   - 1. sütun `No`, 2-3. sütun en önemli iki özellik (kartta görünür),
     **4. sütun sıralanacak öğenin ADI**, 5+ ek özellikler.
   - UTF-8, virgül ayraç, LF. Hücre içinde virgül varsa çift tırnak.
   - En az 6 sütun hedefle (kıyas zenginliği), en az 30 öğe.
2. **DÖRTLÜ SENKRON — TEK COMMIT** (yoksa `HazirListelerSenkronTest` kırılır):
   `liste_kutuphanesi/NN_ad.csv` + `app/src/main/assets/hazir_listeler/NN_ad.csv`
   (birebir kopya) + `data/HazirListeler.kt` kaydı + `liste_kutuphanesi/README.md`
   tablo satırı **ve** dosya sonundaki özet cümlesi (liste/öğe/görselli sayıları).
3. **VERİ DÜRÜSTLÜĞÜ**: uydurma YOK. Emin olmadığın alanı boş bırak ya da
   listeye alma. Örnekleme yaptıysan raporda kaçta kaç doğruladığını yaz.
   Telifli uzun metin (şarkı sözü, şiir tam metni) KOYMA.
4. **YouTube/görsel sütunu**: yalnız DOĞRULANMIŞ kimlik yaz (oembed ile
   başlık+kanal kontrolü). Doğrulayamadığını boş bırak — asla tahmin etme.
   Görsel sütunu başlığı `Görsel 🖼`, YouTube sütunu başlığı `YouTube`.
5. **GRADLE**: `oturumlar/GRADLE-KURALI.md` — kilitsiz koşum YOK.
6. **SINIR**: yalnız `liste_kutuphanesi/`, `app/src/main/assets/`,
   `data/HazirListeler.kt`, `app/src/test/` altına YENİ dosyalar, README.
   Motorlara/ViewModel/ekranlara DOKUNMA (koordinatör orada çalışıyor).
7. **ÇAKIŞMA**: `HazirListeler.kt` ve `README.md` ORTAK dosyalar. Kendi
   lotunu tek commit'te ekle, commit öncesi `git pull --rebase` yap; çakışırsa
   kendi satırlarını koru, başkasınınkini SİLME.
8. Numaralar lot'a göre ayrılmıştır — başka lotun numarasını kullanma.

## LOT A — FEN BİLİMLERİ (numaralar 41-48)
41 Matematik sabitleri ve ünlü sayılar · 42 Ünlü matematikçiler ·
43 Fizik yasaları/denklemleri · 44 Temel kimyasal bileşikler ·
45 İnsan vücudu organları/sistemleri · 46 Hücre organelleri ve biyomoleküller ·
47 Ünlü deneyler (fizik/kimya/biyoloji) · 48 Matematik teoremleri
Kıyas sütunu fikri: keşif yılı, zorluk/karmaşıklık, günlük hayattaki etkisi.

## LOT B — SOSYAL BİLİMLER (numaralar 49-56)
49 Dünya dilleri (konuşan sayısı, dil ailesi, alfabe) · 50 Psikoloji akımları
ve öncüleri · 51 Sosyoloji kuramcıları · 52 Türkiye illeri (plaka, bölge,
nüfus, yüzölçümü) · 53 Antik uygarlıklar · 54 Dünya dinleri ve inanç
sistemleri · 55 Ekonomi kuramcıları/kavramları · 56 Ünlü psikoloji deneyleri

## LOT C — SANAT & EDEBİYAT (numaralar 57-64) ⭐ ÖNCELİK: 57
**57 = EN İYİ 200 KLASİK MÜZİK ESERİ, YouTube linkli** (kullanıcının özel
isteği). Sütunlar: No, Besteci, Dönem, **Eser**, Yıl, Tür (senfoni/konçerto/
opera...), Süre, Ünlü Kayıt/Orkestra, YouTube. YouTube kimliklerini oembed
ile doğrula; doğrulayamadığını boş bırak. 200 hedef, 120'nin altına düşme.
58 Dünya edebiyatı klasikleri (roman) · 59 Türk edebiyatı eserleri ·
60 Şairler · 61 Operalar · 62 Tiyatro oyunları · 63 Caz/blues ustaları ·
64 Dünya müzik türleri

## LOT D — SPOR, POPÜLER KÜLTÜR, TEKNOLOJİ (numaralar 65-72)
65 Olimpik spor dalları · 66 Efsane sporcular (çok branşlı) ·
67 Bilgisayar oyunları (yıl, tür, platform, satış) · 68 TV dizileri ·
69 Animasyon filmleri · 70 Teknoloji şirketleri · 71 İcatlar ve mucitleri ·
72 Uzay görevleri

## LOT E — MEVCUT LİSTELERİ ZENGİNLEŞTİRME (yeni dosya YOK)
Yeni liste eklemez; VAR OLANLARI genişletir:
- 35-40 numaralı yeni listelere **Görsel 🖼 / YouTube sütunu** ekle
  (doğrulanmış olanlar; 80'in raporunda "görsel konmadı" diye yazılıydı).
- Kısa listeleri büyüt: 29_heykeller (27→40), 31_muzik_aletleri (35→50),
  09_ovalar (30→45), 37_gunes_sistemi (35→50).
- 38_klasik_besteciler'e doğum yeri/ünlü eser alanlarının doğrulaması
  (80'in raporunda "tek tek okunmadı" diye yazılıydı).
- Her değişiklikten sonra `HazirListelerSenkronTest` KOŞTUR (kilitli).

## TESLİM
Her lot: `oturumlar/LISTE-LOT-<A|B|C|D|E>-RAPOR.md` — kaç liste, kaç öğe,
hangi alanlar doğrulandı/doğrulanmadı, senkron testi sonucu. Koordinatöre
tek satır mesaj. Commit serbest (kendi lotun), push koordinatörde.
