# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** es un estudio profesional offline de estimación de carga térmica residencial ACCA Manual J y dimensionamiento de conductos Manual D por fricción igual, creado para contratistas de HVAC, inspectores mecánicos y técnicos de campo.

---

## Arquitectura de Estudio CAD Térmico Limpio

- **Lienzo Espacial de Zonas**: Espacio de trabajo interactivo de bloques térmicos de habitaciones con zoom y paneo que mapea cargas de envolvente, coeficientes de ganancia solar (SHGC), infiltración y ganancias internas.
- **Dial Digital Ductulator Interactivo**: Regla deslizante circular personalizada en Compose que sincroniza caudal de aire (CFM), diámetros redondos/rectangulares equivalentes, tasa de fricción ($IWC / 100\text{ ft}$) y velocidad del aire (FPM) con alertas de ruido.
- **Arquitectura de 2 Niveles Sin Facturación**: Nivel gratuito offline totalmente funcional con edición de bloques térmicos multi-habitación y exportación de horarios de fabricación de chapa en CSV; el nivel Pro desbloquea escaneo IA de planos con Firebase, informes PDF profesionales y sincronización en la nube.

---

## Ecuaciones de Ingeniería Manual J y Manual D

### 1. Carga de Bloque Pico Manual J
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **Transmisión Conductiva**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **Ganancia Solar por Ventanas**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **Infiltración y Ventilación**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Dimensionamiento de Conductos por Fricción Igual Manual D
- **Darcy-Weisbach / Fricción de Darcy**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **Diámetro Rectangular Equivalente**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## Política de Privacidad y Resumen de Código Abierto

- **Política de Privacidad**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **Política de Datos**: Cero rastreo, cero telemetría y cero registros obligatorios en la distribución FOSS. Google Auth opcional y sincronización con Cloud Firestore para respaldos de proyectos Pro multi-dispositivo.

---

## Instrucciones de Compilación

```bash
# Clonar y compilar APK de depuración
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Licenciado bajo la Licencia Apache-2.0.
