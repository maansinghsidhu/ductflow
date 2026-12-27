# DuctFlow (`com.northfield.ductflow`)

**DuctFlow**는 HVAC 계약업체, 기계 검사관 및 현장 기술자를 위해 구축된 전문가용 오프라인 우선 ACCA Manual J 주거용 블록 부하 BTU 추정기 및 동일 마찰 Manual D 덕트 사이징 스튜디오입니다.

---

## 깔끔한 써멀 CAD 스튜디오 아키テク처

- **공간 바닥-존 캔버스**: 전도성 외피 부하, 개구부 태양열 취득 계수(SHGC), 침기 및 내부 발열을 매핑하는 팬 및 줌 대화형 방 열부하 블록 작업 공간입니다.
- **대화형 디지털 덕터레이터 다이얼**: 풍량(CFM), 등가 원형/사각 덕트 치수, 마찰 손실률($IWC / 100\text{ ft}$), 공기 속도(FPM)를 소음 임계값 경고와 함께 동기화하는 맞춤형 Compose 슬라이드 원형 자입니다.
- **제로 결제 2계층 아키テクチャ**: 단일 주거지 다중 방 열부하 블록 편집 및 판금 CSV 제조 일정 내보내기가 가능한 100% 오프라인 무료(Free) 계층; Pro 계층에서는 Firebase AI 블루프린트 스캔, 브랜드 인허가용 PDF 보고서 및 클라우드 동기화 잠금이 해제됩니다.

---

## Manual J 및 Manual D 엔지니어링 방정식

### 1. Manual J 피크 블록 부하
$$\dot{q}_{\text{total}} = \dot{q}_{\text{cond}} + \dot{q}_{\text{solar}} + \dot{q}_{\text{inf}} + \dot{q}_{\text{internal}}$$
- **전도성 전달**: $\dot{q}_{\text{cond}} = U \cdot A \cdot \Delta T_{\text{equivalent}}$
- **개구부 태양열 취득**: $\dot{q}_{\text{solar}} = A_{\text{fen}} \cdot \text{SHGC} \cdot \text{CLGF}$
- **침기 및 환기**: $\dot{q}_{\text{sens}} = 1.08 \cdot \text{CFM} \cdot \Delta T$, $\dot{q}_{\text{lat}} = 4.84 \cdot \text{CFM} \cdot \Delta W$

### 2. Manual D 동일 마찰 덕트 사이징
- **다르시-바이스바흐 / 다르시 마찰**: $\Delta P_f = f \cdot \left(\frac{L}{D_h}\right) \cdot \left(\frac{\rho v^2}{2}\right)$
- **등가 사각 직경**: 
$$D_e = 1.30 \cdot \frac{(a \cdot b)^{0.625}}{(a + b)^{0.25}}$$

---

## 개인정보 처리방침 및 오픈소스 요약

- **개인정보 처리방침**: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)
- **데이터 정책**: FOSS 배포판에서는 추적, 원격 측정, 강제 가입이 전혀 없습니다. 멀티 디바이스 Pro 프로젝트 백업을 위한 선택적 Google 인증 및 Cloud Firestore 동기화가 제공됩니다.

---

## 빌드 지침

```bash
# 복제 및 디버그 APK 빌드
git clone https://github.com/northfield-software-ltd/ductflow.git
cd ductflow
./gradlew assembleFossDebug
```

© 2026 Northfield Software LTD. Apache-2.0 라이선스에 따라 라이선스가 부여됩니다.