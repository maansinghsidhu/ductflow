# プライバシーポリシー — DuctFlow (`com.northfield.ductflow`)

**発効日:** 2026年1月1日  
**開発者:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**サポート連絡先:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**オンラインポリシーURL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. オフラインファーストアーキテクチャとローカルストレージ

DuctFlowはデフォルトで**100%オフライン**で動作します。すべての住居の平面図、部屋の熱負荷ブロック、HVAC負荷計算、Manual Dダクトサイジングスケジュール、設定、および生成されたレポート（CSV、JSON、許可証PDF）は、Android Room（SQLite）およびJetpack DataStoreを使用してデバイス上にローカルに保存されます。当社は、アナリティクス、行動テレメトリ、広告識別子を収集しません。

## 2. オプションのクラウド同期と認証

**設定 & 同期**で**オプションのGoogleサインイン**を有効にすることを選択した場合：
- 認証にはAndroid Credential ManagerおよびFirebase Identity Platform（`ductflow-xfkfg`テナント）を使用し、バックアップされた住居案件をアカウントに紐づけます。
- 同期された住居プロジェクトドキュメントは、認証されたユーザーUIDのみがアクセスできる独立したCloud Firestoreデータベース（`ductflow`）に保存されます。
- コアのManual JおよびManual Dエンジニアリングツールは、サインインしなくても完全にご利用いただけます。

## 3. AI図面および窓スケジュールスキャナー

**AI図面スキャナー**（Pro機能）内で、権限不要の**Androidフォトピッカー**経由で明示的に画像を選択した場合：
- 選択された平面図または窓スケジュールの写真は、部屋の寸法、開口部面積、R値、および風量の推奨事項を抽出する目的でのみ、HTTPS経由で**Firebase AI Logic (`gemini-2.5-flash`)**に安全に送信されます。
- 画像がバックグラウンドでアクセスされることはなく、広範なストレージ権限（`READ_MEDIA_IMAGES`）が要求されることもありません。

## 4. サブスクリプションとGoogle Play課金

Proサブスクリプション（`ductflow_pro_monthly`、`ductflow_pro_yearly`、および`ductflow_pro_lifetime`）は、**Google Play課金**によって安全に処理されます。DuctFlowがお客様の支払いカードや銀行詳細を見る、収集する、保存することは一切ありません。

## 5. データのエクスポート、削除、および連絡先

いつでもオープンなCSV、JSON、またはPDF形式でデータをエクスポートしたり、アプリ内でプロジェクトや部屋を直接削除したりできます。オプションのクラウド同期されたプロジェクトデータの削除リクエストやプライバシーに関する質問については、`maanindersinghsidhu@gmail.com`までお問い合わせください。