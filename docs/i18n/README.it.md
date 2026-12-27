# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** è uno studio professionale offline di stima del carico termico residenziale ACCA Manual J e dimensionamento condotti Manual D a attrito uguale, creato per appaltatori HVAC, ispettori meccanici e tecnici di campo.

---

## Architettura di Studio CAD Termico Pulito

- **Tela Spaziale a Zone**: Area di lavoro interattiva di blocchi termici con zoom e pan che mappa i carichi dell'involucro, i coefficienti di guadagno solare (SHGC), l'infiltrazione e gli apporti interni.
- **Quadrante Digitale Ductulator Interattivo**: Regolo calcolatore circolare personalizzato in Compose che sincronizza la portata d'aria (CFM), i diametri equivalenti tondi/rettangolari, il tasso di attrito ($IWC / 100\text{ ft}$) e la velocità dell'aria (FPM) con avvisi di rumorosità.
- **Architettura a 2 Livelli Senza Fatturazione**: Livello gratuito offline completamente funzionale con modifica di blocchi termici multi-stanza ed esportazione CSV della fabbricazione in lamiera; il livello Pro sblocca la scansione IA di piante con Firebase, report PDF professionali e sincronizzazione cloud.

---

## Equazioni Ingegneristiche Manual J e Manual D

### 1. Carico di Blocco di Picco Manual J
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **Trasmissione Conduttiva**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Guadagno Solare Finestre**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Infiltrazione e Ventilazione**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Dimensionamento Condotti a Attrito Uguale Manual D
- **Darcy-Weisbach / Attrito di Darcy**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Diametro Rettangolare Equivalente**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Informativa sulla Privacy e Riepilogo Open Source

- **Informativa sulla Privacy**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Politica dei Dati**: Zero tracciamento, zero telemetria e zero registrazioni obbligatorie nella distribuzione FOSS. Google Auth opzionale e sincronizzazione Cloud Firestore per backup di progetti Pro multi-dispositivo.

---

## Istruzioni di Compilazione

```bash
# Clona e compila l'APK di debug
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Distribuito sotto licenza Apache-2.0.
