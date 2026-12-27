# Privacy Policy — DuctFlow (`com.northfield.ductflow`)

**Effective Date:** January 1, 2026  
**Developer:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Support Contact:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**Online Policy URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Offline-First Architecture & Local Storage

DuctFlow operates **100% offline** by default. All residence floor plans, room thermal blocks, HVAC load calculations, Manual D duct sizing schedules, preferences, and generated reports (CSV, JSON, and permit PDFs) are stored locally on your device using Android Room (SQLite) and Jetpack DataStore. We do not collect analytics, behavioral telemetry, or advertising identifiers.

## 2. Optional Cloud Sync & Authentication

If you choose to enable **Optional Google Sign-In** in **Settings & Sync**:
- Authentication uses Android Credential Manager and Firebase Identity Platform (`ductflow-xfkfg` tenant) strictly to associate your backed-up residence jobs with your account.
- Synced residence project documents are stored in an isolated Cloud Firestore database (`ductflow`) accessible only to your authenticated user UID.
- Core Manual J and Manual D engineering tools remain fully usable without signing in.

## 3. AI Blueprint & Window Schedule Scanner

When you explicitly select an image via the zero-permission **Android Photo Picker** inside **AI Blueprint Scanner** (Pro feature):
- The selected floorplan or window-schedule photo is transmitted securely over HTTPS to **Firebase AI Logic (`gemini-2.5-flash`)** solely to extract structured room dimensions, glazing areas, R-values, and airflow recommendations.
- Images are never accessed in the background and no broad storage (`READ_MEDIA_IMAGES`) permissions are requested.

## 4. Subscriptions & Google Play Billing

Pro subscriptions (`ductflow_pro_monthly`, `ductflow_pro_yearly`, and `ductflow_pro_lifetime`) are processed securely by **Google Play Billing**. DuctFlow never sees, collects, or stores your payment card or bank details.

## 5. Data Export, Deletion & Contact

You can export your data anytime in open CSV, JSON, or PDF formats, or delete projects/rooms directly inside the app. To request deletion of optional cloud-synced project data or ask privacy questions, contact `maanindersinghsidhu@gmail.com`.
