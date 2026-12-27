# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** ist ein professionelles Offline-Studio zur Berechnung von ACCA Manual J Wohnlasten und Manual D Kanälen mit gleicher Reibung für HVAC-Handwerker, Prüfer und Techniker.

---

## Saubere Thermische CAD-Studio-Architektur

- **Räumliche Grundriss-Leinwand**: Interaktiver Raum-Wärmeblock-Arbeitsbereich mit Zoom und Schwenken, der Gebäudehülllasten, solare Wärmegewinne (SHGC), Infiltration und interne Lasten abbildet.
- **Interaktives Digitales Ductulator-Rädchen**: Benutzerdefiniertes kreisförmiges Rechenschieber-Widget in Compose, das Luftmenge (CFM), äquivalente Rund-/Rechteckkanäle, Reibungsrate ($IWC / 100\text{ ft}$) und Luftgeschwindigkeit (FPM) mit Lärmschutz-Warnungen synchronisiert.
- **Zweistufige FOSS-Architektur ohne Abrechnung**: Voll funktionsfähige Offline-Gratisversion mit Multi-Raum-Wärmeblockbearbeitung und CSV-Blechfertigungsexport; die Pro-Stufe schaltet KI-Grundriss-Scans mit Firebase, professionelle PDF-Berichte und Cloud-Sync frei.

---

## Manual J & Manual D Ingenieurmathematik

### 1. Manual J Spitzen-Blocklast
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **Konduktive Übertragung**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Solare Fenstergewinne**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Infiltration & Lüftung**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Manual D Gleiche-Reibung Kanaldimensionierung
- **Darcy-Weisbach / Darcy-Reibung**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Äquivalenter Rechteckdurchmesser**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Datenschutzrichtlinie & Open-Source-Zusammenfassung

- **Datenschutzrichtlinie**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Datenrichtlinie**: Keine Verfolgung, keine Telemetrie und keine obligatorische Registrierung in der FOSS-Distribution. Optionales Google Auth & Cloud Firestore Sync für geräteübergreifende Pro-Projektsicherungen.

---

## Bauanleitung

```bash
# Debug-APK klonen und bauen
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Lizenziert unter der Apache-2.0 Lizenz.
