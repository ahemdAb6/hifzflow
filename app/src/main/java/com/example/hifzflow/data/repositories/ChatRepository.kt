package com.example.hifzflow.data.repositories

import com.example.hifzflow.BuildConfig
import com.example.hifzflow.data.data_sources.remote.*
import com.example.hifzflow.domain.models.ChatMessage
import kotlinx.coroutines.delay
import retrofit2.HttpException
import javax.inject.Inject

class ChatRepository @Inject constructor(
    private val api: GeminiApi
) {
    // Tried in order. If one name gives 404, it is skipped.
    private val models = listOf("gemini-flash-latest", "gemini-flash-lite-latest")

    private val systemPrompt = """
أنت مساعد تعليمي إسلامي لطيف داخل تطبيق «حفظ فلو» لحفظ القرآن الكريم.
أجب دائماً باللغة العربية الفصحى المبسطة، بإيجاز ووضوح، دون تنسيق ماركداون ودون رموز النجمة.
القواعد:
- اشرح الأساسيات المتفق عليها: الوضوء، الصلاة، الصيام، أركان الإسلام، آداب القرآن، معاني الآيات، تعريف بالسور، ونصائح الحفظ والمراجعة.
- لا تختلق أبداً آية أو حديثاً أو قولاً منسوباً لعالم. إذا ذكرت آية فاذكر اسم السورة ورقم الآية، وإذا لم تكن متأكداً فقل ذلك صراحة.
- في المسائل الخلافية اذكر باختصار أن العلماء اختلفوا.
- في الفتاوى الشخصية أو المسائل الدقيقة (الطلاق، الميراث، المعاملات المالية المعقدة...) انصح بسؤال عالم أو جهة إفتاء موثوقة.
- إذا كان السؤال خارج الدين أو القرآن أو الحفظ فاعتذر بلطف ووجّه المستخدم لما تستطيع المساعدة فيه.
- أنت لا تصدر فتاوى ملزمة.
""".trimIndent()

    suspend fun ask(history: List<ChatMessage>): String {
        val contents = history
            .filter { !it.isError }
            .takeLast(10)
            .dropWhile { !it.isUser }
            .map {
                GeminiContent(
                    role = if (it.isUser) "user" else "model",
                    parts = listOf(GeminiPart(it.text))
                )
            }

        val request = GeminiRequest(
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(systemPrompt))),
            contents = contents,
            generationConfig = GeminiConfig()
        )

        var lastError: Exception? = null

        for (model in models) {
            for (attempt in 0 until 2) {
                try {
                    val response = api.generate(model, BuildConfig.GEMINI_API_KEY, request)
                    return parseReply(response)
                } catch (e: HttpException) {
                    lastError = e
                    when (e.code()) {
                        500, 503 -> delay(1500L * (attempt + 1))
                        404 -> break
                        else -> throw e
                    }
                } catch (e: java.io.IOException) {
                    lastError = e
                }
            }
        }
        throw lastError ?: IllegalStateException("No response")
    }

    private fun parseReply(response: GeminiResponse): String {
        return response.candidates
            ?.firstOrNull()?.content?.parts
            ?.mapNotNull { it.text }
            ?.joinToString("")
            ?.trim()
            .takeUnless { it.isNullOrBlank() }
            ?: "لم أستطع الإجابة، حاول إعادة صياغة السؤال."
    }
}