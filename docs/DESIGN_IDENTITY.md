# Clean Thermal CAD Studio — DuctFlow Design Identity

## 1. Brand Archetype & Mood
- **Archetype:** *Clean Thermal CAD Studio* — an architectural mechanical-drafting instrument built for HVAC estimators, duct fabricators, and residential load auditors on bright jobsites or dimly lit attics/mechanical rooms.
- **Core UX Navigation Paradigm:** **Spatial Pan/Zoom Floor-Zone Canvas Studio** — zero generic tab clones. A persistent CAD Telemetry Ribbon crowns a 3-mode studio rail (`Floor Studio`, `Ductulator`, `Schedule`) with tablet/landscape adaptive side-rail support (`WindowSizeClass`).

## 2. Verified WCAG >= 4.5:1 Color System
- **Brand Anchors:** Primary Thermal Cyan `#00838F` · Secondary Burner Amber `#FF6D00`
- **Light Theme (Daylight Blueprint Paper):**
  - `background`: `#F3F6FA` (Blueprint Paper)
  - `surface`: `#FFFFFF` · `surfaceVariant`: `#E4ECF4` (Drafting Grid Card)
  - `onBackground` / `onSurface`: `#0D1B2A` (>= 14:1 contrast)
  - `onSurfaceVariant`: `#3E4F61` (> 7.0:1 contrast)
  - `primary`: `#006D77` with `onPrimary`: `#FFFFFF` (6.0:1 contrast; `primaryContainer`: `#CBEFF3`, `onPrimaryContainer`: `#002C31`)
  - `secondary`: `#C24E00` with `onSecondary`: `#FFFFFF` (5.0:1 contrast; `secondaryContainer`: `#FFE0C7`, `onSecondaryContainer`: `#291100`)
  - `tertiary`: `#1D5B9E` with `onTertiary`: `#FFFFFF` (> 6.0:1 contrast)
- **Dark Theme (Night Mechanical Room):**
  - `background`: `#0D1B2A` (Midnight Blueprint)
  - `surface`: `#132437` · `surfaceVariant`: `#1C3147`
  - `onBackground` / `onSurface`: `#EEF4FA` (> 13:1 contrast)
  - `onSurfaceVariant`: `#B5C5D6` (> 6.5:1 contrast)
  - `primary`: `#4DD0E1` with `onPrimary`: `#00282D` (> 9.0:1 contrast; `primaryContainer`: `#004D56`, `onPrimaryContainer`: `#B8F2FA`)
  - `secondary`: `#FF9142` with `onSecondary`: `#291100` (> 8.0:1 contrast; `secondaryContainer`: `#5C2600`, `onSecondaryContainer`: `#FFDCC4`)
- **Material You Dynamic Color:** Supported as an optional toggle in Settings (default `false` so DuctFlow's Thermal CAD palette remains unmistakable).

## 3. Typography Pairing & Tabular Numerals
- **UI & Room Cards:** `Plus Jakarta Sans` (variable weight `400`–`700`, bundled offline in `res/font/plus_jakarta_sans.ttf`).
- **Telemetry, BTU/CFM/WC Readouts & Duct Gauges:** `IBM Plex Mono` (`400`, `500`, `600`, `700`, bundled offline in `res/font/ibm_plex_mono_*.ttf`) with `fontFeatureSettings = "tnum"` enforced on every numeric readout, slider label, dial badge, and schedule cell.
- **150% Font-Scale Resilience:** All badges, studio rail items, and CAD cards expand vertically via `heightIn(min = 48.dp)` and `FlowRow`/flexible wrapping without clipping.

## 4. Signature Interactive `Canvas` & Tactile Haptics
1. **Zoomable Thermal-Block Floor Canvas:** Multi-touch pan/zoom (`detectTransformGestures`) blueprint grid rendering each room as a scaled thermal envelope block with live Supply/Return CFM balance bars and FPM acoustic zone color coding (`<=600 FPM` Quiet Teal, `600–800 FPM` Optimal Cyan, `800–950 FPM` Caution Amber, `>950 FPM` Noisy Crimson).
2. **Dual-Ring Digital Ductulator Dial:** Custom rotary `Canvas` dial where dragging the outer ring dials CFM (`50–2500`) or Friction Rate (`0.04–0.25 in. w.g./100 ft`) with `HapticFeedbackType.TextHandleMove` ticks while the inner ring sweeps Equivalent Round Diameter (`4"–24"`), Velocity (`FPM`), and Rectangular Equivalent (`W × H`).

## 5. Native Android Superpowers
- **App Shortcuts (`res/xml/shortcuts.xml`):** `+ Room Load` (opens Floor Studio and launches room editor) and `Ductulator Dial` (jumps directly to the rotary Ductulator).
- **Jetpack Glance Home Widget (`DuctFlowWidget`):** Resizable blueprint card displaying the active residence name, Total Cooling BTU/h, Total Heating BTU/h, Total CFM, and Target Static Pressure (`in. w.g.`), syncing automatically on every calculation update.
