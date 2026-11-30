package com.example.core.i18n

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val bcp47: String,
    val nativeName: String,
    val englishName: String,
    val shortBadge: String
) {
    TAMIL("ta", "ta-IN", "தமிழ்", "Tamil", "த"),
    ENGLISH("en", "en-IN", "English", "English", "EN"),
    TELUGU("te", "te-IN", "తెలుగు", "Telugu", "తె"),
    KANNADA("kn", "kn-IN", "ಕನ್ನಡ", "Kannada", "ಕ"),
    MALAYALAM("ml", "ml-IN", "മലയാളം", "Malayalam", "മ"),
    HINDI("hi", "hi-IN", "हिन्दी", "Hindi", "हि"),
    BENGALI("bn", "bn-IN", "বাংলা", "Bengali", "বা"),
    MARATHI("mr", "mr-IN", "मराठी", "Marathi", "म"),
    PUNJABI("pa", "pa-IN", "ਪੰਜਾਬੀ", "Punjabi", "ਪੰ"),
    GUJARATI("gu", "gu-IN", "ગુજરાતી", "Gujarati", "ગુ"),
    ODIA("or", "or-IN", "ଓଡ଼ିଆ", "Odia", "ଓ");

    fun toLocale(): Locale = Locale.forLanguageTag(bcp47)

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}
