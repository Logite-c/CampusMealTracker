# 캠퍼스 식단 관리 (`CampusMealTracker`)

> **2026-2학기 모바일소프트웨어 기말 프로젝트 (12조: 권기윤, 신승연)**  
> Jetpack Compose와 Room 기반의 학생 식당 개인 식단 · 영양 균형 관리 Android 애플리케이션  
> **시연 영상 (YouTube)**: https://youtu.be/AeqxtJPkTTU

---

## 1. 앱 소개 및 주요 기능

매일 먹는 학생식당 메뉴와 음식/반찬을 기록하고, 하루 및 최근 1달간의 영양 균형(칼로리, 탄수화물, 단백질, 지방)을 한눈에 확인할 수 있는 앱입니다.

1. **음식 입력하기 (`음식 입력` 탭)**
   - 식사 날짜(`YYYY-MM-DD`), 시간(`HH:mm`), 식사 종류(`조식`, `중식`, `석식`, `간식/음료`), 메모 입력
   - 갤러리 음식 사진 선택 및 앱 내부 저장소 영구 보존(`PickVisualMedia` + Coil `AsyncImage`)
   - 식약처 공공 DB 기반 **100종 음식·반찬 검색** 및 카테고리 필터 + 섭취량(`g`) 입력
   - 음식/반찬을 담을 때마다 **실시간 칼로리(kcal) 및 탄·단·지(g / 비율 바) 미리보기** 즉시 계산
2. **식사 보여주기 (`식사 목록` 탭)**
   - **일별 요약 헤더**: 날짜별 총 섭취 열량(`kcal`) 및 끼니 수 요약
   - **식사 카드**: 음식 사진 썸네일, 식사 날짜/시간, 식사 종류, 음식 목록 표시
   - **상세 보기 다이얼로그**: 카드 터치 시 확대 사진, 음식·반찬별 g수·열량·탄단지 상세 내역 확인 및 삭제
3. **식사 분석하기 (`식사 분석` 탭)**
   - **최근 1달(30일) 총 칼로리** 및 전체 탄·단·지 비율 시각화
   - **식사 종류별(`조식`, `중식`, `석식`, `간식/음료`)** 1달간 섭취 열량 바 차트 및 영양소 분석
4. **공공데이터 출처 표시**
   - 상단 배너 및 입력/분석 화면에 **식품의약품안전처 식품영양성분 데이터베이스 (공공데이터포털)** 출처 명시

---

## 2. 영양 데이터 출처

- **출처**: 식품의약품안전처 식품영양성분 데이터베이스 (공공데이터포털)
- 학생식당 및 대학생 일상 식단에서 자주 섭취하는 **100종 음식 데이터**(`밥/면류`, `국/찌개류`, `주찬(육류/생선)`, `반찬/김치`, `분식/패스트푸드`, `간식/음료`)를 `MfdsFoodRepository`에 탑재하여 오프라인에서도 즉시 데모 및 검색이 가능하도록 구성했습니다.

---

## 3. 아키텍처 및 기술 스택

- **UI**: Jetpack Compose + Material 3 + Custom Canvas Bar Chart + Coil 2
- **데이터 영속성**: Room (`MealRecordEntity` ↔ `MealItemEntity` 1:N 관계, `Flow` 실시간 관찰)
- **아키텍처**: UI Layer (`Screen` + `MealViewModel`) → Domain Layer (`NutritionCalculator`) → Data Layer (`MealRepository`, `FoodNutritionRepository`, `AppContainer` 수동 DI)

---

## 4. 설치 및 실행 방법

### Android Studio에서 실행
1. Android Studio에서 `CampusMealTracker` 폴더를 엽니다.
2. Gradle Sync 완료 후 에뮬레이터(API 26 이상) 또는 실기기에 실행(`Run 'app'`)합니다.
3. 앱 우측 상단 **`데모 채우기`** 버튼을 누르면 최근 1달치 학생식당 샘플 식단이 자동 등록되어 목록·상세·분석 화면을 바로 확인할 수 있습니다.

### 터미널에서 빌드 및 테스트 실행
```powershell
# 로컬 단위 테스트 + Robolectric Compose UI 테스트 실행
.\gradlew.bat testDebugUnitTest

# Debug APK 및 AndroidTest APK 빌드
.\gradlew.bat assembleDebug assembleDebugAndroidTest
```

---

## 5. 테스트 구성 (총 20개 자동화 테스트)

- **로컬 단위 테스트 (16개)**:
  - `NutritionCalculatorTest` (10개): 100g/210g 비례 계산, 0/음수 방어, 다중 반찬 합산, 일별 요약/끼니 수 집계, 30일 경계 필터링, 4종 식사 타입별 분석, 탄단지 열량 비율, 식약처 100종 DB 무결성 및 검색/필터 검증
  - `MealRepositoryAndViewModelTest` (6개): In-Memory Room 1:N 저장·Flow 관찰·Cascade 삭제, `MealViewModel` 실시간 미리보기, 저장 후 폼 초기화, 반응형 일별/월별 갱신, 데모 시드 검증
- **Compose UI 테스트 (4개)**:
  - `CampusMealUiTest` (`src/test`) & `CampusMealInstrumentedUiTest` (`src/androidTest`): 음식 추가 시 실시간 칼로리 미리보기 갱신, 일별 요약 및 식사 카드 클릭 시 상세 다이얼로그 표시, 1달 분석 및 4종 식사 타입 카드 표시, 공공데이터 출처 배너 표시 검증

---

## 6. 팀원 역할 분담 (12조)

- **권기윤 (2023111959)**: 프로젝트 아키텍처 설계, `NutritionCalculator` 도메인 로직, Room 1:N DB 및 `MfdsFoodRepository` 100종 데이터 구축, 단위/Compose UI 테스트 작성, 전체 앱 통합
- **신승연**: UI/UX 화면 구성(식사 입력·목록·분석 탭 Material 3 디자인), 음식 사진 선택/저장 흐름, 1달 식단 데모 시나리오 검증 및 `README.md`/시연 정리

---

## 7. 팀원별 Vibe Coding 사용 프롬프트 목록

### 권기윤 (2023111959) — 아키텍처, 데이터/도메인 로직, 자동화 테스트
1. **프로젝트 구조 및 Room 1:N 영속성 설계**
   > *"학생 식당 개인 식단 관리 앱을 Jetpack Compose와 Room(`MealRecordEntity` ↔ `MealItemEntity` 1:N CASCADE 관계, `AppContainer` 수동 DI) 구조로 설계하고, 날짜·시간·사진·음식·반찬별 g수 입력 시 실시간으로 탄·단·지가 계산되는 MVVM 구조를 만들어줘."*
   - 결과: `MealDatabase`, `OfflineMealRepository`, `AppContainer`, `MealViewModel` 구현
2. **식약처 공공데이터 기반 100종 음식 Repository 구축**
   > *"식품의약품안전처 식품영양성분 데이터베이스(공공데이터포털)를 기준으로 학생식당 및 대학생 일상 식단 100종(밥/면류, 국/찌개류, 주찬, 반찬/김치, 분식/패스트푸드, 간식/음료)을 중복 없는 ID와 100g당 열량·탄수화물·단백질·지방 데이터로 구성해줘."*
   - 결과: `MfdsFoodRepository` (정확히 100종 + 카테고리 필터/검색 + 출처 문자열) 구현
3. **영양소 비례 계산 및 30일·식사종류별 분석 도메인 로직**
   > *"음식 100g 기준 영양성분을 섭취량(g)에 비례해 계산하고(0 이하 방어), 날짜별 끼니 수·총 열량 요약 및 최근 30일(`referenceDate` 포함 경계) 총 칼로리와 조식·중식·석식·간식/음료별 합산을 계산하는 `NutritionCalculator`를 작성해줘."*
   - 결과: `NutritionCalculator` 순수 도메인 함수군 및 `macroRatioPercent` 비율 계산 구현
4. **로컬 단위 테스트 16개 작성 및 Room 비동기 테스트 동기화**
   > *"`NutritionCalculator` 경계값/비율/100종 DB 무결성 단위 테스트 10개와, In-Memory Room + `MealViewModel`의 실시간 미리보기·저장·Cascade 삭제를 검증하는 테스트 6개를 작성해줘. Room 코루틴 실행기가 `runTest`의 `StandardTestDispatcher`와 어긋나는 문제는 `setQueryExecutor(Runnable::run)`와 `setTransactionExecutor(Runnable::run)`으로 해결해줘."*
   - 결과: `NutritionCalculatorTest`(10개) + `MealRepositoryAndViewModelTest`(6개) 총 16개 통과
5. **Compose UI 테스트 (Robolectric 4개 + AndroidJUnit4 2개) 및 스크롤 안정화**
   > *"입력 화면 실시간 칼로리 미리보기, 식사 목록 일별 요약 및 상세 다이얼로그 열기, 1달 분석 4종 식사 카드, 식약처 출처 배너를 검증하는 Compose UI 테스트를 작성하고, `LazyColumn` 아래에 있는 노드는 `performScrollToNode`로 스크롤한 뒤 검증하도록 수정해줘."*
   - 결과: `CampusMealUiTest`(4개) 통과 및 `CampusMealInstrumentedUiTest`(2개) 동기화
6. **Gradle 빌드 및 Debug/AndroidTest APK 검증**
   > *"OpenJDK 17 + Android SDK 35 환경에서 `testDebugUnitTest`, `assembleDebug`, `assembleDebugAndroidTest`를 실행해 20개 전체 로컬 테스트와 APK 생성이 오류 없이 통과하는지 검증해줘."*
   - 결과: `app-debug.apk` 및 `app-debug-androidTest.apk` 빌드 및 20/20 테스트 통과 확인

### 신승연 (2024112182) — Material 3 UI/UX, 사진 저장 흐름, 1달 분석 시각화, 데모/문서
1. **Material 3 캠퍼스 테마 및 3개 하단 탭 네비게이션 구성**
   > *"따뜻한 캠퍼스 톤의 Material 3 컬러 테마(`CampusMealTheme`)와 3개 하단 탭(식사 목록, 음식 입력, 식사 분석)을 구성하고, 상단에 공공데이터 출처 배너(`DataSourceBanner`)와 `데모 채우기` 버튼을 배치해줘."*
   - 결과: `Theme.kt`, `CampusMealApp.kt`, `DataSourceBanner` 구현
2. **음식 입력 화면 실시간 미리보기 및 커스텀 섭취량(g) UX 개선**
   > *"`AddMealScreen` 상단에 실시간 탄·단·지 비율 바와 총 kcal 미리보기 카드를 고정 배치하고, 100종 음식 목록에서 `+ 기본g` 빠른 담기뿐 아니라 음식 카드를 터치해 원하는 섭취량(g)을 직접 입력해 담을 수 있도록 구현해줘."*
   - 결과: `AddMealScreen.kt` 카드 선택 하이라이트 + 직접 g수 입력 및 빠른 담기 동시 지원
3. **음식 사진 선택 및 앱 내부 저장소 영구 보존**
   > *"Android Photo Picker(`PickVisualMedia`)로 선택한 음식 사진을 앱 내부 저장소(`filesDir/meal_photos`)로 복사해 권한 만료 없이 목록과 상세 다이얼로그에서 Coil `AsyncImage`로 안정적으로 표시해줘."*
   - 결과: `copyUriToInternalStorage` 및 `MealPhotoThumbnail` 구현
4. **식사 목록 일별 요약 헤더 및 상세 보기 다이얼로그**
   > *"`MealListScreen`에서 날짜별 총 열량과 끼니 수 요약 헤더(`DailySummaryHeader`)를 보여주고, 각 식사 카드를 터치하면 확대 사진과 음식·반찬별 g수·탄단지·kcal 내역 및 삭제 버튼이 포함된 `MealDetailDialog`를 띄워줘."*
   - 결과: `MealListScreen.kt` 및 `Components.kt` (`MealDetailDialog`) 구현
5. **최근 1달 식사 분석 및 Canvas 막대 차트 시각화**
   > *"`AnalysisScreen`에서 최근 30일 총 칼로리와 전체 탄·단·지 비율 바를 표시하고, `조식`, `중식`, `석식`, `간식/음료` 4종별 섭취 열량 비율을 Custom `Canvas` 둥근 막대 차트와 영양소 카드로 시각화해줘."*
   - 결과: `AnalysisScreen.kt` (`MealTypeAnalysisCard`, `MacroRatioBar`) 구현
6. **1달 데모 시나리오 시드 및 README 정리**
   > *"시연 영상에서 즉시 목록·상세·1달 분석 화면을 확인할 수 있도록 최근 1달치 학생식당 샘플 데이터를 한 번에 채워주는 `seedDemoMonthData` 기능과 프로젝트 `README.md`를 정리해줘."*
   - 결과: `OfflineMealRepository.seedDemoMonthData` 및 최종 `README.md` 완성
