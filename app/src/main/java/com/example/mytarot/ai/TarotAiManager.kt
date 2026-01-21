package com.example.mytarot.ai

import android.content.Context
import android.util.Log
import com.example.mytarot.model.FortuneResult
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pilju.android.todaytarot.R
import java.io.File
import java.util.Locale

// AI 모델 타입 정의
enum class AiModelType {
    GEMINI_NANO,    // ML Kit Prompt API (Gemini Nano)
    MEDIAPIPE_LLM   // MediaPipe LLM Inference (로컬 모델 파일)
}

class TarotAiManager(
    private val context: Context,
    private val modelType: AiModelType = AiModelType.MEDIAPIPE_LLM // 기본값: Gemini Nano
) {

    private val tarotDeck = listOf(
        // Major Arcana (22장)
        "the_fool", "the_magician", "the_high_priestess", "the_empress", "the_emperor",
        "the_hierophant", "the_lovers", "the_chariot", "strength", "the_hermit",
        "wheel_of_fortune", "justice", "the_hanged_man", "death", "temperance",
        "the_devil", "the_tower", "the_star", "the_moon", "the_sun",
        "judgement", "the_world",

        // Wands (14장)
        "ace_of_wands", "two_of_wands", "three_of_wands", "four_of_wands", "five_of_wands",
        "six_of_wands", "seven_of_wands", "eight_of_wands", "nine_of_wands", "ten_of_wands",
        "page_of_wands", "knight_of_wands", "queen_of_wands", "king_of_wands",

        // Cups (14장)
        "ace_of_cups", "two_of_cups", "three_of_cups", "four_of_cups", "five_of_cups",
        "six_of_cups", "seven_of_cups", "eight_of_cups", "nine_of_cups", "ten_of_cups",
        "page_of_cups", "knight_of_cups", "queen_of_cups", "king_of_cups",

        // Swords (14장)
        "ace_of_swords", "two_of_swords", "three_of_swords", "four_of_swords", "five_of_swords",
        "six_of_swords", "seven_of_swords", "eight_of_swords", "nine_of_swords", "ten_of_swords",
        "page_of_swords", "knight_of_swords", "queen_of_swords", "king_of_swords",

        // Pentacles (14장)
        "ace_of_pentacles", "two_of_pentacles", "three_of_pentacles", "four_of_pentacles", "five_of_pentacles",
        "six_of_pentacles", "seven_of_pentacles", "eight_of_pentacles", "nine_of_pentacles", "ten_of_pentacles",
        "page_of_pentacles", "knight_of_pentacles", "queen_of_pentacles", "king_of_pentacles"
    )

    // 🛡️ AI가 미션을 빼먹었을 때 사용할 '비상용 미션 리스트'
    private val fallbackMissions = listOf(
        "좋아하는 노래 한 곡 듣고 시작하기 🎵",
        "지금 당장 창문 열고 공기 마시기 🌿",
        "거울 보고 나에게 윙크 한번 날리기 😉",
        "가장 최근 대화한 친구에게 이모티콘 보내기 💌",
        "물 한 잔 시원하게 마시기 💧",
        "1분 동안 아무 생각 없이 멍 때리기 😶‍🌫️",
        "기지개 쭉 펴고 어깨 돌리기 💪"
    )

    // MediaPipe LLM Inference용 변수들
    private var llmInference: LlmInference? = null

    // 모델 파일이 저장된 경로 (Device File Explorer로 넣은 경로)
    /**
     * 파일 넣기
     * adb push gemma-2b-it-gpu-int4.bin /data/local/tmp/
     * 권한 설정
     * adb shell chmod 644 /data/local/tmp/gemma-2b-it-gpu-int4.bin
     * 잘 들어갔는지 확인
     * adb shell ls -lh /data/local/tmp/
     */
//    private val modelPath = "/data/local/tmp/gemma2-2b-it-gpu-int8.bin"
    private val modelPath = "/data/local/tmp/Phi-4-mini-instruct_multi-prefill-seq_q8_ekv1280.task"

    /**
     * MediaPipe LLM 모델 초기화 (앱 시작시 혹은 최초 실행시 호출 필요)
     */
    suspend fun initialize() {
        withContext(Dispatchers.IO) {
            if (modelType != AiModelType.MEDIAPIPE_LLM) {
                Log.d("TarotAiManager", "MediaPipe LLM initialization skipped (using ${modelType})")
                return@withContext
            }

            if (llmInference != null) return@withContext

            val file = File(modelPath)
            if (!file.exists()) {
                Log.e("TarotAiManager", context.getString(R.string.ai_model_not_found, modelPath))
                return@withContext
            }

            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelPath)
                .setMaxTokens(512) // 답변 길이 제한
                .build()

            llmInference = LlmInference.createFromOptions(context, options)
            Log.d("TarotAiManager", "MediaPipe LLM initialized successfully")
        }
    }

    suspend fun getFortune(worry: String): FortuneResult = withContext(Dispatchers.IO) {
        // 랜덤으로 카드 한 장 뽑기
        val selectedCardKey = tarotDeck.random() // 예: "ace_of_cups"

        // AI에게 알려주기 위해 이름을 예쁘게 변환 (예: "Ace of cups")
        val readableCardName = selectedCardKey.replace("_", " ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

        Log.d("TarotAiManager", "Selected card: $readableCardName, Model: $modelType")

        // 선택된 모델 타입에 따라 다른 추론 실행
        return@withContext when (modelType) {
            AiModelType.GEMINI_NANO -> getFortuneWithGeminiNano(
                worry,
                selectedCardKey,
                readableCardName
            )

            AiModelType.MEDIAPIPE_LLM -> getFortuneWithMediaPipe(
                worry,
                selectedCardKey,
                readableCardName
            )
        }
    }

    /**
     * Gemini Nano (ML Kit Prompt API)를 사용한 점괘 생성
     */
    private suspend fun getFortuneWithGeminiNano(
        worry: String,
        selectedCardKey: String,
        readableCardName: String
    ): FortuneResult {
        val prompt = """
            System: You are a close friend and a Tarot Counselor.
            
            Instructions:
            1. Analyze the [Input Card] to give advice on the [Input Worry].
            2. Speak in **casual Korean (Banmal)** like a close friend.
            3. Be warm, empathetic, and encouraging.
            4. Keep it short (2~3 sentences).
        
            --- Example ---
            Input Worry: "내일 시험이라 너무 떨려."
            Input Card: "The Sun"
            Output: 걱정하지 마! The Sun 카드는 최고의 성공을 의미하거든. 네 노력이 곧 빛을 발할 테니까, 자신감 갖고 시험 잘 봐!
            --- End of Example ---
        
            Input Worry: "$worry"
            Input Card: "$readableCardName"
            Output:
        """.trimIndent()

        return try {
            // PromptApiClient를 사용하여 AI 추론 실행
            var response = PromptApiClient.generateOnce(prompt)

            // 청소: 앞뒤 군더더기 제거
            if (response.contains("Output:")) response = response.substringAfterLast("Output:")
            response = response.trim()

            FortuneResult(
                cardName = selectedCardKey,
                cardDescription = response,
                mission = fallbackMissions.random()
            )
        } catch (e: IllegalStateException) {
            // Gemini Nano를 사용할 수 없는 경우
            Log.e("TarotAiManager", "Gemini Nano not available", e)
            FortuneResult(
                cardName = context.getString(R.string.ai_demo_card_name),
                cardDescription = context.getString(R.string.ai_demo_description),
                mission = context.getString(R.string.ai_demo_mission)
            )
        } catch (e: Exception) {
            // 기타 오류 발생시
            Log.e("TarotAiManager", "Error generating fortune with Gemini Nano", e)
            FortuneResult(
                cardName = context.getString(R.string.ai_error_card_name),
                cardDescription = context.getString(R.string.ai_error_description),
                mission = context.getString(R.string.ai_error_mission)
            )
        }
    }

    /**
     * MediaPipe LLM Inference를 사용한 점괘 생성
     */
    private suspend fun getFortuneWithMediaPipe(
        worry: String,
        selectedCardKey: String,
        readableCardName: String
    ): FortuneResult {
        // 모델이 로드되지 않았으면 초기화 시도
        if (llmInference == null) initialize()

        // 모델 파일이 없거나 초기화 실패시 더미 데이터 반환
        if (llmInference == null) {
            return FortuneResult(
                cardName = context.getString(R.string.ai_demo_card_name),
                cardDescription = context.getString(R.string.ai_demo_description),
                mission = context.getString(R.string.ai_demo_mission)
            )
        }

        // MediaPipe용 프롬프트 (Gemma 포맷)
        val prompt = """
            <start_of_turn>user
            Role: Tarot Reader.
            Task: Create a NEW Korean response based on the user's card and worry.
            Input Worry: "$worry"
            Input Card: "$readableCardName"
            
            --- Example Start ---
            Input Worry: "내일 시험이라 너무 떨려."
            Input Card: "The Sun"
            Output: 걱정하지 마! The Sun 카드는 최고의 성공을 의미해. 너의 노력은 빛을 발할 거야. 자신감을 가져! 
            --- Example End ---
            
            Output:
            <end_of_turn>
            <start_of_turn>model
        """.trimIndent()

        return try {
            // AI 추론 실행
            var response = llmInference?.generateResponse(prompt) ?: ""

            // 청소: 앞뒤 군더더기 제거
            if (response.contains("Output:")) response = response.substringAfterLast("Output:")
            response = response.trim()

            FortuneResult(
                cardName = selectedCardKey,
                cardDescription = response,
                mission = fallbackMissions.random()
            )
        } catch (e: Exception) {
            Log.e("TarotAiManager", "Error generating fortune with MediaPipe", e)
            FortuneResult(
                cardName = context.getString(R.string.ai_error_card_name),
                cardDescription = context.getString(R.string.ai_error_description),
                mission = context.getString(R.string.ai_error_mission)
            )
        }
    }
}



