# Política de Privacidad — DuctFlow (`com.northfield.ductflow`)

**Fecha de vigencia:** 1 de enero de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto de Soporte:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL de Política en Línea:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Arquitectura Offline y Almacenamiento Local

DuctFlow opera **100% sin conexión** por defecto. Todos los planos de residencias, bloques térmicos de habitaciones, cálculos de carga HVAC, horarios de conductos Manual D, preferencias y informes generados (CSV, JSON y PDF de permisos) se almacenan localmente en su dispositivo usando Android Room (SQLite) y Jetpack DataStore. No recopilamos análisis, telemetría de comportamiento ni identificadores publicitarios.

## 2. Sincronización en la Nube y Autenticación Opcionales

Si decide activar el **Inicio de sesión opcional con Google** en **Ajustes y Sincronización**:
- La autenticación utiliza Android Credential Manager y Firebase Identity Platform (inquilino `ductflow-xfkfg`) estrictamente para asociar sus trabajos de residencia respaldados con su cuenta.
- Los documentos de proyectos residenciales sincronizados se almacenan en una base de datos de Cloud Firestore aislada (`ductflow`) accesible solo para el UID de su usuario autenticado.
- Las herramientas de ingeniería principales Manual J y Manual D siguen siendo 100% utilizables sin iniciar sesión.

## 3. Escáner IA de Planos y Horarios de Ventanas

Cuando selecciona explícitamente una imagen a través del **Selector de Fotos de Android** (sin permisos) dentro del **Escáner de Planos IA** (función Pro):
- La foto del plano o del horario de ventanas seleccionada se transmite de forma segura mediante HTTPS a **Firebase AI Logic (`gemini-2.5-flash`)** únicamente para extraer dimensiones de habitaciones estructuradas, áreas de vidrio, valores R y recomendaciones de caudal.
- Las imágenes nunca se acceden en segundo plano y no se solicitan permisos de almacenamiento amplios (`READ_MEDIA_IMAGES`).

## 4. Suscripciones y Facturación de Google Play

Las suscripciones Pro (`ductflow_pro_monthly`, `ductflow_pro_yearly` y `ductflow_pro_lifetime`) se procesan de forma segura mediante **Google Play Billing**. DuctFlow nunca ve, recopila ni almacena los datos de su tarjeta de pago o banco.

## 5. Exportación de Datos, Eliminación y Contacto

Puede exportar sus datos en cualquier momento en formatos abiertos CSV, JSON o PDF, o eliminar proyectos/habitaciones directamente dentro de la aplicación. Para solicitar la eliminación de datos de proyectos sincronizados en la nube o realizar preguntas de privacidad, contacte a `maanindersinghsidhu@gmail.com`.
