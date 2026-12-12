package com.example.localization

enum class LanguageRegion {
    BASE,
    EUROPEAN,
    ASIAN,
    AFRICA_MIDDLE_EAST
}

/**
 * Supported App UI Languages (27 languages/locales) with metadata, ISO/BCP-47 codes,
 * layout directions (RTL for Arabic), voice locale tags, and regional grouping.
 */
enum class AppLanguage(
    val code: String,
    val displayName: String,
    val englishName: String,
    val nativeName: String,
    val flag: String,
    val isRtl: Boolean,
    val bcp47Tag: String,
    val voiceLocaleTag: String,
    val region: LanguageRegion
) {
    // Base Languages
    ARABIC(
        code = "ar",
        displayName = "العربية",
        englishName = "Arabic",
        nativeName = "العربية (RTL)",
        flag = "🇸🇦",
        isRtl = true,
        bcp47Tag = "ar",
        voiceLocaleTag = "ar-SA",
        region = LanguageRegion.BASE
    ),
    ENGLISH(
        code = "en",
        displayName = "English",
        englishName = "English",
        nativeName = "English (LTR)",
        flag = "🇺🇸",
        isRtl = false,
        bcp47Tag = "en-US",
        voiceLocaleTag = "en-US",
        region = LanguageRegion.BASE
    ),

    // European Languages
    FRENCH(
        code = "fr",
        displayName = "Français",
        englishName = "French",
        nativeName = "Français (France)",
        flag = "🇫🇷",
        isRtl = false,
        bcp47Tag = "fr-FR",
        voiceLocaleTag = "fr-FR",
        region = LanguageRegion.EUROPEAN
    ),
    GERMAN(
        code = "de",
        displayName = "Deutsch",
        englishName = "German",
        nativeName = "Deutsch (Deutschland)",
        flag = "🇩🇪",
        isRtl = false,
        bcp47Tag = "de-DE",
        voiceLocaleTag = "de-DE",
        region = LanguageRegion.EUROPEAN
    ),
    SPANISH_ES(
        code = "es-ES",
        displayName = "Español (España)",
        englishName = "Spanish (Spain)",
        nativeName = "Español de España",
        flag = "🇪🇸",
        isRtl = false,
        bcp47Tag = "es-ES",
        voiceLocaleTag = "es-ES",
        region = LanguageRegion.EUROPEAN
    ),
    SPANISH_419(
        code = "es-419",
        displayName = "Español (Latinoamérica)",
        englishName = "Spanish (Latin America)",
        nativeName = "Español de Latinoamérica",
        flag = "🇲🇽",
        isRtl = false,
        bcp47Tag = "es-419",
        voiceLocaleTag = "es-MX",
        region = LanguageRegion.EUROPEAN
    ),
    ITALIAN(
        code = "it",
        displayName = "Italiano",
        englishName = "Italian",
        nativeName = "Italiano (Italia)",
        flag = "🇮🇹",
        isRtl = false,
        bcp47Tag = "it-IT",
        voiceLocaleTag = "it-IT",
        region = LanguageRegion.EUROPEAN
    ),
    PORTUGUESE_BR(
        code = "pt-BR",
        displayName = "Português (Brasil)",
        englishName = "Portuguese (Brazil)",
        nativeName = "Português do Brasil",
        flag = "🇧🇷",
        isRtl = false,
        bcp47Tag = "pt-BR",
        voiceLocaleTag = "pt-BR",
        region = LanguageRegion.EUROPEAN
    ),
    PORTUGUESE_PT(
        code = "pt-PT",
        displayName = "Português (Portugal)",
        englishName = "Portuguese (Portugal)",
        nativeName = "Português Europeu",
        flag = "🇵🇹",
        isRtl = false,
        bcp47Tag = "pt-PT",
        voiceLocaleTag = "pt-PT",
        region = LanguageRegion.EUROPEAN
    ),
    RUSSIAN(
        code = "ru",
        displayName = "Русский",
        englishName = "Russian",
        nativeName = "Русский (Россия)",
        flag = "🇷🇺",
        isRtl = false,
        bcp47Tag = "ru-RU",
        voiceLocaleTag = "ru-RU",
        region = LanguageRegion.EUROPEAN
    ),
    DUTCH(
        code = "nl",
        displayName = "Nederlands",
        englishName = "Dutch",
        nativeName = "Nederlands (Nederland)",
        flag = "🇳🇱",
        isRtl = false,
        bcp47Tag = "nl-NL",
        voiceLocaleTag = "nl-NL",
        region = LanguageRegion.EUROPEAN
    ),
    POLISH(
        code = "pl",
        displayName = "Polski",
        englishName = "Polish",
        nativeName = "Polski (Polska)",
        flag = "🇵🇱",
        isRtl = false,
        bcp47Tag = "pl-PL",
        voiceLocaleTag = "pl-PL",
        region = LanguageRegion.EUROPEAN
    ),
    TURKISH(
        code = "tr",
        displayName = "Türkçe",
        englishName = "Turkish",
        nativeName = "Türkçe (Türkiye)",
        flag = "🇹🇷",
        isRtl = false,
        bcp47Tag = "tr-TR",
        voiceLocaleTag = "tr-TR",
        region = LanguageRegion.EUROPEAN
    ),
    SWEDISH(
        code = "sv",
        displayName = "Svenska",
        englishName = "Swedish",
        nativeName = "Svenska (Sverige)",
        flag = "🇸🇪",
        isRtl = false,
        bcp47Tag = "sv-SE",
        voiceLocaleTag = "sv-SE",
        region = LanguageRegion.EUROPEAN
    ),

    // Asian Languages
    CHINESE_CN(
        code = "zh-CN",
        displayName = "简体中文",
        englishName = "Chinese (Simplified)",
        nativeName = "简体中文 (中国大陆)",
        flag = "🇨🇳",
        isRtl = false,
        bcp47Tag = "zh-CN",
        voiceLocaleTag = "zh-CN",
        region = LanguageRegion.ASIAN
    ),
    CHINESE_TW(
        code = "zh-TW",
        displayName = "繁體中文 (台灣)",
        englishName = "Chinese (Traditional, Taiwan)",
        nativeName = "繁體中文 (台灣)",
        flag = "🇹🇼",
        isRtl = false,
        bcp47Tag = "zh-TW",
        voiceLocaleTag = "zh-TW",
        region = LanguageRegion.ASIAN
    ),
    CHINESE_HK(
        code = "zh-HK",
        displayName = "繁體中文 (香港)",
        englishName = "Chinese (Traditional, Hong Kong)",
        nativeName = "繁體中文 (香港)",
        flag = "🇭🇰",
        isRtl = false,
        bcp47Tag = "zh-HK",
        voiceLocaleTag = "zh-HK",
        region = LanguageRegion.ASIAN
    ),
    JAPANESE(
        code = "ja",
        displayName = "日本語",
        englishName = "Japanese",
        nativeName = "日本語 (日本)",
        flag = "🇯🇵",
        isRtl = false,
        bcp47Tag = "ja-JP",
        voiceLocaleTag = "ja-JP",
        region = LanguageRegion.ASIAN
    ),
    KOREAN(
        code = "ko",
        displayName = "한국어",
        englishName = "Korean",
        nativeName = "한국어 (대한민국)",
        flag = "🇰🇷",
        isRtl = false,
        bcp47Tag = "ko-KR",
        voiceLocaleTag = "ko-KR",
        region = LanguageRegion.ASIAN
    ),
    HINDI(
        code = "hi",
        displayName = "हिन्दी",
        englishName = "Hindi",
        nativeName = "हिन्दी (भारत)",
        flag = "🇮🇳",
        isRtl = false,
        bcp47Tag = "hi-IN",
        voiceLocaleTag = "hi-IN",
        region = LanguageRegion.ASIAN
    ),
    INDONESIAN(
        code = "id",
        displayName = "Bahasa Indonesia",
        englishName = "Indonesian",
        nativeName = "Bahasa Indonesia",
        flag = "🇮🇩",
        isRtl = false,
        bcp47Tag = "id-ID",
        voiceLocaleTag = "id-ID",
        region = LanguageRegion.ASIAN
    ),
    THAI(
        code = "th",
        displayName = "ไทย",
        englishName = "Thai",
        nativeName = "ภาษาไทย (ประเทศไทย)",
        flag = "🇹🇭",
        isRtl = false,
        bcp47Tag = "th-TH",
        voiceLocaleTag = "th-TH",
        region = LanguageRegion.ASIAN
    ),
    VIETNAMESE(
        code = "vi",
        displayName = "Tiếng Việt",
        englishName = "Vietnamese",
        nativeName = "Tiếng Việt (Việt Nam)",
        flag = "🇻🇳",
        isRtl = false,
        bcp47Tag = "vi-VN",
        voiceLocaleTag = "vi-VN",
        region = LanguageRegion.ASIAN
    ),

    // African & Middle Eastern Languages
    SWAHILI(
        code = "sw",
        displayName = "Kiswahili",
        englishName = "Swahili",
        nativeName = "Kiswahili (Afrika Mashariki)",
        flag = "🇰🇪",
        isRtl = false,
        bcp47Tag = "sw-KE",
        voiceLocaleTag = "sw-KE",
        region = LanguageRegion.AFRICA_MIDDLE_EAST
    ),
    AMHARIC(
        code = "am",
        displayName = "አማርኛ",
        englishName = "Amharic",
        nativeName = "አማርኛ (ኢትዮጵያ)",
        flag = "🇪🇹",
        isRtl = false,
        bcp47Tag = "am-ET",
        voiceLocaleTag = "am-ET",
        region = LanguageRegion.AFRICA_MIDDLE_EAST
    ),
    AFRIKAANS(
        code = "af",
        displayName = "Afrikaans",
        englishName = "Afrikaans",
        nativeName = "Afrikaans (Suid-Afrika)",
        flag = "🇿🇦",
        isRtl = false,
        bcp47Tag = "af-ZA",
        voiceLocaleTag = "af-ZA",
        region = LanguageRegion.AFRICA_MIDDLE_EAST
    ),
    ZULU(
        code = "zu",
        displayName = "isiZulu",
        englishName = "Zulu",
        nativeName = "isiZulu (iNingizimu Afrika)",
        flag = "🇿🇦",
        isRtl = false,
        bcp47Tag = "zu-ZA",
        voiceLocaleTag = "zu-ZA",
        region = LanguageRegion.AFRICA_MIDDLE_EAST
    );

    companion object {
        fun fromCode(code: String?): AppLanguage {
            if (code.isNullOrBlank()) return ARABIC
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: entries.firstOrNull { it.bcp47Tag.equals(code, ignoreCase = true) }
                ?: when (code.lowercase()) {
                    "es" -> SPANISH_ES
                    "pt" -> PORTUGUESE_BR
                    "zh" -> CHINESE_CN
                    else -> ARABIC
                }
        }

        fun fromDialectId(dialectId: String): AppLanguage? {
            return when {
                dialectId == "auto" -> null
                dialectId.startsWith("ar-") -> ARABIC
                dialectId.startsWith("en-") -> ENGLISH
                dialectId == "de-DE" -> GERMAN
                dialectId == "fr-FR" -> FRENCH
                dialectId == "es-ES" -> SPANISH_ES
                dialectId == "es-419" -> SPANISH_419
                dialectId == "it-IT" -> ITALIAN
                dialectId == "pt-BR" -> PORTUGUESE_BR
                dialectId == "pt-PT" -> PORTUGUESE_PT
                dialectId == "ru-RU" -> RUSSIAN
                dialectId == "nl-NL" -> DUTCH
                dialectId == "pl-PL" -> POLISH
                dialectId == "tr-TR" -> TURKISH
                dialectId == "sv-SE" -> SWEDISH
                dialectId == "zh-CN" -> CHINESE_CN
                dialectId == "zh-TW" -> CHINESE_TW
                dialectId == "zh-HK" -> CHINESE_HK
                dialectId == "ja-JP" -> JAPANESE
                dialectId == "ko-KR" -> KOREAN
                dialectId == "hi-IN" -> HINDI
                dialectId == "id-ID" -> INDONESIAN
                dialectId == "th-TH" -> THAI
                dialectId == "vi-VN" -> VIETNAMESE
                dialectId == "sw-KE" -> SWAHILI
                dialectId == "am-ET" -> AMHARIC
                dialectId == "af-ZA" -> AFRIKAANS
                dialectId == "zu-ZA" -> ZULU
                else -> null
            }
        }
    }
}
