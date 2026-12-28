package com.example.data

object StoriesStarterCatalog {
    val items: List<StoryItem> = listOf(
        // === SINDHI FOLK STORIES (لوڪ ڪهاڻيون) ===
        StoryItem(
            id = "story_folk_1",
            title = "عمر مارئي جي سچائي",
            author = "سنڌي لوڪ ادب",
            category = StoryCategory.SINDHI_FOLK,
            language = LitLanguage.SINDHI,
            readTimeMinutes = 3,
            content = "ملير جي سادي رهاڪو مارئيءَ کي عمر بادشاهه پنهنجي محل ۾ آڻي ریشمي لباس ۽ سونا زیور پيش ڪيا، پر مارئيءَ پنهنجي ڳوٺ جي ماڻهن ۽ وطن جي محبت کي وساري نه سگهي.\n\nهن چيو: \"منهنجي لاءِ ملير جي ڏهرن جي سادي پٽي محل جي ريشم کان وڌيڪ قيمتي آهي.\" آخرڪار عمر هن جي عظمت ۽ سچائي اڳيان جهڪي پيو ۽ کيس عزت سان واپس ملير موڪلي ڏنو. هيءَ ڪهاڻي وطن سان وفا ۽ خودداري جو اعليٰ سبق ڏئي ٿي."
        ),
        StoryItem(
            id = "story_folk_2",
            title = "سسئي پنهونءَ جي همت",
            author = "سنڌي لوڪ ادب",
            category = StoryCategory.SINDHI_FOLK,
            language = LitLanguage.SINDHI,
            readTimeMinutes = 3,
            content = "ڀنڀور جي راڻي سسئي جڏهن سجاڳ ٿي ته پنهونءَ جا ڀائر کيس مڪران ڏانهن کڻي ويا هئا. سسئي بنا ڪنهن ڊپ جي تپندڙ صحرا ۽ اڻانگا پهاڙ پار ڪرڻ لاءِ نڪري پئي.\n\nشاهه لطيف هن جي ارادي کي ساراهيندي چيو آهي ته جيڪي ماڻهو سچي نيت سان محنت ڪن ٿا، انهن اڳيان مشڪلاتون به هار مڃين ٿيون."
        ),
        StoryItem(
            id = "story_folk_3",
            title = "مومل راڻو ۽ يقين",
            author = "سنڌي لوڪ ادب",
            category = StoryCategory.SINDHI_FOLK,
            language = LitLanguage.SINDHI,
            readTimeMinutes = 3,
            content = "ڪاڪ محل جي خوبصورت باغن ۽ حیرت انگيز رستن کي صرف راڻو ئي پنهنجي عقل ۽ حڪمت سان پار ڪري سگهيو. پر هڪ غلط فهميءَ سبب ٻنهي جي وچ ۾ فاصلا اچي ويا.\n\nهيءَ لوڪ ڪهاڻي سيکاري ٿي ته رشتن ۽ دوستيءَ ۾ اعتماد سڀ کان وڏو سهارو آهي، ۽ بغير تصديق جي ڪنهن به ڳالهه تي يقين نه ڪرڻ گهرجي."
        ),

        // === MORAL STORIES ===
        StoryItem(
            id = "story_moral_1",
            title = "ايمانداري جو انعام",
            author = "اخلاقي ڪهاڻي",
            category = StoryCategory.MORAL,
            language = LitLanguage.SINDHI,
            readTimeMinutes = 2,
            content = "هڪ غريب ڪاٺو بازار مان واپس ايندي هڪ واپاريءَ جي سون جي ٿيلهي لڌي. هن گهر وڃڻ بدران فوري طور واپاريءَ کي ڳولي ٿيلهي واپس ڪئي.\n\nواپاري حيران ٿي ويو ۽ چيائين ته \"توکي خبر آهي ته ان ۾ منهنجي سڄي زندگيءَ جي ڪمائي هئي؟\" ڪاٺي مسڪرائيندي جواب ڏنو: \"مون کي اها دولت نه گهرجي جيڪا منهنجي ضمير کي آرام نه ڏئي.\" واپاريءَ هن کي پنهنجي دڪان جو ايماندار شراڪتدار بڻائي ڇڏيو."
        ),
        StoryItem(
            id = "story_moral_2",
            title = "پانی کی ایک بوند",
            author = "اخلاقی کہانی",
            category = StoryCategory.MORAL,
            language = LitLanguage.URDU,
            readTimeMinutes = 2,
            content = "شدید گرمی میں ایک کسان نے دیکھا کہ اس کے باغ کا ایک چھوٹا پودا مرجھا رہا ہے۔ اس کے پاس صرف ایک گلاس پانی تھا۔ سب نے کہا کہ اتنے تھوڑے پانی سے کیا ہوگا، مگر کسان نے خاموشی سے وہ پانی پودے کی جڑ میں ڈال دیا۔\n\nاگلے ہفتے بارش ہوئی اور وہی پودا مضبوط درخت بن کر پورے محلے کو سایہ دینے لگا۔ سبق یہ ہے کہ کوئی بھی نیکی چھوٹی نہیں ہوتی۔"
        ),
        StoryItem(
            id = "story_moral_3",
            title = "The Broken Lantern",
            author = "Smart Sindh Classics",
            category = StoryCategory.MORAL,
            language = LitLanguage.ENGLISH,
            readTimeMinutes = 2,
            content = "A blind man walked home every evening carrying a glowing oil lantern. A curious traveler asked him why he carried a light he could not see.\n\n\"I do not carry it for myself,\" the blind man smiled. \"I carry it so others do not stumble in the dark and fall into me.\" Generosity often protects the giver as much as the receiver."
        ),

        // === HISTORICAL STORIES ===
        StoryItem(
            id = "story_hist_1",
            title = "موهن جو دڙو: هڪ مهذب شهر",
            author = "تاريخي ورق",
            category = StoryCategory.HISTORICAL,
            language = LitLanguage.SINDHI,
            readTimeMinutes = 3,
            content = "اڄ کان ساڍا چار هزار سال اڳ سنڌو ماٿريءَ ۾ هڪ اهڙو شهر آباد هو جنهن جا رستا سڌا ۽ ڪشادا هئا، گهر پڪين سرن جا ٺهيل هئا ۽ پاڻيءَ جي نيڪال جو بهترين نظام موجود هو.\n\nموهن جو دڙو ثابت ڪري ٿو ته سنڌ قديم زماني کان علم، نظم و ضبط ۽ امن جو گهوارو رهي آهي. اڄ به هيءَ تاريخي جاءِ اسان کي پنهنجي شاندار ورثي تي فخر ڪرڻ سيکاري ٿي."
        ),
        StoryItem(
            id = "story_hist_2",
            title = "سندھ مدرسۃ الاسلام کا چراغ",
            author = "تاریخی کہانی",
            category = StoryCategory.HISTORICAL,
            language = LitLanguage.URDU,
            readTimeMinutes = 3,
            content = "1885 میں حسن علی آفندی نے کراچی میں سندھ مدرسۃ الاسلام کی بنیاد رکھی تاکہ برصغیر کے نوجوان جدید تعلیم حاصل کر سکیں۔ کسی کو اس وقت اندازہ نہ تھا کہ اسی ادارے کے آنگن میں قائداعظم محمد علی جناح سمیت کئی عظیم رہنما تعلیم حاصل کریں گے۔\n\nیہ داستان ہمیں بتاتی ہے کہ ایک مخلص تعلیمی کوشش آنے والی صدیوں کی تاریخ بدل سکتی ہے۔"
        ),
        StoryItem(
            id = "story_hist_3",
            title = "The Great Wall of Ranikot",
            author = "Sindh Heritage Series",
            category = StoryCategory.HISTORICAL,
            language = LitLanguage.ENGLISH,
            readTimeMinutes = 3,
            content = "Rising dramatically across the Kirthar range in Jamshoro stands Ranikot Fort, often celebrated as the largest fort in the world by circumference. Winding nearly thirty-two kilometers over jagged ridges, its stone ramparts guard hidden springs like Parri Jo Tar.\n\nNo one knows for certain who laid its earliest foundation, yet standing beneath its vast sky reminds every traveler of the courage and engineering vision etched into Sindh's hills."
        ),

        // === HORROR / THRILLER ===
        StoryItem(
            id = "story_thrill_1",
            title = "پراڻي اسٽيشن جي آخري ريل",
            author = "سسپينس ڪهاڻي",
            category = StoryCategory.HORROR_THRILLER,
            language = LitLanguage.SINDHI,
            readTimeMinutes = 3,
            content = "رات جو يارهين جو وقت هو. طارق هڪ سنسان ريلوي اسٽيشن تي گاڏيءَ جو انتظار ڪري رهيو هو ته اوچتو پٽڙيءَ تي هلڪي گھنٽيءَ جو آواز گونجيو.\n\nهن ٽارچ ٻاري ته پريان صرف ڪوهيڙو هو، پر بنچ تي رکيل هڪ پراڻو ٽڪيٽ کيس نظر آيو جنهن تي اڄ کان پنجاهه سال اڳ جي تاريخ لکيل هئي. ايتري ۾ چوڪيدار ڊوڙندو آيو ۽ چيائين: \"پٽ، اها پٽڙي ته ڏهاڪن کان بند آهي!\" طارق جي ساهه ۾ ساهه تڏهن آيو جڏهن صبح جو پهريون بس اسٽيشن تان نڪتو."
        ),
        StoryItem(
            id = "story_thrill_2",
            title = "بند کمرے کی دستک",
            author = "سسپنس کہانی",
            category = StoryCategory.HORROR_THRILLER,
            language = LitLanguage.URDU,
            readTimeMinutes = 3,
            content = "بارش کی طوفانی رات میں دانش نے ایک پرانے ڈاک بنگلے میں پناہ لی۔ بجلی جا چکی تھی اور صرف موم بتی جل رہی تھی۔ ٹھیک بارہ بجے اوپری منزل کے مقفل کمرے سے تین ہلکی دستکیں سنائی دیں۔\n\nدانش کا دل دھڑکنے لگا۔ اس نے ہمت کر کے دروازہ کھولا اور دیکھا کہ ہوا کے تیز جھونکے سے ایک ٹوٹی ہوئی کھڑکی کی کنڈی بار بار دیوار سے ٹکرا رہی تھی اور میز پر ایک پرانا خط پڑا تھا۔ خوف کے سائے میں چھپے اس راز پر آخر وہ خود ہی مسکرا پڑا۔"
        ),
        StoryItem(
            id = "story_thrill_3",
            title = "Footsteps on the Rooftop",
            author = "Late Night Reads",
            category = StoryCategory.HORROR_THRILLER,
            language = LitLanguage.ENGLISH,
            readTimeMinutes = 3,
            content = "Every Tuesday night at 2:10 AM, Bilal heard soft, rhythmic footsteps pacing across the cement roof above his study room. The stairs were locked from the inside, so nobody should have been up there.\n\nOne quiet night, holding his flashlight tightly, he unbolted the iron door and climbed up slowly. A gust of cool wind greeted him—and right beside the water tank stood a small stray owl dragging an old metal wind-chime it had claimed as a toy. Mystery solved, Bilal laughed under the quiet stars."
        ),

        // === SHORT READS ===
        StoryItem(
            id = "story_short_1",
            title = "ٻه کپ چانهه",
            author = "مختصر افسانه",
            category = StoryCategory.SHORT_READS,
            language = LitLanguage.SINDHI,
            readTimeMinutes = 1,
            content = "هڪ هوٽل تي نوجوان جلديءَ ۾ موبائل ڏسي رهيو هو. ڀرسان ويٺل بزرگ چيو: \"پٽ، چانهه ٺري ويندي، ۽ هي پل وري موٽي نه ايندو.\"\n\nنوجوان فون بند ڪري کيسي ۾ رکيو، ٻن منٽن ۾ ٻنهي اهڙي دلچسپ ڳالهه ٻولهه ڪئي جو هن کي زندگيءَ جي سڀ کان سٺي صلاح ملي وئي."
        ),
        StoryItem(
            id = "story_short_2",
            title = "The Empty Cup",
            author = "Micro Fiction",
            category = StoryCategory.SHORT_READS,
            language = LitLanguage.ENGLISH,
            readTimeMinutes = 1,
            content = "A brilliant student visited a wise mentor and spoke for twenty minutes about everything he already knew. The mentor quietly poured tea until the cup overflowed onto the wooden tray.\n\n\"Stop! The cup is full,\" the student cried. The mentor smiled: \"Like this cup, a mind full of pride cannot hold a single drop of new wisdom.\" From that day, the student learned to listen first."
        )
    )
}
