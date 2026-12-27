# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** एक पेशेवर, ऑफ़लाइन-प्रथम ACCA Manual J आवासीय ब्लॉक-लोड BTU अनुमानक और समान-घर्षण Manual D डक्ट साइज़िंग स्टूडियो है जिसे HVAC ठेकेदारों, मैकेनिकल इंस्पेक्टरों और फील्ड तकनीशियनों के लिए बनाया गया है।

---

## स्वच्छ थर्मल CAD स्टूडियो वास्तुकला

- **स्थानिक फ्लोर-ज़ोन कैनवास**: प्रवाहकीय लिफाफा लोड, fenestration सौर ताप लाभ गुणांक (SHGC), घुसपैठ और आंतरिक लाभ को मैप करने वाला पैन-और-ज़ूम इंटरैक्टिव रूम थर्मल-ब्लॉक कार्यक्षेत्र।
- **इंटरैक्टिव डिजिटल डक्टुलेटर डायल**: शोर-सीमा चेतावनियों के साथ लाइव एयरफ्लो (CFM), समतुल्य गोल/आयताकार डक्ट आयाम, घर्षण दर ($IWC / 100\text{ ft}$), और हवा की गति (FPM) को सिंक करने वाला कस्टम कंपोज सर्कुलर स्लाइड नियम।
- **जीरो-बिलिंग 2-टियर आर्किटेक्चर**: एकल-निवास बहु-कमरे थर्मल ब्लॉक संपादन और शीट-मेटल CSV निर्माण शेड्यूल निर्यात के साथ पूरी तरह कार्यात्मक ऑफ़लाइन मुफ़्त (Free) टियर; प्रो टियर Firebase AI ब्लूप्रिंट स्कैनिंग, ब्रांडेड परमिट-तैयार PDF रिपोर्ट और क्लाउड सिंक को अनलॉक करता है।

---

## Manual J और Manual D इंजीनियरिंग समीकरण

### 1. Manual J पीक ब्लॉक लोड
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **प्रवाहकीय संचरण**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Fenestration सौर ताप लाभ**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **घुसपैठ और वेंटिलेशन**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Manual D समान-घर्षण डक्ट साइज़िंग
- **डार्सी-वेसबैक / डार्सी घर्षण**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **समतुल्य आयताकार व्यास**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## गोपनीयता नीति और ओपन-सोर्स सारांश

- **गोपनीयता नीति**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **डेटा नीति**: FOSS वितरण में शून्य ट्रैकिंग, शून्य टेलीमेट्री और शून्य अनिवार्य साइन-अप। बहु-डिवाइस प्रो प्रोजेक्ट बैकअप के लिए वैकल्पिक Google प्रमाणीकरण और Cloud Firestore सिंक।

---

## निर्माण निर्देश

```bash
# क्लोन करें और डिबग APK बनाएं
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Apache-2.0 लाइसेंस के तहत लाइसेंस प्राप्त।