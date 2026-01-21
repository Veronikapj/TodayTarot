// PromptApiClient.kt
package com.example.mytarot.ai

import android.util.Log
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel

private const val TAG = "PromptApi"

object PromptApiClient {

    // ML Kit Prompt API의 Gemini Nano용 클라이언트
    private val generativeModel: GenerativeModel by lazy {
        // 문서 그대로: Generation.getClient()
        Generation.getClient()
    }

    /**
     * Gemini Nano가 이 디바이스에서 사용 가능한지 보장.
     * - 이미 다운로드 되어 있으면 true
     * - 다운로드 가능한 상태면 다운로드 수행
     * - 지원 안 되면 false
     */
    suspend fun ensureModelAvailable(): Boolean {
        return when (val status = generativeModel.checkStatus()) {
            FeatureStatus.AVAILABLE -> {
                Log.d(TAG, "Gemini Nano already available")
                true
            }

            FeatureStatus.DOWNLOADABLE -> {
                Log.d(TAG, "Gemini Nano downloadable, start download")
                var downloaded = false
                try {
                    generativeModel.download().collect { s ->
                        when (s) {
                            is DownloadStatus.DownloadStarted -> {
                                Log.d(TAG, "starting download for Gemini Nano")
                            }

                            is DownloadStatus.DownloadProgress -> {
                                Log.d(TAG, "Nano ${s.totalBytesDownloaded} bytes downloaded")
                            }

                            DownloadStatus.DownloadCompleted -> {
                                Log.d(TAG, "Gemini Nano download complete")
                                downloaded = true
                            }

                            is DownloadStatus.DownloadFailed -> {
                                Log.e(TAG, "Nano download failed: ${s.e.message}")
                                throw s.e
                            }
                        }
                    }
                } catch (e: GenAiException) {
                    Log.e(TAG, "Download error", e)
                    downloaded = false
                }
                downloaded
            }

            FeatureStatus.DOWNLOADING -> {
                Log.d(TAG, "Gemini Nano is currently downloading")
                // 실제 앱이라면 다운로드 진행 상황을 UI에 보여줄 수도 있음
                false
            }

            FeatureStatus.UNAVAILABLE -> {
                Log.w(TAG, "Gemini Nano UNAVAILABLE on this device")
                false
            }

            else -> {
                Log.w(TAG, "Unknown FeatureStatus: $status")
                false
            }
        }
    }

    /**
     * 단순 텍스트 프롬프트 → 전체 응답 한 번에 받기 (non-streaming)
     */
    suspend fun generateOnce(prompt: String): String {
        if (!ensureModelAvailable()) {
            throw IllegalStateException("Gemini Nano not available on this device")
        }

        // 문서 예시: generativeModel.generateContent("...")
        val response = generativeModel.generateContent(prompt)

        // 첫 candidate의 첫 텍스트 파트 추출
        return response.candidates.firstOrNull()?.text.orEmpty()
    }

    /**
     * 스트리밍으로 한 글자/한 덩어리씩 받아보고 싶을 때
     * onChunk: 새로 도착한 텍스트 조각
     */
    suspend fun generateStreaming(
        prompt: String,
        onChunk: (String) -> Unit
    ): String {
        if (!ensureModelAvailable()) {
            throw IllegalStateException("Gemini Nano not available on this device")
        }

        var full = ""

        // 문서 예시: generateContentStream("...").collect { chunk -> ... } :contentReference[oaicite:4]{index=4}
        generativeModel.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.candidates.firstOrNull()?.text.orEmpty()
            if (delta.isNotEmpty()) {
                onChunk(delta)
                full += delta
            }
        }

        return full
    }
}
