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

object StoriesStarterCatalog {
    val items: List<StoryItem> = listOf(
        // === SINDHI FOLK STORIES (لوڪ ڪهاڻيون) ===
        buildPagedStory(
            id = "story_folk_1",
            title = "عمر مارئي جي سچائي",
            author = "سنڌي لوڪ ادب",
            category = StoryCategory.SINDHI_FOLK,
            language = LitLanguage.SINDHI,
            pages = listOf(
                NovelChapter("صفحو 1: ملير جا مارو", "ٿر جي سونهري دڙن ۾ ملير هڪ سادو پر محبتن ڀريو ڳوٺ هو. اتي جي ماڻهن وٽ وڏا محل نه هئا، پر سندن دلين ۾ سچائي، مهمان نوازي ۽ پنهنجي ڌرتيءَ لاءِ گهري محبت هئي. مارئي انهيءَ سادي ماحول ۾ وڏي ٿي هئي."),
                NovelChapter("صفحو 2: عمر ڪوٽ جو محل", "هڪ ڏينهن عمر بادشاهه مارئيءَ کي عمر ڪوٽ جي وڏي محل ۾ آندو ۽ ريشمي لباس، سونا زيور ۽ لذيذ طعام پيش ڪيا. پر محل جون بلند ديوارون مارئيءَ لاءِ قيد مثل هيون."),
                NovelChapter("صفحو 3: لوئيءَ جي قيمت", "مارئيءَ پنهنجي مٽيءَ ڀري لوئي سنڀالي رکي ۽ چيو: \"منهنجي لاءِ ملير جي ڏهرن جي سادي پٽي محل جي ريشم کان وڌيڪ قيمتي آهي. منهنجا مارو مينهن جو انتظار ڪري رهيا آهن.\""),
                NovelChapter("صفحو 4: وفا ۽ خودداري", "مهينن تائين مارئيءَ پنهنجي عزم تان هڪ قدم به پوئتي نه هٽايو. هن جو صبر ۽ پنهنجي وطن سان محبت ڏسي عمر بادشاهه جي سوچ بدلجڻ لڳي."),
                NovelChapter("صفحو 5: ملير ڏانهن واپسي", "آخرڪار عمر هن جي عظمت ۽ سچائي اڳيان جهڪي پيو ۽ کيس عزت ۽ احترام سان واپس ملير موڪلي ڏنو. هيءَ ڪهاڻي هميشه وطن سان وفا ۽ خودداري جو اعليٰ سبق ڏئي ٿي.")
            )
        ),
        buildPagedStory(
            id = "story_folk_2",
            title = "سسئي پنهونءَ جي همت",
            author = "سنڌي لوڪ ادب",
            category = StoryCategory.SINDHI_FOLK,
            language = LitLanguage.SINDHI,
            pages = listOf(
                NovelChapter("صفحو 1: ڀنڀور جي صبح", "ڀنڀور هڪ رونق ڀريو شهر هو جتي سسئي پنهنجي نيڪ سڀاءُ سبب سڀني جي پياري هئي. جڏهن سندس شادي پنهونءَ سان ٿي ته سڄي شهر ۾ خوشين جا نغما گونجي اٿيا."),
                NovelChapter("صفحو 2: خاموش قافلو", "پر رات جي اونداهيءَ ۾ پنهونءَ جا ڀائر کيس مڪران ڏانهن اٺن تي کڻي هليا ويا. صبح جو سسئي جاڳي ته پنهنجو ساٿي غائب ڏسي حيران ۽ پريشان ٿي وئي."),
                NovelChapter("صفحو 3: صحرا ۽ پهاڙ", "ڪيترن ئي ماڻهن کيس روڪيو ته رستو خطرناڪ آهي، پر سسئي بنا ڪنهن ڊپ جي تپندڙ صحرا ۽ اڻانگا پهاڙ پار ڪرڻ لاءِ نڪري پئي."),
                NovelChapter("صفحو 4: پيرن جا نشان", "سسئي جي هر وک سان وفا ۽ همت جو داستان لکيو پيو وڃي. شاهه عبداللطيف ڀٽائيءَ سندس ارادي کي ڀيٽا ڏيندي فرمايو آهي ته سچي جستجو وارا ڪڏهن به هار نٿا مڃين."),
                NovelChapter("صفحو 5: ابدي سبق", "اڄ به جڏهن ڪو انسان مشڪلاتن سان وڙهندو آهي ته سسئيءَ جو صبر ۽ حوصلو کيس اڳتي وڌڻ جي طاقت ڏئي ٿو.")
            )
        ),
        buildPagedStory(
            id = "story_folk_3",
            title = "مومل راڻو ۽ يقين",
            author = "سنڌي لوڪ ادب",
            category = StoryCategory.SINDHI_FOLK,
            language = LitLanguage.SINDHI,
            pages = listOf(
                NovelChapter("صفحو 1: ڪاڪ محل جا رنگ", "ڪاڪ محل پنهنجي خوبصورت باغن، طلسمي رستن ۽ سونهري چراغن سبب مشهور هو. ڪيترائي شهزادا ان جو راز سمجهڻ آيا، پر ناڪام موٽي ويا."),
                NovelChapter("صفحو 2: راڻي جي حڪمت", "صرف راڻو ئي پنهنجي عقل، صبر ۽ حڪمت سان هر ڏکيو مرحلو پار ڪري سگهيو. هن جي ڏاهپ مومل جو دل جيتي ورتو."),
                NovelChapter("صفحو 3: غلط فهميءَ جو ڌنڌ", "هڪ ڏينهن صرف هڪ چھوٹی غلط فهميءَ سبب راڻي بنا تصديق جي شڪ ڪري ورتو. ٻنهي جي وچ ۾ خاموشيءَ جي ديوار اچي وئي."),
                NovelChapter("صفحو 4: دير سان سچ", "جڏهن حقيقت کلي ته ٻنهي کي احساس ٿيو ته جلديءَ ۾ ڪيل فيصلو رشتي کي ڪيترو نقصان پهچائي سگهي ٿو."),
                NovelChapter("صفحو 5: اعتماد جي طاقت", "هيءَ لوڪ ڪهاڻي اسان کي سيکاري ٿي ته رشتن ۽ دوستيءَ ۾ اعتماد سڀ کان وڏو سهارو آهي، ۽ بغير تصديق جي ڪنهن به ڳالهه تي يقين نه ڪرڻ گهرجي.")
            )
        ),

        // === MORAL STORIES ===
        buildPagedStory(
            id = "story_moral_1",
            title = "ايمانداري جو انعام",
            author = "اخلاقي ڪهاڻي",
            category = StoryCategory.MORAL,
            language = LitLanguage.SINDHI,
            pages = listOf(
                NovelChapter("صفحو 1: بازار جو شام", "هڪ غريب پر محنتي ڪاٺو بازار مان واپس گهر اچي رهيو هو ته اوچتو هن کي رتيءَ جي ڍير ڀرسان هڪ ڳري ٿيلهي ملي."),
                NovelChapter("صفحو 2: سون جا سڪا", "ٿيلهي کولي ڏٺائين ته ان ۾ چمڪندڙ سون جا سڪا هئا. هن هڪ لمحو به نه سوچيو ۽ دل ۾ پڪ ڪئي ته اها دولت امانت آهي."),
                NovelChapter("صفحو 3: واپاريءَ جي ڳولا", "ڪاٺو گهر وڃڻ بدران فوري طور بازار ڏانهن موٽي آيو ۽ پريشان واپاريءَ کي ڳولي ٿيلهي سندس حوالي ڪئي."),
                NovelChapter("صفحو 4: ضمير جو سک", "واپاري حيران ٿي ويو ۽ چيائين: \"توکي خبر آهي ته ان ۾ منهنجي سڄي زندگيءَ جي ڪمائي هئي؟\" ڪاٺي مرڪي چيو: \"مون کي اها دولت نه گهرجي جيڪا منهنجي ضمير کي آرام نه ڏئي.\""),
                NovelChapter("صفحو 5: سچي ڪاميابي", "واپاريءَ هن کي پنهنجي دڪان جو ايماندار شراڪتدار بڻائي ڇڏيو. سچي ايمانداري هميشه انسان کي عزت ۽ برڪت عطا ڪري ٿي.")
            )
        ),
        buildPagedStory(
            id = "story_moral_2",
            title = "پانی کی ایک بوند",
            author = "اخلاقی کہانی",
            category = StoryCategory.MORAL,
            language = LitLanguage.URDU,
            pages = listOf(
                NovelChapter("صفحہ 1: شدید گرمی کا دن", "مئی کی تپتی دوپہر تھی۔ کھیتوں کے کنارے کھڑے تمام بڑے درخت بھی دھوپ سے کمہلا رہے تھے۔ ایک کسان نے اپنے باغ کے کونے میں ایک ننھے پودے کو مرجھاتے دیکھا۔"),
                NovelChapter("صفحہ 2: صرف ایک گلاس پانی", "اس وقت کسان کے پاس پینے کے لیے صرف ایک گلاس پانی بچا تھا۔ پاس کھڑے دوست نے ہنس کر کہا: \"اتنے تھوڑے پانی سے کیا ہوگا؟\" مگر کسان نے کچھ نہ کہا۔"),
                NovelChapter("صفحہ 3: خاموش نیکی", "اس نے وہ پانی آہستگی سے پودے کی جڑوں میں ڈال دیا۔ پودے کی خشک پتیوں میں جیسے نئی جان دوڑ گئی۔"),
                NovelChapter("صفحہ 4: رحمت کی بارش", "اگلے ہی ہفتے آسمان پر کالے بادل چھا گئے اور جھما جھم بارش برسی۔ وہی چھوٹا پودا چند برسوں میں گھنا اور مضبوط درخت بن گیا۔"),
                NovelChapter("صفحہ 5: سبق", "اب پورا محلہ اس درخت کے سایہ تلے بیٹھتا ہے۔ سبق یہ ہے کہ کوئی بھی نیکی کبھی چھوٹی یا بے کار نہیں ہوتی۔")
            )
        ),
        buildPagedStory(
            id = "story_moral_3",
            title = "The Broken Lantern",
            author = "Smart Sindh Classics",
            category = StoryCategory.MORAL,
            language = LitLanguage.ENGLISH,
            pages = listOf(
                NovelChapter("Page 1: Twilight Walk", "Every evening after sunset, a blind craftsman walked calmly along the narrow cobblestone lane toward his home. Even though he could not see the stars, he always carried a glowing brass oil lantern."),
                NovelChapter("Page 2: A Curious Traveler", "One windy night a young traveler paused beside him and asked, \"Sir, forgive my curiosity—why carry a bright lantern when your eyes cannot see the road ahead?\""),
                NovelChapter("Page 3: The Unexpected Answer", "The craftsman smiled gently. \"I do not carry this flame for myself,\" he replied. \"I carry it so that hurried travelers like you do not stumble in the dark and knock me down.\""),
                NovelChapter("Page 4: Shared Light", "The traveler stood speechless for a long moment. He realized he had been hurrying through life thinking only about his own path, while the blind man quietly protected everyone around him."),
                NovelChapter("Page 5: A Quiet Lesson", "From that night on, the traveler always checked that his own words and deeds carried warmth for others. Generosity protects the giver just as much as the receiver.")
            )
        ),

        // === HISTORICAL STORIES ===
        buildPagedStory(
            id = "story_hist_1",
            title = "موهن جو دڙو: هڪ مهذب شهر",
            author = "تاريخي ورق",
            category = StoryCategory.HISTORICAL,
            language = LitLanguage.SINDHI,
            pages = listOf(
                NovelChapter("صفحو 1: ساڍا چار هزار سال اڳ", "سنڌو درياهه جي ڪناري تي ساڍا چار هزار سال اڳ هڪ اهڙو شاندار شهر آباد هو جنهن جي منصوبابندي اڄ جي جديد دور جي ماہرن کي به حيران ڪري ڇڏي ٿي."),
                NovelChapter("صفحو 2: رستا ۽ پڪيون سرون", "شهر جا رستا سڌا، ڪشادا ۽ هڪ ٻئي کي سڌي زاويي تي ڪٽيندا هئا. هر گهر پڪين سرن جو ٺهيل هو ۽ صاف هوا لاءِ کليل صحن هوندا هئا."),
                NovelChapter("صفحو 3: وڏو غسل خانو", "گريٽ باٿ ان زماني جي مهندسيءَ جو لاجواب نمونو آهي، جنهن مان صاف پاڻيءَ ۽ صفائيءَ جي اعليٰ شعور جي خبر پوي ٿي."),
                NovelChapter("صفحو 4: امن جو شهر", "کوٽائيءَ مان وڏا هٿيار گهٽ بلڪه رانديڪا، مٽيءَ جا ٿانو، مهرون ۽ واپار جون ترازو مليا آهن—جيڪو ظاهر ڪري ٿو ته هتان جا ماڻهو امن پسند ۽ محنتي هئا."),
                NovelChapter("صفحو 5: اسان جو فخر", "موهن جو دڙو ثابت ڪري ٿو ته سنڌ قديم زماني کان علم، نظم و ضبط ۽ تهذيب جو گهوارو رهي آهي.")
            )
        )
    ) + StoriesStarterExtra.items
}
