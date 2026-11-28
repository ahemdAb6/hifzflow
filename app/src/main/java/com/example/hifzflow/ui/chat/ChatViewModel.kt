package com.example.hifzflow.ui.chat

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hifzflow.data.repositories.ChatRepository
import com.example.hifzflow.domain.models.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

data class ChatState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _state = mutableStateOf(ChatState())
    val state: State<ChatState> = _state

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || _state.value.isLoading) return

        val withUser = _state.value.messages + ChatMessage(question, isUser = true)
        _state.value = _state.value.copy(messages = withUser, isLoading = true)

        viewModelScope.launch {
            val reply = try {
                ChatMessage(repository.ask(withUser), isUser = false)
            } catch (e: Exception) {
                android.util.Log.e("HIFZ_TEST", "chat failed: ${e::class.java.simpleName} - ${e.message}", e)
                ChatMessage(friendlyError(e), isUser = false, isError = true)
            }
            val s = _state.value   // read AFTER the suspend call
            _state.value = s.copy(messages = s.messages + reply, isLoading = false)
        }
    }

    fun clear() {
        _state.value = ChatState()
    }

    private fun friendlyError(e: Exception): String = when {
        e is HttpException && e.code() == 429 -> "تم تجاوز الحد المجاني، حاول بعد قليل."
        e is HttpException && (e.code() == 400 || e.code() == 403) -> "مفتاح API غير صحيح. (${e.code()})"
        e is HttpException && e.code() == 404 -> "اسم النموذج غير صحيح. (404)"
        e is HttpException -> "خطأ في الخادم (${e.code()})."
        else -> "تحقق من الاتصال بالإنترنت وحاول مرة أخرى."
    }
}