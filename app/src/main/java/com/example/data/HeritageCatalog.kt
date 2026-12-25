package com.example.data

object HeritageSection {
    const val RISALO = "RISALO"
    const val ARTISAN = "ARTISAN"
    const val TRADITION = "TRADITION"
}

object HeritageCatalog {
    val defaultItems: List<HeritageItemDoc> = listOf(
        // -----------------------------------------------------
        // SHAH JO RISALO — Editorial quote cards
        // -----------------------------------------------------
        HeritageItemDoc(
            id = "risalo_sur_marui",
            section = HeritageSection.RISALO,
            titleEn = "Sur Marui",
            titleSd = "سر مارئي",
            subtitleEn = "Love for Homeland & Humility",
            subtitleSd = "وطن سان محبت ۽ سادگي",
            poetrySd = "وطن ۽ ويڙهيچن جو، مون کي ڏيهه وڃي نٿو،\nجتي ڀينر ڀلو ڪن، سي مارو من مهيان.",
            meaningEn = "I can never forget my homeland and my humble people; true pride belongs to the soil where my sisters and family live.",
            meaningSd = "مون کي پنهنجو وطن ۽ غريب ماڻهو ڪڏهن به نٿا وسرن؛ اصل فخر انهيءَ مٽيءَ سان آهي جتي منهنجا مارو رهن ٿا.",
            imageUrl = "",
            orderIndex = 1L,
            active = true
        ),
        HeritageItemDoc(
            id = "risalo_sur_sasui",
            section = HeritageSection.RISALO,
            titleEn = "Sur Sasui",
            titleSd = "سر سسئي",
            subtitleEn = "Courage & Unwavering Seeking",
            subtitleSd = "همت ۽ سچي ڳولا",
            poetrySd = "ڏونگر ڏکيا ڏيهه ۾، سسئي ساهه نه هار،\nسچي طلب سجن جي، توڙي رستا خار.",
            meaningEn = "Though the mountain paths are harsh, never lose heart; sincere devotion carries the seeker across every thorn.",
            meaningSd = "ڀلي جبل جا رستا ڏکيا هجن، پر دل نه هارج؛ سچي طلب ماڻهوءَ کي هر ڏکئي واٽ مان پار ڪري ٿي.",
            imageUrl = "",
            orderIndex = 2L,
            active = true
        ),
        HeritageItemDoc(
            id = "risalo_sur_kalyan",
            section = HeritageSection.RISALO,
            titleEn = "Sur Kalyan",
            titleSd = "سر ڪلياڻ",
            subtitleEn = "Peace, Unity & Divine Grace",
            subtitleSd = "امن، وحدت ۽ رحمت",
            poetrySd = "پهريائين پنهنجو منُ، صفا رکُ سڄڻ،\nاندر جي اوصاف سان، ملندئي امن امڻ.",
            meaningEn = "First purify your own heart with kindness and humility; inner goodness brings lasting peace to you and the world.",
            meaningSd = "پهريان پنهنجي دل کي سچائي ۽ نرمي سان صاف رک؛ اندر جي سٺائي ئي دائمي امن ۽ سک آڻي ٿي.",
            imageUrl = "",
            orderIndex = 3L,
            active = true
        ),

        // -----------------------------------------------------
        // RILLI & WOMEN ARTISANS — 2-column photo grid
        // -----------------------------------------------------
        HeritageItemDoc(
            id = "artisan_rilli",
            section = HeritageSection.ARTISAN,
            titleEn = "Rilli (Patchwork Quilts)",
            titleSd = "رلي",
            subtitleEn = "Hand-stitched geometric quilts",
            subtitleSd = "هٿ سان ٺهيل رنگين چادرون",
            meaningEn = "Heirloom Sindhi quilts crafted by joining vibrant cotton diamonds into intricate geometric patterns.",
            meaningSd = "رنگين ڪپڙن جي ٽڪرن کي نفاست سان جوڙي ٺاهيل سنڌي رلي هر گهر جي سونهن ۽ محنت جو نشان آهي.",
            imageUrl = "",
            orderIndex = 10L,
            active = true
        ),
        HeritageItemDoc(
            id = "artisan_embroidery",
            section = HeritageSection.ARTISAN,
            titleEn = "Sindhi Embroidery",
            titleSd = "ڀرت ۽ گج",
            subtitleEn = "Mirror-work (Shisha) & silk threads",
            subtitleSd = "شيشن ۽ ريشمي ڌاڳن جو ڪم",
            meaningEn = "Celebrated needlecraft featuring tiny mirrors and bold floral stitches passed from mothers to daughters.",
            meaningSd = "ننڍن شيشن ۽ ريشمي ڌاڳن سان ڀرت جو هي نازڪ هنر ماءُ کان ڌيءَ تائين ورثي ۾ منتقل ٿئي ٿو.",
            imageUrl = "",
            orderIndex = 11L,
            active = true
        ),
        HeritageItemDoc(
            id = "artisan_khes",
            section = HeritageSection.ARTISAN,
            titleEn = "Khes Weaving",
            titleSd = "کيس",
            subtitleEn = "Traditional handloom cotton throws",
            subtitleSd = "آڏاڻي تي اڻيل روايتي کيس",
            meaningEn = "Thick, reversible woven textiles made on wooden looms across Nasarpur, Hala, and Tharparkar.",
            meaningSd = "نصرپور، هالا ۽ ٿر جي آڏاڻن تي اڻيل هي نرم ۽ مضبوط کيس سردي ۽ گرمي ٻنهي ۾ استعمال ٿين ٿا.",
            imageUrl = "",
            orderIndex = 12L,
            active = true
        ),
        HeritageItemDoc(
            id = "artisan_ajrak",
            section = HeritageSection.ARTISAN,
            titleEn = "Ajrak Block Printing",
            titleSd = "اجرڪ",
            subtitleEn = "Indigo, crimson & natural dye blocks",
            subtitleSd = "ڪاٺ جي ٺپي ۽ قدرتي رنگن جو فن",
            meaningEn = "Iconic hand-printed shawl symbolizing Sindhi respect, hospitality, and ancient Indus geometry.",
            meaningSd = "قدرتي رنگن ۽ ڪاٺ جي ٺپن سان ٺهيل اجرڪ سنڌي عزت، مهمان نوازي ۽ موهن جي دڙي جي تهذيب جي سڃاڻپ آهي.",
            imageUrl = "",
            orderIndex = 13L,
            active = true
        ),
        HeritageItemDoc(
            id = "artisan_rural_women",
            section = HeritageSection.ARTISAN,
            titleEn = "Rural Women Artisans",
            titleSd = "ٻهراڙي جون هنرمند عورتون",
            subtitleEn = "Keepers of living craft heritage",
            subtitleSd = "زنده ثقافت جون امين عورتون",
            meaningEn = "Women across Sindh's villages gather in shaded courtyards to sew Rilli, Gaj, and baskets that sustain families.",
            meaningSd = "سنڌ جي ڳوٺن جون عورتون گڏجي رلي، گج، ٽوڪريون ۽ ٻيو دستڪاري ڪم ڪري پنهنجي گهر ۽ هنر کي زنده رکن ٿيون.",
            imageUrl = "",
            orderIndex = 14L,
            active = true
        ),

        // -----------------------------------------------------
        // OLD SINDHI TRADITIONS — Horizontal story carousel
        // -----------------------------------------------------
        HeritageItemDoc(
            id = "tradition_otaq",
            section = HeritageSection.TRADITION,
            titleEn = "Otaq Culture",
            titleSd = "اوطاق",
            subtitleEn = "Village gathering & storytelling",
            subtitleSd = "ڪچهري، ڀائيچاري ۽ ڳوٺ جو مرڪز",
            meaningEn = "The open-hearted courtyard where neighbors share tea, resolve disputes, and recite Shah Jo Risalo under the stars.",
            meaningSd = "اوطاق سنڌي ڳوٺن جو دل آهي جتي دوست گڏجي چانهه پيئن، صلاح مشورا ڪن ۽ شاهه جو رسالو ٻڌن ٿا.",
            imageUrl = "",
            orderIndex = 20L,
            active = true
        ),
        HeritageItemDoc(
            id = "tradition_mehmani",
            section = HeritageSection.TRADITION,
            titleEn = "Mehmani & Dastarkhwan",
            titleSd = "مهمان نوازي ۽ دسترخوان",
            subtitleEn = "Warm welcome & shared meals",
            subtitleSd = "دل سان آڌرڀاءُ ۽ روايتي طعام",
            meaningEn = "Guests are cherished as a blessing, welcomed with Ajrak, cool drinks, Sindhi biryani, and heartfelt warmth.",
            meaningSd = "سنڌي معاشري ۾ مهمان رحمت سمجهيو ويندو آهي؛ اجرڪ، شربت ۽ گرم طعام سان آڌرڀاءُ اسان جي روايت آهي.",
            imageUrl = "",
            orderIndex = 21L,
            active = true
        ),
        HeritageItemDoc(
            id = "tradition_wedding",
            section = HeritageSection.TRADITION,
            titleEn = "Sindhi Wedding Customs",
            titleSd = "سنڌي شادي جون رسمون",
            subtitleEn = "Laada, Mehndi & joyful blessings",
            subtitleSd = "لاڏا، ميندي ۽ خوشين جا گيت",
            meaningEn = "Colorful gatherings filled with traditional Laada songs, Ajrak gifts, Mehndi artistry, and family unity.",
            meaningSd = "سنڌي شادين ۾ لاڏن جا گيت، ميندي، اجرڪ جو تحفو ۽ سڄي برادري جون دعائون خاص رنگ ڀرين ٿيون.",
            imageUrl = "",
            orderIndex = 22L,
            active = true
        ),
        HeritageItemDoc(
            id = "tradition_folk_music",
            section = HeritageSection.TRADITION,
            titleEn = "Folk Music",
            titleSd = "لوڪ موسيقي",
            subtitleEn = "Alghozo • Surando • Dhol",
            subtitleSd = "الغوزو • سرندو • ڍول",
            meaningEn = "Soulful melodies of the double-flute Alghozo, bowed Surando, and celebratory Dhol echo across Sindh's deserts and plains.",
            meaningSd = "الغوزي جون مٺيون ڌنون، سرندي جا سر ۽ ڍول جي گونج سنڌ جي ريگستانن ۽ ميدانن ۾ روح کي تازو ڪن ٿا.",
            imageUrl = "",
            orderIndex = 23L,
            active = true
        )
    )
}
