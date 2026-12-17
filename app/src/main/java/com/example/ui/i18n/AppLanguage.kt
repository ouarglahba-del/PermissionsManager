package com.example.ui.i18n

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean
) {
    ARABIC(code = "ar", nativeLabel = "العربية", isRtl = true),
    ENGLISH(code = "en", nativeLabel = "English", isRtl = false),
    FRENCH(code = "fr", nativeLabel = "Français", isRtl = false)
}
