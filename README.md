# 🦉 Minik Bilge — 3–6 Yaş Okul Öncesi Eğitim, Zekâ ve Değerler Platformu

**Minik Bilge**, 3–6 yaş arasındaki çocuklar için okul öncesi akademik eğitimi, zekâ ve dikkat oyunlarını, sosyal-duygusal becerileri, **Adıyaman ve Türkiye kültürünü**, kapsamlı İslami eğitimi ve ebeveyn kontrolünü tek çatı altında sunan, tamamen **Türkçe** ve **çevrimdışı öncelikli (offline-first)** Android uygulamasıdır.

Telefon, Tablet ve **Mi Box Android TV** (kumanda D-Pad odaklı gezinme + geniş ekran `NavigationRail`) ile uyumludur.

---

## 🎯 Yaşa Göre Otomatik Eğitim Seviyeleri (3–6 Yaş)

Ebeveyn Kontrolü panelinden çocuk profili oluşturulabilir ve yaş seçilebilir. Çocuk başarı kazandıkça sistem bir üst yaş seviyesini önerebilir (geçiş **ebeveyn onayıyla** yapılır):

- **3 Yaş**: Renkler, şekiller, hayvanlar, 1–10 sayma, ses tanıma, kısa hikâyeler, güzel davranışlar, Allah sevgisi.
- **4 Yaş**: Harfler ve sesler, 1–20 sayılar, hafıza kartları, Elifba başlangıcı, kısa dualar, peygamber kıssaları, duygular.
- **5 Yaş**: Türk alfabesi, yazmaya hazırlık, 1–100 sayılar, toplama-çıkarma temelleri, Elifba & harekeler, kısa sureler, abdest & namaz bilgisi, mantık.
- **6 Yaş**: Okuma-yazma ve hece hazırlığı, problem çözme, temel İngilizce, Kur'an harfleri ve sure tekrarı, ilkokula hazırlık.

---

## 📚 Eğitim Modülleri

1. **Türkçe Öğreniyorum**: 29 harf (büyük/küçük, seslendirme, örnek kelime, parmakla yazma alanı), heceler, basit cümleler, zıt ve eş anlamlılar, mini test.
2. **Matematik Dünyası**: 1–100 sayılar, nesne sayma macerası, büyük-küçük / az-çok / uzun-kısa / ağır-hafif kavramları, saat, para, günler & mevsimler, toplama-çıkarma.
3. **Zekâ Oyunları**: Sesli Zeka Kartları (dinozorlar, uzay, araçlar, hayvanlar), Resimdeki Farkları Bul, Hafıza Kartları, Robot Kodlama Labirenti, Gölge & Örüntü Mantık Bulmacaları.
4. **Bilim ve Keşif**: 5 duyu, su döngüsü, bitkiler, uzay ve gezegenler, geri dönüşüm, trafik ve sağlıklı yaşam.
5. **Kur'an ve Elifba**: 28 Kur'an harfi (başta/ortada/sonda), harekeler (üstün, esre, ötre, cezm, şedde, tenvin) ve sesli harf bulma testi.
6. **Dualar ve Sureler**: 12 doğrulanmış kısa sure (Fâtiha, İhlâs, Felak, Nâs, Kevser, Asr, Fîl, Kureyş, Mâûn, Kâfirûn, Nasr, Tebbet) ayet ayet okuma/meal, tekrar sayacı ve **Ebeveyn Onaylı Ezber** işaretleme; ayrıca 16 günlük dua ve zikir.
7. **Peygamberler ve İslam**: İslam'ın 5 Şartı, İmanın 6 Şartı, Hz. Muhammed'in (S.A.V.) Siyer'i (figüratif tasvir içermez, tamamen saygılı metin ve simgesel rozetler), 14 Peygamber, 9 Sahabe, 8 adımlı Abdest, Namaz kavramları ve Özel Günler.
8. **Güzel Ahlak & Sosyal Beceriler**: Duyguları tanıma, paylaşma, empati, öfke kontrolü, sıra bekleme, hayvan sevgisi.
9. **Çocuk İngilizcesi**: Türkçe açıklamalı sesli kelimeler (`en-US` + `tr-TR` TTS).
10. **Boyama ve Sanat Stüdyosu**: Serbest çizim ve şablon boyama (harf, sayı, yıldız, cami, kedi) — çizimler yerel Room veritabanına kaydedilir.
11. **Hikâyeler ve Sesli Kitaplık**: Çok sayfalı sesli hikâyeler, yeni kelime kutucukları, uyku zamanlayıcısı (5/10/15 dk) ve anlama testleri (`CultureAndStoriesContent.storiesLibrary` içinde 6 çok sayfalı kitap + İslami eğitim bölümünde 33 anlatımlı kıssa/ahlak kartıyla toplam 39 hikâye/kıssa içeriği bulunur).
12. **Müzik ve İlahiler**: 8 notalı etkileşimli renkli ksilofon ve çocuk ilahileri.
13. **Ödüllerim**: Kazanılan yıldızlar, rozetler, çocuk adına özel Başarı Sertifikası ve resim galerisi.
14. **Adıyaman ve Türkiye Kültürü**: Nemrut Dağı, Cendere Köprüsü, Perre Antik Kenti, Fırat Nehri, Besni Üzümü, Sahabe Safvan bin Muattal ve Ankara, İstanbul, Kapadokya, Konya/Urfa/Karadeniz tanıtımları.

---

## 🎙️ Samimi Sesli Anlatım, Ses Efektleri ve Ebeveyn Kontrolü

- **AudioCoach Sistemi**: Android TTS (`tr-TR` ve `en-US`) ile sıcak maskot tonlaması, sayma adımlarında yükselen müzikal nota efektleri, doğru hamlelerde neşeli tebrik fanfarı ve yanlış cevaplarda yargılamayan nazik teşvik.
- **Bilge Yapay Zekâ Öğretmeni (İsteğe Bağlı)**: Varsayılan olarak kapalıdır; **Ebeveyn Kontrolü Paneli** üzerinden açılırsa Firebase AI Logic (`Firebase.ai` + App Check) aracılığıyla okul öncesi konulara özel kısa ve güvenli yanıtlar üretir.
- **Tamamen Yerel Gizlilik**: Çocuk profilleri, ilerleme kayıtları, rozetler ve boyama resimleri cihazda **Room Database** ve **DataStore** üzerinde saklanır. Reklam, takip veya dış bağlantı yoktur. Ebeveyn panelinden JSON rapor dışa aktarılabilir ve tek tuşla veriler silinebilir.

---

## 📱 Tablet & Mi Box Android TV Desteği

- `LEANBACK_LAUNCHER` ve `android.software.leanback` (`required="false"`) yapılandırması ile hem telefon/tablet hem de Android TV kutularında (Mi Box vb.) doğrudan açılır.
- Tüm modül kartları TV kumandası **D-Pad** odaklanma çerçevesiyle (`focusable` + altın kenarlık) çalışır.
- Geniş ekranlarda (`>= 600dp`) alt gezinme çubuğu otomatik olarak yan `NavigationRail` düzenine geçer.

---

## 🛠️ APK / AAB Derleme ve GitHub Actions

Yerel bilgisayarda derlemek için:
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
Üretilen Debug APK yolu: `app/build/outputs/apk/debug/app-debug.apk`

GitHub deposuna (`https://github.com/cengiz718/Minik-bilge`) gönderildiğinde `.github/workflows/android-build.yml` iş akışı otomatik çalışarak **Debug APK**, **Release APK** ve **Play AAB** dosyalarını **Actions → Artifacts** bölümüne yükler. Mağaza imzalı release için GitHub Repo Settings → Secrets bölümüne `KEYSTORE_BASE64`, `STORE_PASSWORD` ve `KEY_PASSWORD` ekleyebilirsiniz.
