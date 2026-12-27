# Gizlilik Politikası — DuctFlow (`com.northfield.ductflow`)

**Yürürlük Tarihi:** 1 Ocak 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Destek İletişim:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**Çevrimiçi Politika URL'si:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Çevrimdışı Öncelikli Mimari ve Yerel Depolama

DuctFlow varsayılan olarak **%100 çevrimdışı** çalışır. Tüm konut kat planları, oda ısıl blokları, HVAC yük hesaplamaları, Manual D kanal çizelgeleri, tercihler ve oluşturulan raporlar (CSV, JSON ve ruhsat PDF'leri) Android Room (SQLite) ve Jetpack DataStore kullanılarak cihazınızda yerel olarak depolanır. Analiz, davranışsal telemetri veya reklam tanımlayıcıları toplamıyoruz.

## 2. İsteğe Bağlı Bulut Eşitleme ve Kimlik Doğrulama

**Ayarlar ve Eşitleme** bölümünde **İsteğe Bağlı Google ile Oturum Açma** özelliğini etkinleştirmeyi seçerseniz:
- Kimlik doğrulama, yedeklenen konut işlerinizi hesabınızla ilişkilendirmek amacıyla kesinlikle Android Credential Manager ve Firebase Identity Platform (`ductflow-xfkfg` kiracısı) kullanır.
- Senkronize edilen konut proje belgeleri, yalnızca kimliği doğrulanmış kullanıcı UID'niz tarafından erişilebilen izole bir Cloud Firestore veritabanında (`ductflow`) depolanır.
- Temel Manual J ve Manual D mühendislik araçları, oturum açmadan %100 kullanılabilir kalmaya devam eder.

## 3. AI Plan ve Pencere Programı Tarayıcısı

**AI Plan Tarayıcısı** (Pro özellik) içinde izinsiz **Android Fotoğraf Seçici** aracılığıyla açıkça bir görsel seçtiğinizde:
- Seçilen kat planı veya pencere programı fotoğrafı, yapılandırılmış oda ölçülerini, cam alanlarını, R-değerlerini ve hava akışı önerilerini çıkarmak amacıyla yalnızca **Firebase AI Logic (`gemini-2.5-flash`)** servisine HTTPS üzerinden güvenli bir şekilde iletilir.
- Görsellere asla arka planda erişilmez ve geniş depolama izinleri (`READ_MEDIA_IMAGES`) istenmez.

## 4. Abonelikler ve Google Play Faturalandırma

Pro abonelikleri (`ductflow_pro_monthly`, `ductflow_pro_yearly` ve `ductflow_pro_lifetime`) güvenli bir şekilde **Google Play Faturalandırma** tarafından işlenir. DuctFlow ödeme kartı veya banka bilgilerinizi asla görmez, toplamaz veya saklamaz.

## 5. Veri Dışa Aktarma, Silme ve İletişim

Verilerinizi istediğiniz zaman açık CSV, JSON veya PDF formatlarında dışa aktarabilir ya da projeleri/odaları doğrudan uygulama içinde silebilirsiniz. Bulut senkronize proje verilerinin silinmesini talep etmek veya gizlilik soruları sormak için `maanindersinghsidhu@gmail.com` adresine ulaşın.
