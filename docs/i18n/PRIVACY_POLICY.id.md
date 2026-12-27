# Kebijakan Privasi — DuctFlow (`com.northfield.ductflow`)

**Tanggal Efektif:** 1 Januari 2026  
**Pengembang:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Kontak Dukungan:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL Kebijakan Online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Arsitektur Offline-First & Penyimpanan Lokal

DuctFlow beroperasi **100% secara offline** secara default. Semua denah lantai hunian, blok termal ruangan, perhitungan beban HVAC, jadwal penentuan ukuran saluran Manual D, preferensi, dan laporan yang dihasilkan (CSV, JSON, dan PDF izin) disimpan secara lokal di perangkat Anda menggunakan Android Room (SQLite) dan Jetpack DataStore. Kami tidak mengumpulkan analitik, telemetri perilaku, atau pengidentifikasi iklan.

## 2. Sinkronisasi Cloud Opsional & Otentikasi

Jika Anda memilih untuk mengaktifkan **Masuk Google Opsional** di **Pengaturan & Sinkronisasi**:
- Otentikasi menggunakan Android Credential Manager dan Firebase Identity Platform (tenant `ductflow-xfkfg`) secara ketat untuk mengaitkan pekerjaan hunian yang Anda cadangkan dengan akun Anda.
- Dokumen proyek hunian yang disinkronkan disimpan dalam database Cloud Firestore terisolasi (`ductflow`) yang hanya dapat diakses oleh UID pengguna yang diautentikasi.
- Alat teknik Manual J dan Manual D inti tetap dapat digunakan sepenuhnya tanpa harus masuk.

## 3. Pemindai Blueprint & Jadwal Jendela AI

Ketika Anda secara eksplisit memilih gambar melalui **Pemilih Foto Android** tanpa izin di dalam **Pemindai Blueprint AI** (fitur Pro):
- Foto denah lantai atau jadwal jendela yang dipilih dikirimkan dengan aman melalui HTTPS ke **Firebase AI Logic (`gemini-2.5-flash`)** semata-mata untuk mengekstrak dimensi ruangan, area kaca, nilai-R, dan rekomendasi aliran udara.
- Gambar tidak pernah diakses di latar belakang dan tidak ada izin penyimpanan luas (`READ_MEDIA_IMAGES`) yang diminta.

## 4. Langganan & Penagihan Google Play

Langganan Pro (`ductflow_pro_monthly`, `ductflow_pro_yearly`, dan `ductflow_pro_lifetime`) diproses dengan aman oleh **Penagihan Google Play**. DuctFlow tidak pernah melihat, mengumpulkan, atau menyimpan kartu pembayaran atau detail bank Anda.

## 5. Ekspor Data, Penghapusan & Kontak

Anda dapat mengekspor data Anda kapan saja dalam format CSV, JSON, atau PDF terbuka, atau menghapus proyek/ruangan secara langsung di dalam aplikasi. Untuk meminta penghapusan data proyek yang disinkronkan cloud opsional atau mengajukan pertanyaan privasi, hubungi `maanindersinghsidhu@gmail.com`.