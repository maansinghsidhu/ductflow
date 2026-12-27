# DuctFlow (`com.northfield.ductflow`)

**DuctFlow** 是一款专为暖通空调 (HVAC) 承包商、机械检查员和现场技术人员构建的专业级、离线优先的 ACCA Manual J 住宅分块负荷 BTU 估算器与等摩擦 Manual D 风管尺寸设计工作室。

---

## 洁净的热力 CAD 工作室架构

- **空间楼层分区画布**：可平移和缩放的交互式房间热负荷块工作区，用于绘制围护结构传导负荷、开口部太阳能得热系数 (SHGC)、渗透风以及内部得热。
- **交互式数字风管计算盘**：自定义 Compose 环形计算尺，可将气流 (CFM)、等效圆/矩形风管尺寸、摩擦损失率 ($IWC / 100\text{ ft}$) 和空气流速 (FPM) 与噪声阈值警告进行实时同步。
- **零计费双层架构**：100% 离线免费 (Free) 层，支持单住宅多房间热负荷块编辑和钣金 CSV 制造明细表导出；专业 (Pro) 层解锁 Firebase AI 蓝图扫描、品牌化许可 PDF 报告和云端同步。

---

## Manual J 与 Manual D 工程方程式

### 1. Manual J 峰值分块负荷
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **传导热传输**：$\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **开口部太阳能得热**：$\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **渗透与通风**：$\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Manual D 等摩擦风管尺寸设计
- **达西-魏斯巴赫 / 达西摩擦**：$\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **等效矩形直径**：
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## 隐私政策与开源摘要

- **隐私政策**：[https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **数据政策**：在开源 (FOSS) 版本中，零跟踪、零遥测、零强制注册。为多设备专业项目备份提供可选的谷歌认证和 Cloud Firestore 同步。

---

## 构建说明

```bash
# 克隆并构建调试版 APK
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. 根据 Apache-2.0 许可证授权。