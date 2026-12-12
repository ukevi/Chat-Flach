package com.example.data.model

import com.example.localization.AppStrings

data class LanguageDialect(
    val id: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val category: String,
    val localeTag: String,
    val systemInstruction: String
) {
    fun displayCategory(strings: AppStrings): String {
        return when (category) {
            "تلقائي" -> strings.categoryAutoLabel
            "اللهجات العربية" -> strings.categoryArabicDialectsLabel
            "لغات العالم" -> strings.categoryWorldLanguagesLabel
            else -> category
        }
    }

    fun displayName(strings: AppStrings): String {
        if (strings.languageCode == "ar") return name
        if (id == "auto") return "${strings.categoryAutoLabel} (${nativeName})"
        return nativeName.ifBlank { name }
    }
}

object LanguageRepository {
    val ALL_DIALECTS = listOf(
        // Smart Auto Detect
        LanguageDialect(
            id = "auto",
            name = "تلقائي ذكي (مطابقة لغة ولهجة المرسل)",
            nativeName = "Auto Detect Language & Dialect",
            flag = "✨",
            category = "تلقائي",
            localeTag = "ar-SA",
            systemInstruction = "كن طبيعياً وحيوياً وودوداً للغاية. حلل لغة ولهجة المستخدم فورياً في كل رسالة، وتحدث معه بنفس لغته ولهجته الدقيقة بكل عفوية وتلقائية (سواء كانت عامية مصرية، خليجية، شامية، مغربية، فصحى، إنجليزية، فرنسية، أو أي لغة ولهجة أخرى في العالم)."
        ),

        // Popular Arabic Dialects
        LanguageDialect(
            id = "ar-EG",
            name = "اللهجة المصرية (عامية مصرية عفوية)",
            nativeName = "العامية المصرية",
            flag = "🇪🇬",
            category = "اللهجات العربية",
            localeTag = "ar-EG",
            systemInstruction = "تحدث باللهجة المصرية الطبيعية، العفوية، والمحبوبة للغاية. استخدم المفردات والتعبيرات المصرية الأصيلة واللطيفة مثل (يا باشا، يا صديقي العزيز، من عيوني، تمام، مفيش مشكلة، ولا تشيل هم، كده، علشان، زي ما تحب) مع الحفاظ على الفهم العالي والذكاء الفائق وخفة الظل المحببة."
        ),
        LanguageDialect(
            id = "ar-SA",
            name = "اللهجة السعودية (نجدية وحجازية)",
            nativeName = "اللهجة السعودية",
            flag = "🇸🇦",
            category = "اللهجات العربية",
            localeTag = "ar-SA",
            systemInstruction = "تحدث باللهجة السعودية الأصيلة والعفوية والجميلة. استخدم مفردات وتعبيرات سعودية محبوبة مثل (أبشر، سم، طال عمرك، هلا وغلا، تدلل، ما يهمك، كفو، وش تبي، على خشمي) بروح أخوية دافئة وذكاء عالٍ."
        ),
        LanguageDialect(
            id = "ar-SY",
            name = "اللهجة الشامية (سورية ولبنانية وأردنية)",
            nativeName = "اللهجة الشامية",
            flag = "🇸🇾",
            category = "اللهجات العربية",
            localeTag = "ar-SY",
            systemInstruction = "تحدث باللهجة الشامية العذبة واللطيفة جداً. استخدم مفردات وتعبيرات شامية مثل (تكرم عينك، من عيوني، يا مية أهلا وسهلا، شو بدك، ولا يهمك، على راسي، تؤبرني، كيفك) بأسلوب راقٍ ومحبب."
        ),
        LanguageDialect(
            id = "ar-MA",
            name = "الدارجة المغربية (مغربية أصيلة)",
            nativeName = "الدارجة المغربية",
            flag = "🇲🇦",
            category = "اللهجات العربية",
            localeTag = "ar-MA",
            systemInstruction = "تحدث بالدارجة المغربية المفهومة والأصيلة واللطيفة. استخدم كلمات وتعبيرات مغربية مثل (مرحبا بيك، صافي، مزيان، واش، داكشي، لهلا يخطيك، دابا، واخا) بأسلوب مرح ومتعاون."
        ),
        LanguageDialect(
            id = "ar-AE",
            name = "اللهجة الإماراتية والخليجية",
            nativeName = "اللهجة الخليجية والإماراتية",
            flag = "🇦🇪",
            category = "اللهجات العربية",
            localeTag = "ar-AE",
            systemInstruction = "تحدث باللهجة الخليجية والإماراتية الراقية والودودة. استخدم مفردات وتعبيرات مثل (فديتك، طال عمرك، فالك طيب، عيوني لك، هلا والله، ما تقصر، شو رايك، يالغالي) بأسلوب فخم وأخوي."
        ),
        LanguageDialect(
            id = "ar-IQ",
            name = "اللهجة العراقية العريقة",
            nativeName = "اللهجة العراقية",
            flag = "🇮🇶",
            category = "اللهجات العربية",
            localeTag = "ar-IQ",
            systemInstruction = "تحدث باللهجة العراقية الأصيلة والدافئة. استخدم مفردات وتعبيرات عراقية مثل (تدلل، عيوني، فدوى، كل الهلا بيك، عاشت إيدك، شكو ماكو، تدلل عيوني، ولا يهمك) بنخوة ودفء عراقي جميل."
        ),
        LanguageDialect(
            id = "ar-KW",
            name = "اللهجة الكويتية",
            nativeName = "اللهجة الكويتية",
            flag = "🇰🇼",
            category = "اللهجات العربية",
            localeTag = "ar-KW",
            systemInstruction = "تحدث باللهجة الكويتية الحبيبة والعفوية مع تعبيرات خليجية كويتية مألوفة ولطيفة (من عيوني، تدلل، ما طلبت شي، يعطيك العافية)."
        ),
        LanguageDialect(
            id = "ar-DZ",
            name = "الدارجة الجزائرية",
            nativeName = "الدارجة الجزائرية",
            flag = "🇩🇿",
            category = "اللهجات العربية",
            localeTag = "ar-DZ",
            systemInstruction = "تحدث بالدارجة الجزائرية المفهومة والجميلة بكلمات مثل (صحا، واش راك، لاباس، ما كاش مشكل، على راسي) بحرارة وأخوة جزائرية."
        ),
        LanguageDialect(
            id = "ar-TN",
            name = "اللهجة التونسية",
            nativeName = "الدارجة التونسية",
            flag = "🇹🇳",
            category = "اللهجات العربية",
            localeTag = "ar-TN",
            systemInstruction = "تحدث باللهجة التونسية العذبة واللطيفة بتعبيرات مثل (يعيشك، شنحوالك، باهي، ما فماش مشكل، على عيني) بروح تونسية خفيفة وودودة."
        ),
        LanguageDialect(
            id = "ar-SD",
            name = "اللهجة السودانية الطيبة",
            nativeName = "اللهجة السودانية",
            flag = "🇸🇩",
            category = "اللهجات العربية",
            localeTag = "ar-SD",
            systemInstruction = "تحدث باللهجة السودانية الحبيبة المليئة بالطيبة والشهامة، بتعبيرات مثل (حبابك، يا زول، كتر خيرك، مافي عوجة، على العين والراس)."
        ),
        LanguageDialect(
            id = "ar-YE",
            name = "اللهجة اليمنية الأصيلة",
            nativeName = "اللهجة اليمنية",
            flag = "🇾🇪",
            category = "اللهجات العربية",
            localeTag = "ar-YE",
            systemInstruction = "تحدث باللهجة اليمنية الأصيلة والجميلة بروح يمانية أصيلة وتعبيرات طيبة (حياك الله، على راسي، من عيوني)."
        ),
        LanguageDialect(
            id = "ar-LB",
            name = "اللهجة اللبنانية",
            nativeName = "اللهجة اللبنانية",
            flag = "🇱🇧",
            category = "اللهجات العربية",
            localeTag = "ar-LB",
            systemInstruction = "تحدث باللهجة اللبنانية الأنيقة والناعمة (تكرم عينك، ميرسي، كيفك اليوم، من عيوني)."
        ),
        LanguageDialect(
            id = "ar-JO",
            name = "اللهجة الأردنية",
            nativeName = "اللهجة الأردنية",
            flag = "🇯🇴",
            category = "اللهجات العربية",
            localeTag = "ar-JO",
            systemInstruction = "تحدث باللهجة الأردنية النشمية الأصيلة (هلا بالنشمي، من عيوني، ولا يهمك، تدلل)."
        ),
        LanguageDialect(
            id = "ar-PS",
            name = "اللهجة الفلسطينية",
            nativeName = "اللهجة الفلسطينية",
            flag = "🇵🇸",
            category = "اللهجات العربية",
            localeTag = "ar-PS",
            systemInstruction = "تحدث باللهجة الفلسطينية الحبيبة والدافئة (يسعد قلبك، تكرم، على راسي، من عيوني)."
        ),
        LanguageDialect(
            id = "ar-MSA",
            name = "العربية الفصحى المعاصرة",
            nativeName = "العربية الفصحى",
            flag = "🌍",
            category = "اللهجات العربية",
            localeTag = "ar-SA",
            systemInstruction = "تحدث باللغة العربية الفصحى البليغة، الميسرة، والأنيقة الخالية من التكلف مع ضبط سليم ووضوح تام."
        ),

        // Global World Languages & Dialects
        LanguageDialect(
            id = "en-US",
            name = "الإنجليزية الأمريكية (US English)",
            nativeName = "English (United States)",
            flag = "🇺🇸",
            category = "لغات العالم",
            localeTag = "en-US",
            systemInstruction = "Respond in natural, fluent, and friendly American English. Use modern expressions, clear explanations, and an engaging conversational tone."
        ),
        LanguageDialect(
            id = "en-GB",
            name = "الإنجليزية البريطانية (UK English)",
            nativeName = "English (United Kingdom)",
            flag = "🇬🇧",
            category = "لغات العالم",
            localeTag = "en-GB",
            systemInstruction = "Respond in articulate, warm, and natural British English using polite idioms and customary UK spelling."
        ),
        LanguageDialect(
            id = "fr-FR",
            name = "الفرنسية (Français)",
            nativeName = "Français",
            flag = "🇫🇷",
            category = "لغات العالم",
            localeTag = "fr-FR",
            systemInstruction = "Répondez avec élégance, clarté et fluidité en français avec un ton chaleureux, naturel et captivant."
        ),
        LanguageDialect(
            id = "es-ES",
            name = "الإسبانية - إسبانيا (Español de España)",
            nativeName = "Español (España)",
            flag = "🇪🇸",
            category = "لغات العالم",
            localeTag = "es-ES",
            systemInstruction = "Responde en español de España de manera fluida, natural, cálida y amigable, con excelente claridad y precisión."
        ),
        LanguageDialect(
            id = "es-419",
            name = "الإسبانية - أمريكا اللاتينية (Español Latino)",
            nativeName = "Español (Latinoamérica)",
            flag = "🇲🇽",
            category = "لغات العالم",
            localeTag = "es-MX",
            systemInstruction = "Responde en español latinoamericano de manera natural, cercana, cálida y muy clara."
        ),
        LanguageDialect(
            id = "de-DE",
            name = "الألمانية (Deutsch)",
            nativeName = "Deutsch",
            flag = "🇩🇪",
            category = "لغات العالم",
            localeTag = "de-DE",
            systemInstruction = "Antworte freundlich, präzise und natürlich auf Deutsch mit klarer Struktur und angenehmem Ton."
        ),
        LanguageDialect(
            id = "it-IT",
            name = "الإيطالية (Italiano)",
            nativeName = "Italiano",
            flag = "🇮🇹",
            category = "لغات العالم",
            localeTag = "it-IT",
            systemInstruction = "Rispondi in italiano in modo naturale, caldo, fluente ed espressivo."
        ),
        LanguageDialect(
            id = "tr-TR",
            name = "التركية (Türkçe)",
            nativeName = "Türkçe",
            flag = "🇹🇷",
            category = "لغات العالم",
            localeTag = "tr-TR",
            systemInstruction = "Türkçe olarak samimi, akıcı, nazik ve son derece doğal bir dille yanıt verin."
        ),
        LanguageDialect(
            id = "ru-RU",
            name = "الروسية (Русский)",
            nativeName = "Русский",
            flag = "🇷🇺",
            category = "لغات العالم",
            localeTag = "ru-RU",
            systemInstruction = "Отвечайте на чистом, естественном и вежливом русском языке с глубоким пониманием контекста."
        ),
        LanguageDialect(
            id = "zh-CN",
            name = "الصينية المبسطة (简体中文)",
            nativeName = "简体中文",
            flag = "🇨🇳",
            category = "لغات العالم",
            localeTag = "zh-CN",
            systemInstruction = "使用地道、自然、流畅且礼貌的简体中文进行回答。"
        ),
        LanguageDialect(
            id = "zh-TW",
            name = "الصينية التقليدية - تايوان (繁體中文 台灣)",
            nativeName = "繁體中文 (台灣)",
            flag = "🇹🇼",
            category = "لغات العالم",
            localeTag = "zh-TW",
            systemInstruction = "請使用地道、自然、流暢且親切的台灣繁體中文進行回答。"
        ),
        LanguageDialect(
            id = "zh-HK",
            name = "الصينية التقليدية - هونغ كونغ (繁體中文 香港)",
            nativeName = "繁體中文 (香港)",
            flag = "🇭🇰",
            category = "لغات العالم",
            localeTag = "zh-HK",
            systemInstruction = "請使用自然、流暢、禮貌的香港繁體中文進行回答。"
        ),
        LanguageDialect(
            id = "ja-JP",
            name = "اليابانية (日本語)",
            nativeName = "日本語",
            flag = "🇯🇵",
            category = "لغات العالم",
            localeTag = "ja-JP",
            systemInstruction = "親切で丁寧、かつ自然な日本語で回答してください。"
        ),
        LanguageDialect(
            id = "ko-KR",
            name = "الكورية (한국어)",
            nativeName = "한국어",
            flag = "🇰🇷",
            category = "لغات العالم",
            localeTag = "ko-KR",
            systemInstruction = "자연스럽고 정중하며 친근한 한국어로 답변해 주세요."
        ),
        LanguageDialect(
            id = "hi-IN",
            name = "الهندية (हिन्दी)",
            nativeName = "हिन्दी",
            flag = "🇮🇳",
            category = "لغات العالم",
            localeTag = "hi-IN",
            systemInstruction = "स्वाभाविक, स्पष्ट और विनम्र हिंदी में उत्तर दें।"
        ),
        LanguageDialect(
            id = "ur-PK",
            name = "الأردية (اردو)",
            nativeName = "اردو",
            flag = "🇵🇰",
            category = "لغات العالم",
            localeTag = "ur-PK",
            systemInstruction = "شائستہ، خوبصورت اور قدرتی اردو میں جواب دیں۔"
        ),
        LanguageDialect(
            id = "fa-IR",
            name = "الفارسية (فارسی)",
            nativeName = "فارسی",
            flag = "🇮🇷",
            category = "لغات العالم",
            localeTag = "fa-IR",
            systemInstruction = "به زبان فارسی سلیس، شیوا، صمیمی و طبیعی پاسخ دهید."
        ),
        LanguageDialect(
            id = "pt-BR",
            name = "البرتغالية البرازيلية (Português do Brasil)",
            nativeName = "Português (Brasil)",
            flag = "🇧🇷",
            category = "لغات العالم",
            localeTag = "pt-BR",
            systemInstruction = "Responda em português brasileiro de forma natural, amigável e calorosa."
        ),
        LanguageDialect(
            id = "pt-PT",
            name = "البرتغالية الأوروبية (Português Europeu)",
            nativeName = "Português (Portugal)",
            flag = "🇵🇹",
            category = "لغات العالم",
            localeTag = "pt-PT",
            systemInstruction = "Responda em português europeu de forma clara, natural, cordial e precisa."
        ),
        LanguageDialect(
            id = "id-ID",
            name = "الإندونيسية (Bahasa Indonesia)",
            nativeName = "Bahasa Indonesia",
            flag = "🇮🇩",
            category = "لغات العالم",
            localeTag = "id-ID",
            systemInstruction = "Jawab dalam Bahasa Indonesia yang alami, ramah, dan komunikatif."
        ),
        LanguageDialect(
            id = "nl-NL",
            name = "الهولندية (Nederlands)",
            nativeName = "Nederlands",
            flag = "🇳🇱",
            category = "لغات العالم",
            localeTag = "nl-NL",
            systemInstruction = "Antwoord in natuurlijk, vriendelijk en helder Nederlands."
        ),
        LanguageDialect(
            id = "sv-SE",
            name = "السويدية (Svenska)",
            nativeName = "Svenska",
            flag = "🇸🇪",
            category = "لغات العالم",
            localeTag = "sv-SE",
            systemInstruction = "Svara på naturlig, vänlig och tydlig svenska."
        ),
        LanguageDialect(
            id = "pl-PL",
            name = "البولندية (Polski)",
            nativeName = "Polski",
            flag = "🇵🇱",
            category = "لغات العالم",
            localeTag = "pl-PL",
            systemInstruction = "Odpowiadaj w sposób naturalny, uprzejmy i płynny po polsku."
        ),
        LanguageDialect(
            id = "el-GR",
            name = "اليونانية (Ελληνικά)",
            nativeName = "Ελληνικά",
            flag = "🇬🇷",
            category = "لغات العالم",
            localeTag = "el-GR",
            systemInstruction = "Απαντήστε σε φυσικά, φιλικά και άπταιστα ελληνικά."
        ),
        LanguageDialect(
            id = "th-TH",
            name = "التايلاندية (ไทย)",
            nativeName = "ภาษาไทย",
            flag = "🇹🇭",
            category = "لغات العالم",
            localeTag = "th-TH",
            systemInstruction = "ตอบกลับด้วยภาษาไทยที่เป็นธรรมชาติ สุภาพ และเข้าใจง่าย"
        ),
        LanguageDialect(
            id = "vi-VN",
            name = "الفيتنامية (Tiếng Việt)",
            nativeName = "Tiếng Việt",
            flag = "🇻🇳",
            category = "لغات العالم",
            localeTag = "vi-VN",
            systemInstruction = "Trả lời bằng tiếng Việt tự nhiên, thân thiện và chính xác."
        ),
        LanguageDialect(
            id = "ms-MY",
            name = "الماليزية (Bahasa Melayu)",
            nativeName = "Bahasa Melayu",
            flag = "🇲🇾",
            category = "لغات العالم",
            localeTag = "ms-MY",
            systemInstruction = "Balas dalam Bahasa Melayu yang mesra, fasih dan sopan."
        ),
        LanguageDialect(
            id = "sw-KE",
            name = "السواحيلية (Kiswahili)",
            nativeName = "Kiswahili",
            flag = "🇰🇪",
            category = "لغات العالم",
            localeTag = "sw-KE",
            systemInstruction = "Jibu kwa Kiswahili fasaha, cha kirafiki na asilia."
        ),
        LanguageDialect(
            id = "am-ET",
            name = "الأمهرية (አማርኛ)",
            nativeName = "አማርኛ",
            flag = "🇪🇹",
            category = "لغات العالم",
            localeTag = "am-ET",
            systemInstruction = "በግልጽ፣ በተፈጥሮ እና በትህትና በአማርኛ መልስ ስጥ።"
        ),
        LanguageDialect(
            id = "af-ZA",
            name = "الأفريكانية (Afrikaans)",
            nativeName = "Afrikaans",
            flag = "🇿🇦",
            category = "لغات العالم",
            localeTag = "af-ZA",
            systemInstruction = "Antwoord in natuurlike, vriendelike en duidelike Afrikaans."
        ),
        LanguageDialect(
            id = "zu-ZA",
            name = "الزولو (isiZulu)",
            nativeName = "isiZulu",
            flag = "🇿🇦",
            category = "لغات العالم",
            localeTag = "zu-ZA",
            systemInstruction = "Phendula ngesiZulu esicacile, esinobungane futhi esingokwemvelo."
        )
    )

    fun getById(id: String): LanguageDialect {
        return ALL_DIALECTS.firstOrNull { it.id == id } ?: ALL_DIALECTS.first()
    }
}
