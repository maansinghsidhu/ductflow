# DuctFlow (`com.northfield.ductflow`)

**DuctFlow**, HVAC yüklenicileri, mekanik denetçiler ve saha teknisyenleri için tasarlanmış profesyonel bir çevrimdışı ACCA Manual J konut blok yükü BTU tahmincisi ve eşit sürtünmeli Manual D kanal boyutlandırma stüdyosudur.

---

## Temiz Isıl CAD Stüdyo Mimarisi

- **Uzamsal Bölge Tuvali**: Zarf yüklerini, güneş ısısı kazanç katsayılarını (SHGC), sızmayı ve iç kazançları haritalandıran, yakınlaştırılabilir ve kaydırılabilir interaktif oda ısıl blok çalışma alanı.
- **İnteraktif Dijital Ductulator Kadranı**: Hava akışını (CFM), eşdeğer yuvarlak/dikdörtgen kanal boyutlarını, sürtünme oranını ($IWC / 100\text{ ft}$) ve gürültü eşiği uyarılarıyla hava hızını (FPM) senkronize eden özel Compose dairesel sürgülü cetvel widget'ı.
- **Faturalandırmasız 2 Kademeli FOSS Mimarisi**: Çok odalı ısıl blok düzenleme ve sac levha CSV imalat programı dışa aktarımı içeren tam işlevsel çevrimdışı Ücretsiz katman; Pro katmanı Firebase AI plan taramayı, profesyonel ruhsat PDF raporlarını ve bulut eşitlemeyi açar.

---

## Manual J & Manual D Mühendislik Denklemleri

### 1. Manual J Pik Blok Yükü
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **İletken İletim**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Fenestrasyon Güneş Isısı Kazancı**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Sızma ve Havalandırma**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Manual D Eşit Sürtünmeli Kanal Boyutlandırma
- **Darcy-Weisbach / Darcy Sürtünmesi**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Eşdeğer Dikdörtgen Çap**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Gizlilik Politikası ve Açık Kaynak Özeti

- **Gizlilik Politikası**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Veri Politikası**: FOSS dağıtımında sıfır takip, sıfır telemetri ve sıfır zorunlu kayıt duvarı. Çok cihazlı Pro proje yedeklemeleri için isteğe bağlı Google Kimlik Doğrulaması ve Cloud Firestore eşitlemesi.

---

## Derleme Talimatları

```bash
# Debug APK'sını klonlayın ve derleyin
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Apache-2.0 Lisansı altında lisanslanmıştır.
