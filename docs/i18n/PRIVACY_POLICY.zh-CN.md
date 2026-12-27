# 隐私政策 — DuctFlow (`com.northfield.ductflow`)

**生效日期：** 2026年1月1日  
**开发者：** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**支持联系方式：** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**在线政策网址：** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. 离线优先架构与本地存储

DuctFlow 默认**100% 离线**运行。所有住宅平面图、房间热负荷块、HVAC 负荷计算、Manual D 风管尺寸明细表、偏好设置以及生成的报告（CSV、JSON 和许可 PDF）均使用 Android Room (SQLite) 和 Jetpack DataStore 本地存储在您的设备上。我们不收集任何分析数据、行为遥测或广告标识符。

## 2. 可选的云端同步与认证

如果您选择在**设置与同步**中启用**可选谷歌登录**：
- 认证使用 Android Credential Manager 和 Firebase Identity Platform（`ductflow-xfkfg` 租户），严格用于将您备份的住宅作业与您的账户关联。
- 同步的住宅项目文档存储在仅限您的已认证用户 UID 访问的独立 Cloud Firestore 数据库（`ductflow`）中。
- 核心的 Manual J 和 Manual D 工程工具无需登录即可完全使用。

## 3. AI 蓝图与窗户日程表扫描仪

当您在**AI 蓝图扫描仪**（专业版功能）内通过无需权限的**Android 照片选择器**显式选择图像时：
- 所选的平面图或窗户日程表照片会通过 HTTPS 安全传输至 **Firebase AI Logic (`gemini-2.5-flash`)**，仅用于提取房间尺寸、玻璃面积、R 值和气流建议。
- 绝不会在后台访问图像，也不会请求宽泛的存储权限（`READ_MEDIA_IMAGES`）。

## 4. 订阅与 Google Play 计费

专业版订阅（`ductflow_pro_monthly`、`ductflow_pro_yearly` 和 `ductflow_pro_lifetime`）由 **Google Play 计费**安全处理。DuctFlow 绝不会看到、收集或存储您的支付卡或银行详细信息。

## 5. 数据导出、删除与联系方式

您可以随时以开放的 CSV、JSON 或 PDF 格式导出数据，或直接在应用内删除项目/房间。如需请求删除可选的云端同步项目数据或询问隐私相关问题，请联系 `maanindersinghsidhu@gmail.com`。