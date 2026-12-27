# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** هو استوديو احترافي يعمل دون إنترنت (Offline-First) لتقدير أحمال البناء السكنية وفق معيار ACCA Manual J وحساب مقاسات مجاري الهواء وفق معيار Manual D، مصمم خصيصاً لمتعهدي التكييف والمفتشين والفنيين الميدانيين.

---

## بنية استوديو التصميم الحراري النقي (CAD)

- **لوحة المخططات والتقسيم الحراري**: مساحة عمل تفاعلية تدعم التكبير والتصغير لتعيين أحمال الأغلفة الحرارية، ومعامل اكتساب الحرارة الشمسية (SHGC) للنوافذ، ومعدلات التسرب والأحمال الداخلية.
- **قرص رقمي تفاعلي لحساب المجاري (Ductulator)**: مسطرة دائرية تفاعلية مصممة بلغة Compose لمزامنة معدل تدفق الهواء (CFM)، وأبعاد مجاري الهواء الدائرية/المستطيلة المكافئة، ومعدل فقد الاحتكاك ($IWC / 100\text{ ft}$)، وسرعة الهواء (FPM) مع تنبيهات الحدود الصوتية.
- **هيكل ثنائي المستويات بدون فواتير**: نسخة مجانية (Free) بالكامل تعمل دون إنترنت تتيح تحرير الكتل الحرارية لغرف المسكن وتصدير جدول تصنيع الصاج بصيغة CSV؛ وتفتح النسخة الاحترافية (Pro) ميزات المسح بالذكاء الاصطناعي من Firebase، وتقارير PDF المعتمدة للتصاريح، والمزامنة السحابية.

---

## المعادلات الهندسية وفق Manual J و Manual D

### 1. ذروة أحمال البناء وفق Manual J
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **التوصيل الحراري**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **اكتساب الحرارة الشمسية عبر النوافذ**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **التسرب والتهوية**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. حساب مقاسات مجاري الهواء بالاحتكاك المتساوي وفق Manual D
- **معادلة دارسي-ويسباخ / احتكاك دارسي**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **القطر المستطيل المكافئ**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## سياسة الخصوصية وملخص المصدر المفتوح

- **سياسة الخصوصية**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **سياسة البيانات**: خالي تماماً من التتبع، والقياسات التجريبية، والتسجيل الإلزامي في النسخة المفتوحة (FOSS). مع توفير تسجيل دخول اختياري عبر Google ومزامنة Cloud Firestore للنسخ الاحتياطي للمشاريع الاحترافية عبر عدة أجهزة.

---

## تعليمات البناء

```bash
# استنساخ المستودع وبناء نسخة التصحيح (Debug APK)
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. مرخص بموجب ترخيص Apache-2.0.