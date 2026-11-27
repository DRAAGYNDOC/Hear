package com.example.speech

object LanguageTranslator {

    // Common conversational categories: Greetings, Health, Daily, Questions, Directions, Common Statements
    private val phraseDict: Map<String, Map<SupportedLanguage, String>> = mapOf(
        "hello" to mapOf(
            SupportedLanguage.ENGLISH to "Hello",
            SupportedLanguage.HINDI to "नमस्ते (Namaste)",
            SupportedLanguage.MALAYALAM to "നമസ്കാരം (Namaskaram)",
            SupportedLanguage.TAMIL to "வணக்கம் (Vanakkam)",
            SupportedLanguage.KANNADA to "ನಮಸ್ಕಾರ (Namaskara)",
            SupportedLanguage.TELUGU to "నమస్కారం (Namaskaram)",
            SupportedLanguage.BANGLA to "নমস্কার (Nomoshkar)"
        ),
        "how are you" to mapOf(
            SupportedLanguage.ENGLISH to "How are you?",
            SupportedLanguage.HINDI to "आप कैसे हैं? (Aap kaise hain?)",
            SupportedLanguage.MALAYALAM to "സുഖമാണോ? (Sukhamano?)",
            SupportedLanguage.TAMIL to "எப்படி இருக்கிறீர்கள்? (Eppadi irukireerkal?)",
            SupportedLanguage.KANNADA to "ಹೇಗಿದ್ದೀರಾ? (Hegiddira?)",
            SupportedLanguage.TELUGU to "ఎలా ఉన్నారు? (Ela unnaru?)",
            SupportedLanguage.BANGLA to "আপনি কেমন আছেন? (Apni kemon achhen?)"
        ),
        "i am fine" to mapOf(
            SupportedLanguage.ENGLISH to "I am doing well, thank you.",
            SupportedLanguage.HINDI to "मैं ठीक हूँ, धन्यवाद।",
            SupportedLanguage.MALAYALAM to "എനിക്ക് സുഖമാണ്, നന്ദി.",
            SupportedLanguage.TAMIL to "நான் நலமாக இருக்கிறேன், நன்றி.",
            SupportedLanguage.KANNADA to "ನಾನು ಚೆನ್ನಾಗಿದ್ದೇನೆ, ಧನ್ಯವಾದ.",
            SupportedLanguage.TELUGU to "నేను బాగున్నాను, ధన్యవాదాలు.",
            SupportedLanguage.BANGLA to "আমি ভালো আছি, ধন্যবাদ।"
        ),
        "thank you" to mapOf(
            SupportedLanguage.ENGLISH to "Thank you very much.",
            SupportedLanguage.HINDI to "बहुत बहुत धन्यवाद।",
            SupportedLanguage.MALAYALAM to "വളരെ നന്ദി.",
            SupportedLanguage.TAMIL to "மிக்க நன்றி.",
            SupportedLanguage.KANNADA to "ತುಂಬಾ ಧನ್ಯವಾದಗಳು.",
            SupportedLanguage.TELUGU to "చాలా ధన్యవాదాలు.",
            SupportedLanguage.BANGLA to "অনেক ধন্যবাদ।"
        ),
        "please speak slowly" to mapOf(
            SupportedLanguage.ENGLISH to "Please speak slowly and clearly.",
            SupportedLanguage.HINDI to "कृपया धीरे और साफ़ बोलें।",
            SupportedLanguage.MALAYALAM to "ദയവായി പതുക്കെയും വ്യക്തമായും സംസാരിക്കുക.",
            SupportedLanguage.TAMIL to "தயவுசெய்து மெதுவாகவும் தெளிவாகவும் பேசுங்கள்.",
            SupportedLanguage.KANNADA to "ದಯವಿಟ್ಟು ನಿಧಾನವಾಗಿ ಮತ್ತು ಸ್ಪಷ್ಟವಾಗಿ ಮಾತನಾಡಿ.",
            SupportedLanguage.TELUGU to "దయచేసి నెమ్మదిగా మరియు స్పష్టంగా మాట్లాడండి.",
            SupportedLanguage.BANGLA to "দয়া করে আস্তে এবং পরিষ্কারভাবে বলুন।"
        ),
        "can you hear me" to mapOf(
            SupportedLanguage.ENGLISH to "Can you hear me clearly?",
            SupportedLanguage.HINDI to "क्या आप मुझे साफ़ सुन पा रहे हैं?",
            SupportedLanguage.MALAYALAM to "ഞാൻ പറയുന്നത് വ്യക്തമായി കേൾക്കുന്നുണ്ടോ?",
            SupportedLanguage.TAMIL to "நான் பேசுவது தெளிவாக கேட்கிறதா?",
            SupportedLanguage.KANNADA to "ನಾನು ಮಾತನಾಡುತ್ತಿರುವುದು ಸ್ಪಷ್ಟವಾಗಿ ಕೇಳಿಸುತ್ತಿದೆಯೇ?",
            SupportedLanguage.TELUGU to "నేను మాట్లాడేది మీకు స్పష్టంగా వినబడుతుందా?",
            SupportedLanguage.BANGLA to "আপনি কি আমাকে পরিষ্কার শুনতে পাচ্ছেন?"
        ),
        "i can hear you" to mapOf(
            SupportedLanguage.ENGLISH to "Yes, I can hear you clearly now.",
            SupportedLanguage.HINDI to "हाँ, मैं अब आपको साफ़ सुन सकता हूँ।",
            SupportedLanguage.MALAYALAM to "അതെ, ഇപ്പോൾ വ്യക്തമായി കേൾക്കാം.",
            SupportedLanguage.TAMIL to "ஆம், இப்போது தெளிவாக கேட்கிறது.",
            SupportedLanguage.KANNADA to "ಹೌದು, ಈಗ ಸ್ಪಷ್ಟವಾಗಿ ಕೇಳಿಸುತ್ತಿದೆ.",
            SupportedLanguage.TELUGU to "అవును, ఇప్పుడు స్పష్టంగా వినబడుతోంది.",
            SupportedLanguage.BANGLA to "হ্যাঁ, এখন পরিষ্কার শুনতে পাচ্ছি।"
        ),
        "please repeat" to mapOf(
            SupportedLanguage.ENGLISH to "Could you please repeat that?",
            SupportedLanguage.HINDI to "क्या आप फिर से दोहरा सकते हैं?",
            SupportedLanguage.MALAYALAM to "ഒന്നുകൂടി പറയാമോ?",
            SupportedLanguage.TAMIL to "மீண்டும் சொல்ல முடியுமா?",
            SupportedLanguage.KANNADA to "ದಯವಿಟ್ಟು ಪುನರಾವರ್ತಿಸಬಹುದೇ?",
            SupportedLanguage.TELUGU to "దయచేసి మళ్లీ చెప్పగలరా?",
            SupportedLanguage.BANGLA to "দয়া করে আবার বলবেন?"
        ),
        "what is your name" to mapOf(
            SupportedLanguage.ENGLISH to "What is your name?",
            SupportedLanguage.HINDI to "आपका नाम क्या है?",
            SupportedLanguage.MALAYALAM to "നിങ്ങളുടെ പേരെന്താണ്?",
            SupportedLanguage.TAMIL to "உங்கள் பெயர் என்ன?",
            SupportedLanguage.KANNADA to "ನಿಮ್ಮ ಹೆಸರೇನು?",
            SupportedLanguage.TELUGU to "మీ పేరేమిటి?",
            SupportedLanguage.BANGLA to "আপনার নাম কি?"
        ),
        "where are you going" to mapOf(
            SupportedLanguage.ENGLISH to "Where are you going?",
            SupportedLanguage.HINDI to "आप कहाँ जा रहे हैं?",
            SupportedLanguage.MALAYALAM to "എങ്ങോട്ടാണ് പോകുന്നത്?",
            SupportedLanguage.TAMIL to "எங்கே போகிறீர்கள்?",
            SupportedLanguage.KANNADA to "ಎಲ್ಲಿಗೆ ಹೋಗುತ್ತಿದ್ದೀರಿ?",
            SupportedLanguage.TELUGU to "ఎక్కడికి వెళ్తున్నారు?",
            SupportedLanguage.BANGLA to "আপনি কোথায় যাচ্ছেন?"
        ),
        "what time is it" to mapOf(
            SupportedLanguage.ENGLISH to "What time is it right now?",
            SupportedLanguage.HINDI to "अभी क्या समय हुआ है?",
            SupportedLanguage.MALAYALAM to "ഇപ്പോൾ സമയം എത്രയായി?",
            SupportedLanguage.TAMIL to "இப்போது என்ன நேரம்?",
            SupportedLanguage.KANNADA to "ಈಗ ಸಮಯ ಎಷ್ಟು?",
            SupportedLanguage.TELUGU to "ఇప్పుడు సమయం ఎంత?",
            SupportedLanguage.BANGLA to "এখন কয়টা বাজে?"
        ),
        "take your medicine" to mapOf(
            SupportedLanguage.ENGLISH to "Please remember to take your medicine.",
            SupportedLanguage.HINDI to "कृपया अपनी दवाई समय पर लें।",
            SupportedLanguage.MALAYALAM to "ദയവായി മരുന്ന് കഴിക്കാൻ മറക്കരുത്.",
            SupportedLanguage.TAMIL to "மருந்தை தவறாமல் உட்கொள்ளுங்கள்.",
            SupportedLanguage.KANNADA to "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಔಷಧಿಯನ್ನು ತೆಗೆದುಕೊಳ್ಳಿ.",
            SupportedLanguage.TELUGU to "దయచేసి మీ మందులు వేసుకోండి.",
            SupportedLanguage.BANGLA to "দয়া করে ওষুধ খেয়ে নিন।"
        ),
        "good morning" to mapOf(
            SupportedLanguage.ENGLISH to "Good Morning!",
            SupportedLanguage.HINDI to "शुभ प्रभात (Shubh Prabhat)",
            SupportedLanguage.MALAYALAM to "സുപ്രഭാതം (Suprabhatham)",
            SupportedLanguage.TAMIL to "காலை வணக்கம் (Kaalai Vanakkam)",
            SupportedLanguage.KANNADA to "ಶುಭೋದಯ (Shubhodaya)",
            SupportedLanguage.TELUGU to "శుభోదయం (Shubhodhayam)",
            SupportedLanguage.BANGLA to "সুপ্রভাত (Suprobhat)"
        ),
        "good evening" to mapOf(
            SupportedLanguage.ENGLISH to "Good Evening!",
            SupportedLanguage.HINDI to "शुभ संध्या (Shubh Sandhya)",
            SupportedLanguage.MALAYALAM to "ശുഭ സായാഹ്നം",
            SupportedLanguage.TAMIL to "மாலை வணக்கம்",
            SupportedLanguage.KANNADA to "ಶುಭ ಸಂಜೆ",
            SupportedLanguage.TELUGU to "శుభ సాయంత్రం",
            SupportedLanguage.BANGLA to "শুভ সন্ধ্যা"
        ),
        "good night" to mapOf(
            SupportedLanguage.ENGLISH to "Good Night, sleep well.",
            SupportedLanguage.HINDI to "शुभ रात्रि, अच्छे से सोएं।",
            SupportedLanguage.MALAYALAM to "ശുഭരാത്രി, നന്നായി ഉറങ്ങുക.",
            SupportedLanguage.TAMIL to "இனிய இரவு, நன்று தூங்குங்கள்.",
            SupportedLanguage.KANNADA to "ಶುಭ ರಾತ್ರಿ.",
            SupportedLanguage.TELUGU to "శుభ రాత్రి.",
            SupportedLanguage.BANGLA to "শুভ রাত্রি।"
        ),
        "yes" to mapOf(
            SupportedLanguage.ENGLISH to "Yes",
            SupportedLanguage.HINDI to "हाँ (Haan)",
            SupportedLanguage.MALAYALAM to "അതെ (Athe)",
            SupportedLanguage.TAMIL to "ஆம் (Aam)",
            SupportedLanguage.KANNADA to "ಹೌದು (Haudu)",
            SupportedLanguage.TELUGU to "అవును (Avunu)",
            SupportedLanguage.BANGLA to "হ্যাঁ (Hae)"
        ),
        "no" to mapOf(
            SupportedLanguage.ENGLISH to "No",
            SupportedLanguage.HINDI to "नहीं (Nahi)",
            SupportedLanguage.MALAYALAM to "അല്ല / ഇല്ല (Alla / Illa)",
            SupportedLanguage.TAMIL to "இல்லை (Illai)",
            SupportedLanguage.KANNADA to "ಇಲ್ಲ (Illa)",
            SupportedLanguage.TELUGU to "కాదు / లేదు (Kaadhu)",
            SupportedLanguage.BANGLA to "না (Na)"
        ),
        "please" to mapOf(
            SupportedLanguage.ENGLISH to "Please",
            SupportedLanguage.HINDI to "कृपया (Kripya)",
            SupportedLanguage.MALAYALAM to "ദയവായി (Dayavayi)",
            SupportedLanguage.TAMIL to "தயவுசெய்து (Thayavuseithu)",
            SupportedLanguage.KANNADA to "ದಯವಿಟ್ಟು (Dayavittu)",
            SupportedLanguage.TELUGU to "దయచేసి (Dayachesi)",
            SupportedLanguage.BANGLA to "দয়া করে (Doya kore)"
        ),
        "doctor" to mapOf(
            SupportedLanguage.ENGLISH to "Doctor",
            SupportedLanguage.HINDI to "डॉक्टर / चिकित्सक",
            SupportedLanguage.MALAYALAM to "ഡോക്ടർ / വൈദ്യൻ",
            SupportedLanguage.TAMIL to "மருத்துவர்",
            SupportedLanguage.KANNADA to "ವೈದ್ಯರು",
            SupportedLanguage.TELUGU to "వైద్యుడు",
            SupportedLanguage.BANGLA to "ডাক্তার"
        ),
        "water" to mapOf(
            SupportedLanguage.ENGLISH to "Water",
            SupportedLanguage.HINDI to "पानी (Paani)",
            SupportedLanguage.MALAYALAM to "വെള്ളം (Vellam)",
            SupportedLanguage.TAMIL to "தண்ணீர் (Thanneer)",
            SupportedLanguage.KANNADA to "ನೀರು (Neeru)",
            SupportedLanguage.TELUGU to "నీరు / మంచినీరు (Neeru)",
            SupportedLanguage.BANGLA to "জল / পানি (Jol)"
        ),
        "food" to mapOf(
            SupportedLanguage.ENGLISH to "Food / Meal",
            SupportedLanguage.HINDI to "खाना / भोजन",
            SupportedLanguage.MALAYALAM to "ഭക്ഷണം / ഊണ്",
            SupportedLanguage.TAMIL to "உணவு / சாப்பாடு",
            SupportedLanguage.KANNADA to "ಊಟ / ಆಹಾರ",
            SupportedLanguage.TELUGU to "భోజనం / ఆహారం",
            SupportedLanguage.BANGLA to "খাবার"
        ),
        "help" to mapOf(
            SupportedLanguage.ENGLISH to "Help me please",
            SupportedLanguage.HINDI to "कृपया मेरी मदद करें",
            SupportedLanguage.MALAYALAM to "ദയവായി എന്നെ സഹായിക്കൂ",
            SupportedLanguage.TAMIL to "தயவுசெய்து எனக்கு உதவுங்கள்",
            SupportedLanguage.KANNADA to "ದಯವಿಟ್ಟು ನನಗೆ ಸಹಾಯ ಮಾಡಿ",
            SupportedLanguage.TELUGU to "దయచేసి నాకు సహాయం చేయండి",
            SupportedLanguage.BANGLA to "দয়া করে আমাকে সাহায্য করুন"
        )
    )

    fun translate(
        inputText: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage
    ): String {
        if (sourceLang == targetLang || inputText.isBlank()) {
            return inputText
        }

        val cleaned = inputText.lowercase().trim()
            .replace(Regex("[?!.,]"), "")

        // 1. Direct phrase lookup
        for ((key, translations) in phraseDict) {
            if (cleaned == key || cleaned.contains(key)) {
                translations[targetLang]?.let { return it }
            }
        }

        // 2. Check if source matches any target in dictionary
        for ((_, translations) in phraseDict) {
            val srcValue = translations[sourceLang]?.lowercase()
            if (srcValue != null && (cleaned.contains(srcValue) || srcValue.contains(cleaned))) {
                translations[targetLang]?.let { return it }
            }
        }

        // 3. Word-by-word translation fallback
        val words = cleaned.split(Regex("\\s+"))
        val translatedWords = words.map { word ->
            phraseDict[word]?.get(targetLang) ?: word
        }

        val joined = translatedWords.joinToString(" ")
        if (joined != cleaned) {
            return joined
        }

        // If phrase is freeform, format with source/target indication
        return "${targetLang.displayName}: $inputText"
    }

    val quickPhrases: List<String> = listOf(
        "Hello",
        "How are you?",
        "Can you hear me?",
        "Please speak slowly",
        "Could you please repeat that?",
        "Yes, I understand",
        "Thank you very much",
        "Please remember to take your medicine",
        "What time is it?",
        "Help me please"
    )
}
