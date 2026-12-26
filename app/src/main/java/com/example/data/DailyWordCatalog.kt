package com.example.data

import java.util.Calendar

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
            meaningSd = "مشڪلاتن مان جلدي سنڀلجندڙ ۽ مضبوط",
            exampleEn = "Resilient farmers adapt their crops to changing weather.",
            exampleSd = "مضبوط هاري بدليل موسم موجب پنهنجون فصلون سنڀاليندا آهن."
        ),
        DailyWordItem(
            word = "Diligent",
            pronunciation = "/ˈdɪl.ɪ.dʒənt/",
            partOfSpeech = "Adjective",
            meaningEn = "Showing careful, steady effort in one's studies or duties.",
            meaningSd = "محنتي، سچي لگن سان ڪم ڪندڙ",
            exampleEn = "Diligent students prepare daily for PST and JEST exams.",
            exampleSd = "محنتي شاگرد روزانو امتحان جي تياري ڪن ٿا."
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
            meaningSd = "ايمانداري ۽ اصول پسندي",
            exampleEn = "Public officers must serve every citizen with integrity.",
            exampleSd = "سرڪاري آفيسرن کي هر شهري جي خدمت ايمانداري سان ڪرڻ گهرجي."
        ),
        DailyWordItem(
            word = "Heritage",
            pronunciation = "/ˈher.ɪ.tɪdʒ/",
            partOfSpeech = "Noun",
            meaningEn = "Valued traditions, culture, and history passed down generations.",
            meaningSd = "ثقافتي ورثو ۽ تاريخ",
            exampleEn = "Ajrak and Sindhi Topi are proud symbols of our heritage.",
            exampleSd = "اجرڪ ۽ سنڌي ٽوپي اسان جي ورثي جون نشانيون آهن."
        ),
        DailyWordItem(
            word = "Prosperity",
            pronunciation = "/prɒsˈper.ə.ti/",
            partOfSpeech = "Noun",
            meaningEn = "A state of thriving success, growth, and financial well-being.",
            meaningSd = "خوشحالي ۽ ترقي",
            exampleEn = "Quality education builds lasting prosperity for Sindh.",
            exampleSd = "معياري تعليم سنڌ لاءِ پائيدار خوشحالي آڻيندي آهي."
        ),
        DailyWordItem(
            word = "Persevere",
            pronunciation = "/ˌpɜː.sɪˈvɪər/",
            partOfSpeech = "Verb",
            meaningEn = "Continue trying firmly despite challenges or delays.",
            meaningSd = "همت نه هارڻ ۽ مسلسل محنت ڪرڻ",
            exampleEn = "If you persevere in learning, success will surely follow.",
            exampleSd = "جيڪڏهن همت نه هاريندا ته ڪاميابي ضرور ملندي."
        ),
        DailyWordItem(
            word = "Benevolent",
            pronunciation = "/bəˈnev.ə.lənt/",
            partOfSpeech = "Adjective",
            meaningEn = "Kind, generous, and eager to help others.",
            meaningSd = "رحمدل، سخي ۽ همدرد",
            exampleEn = "Benevolent volunteers support blood donation drives across Sindh.",
            exampleSd = "همدرد رضاڪار سڄي سنڌ ۾ رت جي عطئي جي مهم هلائين ٿا."
        ),
        DailyWordItem(
            word = "Eloquent",
            pronunciation = "/ˈel.ə.kwənt/",
            partOfSpeech = "Adjective",
            meaningEn = "Fluent, clear, and persuasive in speech or writing.",
            meaningSd = "فصيح، خوش بيان ۽ اثر انگيز",
            exampleEn = "Shah Abdul Latif Bhittai's poetry is deeply eloquent.",
            exampleSd = "شاهه عبداللطيف ڀٽائي جي شاعري نهايت اثر انگيز آهي."
        ),
        DailyWordItem(
            word = "Prudent",
            pronunciation = "/ˈpruː.dənt/",
            partOfSpeech = "Adjective",
            meaningEn = "Acting with care and good judgment for the future.",
            meaningSd = "سمجهدار ۽ احتياط پسند",
            exampleEn = "Prudent farmers check weather alerts before spraying crops.",
            exampleSd = "سمجهدار هاري دوا ڦوڪڻ کان اڳ موسم جو الرٽ ڏسندا آهن."
        ),
        DailyWordItem(
            word = "Abundant",
            pronunciation = "/əˈbʌn.dənt/",
            partOfSpeech = "Adjective",
            meaningEn = "Existing in large quantities; more than enough.",
            meaningSd = "وافر، تمام گهڻو",
            exampleEn = "Clean water and sunshine bring an abundant harvest.",
            exampleSd = "صاف پاڻي ۽ سج جي روشني سان وافر فصل لهي ٿو."
        ),
        DailyWordItem(
            word = "Harmony",
            pronunciation = "/ˈhɑː.mə.ni/",
            partOfSpeech = "Noun",
            meaningEn = "Peaceful agreement and unity among people.",
            meaningSd = "هم آهنگي، اتحاد ۽ امن",
            exampleEn = "Sufi saints of Sindh taught love, peace, and harmony.",
            exampleSd = "سنڌ جي صوفين محبت، امن ۽ هم آهنگي جو درس ڏنو."
        ),
        DailyWordItem(
            word = "Ambition",
            pronunciation = "/æmˈbɪʃ.ən/",
            partOfSpeech = "Noun",
            meaningEn = "A strong desire to achieve something meaningful.",
            meaningSd = "بلند حوصلو ۽ ڪاميابي جو جذبو",
            exampleEn = "With clear ambition and effort, every student can succeed.",
            exampleSd = "صاف مقصد ۽ محنت سان هر شاگرد ڪامياب ٿي سگهي ٿو."
        ),
        DailyWordItem(
            word = "Concise",
            pronunciation = "/kənˈsaɪs/",
            partOfSpeech = "Adjective",
            meaningEn = "Giving a lot of information clearly in a few words.",
            meaningSd = "مختصر ۽ جامع",
            exampleEn = "Write concise notes to revise quickly before the exam.",
            exampleSd = "امتحان کان اڳ تيزي سان دهرائڻ لاءِ مختصر نوٽس لکو."
        )
    )

    /**
     * Rotates automatically every calendar day using Calendar.DAY_OF_YEAR % wordsList.size
     * (API 24+ safe without desugaring). If admin publishes a live override, shows it first.
     */
    fun dailyIndex(poolSize: Int = allWords.size): Int {
        if (poolSize <= 0) return 0
        return try {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            (dayOfYear.coerceAtLeast(0)) % poolSize
        } catch (_: Exception) {
            0
        }
    }

    fun getActiveWord(
        liveAdminWord: DailyWordDoc?,
        nowMs: Long = System.currentTimeMillis()
    ): DailyWordItem {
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
        return allWords[dailyIndex(allWords.size)]
    }
}
