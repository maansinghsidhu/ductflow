# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** is a professional, offline-first ACCA Manual J residential block-load BTU estimator and equal-friction Manual D duct sizing studio built for HVAC contractors, mechanical inspectors, and field technicians.

---

## Clean Thermal CAD Studio Architecture

- **Spatial Floor-Zone Canvas**: Pan-and-zoom interactive room thermal-block workspace mapping conductive envelope loads, fenestration solar heat gain coefficients (SHGC), infiltration, and internal gains.
- **Interactive Digital Ductulator Dial**: Custom Compose circular slide rule syncing live airflow (CFM), equivalent round/rectangular duct dimensions, friction rate ($IWC / 100\text{ ft}$), and air velocity (FPM) with noise-threshold warnings.
- **Zero-Billing 2-Tier Architecture**: Fully functional offline Free tier with single-residence multi-room thermal block editing and sheet-metal CSV fabrication schedule export; Pro tier unlocks Firebase AI blueprint scanning, branded permit-ready PDF reports, and cloud sync.

---

## Manual J & Manual D Engineering Equations

### 1. Manual J Peak Block Load
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **Conductive Transmission**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Fenestration Solar Heat Gain**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Infiltration & Ventilation**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Manual D Equal-Friction Duct Sizing
- **Darcy-Weisbach / Darcy Friction**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Equivalent Rectangular Diameter**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Privacy Policy & Open-Source Summary

- **Privacy Policy**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Data Policy**: Zero tracking, zero telemetry, and zero mandatory sign-up in the FOSS distribution. Optional Google Auth & Cloud Firestore sync for multi-device Pro project backups.

---

## Build Instructions

```bash
# Clone and build debug APK
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Licensed under the Apache-2.0 License.
