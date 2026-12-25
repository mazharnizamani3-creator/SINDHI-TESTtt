package com.example.data

data class DailyWordItem(
    val word: String,
    val pronunciation: String,
    val partOfSpeech: String,
    val meaningEn: String,
    val meaningSd: String,
    val exampleEn: String,
    val exampleSd: String,
    val isLiveFromAdmin: Boolean = false
)

object DailyWordCatalog {
    private const val TWELVE_HOURS_MS = 12L * 60L * 60L * 1000L

    val allWords: List<DailyWordItem> = listOf(
        DailyWordItem(
            word = "Knowledge",
            pronunciation = "/ˈnɒl.ɪdʒ/",
            partOfSpeech = "Noun",
            meaningEn = "Understanding, facts, and skills gained through learning.",
            meaningSd = "علم",
            exampleEn = "Knowledge is the brightest light for every generation in Sindh.",
            exampleSd = "علم هر نسل لاءِ سڀ کان روشن ڏيئو آهي."
        ),
        DailyWordItem(
            word = "Resilient",
            pronunciation = "/rɪˈzɪl.jənt/",
            partOfSpeech = "Adjective",
            meaningEn = "Able to recover quickly from difficulties or tough conditions.",
            meaningSd = "مشڪلاتن ۽ سخت حالتن مان جلدي سنڀلجندڙ ۽ مضبوط",
            exampleEn = "Resilient farmers adapt their crops to changing weather.",
            exampleSd = "مضبوط هاري بدليل موسم موجب پنهنجون فصلون سنڀاليندا آهن."
        ),
        DailyWordItem(
            word = "Diligent",
            pronunciation = "/ˈdɪl.ɪ.dʒənt/",
            partOfSpeech = "Adjective",
            meaningEn = "Showing careful, steady effort in one's studies or duties.",
            meaningSd = "محنتي، سچي لگن ۽ ڌيان سان ڪم ڪندڙ",
            exampleEn = "Diligent students prepare daily for PST and JEST exams.",
            exampleSd = "محنتي شاگرد روزانو پي ايس ٽي ۽ جي اي ايس ٽي امتحان جي تياري ڪن ٿا."
        ),
        DailyWordItem(
            word = "Fertile",
            pronunciation = "/ˈfɜː.taɪl/",
            partOfSpeech = "Adjective",
            meaningEn = "Producing abundant crops or vegetation; rich in nutrients.",
            meaningSd = "زرخيز، گهڻي پيداوار ڏيندڙ زمين",
            exampleEn = "The Indus Valley is famous for its fertile plains.",
            exampleSd = "سنڌو ماٿري پنهنجي زرخيز ميدانن سبب مشهور آهي."
        ),
        DailyWordItem(
            word = "Integrity",
            pronunciation = "/ɪnˈteɡ.rə.ti/",
            partOfSpeech = "Noun",
            meaningEn = "The quality of being honest and having strong moral principles.",
            meaningSd = "ايمانداري، ديانتداري ۽ اصول پسندي",
            exampleEn = "Public officers must serve every citizen with integrity.",
            exampleSd = "سرڪاري آفيسرن کي هر شهري جي خدمت ايمانداري سان ڪرڻ گهرجي."
        ),
        DailyWordItem(
            word = "Heritage",
            pronunciation = "/ˈher.ɪ.tɪdʒ/",
            partOfSpeech = "Noun",
            meaningEn = "Valued traditions, culture, and history passed down generations.",
            meaningSd = "ثقافتي ورثو، روايتون ۽ تاريخ",
            exampleEn = "Ajrak and Sindhi Topi are proud symbols of our heritage.",
            exampleSd = "اجرڪ ۽ سنڌي ٽوپي اسان جي ورثي جون فخر جوڳيون نشانيون آهن."
        ),
        DailyWordItem(
            word = "Prosperity",
            pronunciation = "/prɒsˈper.ə.ti/",
            partOfSpeech = "Noun",
            meaningEn = "A state of thriving success, growth, and financial well-being.",
            meaningSd = "خوشحالي، ترقي ۽ سُڪون",
            exampleEn = "Quality education builds lasting prosperity for Sindh.",
            exampleSd = "معياري تعليم سنڌ لاءِ پائيدار خوشحالي آڻيندي آهي."
        ),
        DailyWordItem(
            word = "Persevere",
            pronunciation = "/ˌpɜː.sɪˈvɪər/",
            partOfSpeech = "Verb",
            meaningEn = "Continue trying firmly despite challenges or delays.",
            meaningSd = "همت نه هارڻ ۽ مسلسل محنت جاري رکڻ",
            exampleEn = "If you persevere in learning, success will surely follow.",
            exampleSd = "جيڪڏهن اوهان سکڻ ۾ همت نه هاريندا ته ڪاميابي ضرور ملندي."
        )
    )

    /**
     * Automatically refreshes every 12 hours.
     * If admin has published a live word in Firestore, show it directly.
     */
    fun getActiveWord(liveAdminWord: DailyWordDoc?, nowMs: Long = System.currentTimeMillis()): DailyWordItem {
        if (liveAdminWord != null && liveAdminWord.word.isNotBlank()) {
            return DailyWordItem(
                word = liveAdminWord.word,
                pronunciation = liveAdminWord.pronunciation.ifBlank { "/.../" },
                partOfSpeech = "Word of the Day",
                meaningEn = liveAdminWord.meaningEn,
                meaningSd = liveAdminWord.meaningSd,
                exampleEn = liveAdminWord.exampleEn,
                exampleSd = liveAdminWord.exampleSd,
                isLiveFromAdmin = true
            )
        }
        return allWords.first()
    }

    fun millisUntilNextRefresh(nowMs: Long = System.currentTimeMillis()): Long {
        val elapsedInSlot = nowMs % TWELVE_HOURS_MS
        return (TWELVE_HOURS_MS - elapsedInSlot).coerceAtLeast(0L)
    }
}
