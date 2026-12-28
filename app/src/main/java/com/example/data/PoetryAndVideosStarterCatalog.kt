package com.example.data

object PoetryStarterCatalog {
    val items: List<PoemItem> = listOf(
        // === SHAH ABDUL LATIF BHITTAI ===
        PoemItem(
            id = "poem_latif_1",
            title = "وحدت ۽ امن جو پيغام",
            poet = "شاهه عبداللطيف ڀٽائي",
            category = PoetryCategory.SHAH_LATIF,
            language = LitLanguage.SINDHI,
            lines = "سائينم سدائين ڪرين مٿي سنڌ سڪار،\nدوست مٺا دلدار، عالم سڀ آباد ڪرين.",
            meaning = "O Lord, forever keep Sindh prosperous, and fill the entire world with peace and abundance."
        ),
        PoemItem(
            id = "poem_latif_2",
            title = "همت ۽ ڪوشش",
            poet = "شاهه عبداللطيف ڀٽائي",
            category = PoetryCategory.SHAH_LATIF,
            language = LitLanguage.SINDHI,
            lines = "اُٿي اوڙاهه تَرُ، بُتَ بُڻُ ته بُڪَ ٻُجهين،\nتِکو نه تَرِڻُ، پَسِي پَراوِي پارَ کي.",
            meaning = "Rise and swim courageously through deep waters; only steady effort reaches the far shore."
        ),
        PoemItem(
            id = "poem_latif_3",
            title = "پهريون قدم",
            poet = "شاهه عبداللطيف ڀٽائي",
            category = PoetryCategory.SHAH_LATIF,
            language = LitLanguage.SINDHI,
            lines = "نڪر پير ڀري، جي تون سچو سپرين،\nتنهن جي تاتِ تري، جنهن کي آس الله جي.",
            meaning = "Step forward with sincere faith; whoever trusts in the Almighty crosses every storm."
        ),

        // === SACHAL SARMAST ===
        PoemItem(
            id = "poem_sachal_1",
            title = "انسانيت جي سڃاڻپ",
            poet = "سچل سرمست",
            category = PoetryCategory.SACHAL_SARMAST,
            language = LitLanguage.SINDHI,
            lines = "مذهب سڀ محبت آ، دل کي صاف رکج تون،\nجنهن ۾ درد پرايو آ، سو ئي سچو انسان.",
            meaning = "Love and compassion are the truest path; keep the heart pure and feel others' pain."
        ),
        PoemItem(
            id = "poem_sachal_2",
            title = "سچائي جو نور",
            poet = "سچل سرمست",
            category = PoetryCategory.SACHAL_SARMAST,
            language = LitLanguage.SINDHI,
            lines = "سچ چوڻ کان نه ڊڄ، سج لڪڻو ناهي،\nهڪ ڏينهن سڀ اونداهيون روشنيءَ ۾ بدلبيون.",
            meaning = "Never fear speaking the truth; like the rising sun, truth always overcomes darkness."
        ),

        // === MODERN SINDHI POETRY ===
        PoemItem(
            id = "poem_modern_sd_1",
            title = "اميد جو ڏيئو",
            poet = "شيخ اياز (روايتي خراج)",
            category = PoetryCategory.MODERN_SINDHI,
            language = LitLanguage.SINDHI,
            lines = "ڏيئو ٻاري رک، رات ڪيتري به ڊگهي هجي،\nصبح جو تارا توکي سلام ڪندا.",
            meaning = "Keep the lamp of hope burning, no matter how long the night may feel."
        ),
        PoemItem(
            id = "poem_modern_sd_2",
            title = "سنڌ جا خواب",
            poet = "جديد سنڌي شاعري",
            category = PoetryCategory.MODERN_SINDHI,
            language = LitLanguage.SINDHI,
            lines = "قلم جي طاقت تلوار کان وڏي آهي،\nاسان کتابن سان نئون سڀاڻو ٺاهينداسين.",
            meaning = "The power of the pen outlasts the sword; with books we build a brighter tomorrow."
        ),

        // === URDU SHAYARI ===
        PoemItem(
            id = "poem_ur_1",
            title = "خودی اور یقین",
            poet = "علامہ محمد اقبال",
            category = PoetryCategory.URDU_SHAYARI,
            language = LitLanguage.URDU,
            lines = "خودی کو کر بلند اتنا کہ ہر تقدیر سے پہلے\nخدا بندے سے خود پوچھے بتا تیری رضا کیا ہے",
            meaning = "Elevate your resolve and character through hard work and faith."
        ),
        PoemItem(
            id = "poem_ur_2",
            title = "ستاروں سے آگے",
            poet = "علامہ محمد اقبال",
            category = PoetryCategory.URDU_SHAYARI,
            language = LitLanguage.URDU,
            lines = "ستاروں سے آگے جہاں اور بھی ہیں\nابھی عشق کے امتحاں اور بھی ہیں",
            meaning = "There are still greater worlds beyond the stars; keep learning and striving."
        ),
        PoemItem(
            id = "poem_ur_3",
            title = "حوصلے کی اڑان",
            poet = "اردو ادبی انتخاب",
            category = PoetryCategory.URDU_SHAYARI,
            language = LitLanguage.URDU,
            lines = "نہیں ہے ناامید اقبال اپنی کشتِ ویراں سے\nذرا نم ہو تو یہ مٹی بہت زرخیز ہے ساقی",
            meaning = "Even barren ground blooms richly with just a little care and determination."
        ),

        // === ENGLISH QUOTES ===
        PoemItem(
            id = "poem_en_1",
            title = "Consistency Wins",
            poet = "Smart Sindh Wisdom",
            category = PoetryCategory.ENGLISH_QUOTES,
            language = LitLanguage.ENGLISH,
            lines = "Small daily improvements over time lead to stunning exam results.",
            meaning = "Steady daily study beats last-minute cramming."
        ),
        PoemItem(
            id = "poem_en_2",
            title = "Knowledge Is Light",
            poet = "Classical Proverb",
            category = PoetryCategory.ENGLISH_QUOTES,
            language = LitLanguage.ENGLISH,
            lines = "Education is the most powerful lamp you can carry into your future.",
            meaning = "Learning transforms opportunity into lasting success."
        ),
        PoemItem(
            id = "poem_en_3",
            title = "Quiet Courage",
            poet = "Smart Sindh Wisdom",
            category = PoetryCategory.ENGLISH_QUOTES,
            language = LitLanguage.ENGLISH,
            lines = "Success does not always roar; sometimes it is the quiet voice that says: I will try again tomorrow.",
            meaning = "Resilience builds real mastery."
        )
    )
}

object VideosStarterCatalog {
    val items: List<VideoItem> = listOf(
        VideoItem(
            id = "vid_1",
            title = "Shah Jo Risalo — Soulful Poetry Recital (Sample)",
            creator = "Sindhi Heritage Channel (Admin Editable)",
            category = VideoCategory.POETRY_RECITALS,
            youtubeUrl = "https://www.youtube.com/results?search_query=Shah+Abdul+Latif+Bhittai+poetry+recital",
            durationLabel = "12:40",
            description = "Curated placeholder link for Shah Latif verses and classical narration. Replace with your own YouTube URL in Admin → Library."
        ),
        VideoItem(
            id = "vid_2",
            title = "Sachal Sarmast Sufi Kalam (Sample)",
            creator = "Daraza Folk Archive (Admin Editable)",
            category = VideoCategory.POETRY_RECITALS,
            youtubeUrl = "https://www.youtube.com/results?search_query=Sachal+Sarmast+kalam+sindhi",
            durationLabel = "09:15",
            description = "Explore soulful recitals celebrating peace and humanity across Sindh."
        ),
        VideoItem(
            id = "vid_3",
            title = "Mohenjo-daro & Indus Valley Heritage Tour (Sample)",
            creator = "Smart Sindh Culture (Admin Editable)",
            category = VideoCategory.SINDH_HERITAGE,
            youtubeUrl = "https://www.youtube.com/results?search_query=Mohenjo+Daro+Sindh+heritage+documentary",
            durationLabel = "15:20",
            description = "Walk through 4,500 years of urban planning, trade, and Sindhi civilization."
        ),
        VideoItem(
            id = "vid_4",
            title = "Ajrak Craft & Ranikot Fort Documentary (Sample)",
            creator = "Sindh Arts Desk (Admin Editable)",
            category = VideoCategory.SINDH_HERITAGE,
            youtubeUrl = "https://www.youtube.com/results?search_query=Ranikot+Fort+Ajrak+Sindh+culture",
            durationLabel = "11:05",
            description = "Discover how artisans block-print emerald, indigo, and crimson Ajrak patterns."
        ),
        VideoItem(
            id = "vid_5",
            title = "Top 5 Daily Habits for PST / JEST / SPSC Success (Sample)",
            creator = "Smart Sindh Academy (Admin Editable)",
            category = VideoCategory.MOTIVATIONAL,
            youtubeUrl = "https://www.youtube.com/results?search_query=PST+JEST+SPSC+exam+preparation+tips",
            durationLabel = "08:50",
            description = "Practical time management and zero-repeat MCQ revision tips for competitive exams."
        ),
        VideoItem(
            id = "vid_6",
            title = "Stay Focused & Overcome Exam Stress (Sample)",
            creator = "Smart Sindh Academy (Admin Editable)",
            category = VideoCategory.MOTIVATIONAL,
            youtubeUrl = "https://www.youtube.com/results?search_query=student+motivation+study+focus+tips",
            durationLabel = "07:30",
            description = "Short motivational reminder to keep studying consistently every single day."
        )
    )
}
