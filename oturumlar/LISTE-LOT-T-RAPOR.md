# LOT T — Türkiye Panoraması (99-107) Raporu

İşçi oturumu: `ranking-b1` (SONNET HAZIR KITA 104.6)
Koordinatör: `ranking-3a`

## Özet

9 liste, toplam **579 öğe** (hedef 9×100=900'dü; hiçbiri uydurma veriyle
doldurulmadı, 50 tabanının altına düşen olmadı). Dörtlü senkron (kaynak CSV +
assets kopyası + `HazirListeler.kt` + `README.md`) tamamlandı ve script ile
çapraz doğrulandı. **Commit atılmadı.**

| No | Dosya | Öğe | Hedefe göre |
|---|---|---|---|
| 99 | 99_turk_sarkicilari.csv | 85 | 100'e ulaşılamadı |
| 100 | 100_turk_sinema_sanatcilari.csv | 81 | 100'e ulaşılamadı |
| 101 | 101_turk_ressamlari.csv | 60 | 100'e ulaşılamadı (en dar liste) |
| 102 | 102_turk_yonetmenleri.csv | 74 | 100'e ulaşılamadı |
| 103 | 103_turk_bestekarlari.csv | 50 | tam tabanda kaldı |
| 104 | 104_turk_futbolculari.csv | 50 | tam tabanda kaldı |
| 105 | 105_turk_bilim_insanlari.csv | 55 | 100'e ulaşılamadı |
| 106 | 106_turk_siyasetcileri.csv | 72 | 100'e ulaşılamadı |
| 107 | 107_turk_devlet_adamlari.csv | 52 | 100'e ulaşılamadı |

**100'e neden ulaşılamadı**: Şartnamedeki "uydurma isim/veri yok" kuralına
harfiyen uymak için üç alt oturum da yalnızca eğitim verisinde (ve 102/104
listelerinde ayrıca web taramasıyla) doğrulayabildiği kişilerle sınırlı kaldı;
güvenilir isim havuzu tükenince listeyi durdurdular. Bu bilinçli bir tercih —
dolgu isim eklemek yerine dürüstlük kuralına uyuldu.

## Yöntem

9 liste 3 alt oturuma (her biri 3 liste) arka planda dağıtıldı; her alt
oturuma veri dürüstlüğü kuralları (uydurma yok, emin olunmayan yıl `-`/tek
yıl, canlı siyasette değer yargısı yasağı, mükerrer isim yasağı) ayrı ayrı
yazıldı. Ben (koordinasyon eden işçi) üç alt oturumun çıktısını topladıktan
sonra:

1. Her 9 dosyayı Python `csv` modülüyle ayrıştırıp **sütun sayısı tutarlılığı**
   ve **mükerrer isim** kontrolünden geçirdim.
2. **`103_turk_bestekarlari.csv`'de 2 bozuk satır bulundu ve düzelttim**:
   Tanburi Cemil Bey ve Cemal Reşit Rey satırlarında "İlginç Bilgi" alanı
   içinde tırnaksız virgül vardı (CSV'yi 9-10 sütuna bölüyordu). Değeri çift
   tırnak içine alarak düzelttim, yeniden doğruladım (0 hata).
3. Diğer 8 dosyada sütun sayısı hatası veya mükerrer isim **bulunmadı**.
4. 9 dosyayı `app/src/main/assets/hazir_listeler/`'e kopyaladım, `diff` ile
   birebir aynı olduğunu doğruladım.
5. `HazirListeler.kt`'ye yeni "Türkiye Panoraması" kategorisi olarak 9 kaydı
   ekledim (dosya diskte değişmiş haldeydi — F1/A/108 lotları zaten
   eklenmişti — edit temiz uygulandı, başka satır silinmedi).
6. `README.md` tablosuna 9 satır ekledim, özet cümlesini script ile
   yeniden hesaplayıp güncelledim: **81 liste, 5233 öğe, 1096 görselli**
   (script'le README tablosunu ve `HazirListeler.kt`'yi ayrı ayrı topladım,
   ikisi de 81/5233 çıktı — tutarlı).

## Doğruladım / Doğrulayamadım (açık beyan)

**Doğruladım (script/otomatik):**
- Her CSV'nin başlık satırı verdiğim şablonla birebir eşleşiyor.
- Her CSV'de sütun sayısı tüm satırlarda tutarlı (RFC-4180 parse hatasız).
- Hiçbir listede mükerrer isim yok.
- `liste_kutuphanesi/` ve `app/src/main/assets/hazir_listeler/` kopyaları
  9 dosyada da byte-birebir aynı (`diff`).
- `HazirListeler.kt` toplamı (81 liste/5233 öğe) ile `README.md` tablo
  toplamı birbirini tutuyor.

**Doğrulayamadım (alt oturumların kendi beyanı, benim tarafımdan tek tek
kaynak taraması yapılmadı):**
- Her bir kişinin doğum yılı/yaşadığı yıllar/doğum yeri bilgisinin doğruluğu
  — bu, alt oturumların kendi bilgisi (ve 102/104'te kısmi web taraması) ile
  sınırlı. Riskli alanlarda (~%15-30 satırda, listeye göre değişir) `-` veya
  tek-yıl (belirsiz) bırakıldığı alt oturum raporlarında belirtildi.
- 106 (Siyasetçiler) listesinde değer yargısı olmadığını satır satır ben
  gözden geçirmedim; alt oturum "hiçbir değer yargısı eklemedim" dedi, kısa
  bir örnekleme yaptım (birkaç satır okudum, nesnel görünüyor) ama tam tarama
  değil.

## Alt oturum notları (özetlenmiş)

- **99-101**: 99'da açık uçlu (`yıl-`) format sadece güçlü kanaat olan
  isimlerde (Sezen Aksu, Tarkan, Türkan Şoray vb.) kullanıldı. 101 en dar
  liste (60) — çağdaş ressamlarda güvenilir doğum yeri/yıl bilgisi kısıtlıydı.
- **102-104**: 104'te "Milli Maç Sayısı" 44/50 satırda `-`; sadece 6 oyuncuda
  (Rüştü, Hakan Şükür, Arda Turan, Alpay Özalan, Metin Oktay, Cemil Turan) web
  taramasıyla teyit edilen rakam yazıldı. 103'te bozuk satırları ben düzelttim
  (yukarıda).
- **105-107**: 107'de ilk taslakta 3-4 isimde çelişkili/yanlış tarih ve bir
  mükerrer kayıt (Koca Hüsrev Paşa) bulunup alt oturumun kendisi tarafından
  düzeltildi/çıkarıldı (raporunda belirtti). 106'da 72 satırın tamamında
  doğum yılı dolduruldu, sadece 2 satırda doğum yeri `-`.

## Sınırlar / dokunulmayanlar

Yalnız `liste_kutuphanesi/99..107_*.csv`, ilgili 9 assets kopyası,
`HazirListeler.kt`'de kendi 9 satırım, `README.md`'de kendi 9 satırım ve
özet cümlesi değiştirildi. Motorlara, ViewModel'e, ekranlara, testlere,
başka lotların dosyalarına dokunulmadı. Commit atılmadı.
