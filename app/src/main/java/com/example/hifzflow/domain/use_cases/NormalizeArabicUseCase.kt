package com.example.hifzflow.domain.use_cases

import javax.inject.Inject

class NormalizeArabicUseCase @Inject constructor() {

    operator fun invoke(input: String): String {
        return input
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace(Regex("[\\u06D6-\\u06ED]"), "")
            .replace("\u0640", "")
            .replace(Regex("[أإآٱ]"), "ا")
            .replace("ة", "ه")
            .replace("ى", "ي")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}