# DuctFlow (`com.northfield.ductflow`)

**DuctFlow**は、HVAC業者、機械検査官、および現場技術者向けに構築された、プロ仕様かつオフラインファーストのACCA Manual J住宅ブロック負荷BTU推算・等摩擦Manual Dダクトサイジングスタジオです。

---

## クリーンなサーマルCADスタジオアーキテクチャ

- **空間型床面ゾーンキャンバス**: 伝導性外皮負荷、開口部日射熱取得率（SHGC）、侵入空気、内部発熱をマッピングする、パン＆ズーム可能なインタラクティブな部屋の熱負荷ブロックワークスペース。
- **双方向デジタルダクトレーターダイヤル**: 風量（CFM）、等価丸・矩形ダクト寸法、摩擦損失率（$IWC / 100\text{ ft}$）、空気速度（FPM）を騒音制限警告とともに同期する、カスタムCompose製スライド式円形定規。
- **ゼロ課金2階層アーキテクチャ**: 単一住居の複数部屋の熱負荷ブロック編集および板金CSV製造スケジュールエクスポートが可能な100%オフラインの無料（Free）階層；Pro階層ではFirebase AI図面スキャン、ブランド入り許可証用PDFレポート、クラウド同期のロックが解除されます。

---

## Manual J & Manual D エンジニアリング方程式

### 1. Manual J ピークブロック負荷
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **伝導伝熱**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **開口部日射熱取得**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **侵入および換気**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Manual D 等摩擦ダクトサイジング
- **ダルシー・ワイスバッハ / ダルシー摩擦**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **等価矩形直径**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## プライバシーポリシー & オープンソース概要

- **プライバシーポリシー**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **データポリシー**: FOSSディストリビューションでは、トラッキング、テレメトリ、強制的なサインアップは一切ありません。複数端末でのPro案件バックアップ用に、オプションのGoogle認証およびCloud Firestore同期が用意されています。

---

## ビルド手順

```bash
# クローンしてデバッグ用APKをビルド
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Apache-2.0ライセンスのもとでライセンスされています。