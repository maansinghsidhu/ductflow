# DuctFlow (`ductflow`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #2 of 150 (Wave 1 · Position #2/30)
- **Package ID:** `com.northfield.ductflow`
- **Google Play Title (`<= 30` chars):** `DuctFlow: HVAC Load & Duct`
- **Cluster & Pillar:** `A1` — MEP Trades: Electrical, HVAC, Plumbing, Refrigeration & Solar Installers (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `ductflow-xfkfg`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `ductflow`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline HVAC block-load BTU estimator and equal-friction duct sizer built for phones
- **Competitor Gap Verified:** True Manual J tools like CoolCalc and Wrightsoft are web-based with tedious mobile forms, state loss on weak jobsite cell service, and $50-$59/user/month subscriptions or pay-per-report fees, while Play Store ductulators are disconnected single-purpose calculators.
- **Primary ASO Keyword:** `hvac load calculator`
- **Secondary ASO Keywords:** `ductulator cfm calculator`, `manual j block load app`, `hvac duct sizer offline`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Spatial Pan/Zoom Floor-Zone Canvas Studio**
- **Design Archetype:** Clean Thermal CAD Studio
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F3F6FA` · Dark Surface: `#0D1B2A`
  - Primary Accent: `#00838F` · Secondary Accent: `#FF6D00`
- **Typography Pairing:** Plus Jakarta Sans (UI/Room Cards) + IBM Plex Mono (BTU/CFM/WC Telemetry) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive dual-ring digital Ductulator dial and zoomable room thermal-block canvas showing live supply/return CFM balance bars and FPM noise-threshold zones.
- **Native Android Superpower:** App Shortcuts ('+ Room Load', 'Ductulator Dial') + Glance Home Widget showing active residence total heating/cooling BTU and static pressure target
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Offline ACCA Manual J-aligned residential block-load heat-gain/loss engine (conductive UA delta-T, solar SHGC fenestration, infiltration ACH, internal gains, and latent cooling) paired with Manual D equal-friction duct sizing (Darcy-Weisbach air friction loss per 100 ft, round-to-rectangular equivalent diameter De = 1.30*(a*b)^0.625 / (a+b)^0.25, FPM velocity checks, and register CFM split).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline residential block-load BTU estimator and equal-friction Ductulator with zero login wall and zero ads
- Interactive dual-ring digital Ductulator wheel synced with live room CFM and velocity warning bars
- Complete single-residence multi-room thermal & trunk/branch duct worksheet persisted offline
- Plain-text & CSV room CFM schedule export for sheet-metal shop fabrication

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`ductflow_pro_monthly`): `$6.99/mo`
  - Annual Subscription (`ductflow_pro_yearly`): `$49.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`ductflow_pro_lifetime`): `$79.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) floorplan/window-schedule photo extraction to room thermal blocks
- Multi-device project backup & estimator-to-installer sync via Firebase Auth + Cloud Firestore
- Branded homeowner & permit-office PDF heat-load + Manual D duct balancing report
- Unlimited multi-house job archive, climate-zone design-temp presets, and 2-stage vs. inverter heat-pump comparison matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal sketch/blueprint & equipment-tag analyzer via Firebase AI Logic (gemini-2.5-flash): import a floorplan image or window schedule photo via Photo Picker to extract room dimensions, glass areas, and R-values into structured JSON room blocks with duct balancing recommendations.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`hvac_projects`, `room_blocks`, `duct_schedules`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-block-load-room-entry.yaml`
- `.maestro/02-ductulator-friction-sizing.yaml`
- `.maestro/03-csv-schedule-export.yaml`
