# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** adalah estimator beban blok BTU perumahan ACCA Manual J offline-first profesional dan studio penentuan ukuran saluran Manual D gesekan-setara yang dibangun untuk kontraktor HVAC, inspektur mekanik, dan teknisi lapangan.

---

## Arsitektur Studio CAD Termal Bersih

- **Kanvas Zona Lantai Spasial**: Ruang kerja blok termal ruangan interaktif pan-and-zoom yang memetakan beban selubung konduktif, koefisien perolehan panas matahari fenestrasi (SHGC), infiltrasi, dan perolehaninternal.
- **Dial Ductulator Digital Interaktif**: Penggaris geser melingkar Compose kustom yang menyinkronkan aliran udara langsung (CFM), dimensi saluran bulat/persegi panjang ekuivalen, laju kehilangan gesekan ($IWC / 100\text{ ft}$), dan kecepatan udara (FPM) dengan peringatan ambang batas kebisingan.
- **Arsitektur 2-Tier Tanpa Penagihan**: Tingkat Gratis (Free) offline sepenuhnya dengan pengeditan blok termal multi-ruangan hunian tunggal dan ekspor jadwal fabrikasi CSV lembaran logam; Tingkat Pro membuka pemindaian blueprint Firebase AI, laporan PDF siap izin bermerek, dan sinkronisasi cloud.

---

## Persamaan Teknik Manual J & Manual D

### 1. Beban Blok Puncak Manual J
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **Transmisi Konduktif**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Perolehan Panas Matahari Fenestrasi**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Infiltrasi & Ventilasi**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Ukuran Saluran Gesekan-Setara Manual D
- **Darcy-Weisbach / Gesekan Darcy**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Diameter Ekuivalen Persegi Panjang**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Kebijakan Privasi & Ringkasan Sumber Terbuka

- **Kebijakan Privasi**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Kebijakan Data**: Tanpa pelacakan, tanpa telemetri, dan tanpa pendaftaran wajib dalam distribusi FOSS. Otentikasi Google opsional & sinkronisasi Cloud Firestore untuk cadangan proyek Pro multi-perangkat.

---

## Petunjuk Pembuatan

```bash
# Kloning dan bangun APK debug
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Dilisensikan di bawah Lisensi Apache-2.0.