# Datenschutzrichtlinie — DuctFlow (`com.northfield.ductflow`)

**Gültig ab:** 1. Januar 2026  
**Entwickler:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Support-Kontakt:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**Online-Richtlinien-URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Offline-First-Architektur & Lokaler Speicher

DuctFlow arbeitet standardmäßig zu **100 % offline**. Alle Wohnungs-Grundrisse, Raum-Wärmeblöcke, HVAC-Lastberechnungen, Manual D Kanalpläne, Einstellungen und generierten Berichte (CSV, JSON und Genehmigungs-PDFs) werden lokal auf Ihrem Gerät über Android Room (SQLite) und Jetpack DataStore gespeichert. Wir erheben keine Analysen, Verhaltens-Telemetrie oder Werbe-IDs.

## 2. Optionale Cloud-Synchronisierung & Authentifizierung

Wenn Sie in den **Studio-Einstellungen & Sync** die **Optionale Google-Anmeldung** aktivieren:
- Die Authentifizierung erfolgt über den Android Credential Manager und die Firebase Identity Platform (Mandant `ductflow-xfkfg`), ausschließlich um Ihre gesicherten Wohnungsaufträge Ihrem Konto zuzuordnen.
- Synchronisierte Wohnungs-Projektdokumente werden in einer isolierten Cloud Firestore-Datenbank (`ductflow`) gespeichert, auf die nur Ihre authentifizierte Benutzer-UID zugreifen kann.
- Die wesentlichen Manual J und Manual D Ingenieurwerkzeuge bleiben auch ohne Anmeldung zu 100 % nutzbar.

## 3. KI-Grundriss- & Fensterplan-Scanner

Wenn Sie im **KI-Grundriss-Scanner** (Pro-Funktion) über den berechtigungsfreien **Android Photo Picker** explizit ein Bild auswählen:
- Das ausgewählte Grundriss- oder Fensterplan-Foto wird per HTTPS sicher an **Firebase AI Logic (`gemini-2.5-flash`)** übermittelt, ausschließlich um strukturierte Raummaße, Glasflächen, R-Werte und Luftstrom-Empfehlungen zu extrahieren.
- Auf Bilder wird niemals im Hintergrund zugegriffen, und es werden keine umfassenden Speicherberechtigungen (`READ_MEDIA_IMAGES`) angefordert.

## 4. Abonnements & Google Play Billing

Pro-Abonnements (`ductflow_pro_monthly`, `ductflow_pro_yearly` und `ductflow_pro_lifetime`) werden sicher über **Google Play Billing** abgewickelt. DuctFlow sieht, sammelt oder speichert niemals Ihre Zahlungskartendaten oder Bankdaten.

## 5. Datenexport, Löschung & Kontakt

Sie können Ihre Daten jederzeit in offenen CSV-, JSON- oder PDF-Formaten exportieren oder Projekte/Räume direkt in der App löschen. Um die Löschung von Cloud-synchronisierten Projektdaten zu beantragen oder Datenschutzfragen zu stellen, wenden Sie sich an `maanindersinghsidhu@gmail.com`.
