# 🔮 Today's Tarot (오늘의 타로)

**온디바이스 AI를 활용한 타로 운세 앱 - Gemini Nano & MediaPipe LLM 지원**

이 샘플 앱은 **온디바이스 AI (On-Device AI)**를 Android 앱에서 어떻게 활용하는지 보여주기 위한 데모 프로젝트입니다.  
서버 없이, 사용자의 기기에서 직접 AI 모델을 실행하여 개인화된 타로 운세를 제공합니다.

## 🎯 지원하는 AI 모델

이 앱은 **두 가지 온디바이스 AI 엔진**을 지원합니다:

| 모델              | 엔진                      | 특징                                         | 지원 기기            |
|-----------------|-------------------------|--------------------------------------------|------------------|
| **Gemini Nano** | ML Kit Prompt API       | • 자동 모델 관리<br>• 빠른 추론 속도<br>• 최신 Gemini 기술 | Pixel 9+ 등 지원 기기 |
| **Gemma 2B**    | MediaPipe LLM Inference | • 로컬 모델 파일 사용<br>• 완전한 오프라인<br>• 커스터마이징 가능 | 대부분의 Android 기기  |

<br/>

## 📱 앱 소개

사용자가 오늘의 고민을 입력하면, 타로 카드를 뽑아 AI가 그에 맞는 응원 메시지와 행운의 미션을 생성해주는 힐링 앱입니다.

### 주요 화면 흐름

1. **InputScreen**: 고민 입력
2. **SelectionScreen**: 타로 카드 선택
3. **LoadingScreen**: AI 추론 중
4. **ResultScreen**: 카드 해석 & 미션 표시

<br/>

---

## 🎯 이 앱의 목적

> **온디바이스 AI (On-Device AI)**를 실제 앱에서 어떻게 사용하는지 보여주는 샘플입니다.

- ✅ **Google MediaPipe LLM Inference API** 사용법 시연
- ✅ Gemma 2B 모델을 Android 기기에서 직접 실행
- ✅ 서버 없이 완전히 오프라인에서 동작하는 AI 앱

<br/>

---

## 🛠️ 기술 스택

| 분야        | 기술                                                           |
|-----------|--------------------------------------------------------------|
| **언어**    | Kotlin                                                       |
| **UI**    | Jetpack Compose + Material3                                  |
| **아키텍처**  | MVVM (ViewModel + StateFlow)                                 |
| **AI 엔진** | • ML Kit Prompt API (Gemini Nano)<br>• MediaPipe Tasks GenAI |
| **모델**    | • Gemini Nano (온디바이스)<br>• Gemma 2B (GPU INT8 quantized)     |
| **빌드**    | Gradle Kotlin DSL                                            |

<br/>

---

## 📦 프로젝트 구조

```
app/src/main/java/
├── pilju.android.todaytarot/
│   ├── MainActivity.kt                    # 앱 진입점 & 화면 전환 로직
│   └── ui/theme/                          # Compose 테마 (Color, Type, Theme)
│
└── com.example.mytarot/
    ├── ai/
    │   └── TarotAiManager.kt              # 🧠 핵심! AI 모델 로드 & 추론
    ├── model/
    │   ├── FortuneResult.kt               # 운세 결과 데이터 클래스
    │   └── TarotCard.kt                   # 타로 카드 데이터 클래스
    └── ui/
        ├── TarotViewModel.kt              # 상태 관리 (StateFlow)
        ├── InputScreen.kt                 # 고민 입력 화면
        ├── SelectScreen.kt                # 카드 선택 화면
        └── ResultScreen.kt                # 결과 화면
```

<br/>

---

## 🔥 핵심 코드 분석: 온디바이스 AI 사용법

### 0️⃣ AI 모델 선택하기

앱은 두 가지 AI 모델을 지원합니다. `TarotViewModel.kt`에서 선택할 수 있습니다:

```kotlin
class TarotViewModel(application: Application) : AndroidViewModel(application) {
    // 모델 타입 선택
    private val selectedModelType = AiModelType.GEMINI_NANO      // Gemini Nano 사용
    // private val selectedModelType = AiModelType.MEDIAPIPE_LLM  // MediaPipe 모델 사용
    
    private val aiManager = TarotAiManager(
        application.applicationContext,
        selectedModelType
    )
}
```

**모델 선택 가이드:**

- **Gemini Nano**: Pixel 9+ 등 지원 기기에서 권장 (자동 관리, 빠른 속도)
- **MediaPipe LLM**: 모든 Android 기기에서 사용 가능 (수동 모델 파일 필요)

### 1️⃣ Gemini Nano 사용하기 (ML Kit Prompt API)

```kotlin
// PromptApiClient.kt
suspend fun generateOnce(prompt: String): String {
    // 1. 모델 가용성 체크 (자동 다운로드 포함)
    if (!ensureModelAvailable()) {
        throw IllegalStateException("Gemini Nano not available")
    }

    // 2. AI 추론 실행 (단 한 줄!)
    val response = generativeModel.generateContent(prompt)
    
    // 3. 결과 추출
    return response.candidates.firstOrNull()?.text.orEmpty()
}
```

**핵심 포인트:**

- 모델 파일 관리 불필요 (자동 다운로드)
- `Generation.getClient()`로 클라이언트 생성
- 최신 Gemini 기술 활용

### 2️⃣ MediaPipe LLM 사용하기 (로컬 모델)

```kotlin
// TarotAiManager.kt
suspend fun initialize() {
    val options = LlmInference.LlmInferenceOptions.builder()
        .setModelPath(modelPath)        // 로컬 모델 경로
        .setMaxTokens(512)               // 최대 생성 토큰
        .build()

    llmInference = LlmInference.createFromOptions(context, options)
}

// AI 추론 실행
val response = llmInference?.generateResponse(prompt) ?: ""
```

**핵심 포인트:**

- 로컬 모델 파일 필요 (예: `gemma2-2b-it-gpu-int8.bin`)
- 완전한 오프라인 동작
- 모델 커스터마이징 가능

<br/>

### 3️⃣ AI 추론 실행 통합

`TarotAiManager`는 선택된 모델에 따라 자동으로 적절한 추론 방식을 사용합니다:

```kotlin
suspend fun getFortune(worry: String): FortuneResult = withContext(Dispatchers.IO) {
    val selectedCardKey = tarotDeck.random()
    val readableCardName = selectedCardKey.replace("_", " ")
    
    // 모델 타입에 따라 자동 분기
    return when (modelType) {
        AiModelType.GEMINI_NANO -> getFortuneWithGeminiNano(...)
        AiModelType.MEDIAPIPE_LLM -> getFortuneWithMediaPipe(...)
    }
}

// Gemini Nano 추론
private suspend fun getFortuneWithGeminiNano(...): FortuneResult {
    val prompt = """
        Role: Tarot Reader.
        Task: Create a NEW Korean response...
    """.trimIndent()
    
    val response = PromptApiClient.generateOnce(prompt)
    return FortuneResult(cardName, cardDescription = response.trim(), mission)
}

// MediaPipe 추론
private suspend fun getFortuneWithMediaPipe(...): FortuneResult {
    val prompt = """
        <start_of_turn>user
        Role: Tarot Reader...
        <end_of_turn>
        <start_of_turn>model
    """.trimIndent()
    
    val response = llmInference?.generateResponse(prompt) ?: ""
    return FortuneResult(cardName, cardDescription = response.trim(), mission)
}
```

**핵심 포인트:**

- 단일 인터페이스로 두 모델 지원
- Gemini Nano는 간단한 프롬프트, MediaPipe는 Gemma 포맷 사용
- Coroutine으로 백그라운드 처리

<br/>

### 4️⃣ ViewModel에서 AI 호출

```kotlin
class TarotViewModel(application: Application) : AndroidViewModel(application) {
    // 모델 타입 선택
    private val selectedModelType = AiModelType.GEMINI_NANO
    
    private val aiManager = TarotAiManager(
        application.applicationContext,
        selectedModelType
    )
    
    init {
        // MediaPipe 모델 사용시 초기화 필요
        if (selectedModelType == AiModelType.MEDIAPIPE_LLM) {
            viewModelScope.launch {
                aiManager.initialize()
            }
        }
    }
    
    fun pickCard() {
        viewModelScope.launch {
            _screenState.value = ScreenState.LOADING
            val result = aiManager.getFortune(_worryText.value)  // AI 호출
            _fortuneResult.value = result
            _screenState.value = ScreenState.RESULT
        }
    }
}
```

**핵심 포인트:**

- 모델 타입에 따라 조건부 초기화
- `viewModelScope.launch`로 비동기 실행
- StateFlow로 UI 상태 관리

<br/>

---

## 🚀 빌드 & 실행 가이드

### 방법 1: Gemini Nano 사용하기 (권장)

**사전 요구사항:**

- Pixel 9 이상 또는 [지원 기기](https://developers.google.com/ml-kit/genai#device-support)
- Android Studio Hedgehog (2023.1.1) 이상
- Android SDK 26 이상

**설정 방법:**

1. `TarotViewModel.kt`에서 모델 타입 확인:

```kotlin
private val selectedModelType = AiModelType.GEMINI_NANO  // 기본값
```

2. 앱 빌드 & 실행:

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

3. 첫 실행 시 Gemini Nano가 자동으로 다운로드됩니다 (약 1-2분 소요)

**장점:**

- ✅ 모델 파일 관리 불필요
- ✅ 자동 업데이트
- ✅ 빠른 추론 속도

---

### 방법 2: MediaPipe LLM 사용하기 (모든 기기)

**사전 요구사항:**

- 대부분의 Android 기기 (물리 디바이스 권장)
- 로컬 모델 파일 필요

**1단계: AI 모델 파일 다운로드**

Gemma 모델을 [Kaggle](https://www.kaggle.com/models/google/gemma/tfLite/)
또는 [AI Edge](https://ai.google.dev/edge/mediapipe/solutions/genai/llm_inference) 페이지에서 다운로드하세요.

**추천 모델:**

- `gemma2-2b-it-gpu-int8.bin` (약 2.5GB) - 더 정확한 결과
- `gemma-3-270m-it-int8.task` (약 400MB) - 가벼운 버전

**2단계: 모델 파일을 기기에 업로드**

```bash
# 1. 모델 파일을 기기의 임시 디렉토리로 push
adb push gemma2-2b-it-gpu-int8.bin /data/local/tmp/

# 2. 파일 권한 설정
adb shell chmod 644 /data/local/tmp/gemma2-2b-it-gpu-int8.bin

# 3. 파일이 잘 들어갔는지 확인
adb shell ls -lh /data/local/tmp/
```

> **⚠️ 주의:** `/data/local/tmp/` 경로는 디버그 빌드에서만 접근 가능합니다.  
> 실제 배포 시에는 앱의 내부 저장소 (`context.filesDir`)로 복사하는 로직이 필요합니다.

**3단계: 모델 타입 변경**

`TarotViewModel.kt`에서 모델 타입을 변경하세요:

```kotlin
private val selectedModelType = AiModelType.MEDIAPIPE_LLM  // MediaPipe 사용
```

**4단계: 앱 빌드 & 실행**

```bash
# Gradle 빌드
./gradlew assembleDebug

# 앱 설치
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 실행
adb shell am start -n pilju.android.todaytarot/.MainActivity
```

또는 Android Studio에서 `Run` 버튼을 클릭하세요!

**장점:**

- ✅ 모든 Android 기기에서 동작
- ✅ 완전한 오프라인
- ✅ 모델 커스터마이징 가능

<br/>

---

## 📂 주요 파일 설명

### `TarotAiManager.kt` - AI 엔진 핵심

- Gemini Nano & MediaPipe LLM 통합 관리 클래스
- 모델 타입에 따라 자동으로 적절한 추론 방식 선택
- 78장의 타로 카드 덱 관리 (Major Arcana + 4 Suits)
- 프롬프트 생성 및 응답 처리 담당

### `PromptApiClient.kt` - Gemini Nano 클라이언트

- ML Kit Prompt API 래퍼
- 모델 가용성 체크 및 자동 다운로드
- 스트리밍/논스트리밍 추론 지원

### `TarotViewModel.kt` - 상태 관리

- `StateFlow`로 화면 상태 관리
- `INPUT` → `SELECTION` → `LOADING` → `RESULT` 플로우 제어
- AI 호출을 Coroutine으로 비동기 처리

### `MainActivity.kt` - 화면 전환

- Jetpack Compose로 UI 구성
- Navigation 라이브러리 없이 간단한 `when` 분기로 화면 전환
- Material3 테마 적용

### `InputScreen.kt` / `SelectScreen.kt` / `ResultScreen.kt`

- Compose UI 컴포넌트
- Material3 디자인 (둥근 버튼, 카드 그림자, 베이지 테마)
- 78장의 타로 카드 이미지를 동적으로 로드

<br/>

---

## 🎨 UI/UX 특징

- **컬러 테마**: 따뜻한 베이지 & 골드 컬러 (힐링 컨셉)
- **타이포그래피**: Material3 기본 폰트 + 미션 섹션에 Cursive 폰트
- **애니메이션**: 로딩 시 CircularProgressIndicator
- **다국어 지원**: 한국어(`values-ko`) 및 영어(`values`) 리소스 제공

<br/>

---

## 🧪 테스트 시나리오

### 정상 동작 테스트

1. 앱 실행 → "취업이 될까?" 입력
2. 카드 선택 → AI 추론 대기 (3~10초)
3. 결과 화면에서 카드 이미지, 해석, 미션 확인
4. "다시하기" 버튼 클릭 → 처음 화면으로 돌아가기

### 에러 핸들링 테스트

- **모델 파일 없음**: 더미 메시지 표시 (앱 크래시 방지)
- **AI 추론 실패**: Try-Catch로 에러 메시지 반환
- **빈 입력**: 버튼 비활성화 (실제로는 `isNotBlank()` 체크)

<br/>

---

## 🤔 FAQ

### Q1. Gemini Nano와 MediaPipe 모델, 어느 것을 사용해야 하나요?

**A.** 상황에 따라 다릅니다:

| 상황             | 추천 모델             | 이유               |
|----------------|-------------------|------------------|
| Pixel 9+ 기기 보유 | **Gemini Nano**   | 자동 관리, 빠른 속도     |
| 다양한 기기 지원 필요   | **MediaPipe LLM** | 모든 Android 기기 지원 |
| 완전한 오프라인 필요    | **MediaPipe LLM** | 로컬 모델 파일 사용      |
| 프로토타입 빠른 개발    | **Gemini Nano**   | 설정 간편            |

### Q2. 왜 `/data/local/tmp/`에 모델을 넣나요? (MediaPipe)

**A.** 샘플 앱이므로 간편하게 테스트하기 위한 방법입니다. 실제 배포 시에는:

- APK의 `assets/` 폴더에 모델 추가 (용량 주의!)
- 또는 앱 최초 실행 시 다운로드 후 내부 저장소에 저장

### Q3. 에뮬레이터에서도 동작하나요?

**A.**

- **Gemini Nano**: 에뮬레이터에서 지원 안 됨 (물리 기기 필수)
- **MediaPipe LLM**: 동작은 하지만 **매우 느립니다** (GPU 가속 필요)

### Q4. 두 모델의 추론 속도 차이는?

**A.** (Pixel 9 Pro 기준)

- **Gemini Nano**: 약 2-3초
- **MediaPipe Gemma 2B**: 약 5-10초

기기 성능에 따라 차이가 있을 수 있습니다.

### Q5. iOS 버전도 있나요?

**A.** 이 샘플은 Android 전용입니다. iOS에서는:

- **Gemini Nano**: 향후 지원 예정 (2025년)
- **로컬 모델**: Core ML이나 TensorFlow Lite 사용

### Q6. 다른 AI 모델로 교체 가능한가요?

**A.**

- **Gemini Nano**: ML Kit에서 제공하는 모델만 사용 가능
- **MediaPipe**: Gemma, Phi-2 등 호환 모델로 교체 가능  
  → `TarotAiManager.kt`의 `modelPath` 변수 수정

### Q7. 상용 앱에 사용해도 되나요?

**A.** 예! 단, 다음 사항을 고려하세요:

| 체크 항목  | Gemini Nano  | MediaPipe LLM          |
|--------|--------------|------------------------|
| 라이선스   | Google 이용약관  | Apache 2.0 (상업적 사용 가능) |
| APK 용량 | 영향 없음        | 모델 파일 크기만큼 증가          |
| 기기 호환성 | 제한적 (지원 기기만) | 대부분의 기기                |
| 업데이트   | 자동           | 수동 (새 모델 배포 필요)        |

<br/>

---

## 📚 참고 자료

### Gemini Nano (ML Kit)

- [ML Kit Prompt API 공식 문서](https://developers.google.com/ml-kit/genai/prompt/android)
- [ML Kit GenAI API 개요](https://developers.google.com/ml-kit/genai)
- [지원 기기 목록](https://developers.google.com/ml-kit/genai#device-support)

### MediaPipe LLM

- [Google AI Edge - MediaPipe LLM Inference](https://ai.google.dev/edge/mediapipe/solutions/genai/llm_inference/android)
- [MediaPipe Tasks GenAI API Docs](https://developers.google.com/mediapipe/api/solutions/java/com/google/mediapipe/tasks/genai)
- [Gemma Model on Kaggle](https://www.kaggle.com/models/google/gemma)

### 기타

- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Android On-Device AI Blog](https://android-developers.googleblog.com/)

<br/>

---

## 📄 라이선스

이 프로젝트는 **Apache 2.0 License** 하에 배포됩니다.  
타로 카드 이미지는 퍼블릭 도메인(Rider-Waite 덱)을 사용했습니다.

<br/>

---

## 👨‍💻 개발자

**pilju.bae**  
이 샘플 앱에 대한 질문이나 피드백은 이슈로 남겨주세요!

---

## 🌟 더 알아보기

### 온디바이스 AI의 장점

- ✅ **개인정보 보호**: 서버에 데이터를 보내지 않음
- ✅ **오프라인 동작**: 인터넷 연결 불필요
- ✅ **빠른 응답**: 네트워크 지연 없음
- ✅ **비용 절감**: 서버 운영 비용 제로

### 이 기술을 활용할 수 있는 분야

- 📝 일기 앱 (감정 분석)
- 🎓 언어 학습 앱 (문법 교정)
- 💬 채팅봇 (고객 지원)
- 🖼️ 이미지 캡션 생성
- 🎵 음악 추천 시스템

---

**Happy Coding! 🚀**
