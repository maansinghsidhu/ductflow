# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** est un studio professionnel hors ligne d'estimation de charge thermique résidentielle ACCA Manual J et de dimensionnement de conduits Manual D à friction égale, conçu pour les entrepreneurs en CVC, les inspecteurs mécaniques et les techniciens de terrain.

---

## Architecture de Studio DAO Thermique Propre

- **Canevas Spatial de Zones** : Espace de travail interactif de blocs thermiques de pièces avec zoom et déplacement, cartographiant les charges d'enveloppe, les coefficients de gain solaire (SHGC), l'infiltration et les apports internes.
- **Cadran Numérique Ductulator Interactif** : Règle à calcul circulaire personnalisée en Compose synchronisant le débit d'air (CFM), les diamètres ronds/rectangulaires équivalents, le taux de friction ($IWC / 100\text{ ft}$) et la vitesse de l'air (FPM) avec des alertes de bruit.
- **Architecture 2 Niveaux sans Facturation** : Niveau gratuit hors ligne complet avec édition de blocs thermiques multi-pièces et export de fabrication de tôle en CSV ; le niveau Pro déverrouille le scan IA de plans avec Firebase, des rapports PDF de permis et la synchro cloud.

---

## Équations d'Ingénierie Manual J et Manual D

### 1. Charge de Bloc de Pointe Manual J
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **Transmission Conductive** : $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Gain Solaire par Fenêtres** : $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Infiltration et Ventilation** : $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Dimensionnement de Conduits à Friction Égale Manual D
- **Darcy-Weisbach / Friction de Darcy** : $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Diamètre Rectangulaire Équivalent** : 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Politique de Confidentialité et Résumé Open Source

- **Politique de Confidentialité** : [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Politique de Données** : Zéro suivi, zéro télémétrie et zéro inscription obligatoire dans la distribution FOSS. Google Auth en option et synchronisation Cloud Firestore pour les sauvegardes de projets Pro multi-appareils.

---

## Instructions de Compilation

```bash
# Cloner et compiler l'APK de débogage
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Distribué sous licence Apache-2.0.
