package com.example.model

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isRtl: Boolean = false
) {
    ENGLISH("en", "English", "English", false),
    URDU("ur", "Urdu", "اردو", true),
    HINDI("hi", "Hindi", "हिन्दी", false),
    ARABIC("ar", "Arabic", "العربية", true),
    SPANISH("es", "Spanish", "Español", false),
    FRENCH("fr", "French", "Français", false),
    CHINESE("zh", "Chinese", "中文", false),
    PORTUGUESE("pt", "Portuguese", "Português", false),
    BENGALI("bn", "Bengali", "বাংলা", false),
    INDONESIAN("id", "Indonesian", "Bahasa Indonesia", false);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}
