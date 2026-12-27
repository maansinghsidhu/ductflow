# 개인정보 처리방침 — DuctFlow (`com.northfield.ductflow`)

**발효일:** 2026년 1월 1일  
**개발자:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**지원 연락처:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**온라인 정책 URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. 오프라인 우선 아키텍처 및 로컬 저장소

DuctFlow는 기본적으로 **100% 오프라인**으로 작동합니다. 모든 주거지 평면도, 방 열부하 블록, HVAC 부하 계산, Manual D 덕트 사이징 일정, 기본 설정 및 생성된 보고서(CSV, JSON 및 인허가 PDF)는 Android Room(SQLite) 및 Jetpack DataStore를 사용하여 기기에 로컬로 저장됩니다. 당사는 분석, 행동 원격 측정 또는 광고 식별자를 수집하지 않습니다.

## 2. 선택적 클라우드 동기화 및 인증

**설정 및 동기화**에서 **선택적 Google 로그인**을 활성화하기로 선택한 경우:
- 인증은 Android Credential Manager 및 Firebase Identity Platform(`ductflow-xfkfg` 테넌트)을 사용하여 백업된 주거지 작업을 계정과 연결합니다.
- 동기화된 주거지 프로젝트 문서는 인증된 사용자 UID만 액세스할 수 있는 격리된 Cloud Firestore 데이터베이스(`ductflow`)에 저장됩니다.
- 핵심 Manual J 및 Manual D 엔지니어링 도구는 로그인하지 않고도 완전히 사용할 수 있습니다.

## 3. AI 블루프린트 및 창문 일정 스캐너

**AI 블루프린트 스캐너**(Pro 기능) 내에서 권한이 필요 없는 **안드로이드 포토 피커**를 통해 이미지를 명시적으로 선택하는 경우:
- 선택한 평면도 또는 창문 일정 사진은 방 치수, 유리 면적, R-값 및 풍량 권장 사항을 추출할 목적으로만 HTTPS를 통해 **Firebase AI Logic (`gemini-2.5-flash`)**으로 안전하게 전송됩니다.
- 이미지는 백그라운드에서 액세스되지 않으며 광범위한 저장소 권한(`READ_MEDIA_IMAGES`)이 요청되지 않습니다.

## 4. 구독 및 Google Play 결제

Pro 구독(`ductflow_pro_monthly`, `ductflow_pro_yearly` 및 `ductflow_pro_lifetime`)은 **Google Play 결제**를 통해 안전하게 처리됩니다. DuctFlow는 결제 카드나 은행 세부 정보를 보거나, 수집하거나, 저장하지 않습니다.

## 5. 데이터 내보내기, 삭제 및 연락처

열린 CSV, JSON 또는 PDF 형식으로 언제든지 데이터를 내보내거나 앱 내에서 직접 프로젝트/방을 삭제할 수 있습니다. 선택적 클라우드 동기화 프로젝트 데이터 삭제를 요청하거나 개인정보 관련 질문이 있는 경우 `maanindersinghsidhu@gmail.com`으로 문의하세요.