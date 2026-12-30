package com.example.data

private fun buildPagedStory(
    id: String,
    title: String,
    author: String,
    category: StoryCategory,
    language: LitLanguage,
    pages: List<NovelChapter>
): StoryItem {
    val joined = pages.joinToString("\n\n") { it.content }
    val wordCount = joined.split(Regex("\\s+")).count { it.isNotBlank() }
    val readMinutes = (wordCount / 110).coerceAtLeast(4)
    return StoryItem(
        id = id,
        title = title,
        author = author,
        category = category,
        language = language,
        readTimeMinutes = readMinutes,
        content = joined,
        pages = pages
    )
}

object StoriesStarterExtra {
    val items: List<StoryItem> = listOf(
        // === HISTORICAL STORIES (continued) ===
        buildPagedStory(
            id = "story_hist_2",
            title = "سندھ مدرسۃ الاسلام کا چراغ",
            author = "تاریخی کہانی",
            category = StoryCategory.HISTORICAL,
            language = LitLanguage.URDU,
            pages = listOf(
                NovelChapter("صفحہ 1: ایک خواب کی بنیاد", "1885 میں حسن علی آفندی نے کراچی میں ایک ایسا خواب دیکھا جو آنے والی نسلوں کا نصیب بدلنے والا تھا۔ وہ جانتے تھے کہ جدید تعلیم کے بغیر قوم آگے نہیں بڑھ سکتی۔"),
                NovelChapter("صفحہ 2: سرخ اینٹوں کی عمارت", "سادہ مگر پُرکشش فنِ تعمیر سے بنی اس درسگاہ کا صحن ہمیشہ علم کی خوشبو سے مہکتا رہا۔ یہاں انگریزی، سائنس، سندھی اور اردو سب زبانوں کو یکساں عزت دی جاتی تھی۔"),
                NovelChapter("صفحہ 3: ایک ہونہار طالب علم", "اسی آنگن میں ایک باوقار لڑکا کتابیں بغل میں دبائے داخل ہوا۔ اس کا نظم و ضبط اور سچائی اسے سب سے ممتاز کرتی تھی۔ دنیا بعد میں اسے قائداعظم محمد علی جناح کے نام سے جاننے والی تھی۔"),
                NovelChapter("صفحہ 4: اساتذہ کی تربیت", "ادارے کے اساتذہ صرف نصاب نہیں بلکہ اخلاق، کردار اور خود اعتمادی سکھاتے تھے۔ صبح کی اسمبلی میں ہر طالب علم کو سچ بولنے اور دوسروں کا احترام کرنے کا درس دیا جاتا تھا۔"),
                NovelChapter("صفحہ 5: آج کا پیغام", "سندھ مدرسۃ الاسلام کی کہانی ہمیں یاد دلاتی ہے کہ ایک مخلص تعلیمی کوشش آنے والی صدیوں کی تاریخ بدل سکتی ہے۔")
            )
        ),
        buildPagedStory(
            id = "story_hist_3",
            title = "The Great Wall of Ranikot",
            author = "Sindh Heritage Series",
            category = StoryCategory.HISTORICAL,
            language = LitLanguage.ENGLISH,
            pages = listOf(
                NovelChapter("Page 1: Ridges of the Kirthar", "Rising dramatically across the arid Kirthar hills of Jamshoro stands Ranikot Fort, celebrated as the largest fort in the world by circumference. From afar, its limestone ramparts look like a golden crown resting across the mountains."),
                NovelChapter("Page 2: Thirty-Two Kilometers of Stone", "Winding nearly thirty-two kilometers over jagged cliffs and steep valleys, the outer wall astonishes every modern engineer. Watchtowers stand evenly spaced so sentries could signal danger across distant ridges within seconds."),
                NovelChapter("Page 3: Hidden Springs", "Inside the fort lies a gentler surprise: Parri Jo Tar, a cool natural spring tucked between rocks. Even during dry summer months, the shimmering water sustains small gardens and resting birds."),
                NovelChapter("Page 4: Mysteries of Time", "Historians still debate who laid its earliest foundation and when the inner Meeri and Shergarh citadels were rebuilt. Yet every gate—from Sann Gate to Mohan Gate—whispers stories of resilience."),
                NovelChapter("Page 5: Standing Under the Vast Sky", "At sunset, travelers sit quietly on the stone parapet listening to the wind rush through the hills. Ranikot reminds us that courage and vision can endure for centuries.")
            )
        ),

        // === HORROR / THRILLER ===
        buildPagedStory(
            id = "story_thrill_1",
            title = "پراڻي اسٽيشن جي آخري ريل",
            author = "سسپينس ڪهاڻي",
            category = StoryCategory.HORROR_THRILLER,
            language = LitLanguage.SINDHI,
            pages = listOf(
                NovelChapter("صفحو 1: سنسان رات", "رات جو يارهين جو وقت هو. برسات کان پوءِ طارق هڪ سنسان ريلوي اسٽيشن تي گاڏيءَ جو انتظار ڪري رهيو هو. چئني پاسن کان خاموشي هئي ۽ پيلا بلب ڪوهيڙي ۾ ڌنڌلا نظر اچي رهيا هئا."),
                NovelChapter("صفحو 2: گهنٽيءَ جو آواز", "اوچتو پريان پٽڙيءَ تي هلڪي گھنٽيءَ جو آواز گونجيو. طارق سڌو ٿي ويٺو، پر نه ڪا روشني نظر آئي ۽ نه ئي ريل جو هارن ٻڌو ويو."),
                NovelChapter("صفحو 3: پراڻو ٽڪيٽ", "هن ٽارچ ٻاري ته بنچ جي ڪنڊ ۾ کيس هڪ زرد ڪاغذ جو ٽڪيٽ نظر آيو. کڻي ڏٺائين ته ان تي اڄ کان پنجاهه سال اڳ جي تاريخ لکيل هئي ۽ منزل جو نالو \"سنڌو نگر\" هو."),
                NovelChapter("صفحو 4: چوڪيدار جو انڪشاف", "ايتري ۾ هڪ بوڙهو چوڪيدار لالٽين کنيو ڊوڙندو آيو. هن ٽڪيٽ ڏسي ساهه کنيو ۽ چيو: \"پٽ، اها پٽڙي ته ڏهاڪن کان بند آهي! اها گھنٽي پراڻي سگنل جي هوا ۾ لڏڻ جو آواز آهي.\""),
                NovelChapter("صفحو 5: صبح جو ساهه", "چوڪيدار کيس گرم چانهه پياري ۽ ٻڌايو ته اهو ٽڪيٽ ڪنهن تاريخدان جي پراڻي فائل مان ڪري پيو هوندو. طارق مرڪي پيو، ۽ صبح جو پهريون بس اسٽيشن تان سک سان نڪتو.")
            )
        ),
        buildPagedStory(
            id = "story_thrill_2",
            title = "بند کمرے کی دستک",
            author = "سسپنس کہانی",
            category = StoryCategory.HORROR_THRILLER,
            language = LitLanguage.URDU,
            pages = listOf(
                NovelChapter("صفحہ 1: طوفانی شام", "بارش کی طوفانی رات میں دانش نے ایک پرانے ڈاک بنگلے میں پناہ لی۔ بجلی جا چکی تھی اور میز پر صرف ایک موم بتی کی لو تھرتھرا رہی تھی۔"),
                NovelChapter("صفحہ 2: تین دستکیں", "ٹھیک بارہ بجے اوپری منزل کے مقفل کمرے سے تین ہلکی دستکیں سنائی دیں۔ دانش نے سوچا شاید ہوا کا دباؤ ہوگا، مگر چند لمحوں بعد پھر وہی آواز آئی۔"),
                NovelChapter("صفحہ 3: لکڑی کی سیڑھیاں", "موم بتی اٹھائے وہ آہستہ آہستہ پرانی سیڑھیوں پر چڑھا۔ ہر قدم پر لکڑی چرچراتی تھی اور باہر بجلی چمک کر روشن دانوں کو روشن کر رہی تھی۔"),
                NovelChapter("صفحہ 4: دروازے کے اس پار", "ہمت کر کے اس نے کنڈی کھولی۔ کمرے کے اندر کوئی سایہ نہیں تھا، بس کھلی ہوئی کھڑکی کی ایک ٹوٹی زنجیر تیز ہوا سے بار بار دیوار پر لگ رہی تھی۔"),
                NovelChapter("صفحہ 5: میز پر رکھا خط", "میز پر ایک پرانا خط پڑا تھا جس میں ڈاک بنگلے کی تعمیر کی خوبصورت یادیں لکھی تھیں۔ خوف کے سائے میں چھپے اس راز پر دانش خود ہی مسکرا پڑا۔")
            )
        ),
        buildPagedStory(
            id = "story_thrill_3",
            title = "Footsteps on the Rooftop",
            author = "Late Night Reads",
            category = StoryCategory.HORROR_THRILLER,
            language = LitLanguage.ENGLISH,
            pages = listOf(
                NovelChapter("Page 1: Two Ten AM", "Every Tuesday night at exactly 2:10 AM, Bilal heard soft, rhythmic footsteps pacing across the cement roof directly above his study room. At first he blamed his tired imagination."),
                NovelChapter("Page 2: The Locked Staircase", "Yet the heavy iron door leading upstairs was always bolted from the inside. Nobody in the house stayed awake past midnight, and the rain gutters stayed completely silent."),
                NovelChapter("Page 3: Gathering Courage", "One crisp autumn night, determined to end his sleepless curiosity, Bilal grabbed a sturdy flashlight and quietly slid the bolt open. Step by step, he climbed toward the cool night air."),
                NovelChapter("Page 4: The Shadow by the Tank", "Near the concrete water tank something shuffled swiftly, rattling a tin ring across the floor. Bilal raised the flashlight beam, heart racing."),
                NovelChapter("Page 5: A Nighttime Visitor", "Two bright amber eyes blinked back at him—a small stray barn owl playfully dragging an old fallen wind-chime! Laughing softly under the quiet stars, Bilal finally understood his midnight mystery.")
            )
        ),

        // === SHORT READS ===
        buildPagedStory(
            id = "story_short_1",
            title = "ٻه کپ چانهه",
            author = "مختصر افسانه",
            category = StoryCategory.SHORT_READS,
            language = LitLanguage.SINDHI,
            pages = listOf(
                NovelChapter("صفحو 1: شام جي هوٽل", "هڪ ننڍڙي هوٽل تي نوجوان تڪڙ ۾ پنهنجي موبائل تي پيغام پڙهي رهيو هو. ڀرسان هڪ پرسڪون بزرگ گرم چانهه جو ڪپ هٿن ۾ جهلي ويٺو هو."),
                NovelChapter("صفحو 2: هڪ سادي نصیحت", "بزرگ مسڪرائي چيو: \"پٽ، چانهه ٺري ويندي، ۽ هي پل وري موٽي نه ايندو.\" نوجوان حيران ٿي مٿي ڏٺو."),
                NovelChapter("صفحو 3: فون بند", "نوجوان موبائل بند ڪري کيسي ۾ رکيو. ٻنهي چانهه پيئندي پنهنجن ڳوٺن، ڪتابن ۽ خوابن بابت ڳالهيون ڪيون."),
                NovelChapter("صفحو 4: قيمتي سبق", "بزرگ چيو: \"اسڪرين توکي دنيا ڏيکاري ٿي، پر ڀرسان ويٺل انسان توکي زندگي سيکاري ٿو.\""),
                NovelChapter("صفحو 5: نئون واعدو", "انهيءَ شام کان پوءِ نوجوان هر روز گهر وارن سان گڏ بنا موبائل جي هڪ ڪپ چانهه ضرور پيئندو آهي.")
            )
        ),
        buildPagedStory(
            id = "story_short_2",
            title = "The Empty Cup",
            author = "Micro Fiction",
            category = StoryCategory.SHORT_READS,
            language = LitLanguage.ENGLISH,
            pages = listOf(
                NovelChapter("Page 1: The Proud Visitor", "A brilliant young scholar traveled across three valleys to visit a famous mentor. Eager to impress, he talked nonstop for twenty minutes about every book he had read."),
                NovelChapter("Page 2: Quiet Tea", "The mentor said nothing. Calmly, he placed two clay cups on the low wooden table and began pouring steaming cardamom tea into the visitor's cup."),
                NovelChapter("Page 3: Overflowing", "The tea reached the rim, yet the mentor kept pouring. Hot liquid spilled across the polished tray before the scholar jumped back and cried, \"Stop! The cup is already full!\""),
                NovelChapter("Page 4: The Gentle Lesson", "The mentor set down the kettle and smiled warmly. \"Like this cup, a mind full of its own opinions cannot hold a single drop of new wisdom. Empty it first.\""),
                NovelChapter("Page 5: Learning to Listen", "Humiliated at first and then grateful, the scholar stayed for three quiet weeks—asking fewer questions to show off, and far more questions to truly learn.")
            )
        )
    )
}
