package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class HeritageLongForm(
    val id: String,
    val titleEn: String,
    val titleSd: String,
    val locationEn: String,
    val locationSd: String,
    val eraEn: String,
    val eraSd: String,
    val categoryEn: String,
    val categorySd: String,
    @DrawableRes val fallbackDrawable: Int,
    val overviewEn: String,
    val overviewSd: String,
    val historyEn: String,
    val historySd: String,
    val craftsmanshipEn: String,
    val craftsmanshipSd: String,
    val significanceEn: String,
    val significanceSd: String,
    val didYouKnowEn: List<String>,
    val didYouKnowSd: List<String>
)

data class OtaqStoryItem(
    val id: String,
    val titleEn: String,
    val titleSd: String,
    val regionEn: String,
    val regionSd: String,
    val narratorEn: String,
    val narratorSd: String,
    val readingMinutes: Int,
    @DrawableRes val bannerDrawable: Int,
    val paragraphsEn: List<String>,
    val paragraphsSd: List<String>,
    val moralEn: String,
    val moralSd: String
)

data class FolkMusicTrack(
    val id: String,
    val titleEn: String,
    val titleSd: String,
    val artistOrTraditionEn: String,
    val artistOrTraditionSd: String,
    val categoryEn: String,
    val categorySd: String,
    val instrumentEn: String,
    val instrumentSd: String,
    val durationLabel: String,
    val rawResName: String,
    @DrawableRes val artworkDrawable: Int,
    val backgroundEn: String,
    val backgroundSd: String,
    val lyricsSd: String,
    val lyricsMeaningEn: String
)

object CultureDetailCatalog {

    val allHeritageDetails: List<HeritageLongForm> = listOf(
        HeritageLongForm(
            id = "mohenjo_daro",
            titleEn = "Mohenjo-daro",
            titleSd = "موئن جو دڙو",
            locationEn = "Larkana District, Sindh",
            locationSd = "ضلعو لاڙڪاڻو، سنڌ",
            eraEn = "c. 2500 BCE",
            eraSd = "تقريباً 2500 ق.م",
            categoryEn = "Ancient Civilization",
            categorySd = "قديم تهذيب",
            fallbackDrawable = R.drawable.mohenjodaro_hero,
            overviewEn = "Mohenjo-daro, meaning 'Mound of the Dead', was one of the world's earliest and most advanced urban metropolises of the Indus Valley Civilization. Situated along the western bank of the River Indus in Larkana, Sindh, this UNESCO World Heritage Site reveals extraordinary civic engineering nearly 4,500 years ago.",
            overviewSd = "موئن جو دڙو، جنهن جو مطلب 'مئلن جو دڙو' آهي، سنڌو تهذيب جو دنيا ۾ قديم ترين ۽ سڀ کان وڌيڪ ترقي يافته شهر هو. ضلع لاڙڪاڻي ۾ درياهه سنڌ جي اولهه ڪناري تي واقع هي عالمي ورثو اٽڪل ساڍا چار هزار سال اڳ جي شاندار شهري منصوبابنديءَ جو ثبوت آهي.",
            historyEn = "Flourishing between 2500 BCE and 1900 BCE, Mohenjo-daro housed an estimated 35,000 to 40,000 residents. It traded lapis lazuli, carnelian beads, cotton cloth, and steatite seals across Mesopotamia and the Persian Gulf. Rediscovered in 1922 by archaeologist R.D. Banerji under the Archaeological Survey of India, the site transformed global understanding of ancient South Asian urban life.",
            historySd = "2500 ق.م کان 1900 ق.م تائين هي شهر پنهنجي عروج تي هو ۽ هتي لڳ ڀڳ 35 کان 40 هزار ماڻهو آباد هئا. هتان جا واپاري سوتي ڪپڙا، موتي ۽ مهرون ميسوپوٽيميا ۽ ٻين علائقن ڏانهن موڪليندا هئا. 1922ع ۾ هن قديم شهر جي دريافت دنيا جي تاريخ ۾ نئون باب کوليو.",
            craftsmanshipEn = "The city was laid out on a strict grid of straight streets aligned north-south and east-west, built with standardized kiln-baked bricks. Nearly every home featured private bathrooms, brick wells, and covered street drains. Its crowning landmark, the Great Bath, was waterproofed with natural bitumen, alongside granaries, assembly halls, the iconic 'Priest-King' bust, and the bronze 'Dancing Girl'.",
            craftsmanshipSd = "شهر جون گهٽيون بلڪل سڌيون ۽ پڪين سرن سان ٺهيل هيون. هر گهر ۾ غسل خانو، کوهه ۽ ڍڪيل نالين جو نظام موجود هو. وڏو حمام (Great Bath) قدرتي گندڪ سان واٽر پروف ڪيو ويو هو، جڏهن ته پروهت بادشاهه جو مجسمو ۽ ناچڻي جو پتل وارو مجسمو هتان جي نفيس فن جا شاهد آهن.",
            significanceEn = "Mohenjo-daro proves that Sindh's heritage is rooted in peace, hygiene, public welfare, trade, and architectural genius rather than monuments of warfare. No palaces of absolute monarchs or grand war memorials dominate the skyline — instead, shared baths, markets, and homes tell the story of an organized, egalitarian society.",
            significanceSd = "موئن جو دڙو ثابت ڪري ٿو ته سنڌ جي قديم تهذيب امن، صفائي، واپار ۽ عوامي ڀلائيءَ تي ٻڌل هئي. هتي جنگي يادگارن بدران عوامي حمام، اناج گودام ۽ صاف سٿرا گهر ملن ٿا جيڪي هڪ منظم ۽ مهذب معاشري جي سڃاڻپ آهن.",
            didYouKnowEn = listOf(
                "Mohenjo-daro's standardized bricks shared a universal 1:2:4 ratio across hundreds of kilometers.",
                "The Indus script found on steatite seals remains one of history's greatest undeciphered mysteries.",
                "Over 700 private and public brick wells kept fresh drinking water accessible throughout the city."
            ),
            didYouKnowSd = listOf(
                "موئن جي دڙي جون پڪيون سرون سڄي تهذيب ۾ 1:2:4 جي هڪجهڙي ماپ سان ٺاهيون وينديون هيون.",
                "هتان مليل مهران تي لکيل سنڌو لکت اڄ تائين مڪمل طرح پڙهي ناهي سگهجي.",
                "شهر اندر 700 کان وڌيڪ پڪا کوهه موجود هئا جيڪي صاف پيئڻ جي پاڻي لاءِ استعمال ٿيندا هئا."
            )
        ),
        HeritageLongForm(
            id = "makli_necropolis",
            titleEn = "Makli Historical Tombs",
            titleSd = "مڪلي جا تاريخي مقبرا",
            locationEn = "Thatta, Sindh",
            locationSd = "ٺٽو، سنڌ",
            eraEn = "14th – 18th Century CE",
            eraSd = "14هين کان 18هين صدي",
            categoryEn = "UNESCO Necropolis",
            categorySd = "عالمي ثقافتي ورثو",
            fallbackDrawable = R.drawable.historical_places,
            overviewEn = "Rising on a limestone ridge near Thatta, the Makli Necropolis is one of the largest historic funerary cities in the world. Spanning roughly 10 square kilometers, it shelters hundreds of thousands of graves and monumental sandstone and glazed-tile mausoleums honoring kings, scholars, Sufi saints, and poets.",
            overviewSd = "ٺٽي جي ڀرسان مڪلي جي ٽڪريءَ تي واقع قبرستان دنيا جي وڏن تاريخي قبرستانن مان هڪ آهي. لڳ ڀڳ 10 چورس ڪلوميٽرن تي پکڙيل هن هنڌ تي بادشاهن، عالمن، صوفين ۽ شاعرن جا شاندار مقبرا ۽ لکين قبرون موجود آهن.",
            historyEn = "Makli served as a sacred burial ground over four centuries during the Samma, Arghun, Tarkhan, and Mughal periods when Thatta flourished as a center of Sindhi learning, river trade, and spiritual poetry. Inscribed by UNESCO in 1981, its monuments preserve a seamless timeline of Sindh's royal artistry.",
            historySd = "مڪلي سمن، ارغونن، ترخانن ۽ مغلن جي دور ۾ چئن صدين تائين روحاني ۽ شاهي مرڪز رهيو. جڏهن ٺٽو علم، ادب ۽ واپار جو گاديءَ جو هنڌ هو تڏهن هتي نفيس مقبرا تعمير ٿيا. 1981ع ۾ يونيسڪو ان کي عالمي ورثو قرار ڏنو.",
            craftsmanshipEn = "Two contrasting architectural languages shine side by side: golden yellow sandstone carved like delicate lacework (as seen in Jam Nizamuddin II's tomb and Isa Khan Tarkhan's pavilion) and deep cobalt-blue and turquoise Kashi glazed bricks (celebrated in Mirza Jani Beg and Sultan Ibrahim's mausoleums).",
            craftsmanshipSd = "هتي ٻن شاندار طرز تعمير جا نمونا ملن ٿا: سونهري پٿر تي نفيس ڄاري جهڙي سنگتراشي (جهڙوڪ ڄام نظام الدين ۽ عيسيٰ خان ترخان جا مقبرا) ۽ نيرا ۽ فيروزي ڪاشيءَ جا سرون (جهڙوڪ مرزا جاني بيگ ۽ سلطان ابراهيم جا روضا).",
            significanceEn = "Makli unites Islamic calligraphy, Hindu-Sindhi lotus motifs, Central Asian domes, and Persian geometry into an unmistakable Sindhi aesthetic. Walking through Makli feels like turning the carved stone pages of Sindh's literary and spiritual history.",
            significanceSd = "مڪلي اسلامي خطاطي، مقامي ڪنول جي گلن، وچ ايشيائي گنبذن ۽ فارسي نقاشيءَ جو حسين امتزاج آهي. هتي گهمڻ ايئن محسوس ٿئي ٿو ڄڻ سنڌ جي روحاني ۽ ادبي تاريخ جا ورق پٿرن تي اُڪريل هجن.",
            didYouKnowEn = listOf(
                "Jam Nizamuddin II's tomb blends 14th-century Islamic arches with traditional carved lotus flowers.",
                "Some stone slabs feature floral borders inspired by the very same motifs seen on Sindhi Ajrak.",
                "Over 500,000 graves are believed to rest across the Makli plateau overlooking Keenjhar and the Indus delta."
            ),
            didYouKnowSd = listOf(
                "ڄام نظام الدين ثانيءَ جي مقبري ۾ اسلامي محرابن سان گڏ ڪنول جا روايتي گل پڻ اُڪريل آهن.",
                "ڪيترن ئي پٿرن تي سنڌي اجرڪ جهڙا قديم جاميٽري نقشا ڏسڻ ۾ اچن ٿا.",
                "مڪلي جي ٽڪريءَ تي پنج لک کان وڌيڪ قبرون ۽ سوين وڏا مقبرا موجود آهن."
            )
        ),
        HeritageLongForm(
            id = "artisan_ajrak",
            titleEn = "Ajrak Block Printing",
            titleSd = "اجرڪ جو فن",
            locationEn = "Bhit Shah, Hala & Matiari",
            locationSd = "ڀٽ شاهه، هالا ۽ مٽياري",
            eraEn = "Indus Tradition (4000+ yrs)",
            eraSd = "سنڌو تهذيب (4000+ سال)",
            categoryEn = "Royal Textile Craft",
            categorySd = "شاهي دستڪاري",
            fallbackDrawable = R.drawable.ajrak_pattern,
            overviewEn = "Ajrak is the unmistakable emblem of Sindhi pride, dignity, and hospitality. Printed on pure cotton using hand-carved wooden blocks and natural mineral/plant dyes, every shawl weaves deep crimson, indigo blue, crisp white, and charcoal black into symmetrical star-and-lotus geometry.",
            overviewSd = "اجرڪ سنڌي عزت، وقار ۽ مهمان نوازيءَ جي عالمگير سڃاڻپ آهي. خالص سوتي ڪپڙي تي ڪاٺ جي هٿ سان اُڪريل ٺپن ۽ قدرتي رنگن سان ٺهيل هي شال ڳاڙهي، نيري، اڇي ۽ ڪاري رنگن جي دلڪش هم آهنگي پيش ڪري ٿي.",
            historyEn = "The celebrated 'Priest-King' sculpture excavated from Mohenjo-daro wears a draped shawl patterned with trefoil stars astonishingly close to modern Ajrak motifs. Through centuries, master artisans (Khatris) in Matiari, Hala, Bhit Shah, and Khairpur kept this labor-intensive resist-dyeing process alive.",
            historySd = "موئن جي دڙي مان مليل پروهت بادشاهه جي مجسمي تي اوڍيل شال جا نقشا اڄوڪي اجرڪ سان حيرت انگيز هڪجهڙائي رکن ٿا. صدين کان مٽياري، هالا، ڀٽ شاهه ۽ خيرپور جي ماهر ڪاريگرن هن قديم فن کي زنده رکيو آهي.",
            craftsmanshipEn = "An authentic double-sided Ajrak passes through 14 to 16 meticulous stages over nearly two weeks: scouring in river water, treating with myrobalan (hardo), stamping with lime and gum-arabic resist paste, dyeing in indigo vats, boiling with madder root (manjit) for crimson, and sun-drying on warm sandy banks.",
            craftsmanshipSd = "هڪ اصل ٻه طرفي اجرڪ تيار ٿيڻ ۾ لڳ ڀڳ ٻه هفتا ۽ 14 کان 16 مرحلا لڳن ٿا؛ ڪپڙي کي درياهه جي پاڻيءَ ۾ ڌوئڻ، هريڙ جو رنگ، چن ۽ گوند جو ٺپو، نيل جا حوض، مجيٺ سان ڳاڙهو رنگ ۽ تپندڙ ريتيءَ تي اس ۾ سڪائڻ ان جا اهم مرحلا آهن.",
            significanceEn = "From welcoming honored guests and celebrating weddings to marking Sindh Culture Day every December, Ajrak unites every Sindhi household regardless of background. Gifting an Ajrak is the highest gesture of warmth and mutual respect.",
            significanceSd = "مهمانن جي آڌرڀاءَ کان وٺي شادين ۽ ڊسمبر ۾ سنڌي ثقافتي ڏهاڙي تائين، اجرڪ هر سنڌي گهر جي شان آهي. ڪنهن کي اجرڪ جو تحفو ڏيڻ محبت ۽ عزت جو سڀ کان وڏو اظهار سمجهيو ويندو آهي.",
            didYouKnowEn = listOf(
                "Its deep indigo comes from the Indigofera plant, helping the cloth stay cool in Sindh's summer heat.",
                "Because both sides are carefully registered by hand, the front and back patterns match identically.",
                "True Ajrak motifs reflect stars, lotus petals, and flowing water channels symbolizing the night sky."
            ),
            didYouKnowSd = listOf(
                "قدرتي نير مان تيار ٿيل اجرڪ گرميءَ ۾ جسم کي ٿڌڪ ۽ سياري ۾ گرمي ڏئي ٿي.",
                "ڪاريگرن جي مهارت سبب ٻه طرفي اجرڪ جا اڳيون ۽ پوئتي نقشا بلڪل هڪجهڙا ٺهن ٿا.",
                "اجرڪ جا جاميٽري گل ستارن، ڪنول ۽ وهندڙ پاڻيءَ جي عڪاسي ڪن ٿا."
            )
        ),
        HeritageLongForm(
            id = "sindhi_topi",
            titleEn = "Sindhi Topi",
            titleSd = "سنڌي ٽوپي",
            locationEn = "All Sindh (Larkana, Shikarpur, Tharparkar)",
            locationSd = "سڄي سنڌ (لاڙڪاڻو، شڪارپور، ٿر)",
            eraEn = "Centuries-Old Living Tradition",
            eraSd = "صدين کان زنده روايت",
            categoryEn = "Cultural Emblem",
            categorySd = "ثقافتي سڃاڻپ",
            fallbackDrawable = R.drawable.sindhi_culture,
            overviewEn = "The Sindhi Topi is a vibrant cylindrical cap celebrated for its iconic front arch cutout and shimmering mirror-work (Shisha). Worn with pride alongside the Ajrak, it stands as one of South Asia's most recognizable symbols of heritage and brotherhood.",
            overviewSd = "سنڌي ٽوپي پنهنجي اڳئين محراب نما ڪٽ ۽ چمڪندڙ شيشن جي ڪري سڄي دنيا ۾ مشهور آهي. اجرڪ سان گڏ پاتل هي ٽوپي سنڌي عزت، ڀائيچاري ۽ سڃاڻپ جي شاندار علامت آهي.",
            historyEn = "Historically favored by elders, poets, scholars, and community leaders across Sindh and southern Punjab, the Sindhi Topi evolved from everyday hand-embroidered headgear into a cherished cultural crown celebrated worldwide during Sindh Culture Day.",
            historySd = "تاريخي طور تي سنڌ جا بزرگ، شاعر، عالم ۽ سڄاڻ ماڻهو هيءَ ٽوپي فخر سان پائيندا هئا. اڄ هيءَ ٽوپي رڳو لباس ناهي پر عالمي سطح تي سنڌي ثقافت جو تاج بڻجي چڪي آهي.",
            craftsmanshipEn = "Crafted primarily by skilled women artisans in Larkana, Shikarpur, Khairpur, and Tharparkar, each Topi blends fine cotton backing with dense satin stitches, silk threads in crimson, gold, emerald, and ivory, and hundreds of hand-cut tiny mirrors that catch the sunlight.",
            craftsmanshipSd = "هيءَ ٽوپي خاص طور تي لاڙڪاڻي، شڪارپور، خيرپور ۽ ٿر جي هنرمند عورتن جي هٿن سان تيار ٿئي ٿي، جنهن ۾ سنهن ريشمي ڌاڳن، ڳاڙهن، سونهري، سائي رنگن ۽ چمڪندڙ شيشن جو نازڪ ڪم ڪيو ويندو آهي.",
            significanceEn = "The curved forehead arch was originally designed to touch the ground easily during prostration in prayer while expressing openness and humility. Today, gifting a Topi and Ajrak honors guests with unforgettable Sindhi hospitality.",
            significanceSd = "ٽوپيءَ جو اڳيون محراب نما حصو نماز دوران سجدي ۾ آسانيءَ لاءِ ٺاهيو ويو هو جيڪو عاجزي ۽ احترام جو نشان آهي. اڄ ٽوپي ۽ اجرڪ جو تحفو مهمان نواز سنڌ جي سڃاڻپ آهي.",
            didYouKnowEn = listOf(
                "A heavily embroidered heirloom Sindhi Topi can take up to two weeks of meticulous handwork.",
                "Different regions favor distinct color accents—deeper reds in upper Sindh, vibrant mirror clusters in Thar.",
                "On the first Sunday of December, millions celebrate Sindh Culture Day wearing Topi and Ajrak."
            ),
            didYouKnowSd = listOf(
                "هڪ نفيس هٿ جي ڀريل سنڌي ٽوپي ٺاهڻ ۾ ٻن هفتن تائين محنت لڳي ٿي.",
                "اتر سنڌ ۾ ڳاڙهي رنگ ۽ ٿرپارڪر ۾ گهڻن شيشن وارن نمونن کي وڌيڪ پسند ڪيو وڃي ٿو.",
                "هر سال ڊسمبر جي پهرئين آچر تي لکين ماڻهو ٽوپي ۽ اجرڪ پائي ثقافتي ڏهاڙو ملهائن ٿا."
            )
        ),
        HeritageLongForm(
            id = "artisan_rilli",
            titleEn = "Rilli (Patchwork Quilts)",
            titleSd = "رلي",
            locationEn = "Tharparkar, Umerkot & Rural Sindh",
            locationSd = "ٿرپارڪر، عمرڪوٽ ۽ ٻهراڙي سنڌ",
            eraEn = "Generational Folk Art",
            eraSd = "نسل در نسل لوڪ هنر",
            categoryEn = "Patchwork Textile",
            categorySd = "دستڪاري ۽ رليون",
            fallbackDrawable = R.drawable.rilli_craft,
            overviewEn = "Rilli (or Ralli) is Sindh's treasured handmade patchwork quilt—an explosion of joyous triangles, diamonds, squares, and waves stitched lovingly from cotton scraps. Both functional bedding and museum-worthy wall art, every Rilli tells the story of its maker.",
            overviewSd = "رلي سنڌي گهرن جي شان ۽ هنرمند عورتن جو لاجواب فن پارو آهي. رنگين سوتي ڪپڙن جي ٽڪرن کي تکونن، چورس ۽ هيرن جهڙين شڪلين ۾ جوڙي ٺهيل هر رلي پنهنجي ٺاهڻ واري جي محنت ۽ ذوق جي ڪهاڻي ٻڌائي ٿي.",
            historyEn = "For generations, mothers and grandmothers across rural Sindh recycled precious dyed cotton into heirloom Rillis prepared especially for weddings, newborn welcomes, and honoring respected guests.",
            historySd = "صدين کان سنڌي ڳوٺن جون مائرون ۽ ڏاڏيون نئين ۽ رنگين ڪپڙن مان شادين، ٻار جي ڄمڻ ۽ خاص مهمانن جي آڌرڀاءَ لاءِ رليون تيار ڪنديون رهيون آهن.",
            craftsmanshipEn = "There are three classic Rilli techniques: Patchwork (tukk), Appliqué (kattar/cut-out patterns layered on solid cloth), and Embroidered Rillis finished with fine running stitches (taga) holding three crisp cotton layers together.",
            craftsmanshipSd = "رلي ٺاهڻ جا ٽي خاص انداز مشهور آهن: ٽڪن واري رلي، ڪٽار (appliqué) رلي ۽ ڀرت واري رلي، جن کي هٿ جي سنهن ٽانڪن (تاڳي) سان ٽن تهن ۾ مضبوط جوڙيو ويندو آهي.",
            significanceEn = "Today Rilli sustains thousands of rural women artisans while winning admiration in galleries worldwide. Beyond beauty, it embodies sustainability—transforming humble pieces of fabric into timeless geometric poetry.",
            significanceSd = "اڄ رلي هزارين ٻهراڙي عورتن جي روزگار جو ذريعو پڻ آهي ۽ عالمي نمائشن ۾ ساراهي وڃي ٿي. هيءَ دستڪاري رنگين ٽڪرن مان خوبصورت جاميٽري شاعري ٺاهڻ جو بهترين نمونو آهي.",
            didYouKnowEn = listOf(
                "A single detailed wedding Rilli may contain more than 1,000 individually cut fabric pieces.",
                "Artisans balance warm reds and golds against cool indigo, emerald, and crisp white without digital grids.",
                "Historically, Sindhi brides receive seven handmade Rillis symbolizing warmth and prosperity."
            ),
            didYouKnowSd = listOf(
                "هڪ نفيس شاديءَ واري رلي ۾ هڪ هزار کان وڌيڪ هٿ سان ڪٽيل ڪپڙي جا ٽڪرا هوندا آهن.",
                "هنرمند عورتون بنا ڪنهن نقشي جي رڳو ذهن جي اندازي سان مڪمل هم آهنگ ڊيزائن ٺاهينديون آهن.",
                "روايتي طور تي سنڌي ڪنوار کي ڏاج ۾ ست خوبصورت هٿ جون ٺهيل رليون ڏنيون وينديون آهن."
            )
        ),
        HeritageLongForm(
            id = "artisan_rural_women",
            titleEn = "Rural Women Artisans",
            titleSd = "ٻهراڙي جون هنرمند عورتون",
            locationEn = "Sanghar, Umerkot, Badin & Dadu",
            locationSd = "سانگهڙ، عمرڪوٽ، بدين ۽ دادو",
            eraEn = "Living Heritage",
            eraSd = "زنده ثقافتي ورثو",
            categoryEn = "Women Empowerment",
            categorySd = "عورتن جو هنر",
            fallbackDrawable = R.drawable.women_artisans,
            overviewEn = "Behind Sindh's world-famous textiles stand extraordinary rural women artisans. Gathering in sunlit courtyards under neem trees, mothers, sisters, and daughters transform needles, threads, mirrors, and palm fronds into living heritage that feeds families and preserves identity.",
            overviewSd = "سنڌ جي عالمي شهرت يافته دستڪاريءَ پٺيان اسان جي ٻهراڙي جون باهمت ۽ هنرمند عورتون آهن. نم جي ڇانوَ هيٺ گڏجي وهندڙ مائرون، ڀينرون ۽ ڌيئرون سئي ۽ ڌاڳي سان گهر جي معيشت ۽ سنڌي ثقافت ٻنهي کي زنده رکن ٿيون.",
            historyEn = "Craft guilds inside villages have passed designs orally and visually for centuries. Even without formal textbooks, young girls learn symmetry, natural dye harmony, and mirror embroidery directly beside elder women.",
            historySd = "ڳوٺن اندر صديون گذرڻ باوجود هي فن بنا ڪنهن رسمي اسڪول جي ماءُ کان ڌيءَ تائين منتقل ٿيندو رهيو آهي، جتي ننڍيون ڇوڪريون وڏڙين کان ڀرت، رلي ۽ رنگن جي هم آهنگي سکن ٿيون.",
            craftsmanshipEn = "Artisans produce Rilli patchwork, Gaj bridal shirts, mirror-studded caps, hand-woven fans (pakhro), baskets (chhajo), and beaded jewelry—all while singing timeless Sindhi folk songs that keep rhythm with every stitch.",
            craftsmanshipSd = "هي عورتون رلي، گج، ٽوپي، هٿ جا پنکا، ڇجا ۽ مڻين جا زيور تيار ڪن ٿيون؛ ڪم دوران لوڪ گيت ۽ لاڏا سندن محنت ۾ خوشي ۽ لئي ڀري ڇڏيندا آهن.",
            significanceEn = "Empowering rural women artisans with fair direct pricing connects village workshops directly to global appreciation while keeping Sindh's centuries-old cultural diversity thriving for future generations.",
            significanceSd = "هنرمند عورتن کي سندن محنت جو مناسب معاوضو ڏيڻ سان ڳوٺن جا گهر مضبوط ٿين ٿا ۽ اسان جو صدين پراڻو ثقافتي ورثو ايندڙ نسلن لاءِ محفوظ رهي ٿو.",
            didYouKnowEn = listOf(
                "Community sewing circles often complete large quilts in a single joyful week of teamwork.",
                "Traditional mirror embroidery originally used tiny pieces of reflective mica before glass mirrors arrived.",
                "Many artisans sign subtle personal color stripes into the border so their family remembers the maker."
            ),
            didYouKnowSd = listOf(
                "ڳوٺاڻيون عورتون گڏجي ڪم ڪري هڪ وڏي رلي رڳو هڪ هفتي ۾ مڪمل ڪري وٺنديون آهن.",
                "قديم دور ۾ شيشي جي بدران قدرتي چمڪندڙ ابرق جا ٽڪرا استعمال ڪيا ويندا هئا.",
                "ڪيتريون ئي هنرمند عورتون رليءَ جي ڪناري تي پنهنجو خاص رنگين نشان ڇڏينديون آهن."
            )
        ),
        HeritageLongForm(
            id = "risalo_sur_marui",
            titleEn = "Shah Jo Risalo",
            titleSd = "شاهه جو رسالو",
            locationEn = "Bhit Shah, Matiari, Sindh",
            locationSd = "ڀٽ شاهه، مٽياري، سنڌ",
            eraEn = "1689 – 1752 CE",
            eraSd = "1689ع – 1752ع",
            categoryEn = "Sufi Literature",
            categorySd = "صوفياڻي شاعري",
            fallbackDrawable = R.drawable.shah_jo_risalo_bg,
            overviewEn = "Compiled from the timeless verses of Hazrat Shah Abdul Latif Bhittai (RA), Shah Jo Risalo is the spiritual heartbeat of Sindhi literature. Organized into 30 musical chapters called 'Surs', its verses celebrate peace, humility, love for the homeland, courage, and unity of all humanity.",
            overviewSd = "حضرت شاهه عبداللطيف ڀٽائي رحه جو لافاني ڪلام 'شاهه جو رسالو' سنڌي ادب جو روح آهي. ٽيهن سرن تي مشتمل هن ڪلام ۾ امن، عاجزي، وطن سان محبت، همت ۽ انساني وحدت جو آفاقي پيغام سمايل آهي.",
            historyEn = "Shah Latif traveled across Sindh, Thar, Makran, and Hinglaj, absorbing the dialects, sorrows, and wisdom of fishermen, potters, desert women, and travelers. At Bhit Shah, his disciples recorded his sung poetry so future generations could hear his voice intact.",
            historySd = "شاهه سائين سنڌ، ٿر، مڪران ۽ هنگلاج جو سفر ڪري ماڻهن جي ڏکن سکن ۽ ٻوليءَ کي ويجهو کان ڏٺو. ڀٽ شاهه ۾ سندس مريدن هي ڪلام محفوظ ڪيو جيڪو اڄ تائين دنيا کي روشني ڏئي رهيو آهي.",
            craftsmanshipEn = "Each Sur carries its own melody performed on the five-stringed Danburo (invented in Shah's shrine tradition). Famous heroines—Marui, Sasui, Sohni, Momal, and Noori—become courageous symbols of truth, dignity, and unwavering spiritual seeking.",
            craftsmanshipSd = "هر سر پنهنجي منفرد راڳ ۾ پنجن تارن واري دنبوري تي ڳايو ويندو آهي. مارئي، سسئي، سهڻي، مومل ۽ نوري جھڙيون سورميون سچائي، خودداري ۽ عزم جو عظيم مثال بڻيل آهن.",
            significanceEn = "Shah Jo Risalo transcends language and era. In Sur Kalyan, he teaches purifying one's own heart; in Sur Marui, loyalty to humble roots; and in Sur Sarang, gratitude for the monsoon rains that bless all lands equally.",
            significanceSd = "شاهه جو رسالو هر دور لاءِ رهنمائي آهي. سر ڪلياڻ ۾ دل جي صفائي، سر مارئي ۾ وطن سان وفاداري ۽ سر سارنگ ۾ پوري انسانيت لاءِ رحمت جي دعا گهري وئي آهي.",
            didYouKnowEn = listOf(
                "Shah Latif's shrine at Bhit Shah hosts live nightly Raag sessions continuing uninterrupted for centuries.",
                "Sur Marui remains one of South Asia's most moving anthems of love for rural homeland.",
                "Shah Jo Risalo has been translated into English, Urdu, Persian, German, and several world languages."
            ),
            didYouKnowSd = listOf(
                "ڀٽ شاهه جي درگاهه تي صدين کان هر رات شاهه جو راڳ زنده روايت طور جاري آهي.",
                "سر مارئي وطن سان بي لوث محبت جو هڪ لافاني گيت سمجهيو وڃي ٿو.",
                "شاهه جي رسالي جو ترجمو انگريزي، اردو، فارسي، جرمن ۽ ٻين عالمي ٻولين ۾ ٿي چڪو آهي."
            )
        ),
        HeritageLongForm(
            id = "artisan_embroidery",
            titleEn = "Sindhi Embroidery (Bharat & Gaj)",
            titleSd = "سنڌي ڀرت ۽ گج",
            locationEn = "Tharparkar, Mirpurkhas & Sanghar",
            locationSd = "ٿرپارڪر، ميرپورخاص ۽ سانگهڙ",
            eraEn = "Traditional Needlecraft",
            eraSd = "روايتي سئيءَ جو فن",
            categoryEn = "Embroidery Art",
            categorySd = "ڀرت جو هنر",
            fallbackDrawable = R.drawable.women_artisans,
            overviewEn = "Sindhi Bharat (embroidery) transforms everyday cotton into jewel-toned art through dense interlocking stitches, silk threads, and gleaming tiny mirrors. The bridal Gaj tunic is among the most treasured heirlooms in any Sindhi family.",
            overviewSd = "سنڌي ڀرت رنگين ريشمي ڌاڳن ۽ چمڪندڙ شيشن سان عام ڪپڙي کي زيور جهڙي خوبصورتي ڏئي ٿو. شاديءَ جو گج هر سنڌي خاندان لاءِ قيمتي يادگار هوندو آهي.",
            historyEn = "Practiced widely across Tharparkar, Umerkot, Mirpurkhas, and Badin, every sub-region created signature motifs representing peacocks, flowering desert shrubs, and geometric diamond chains.",
            historySd = "ٿرپارڪر، عمرڪوٽ، ميرپورخاص ۽ بدين جي مختلف علائقن ۾ مورن، ريگستاني گلن ۽ جاميٽري نقشن جا پنهنجا خاص نمونا مشهور آهن.",
            craftsmanshipEn = "Classic techniques include Hurmucho (interlaced diamond lattice), Shisha (mirror encasing), Pakko (dense geometric satin stitch), and Kachho (light airy floral work).",
            craftsmanshipSd = "مشھور ڀرت جي قسمن ۾ هرمچو، شيشو (آرسي جو ڪم)، پڪو ڀرت ۽ ڪچو ڀرت شامل آهن، جن مان هر هڪ منفرد نفاست رکي ٿو.",
            significanceEn = "Each embroidered garment celebrates joyous milestones—Eid, weddings, and cultural festivals—while honoring the patience and imagination of Sindhi women.",
            significanceSd = "هر ڀريل وڳو عيد، شادي ۽ ثقافتي خوشين کي دوبالا ڪري ٿو ۽ سنڌي عورتن جي صبر ۽ فنڪاراڻي سوچ کي سلام پيش ڪري ٿو.",
            didYouKnowEn = listOf(
                "Some heirloom bridal Gaj shirts take three to six months of steady evening stitching.",
                "Artisans often contrast bright saffron and fuchsia against deep black or indigo cloth so mirrors glow.",
                "Hurmucho stitching binds threads across both warp and weft without leaving messy knots behind."
            ),
            didYouKnowSd = listOf(
                "ڪجهه خاص شاديءَ جا گج تيار ٿيڻ ۾ ٽن کان ڇهن مهينن تائين محنت لڳي ٿي.",
                "ڪاري يا نيري ڪپڙي تي تيز ڳاڙها ۽ سونهري ڌاڳا شيشن جي چمڪ کي وڌيڪ اجاگر ڪن ٿا.",
                "هرمچي ڀرت جي مضبوطيءَ سبب ڪپڙو سالن تائين نئون جهڙو رهندو آهي."
            )
        ),
        HeritageLongForm(
            id = "artisan_khes",
            titleEn = "Khes Weaving",
            titleSd = "کيس جي اُڻت",
            locationEn = "Nasarpur, Hala & Tharparkar",
            locationSd = "نصرپور، هالا ۽ ٿرپارڪر",
            eraEn = "Handloom Heritage",
            eraSd = "آڏاڻي جي قديم روايت",
            categoryEn = "Handloom Textile",
            categorySd = "هٿ اُڻيل ڪپڙو",
            fallbackDrawable = R.drawable.ajrak_pattern,
            overviewEn = "Khes is Sindh's classic double-cloth handloom shawl, prized for its comforting weight, breathable cotton weave, and crisp reversible checkerboard or diamond patterns.",
            overviewSd = "کيس سنڌ جي مشهور ٻه طرفي هٿ اُڻيل چادر آهي جيڪا پنهنجي نرمي، مضبوطي ۽ چورس يا هيري نما نقشن جي ڪري سڄي ملڪ ۾ پسند ڪئي وڃي ٿي.",
            historyEn = "Master weavers (Koris) in Nasarpur, Hala, and Gambat established thriving handloom guilds centuries ago, crafting blankets suited to desert nights and crisp winter mornings.",
            historySd = "نصرپور، هالا ۽ گنبٽ جي ماهر ڪورين صدين کان آڏاڻي تي اهڙا مضبوط کيس اُڻيا آهن جيڪي ريگستاني راتين ۽ سياري جي صبح لاءِ مثالي آهن.",
            craftsmanshipEn = "Woven on traditional wooden pit looms (Khaddi), skilled weavers interlace pairs of colored cotton yarns so opposing sides display mirrored color palettes.",
            craftsmanshipSd = "ڪاٺ جي روايتي آڏاڻي (کڏي) تي رنگين ڌاڳن جي هٿ سان جوڙجڪ ڪري اهڙو ڪپڙو ٺاهيو ويندو آهي جنهن جا ٻئي پاسا خوبصورت رنگ بدليندا آهن.",
            significanceEn = "Khes embodies comfort and warmth—often draped over charpoys in village Otaqs or gifted to elders during winter gatherings.",
            significanceSd = "کيس آرام ۽ گرمائش جو نشان آهي، جيڪو ڳوٺن جي اوطاقن ۾ کٽن تي وڇايو وڃي ٿو ۽ سياري ۾ بزرگن کي تحفي طور ڏنو وڃي ٿو.",
            didYouKnowEn = listOf(
                "Nasarpur Khes is celebrated across Pakistan for its silky twist and long-lasting natural dyes.",
                "A woven Khes can easily stay vibrant and usable for over 25 years.",
                "Because of its double-weft structure, it feels cool over bedding in spring yet cozy in winter."
            ),
            didYouKnowSd = listOf(
                "نصرپور جو کيس پنهنجي نفاست ۽ پائيدار رنگن جي ڪري سڄي پاڪستان ۾ مشهور آهي.",
                "هڪ اصل هٿ اُڻيل کيس پچيهن سالن کان وڌيڪ عرصي تائين مضبوط رهي ٿو.",
                "ان جي خاص اُڻت سبب هي بهار ۾ ٿڌڪ ۽ سياري ۾ سڪون واري گرمائش ڏئي ٿو."
            )
        )
    )

    val otaqStories: List<OtaqStoryItem> = listOf(
        OtaqStoryItem(
            id = "story_well_of_wisdom",
            titleEn = "The Farmer & The Honest Well",
            titleSd = "هاري ۽ سچائيءَ وارو کوهه",
            regionEn = "Matiari, Sindh",
            regionSd = "مٽياري، سنڌ",
            narratorEn = "Otaq Elder — Sain Ghulam Ali",
            narratorSd = "اوطاق جو بزرگ — سائين غلام علي",
            readingMinutes = 4,
            bannerDrawable = R.drawable.historical_places,
            paragraphsEn = listOf(
                "Long ago, on the fertile edge of Matiari, an elderly farmer named Allahdino tended a small patch of wheat nourished by a stone well. Under the shade of an ancient banyan tree stood his welcoming Otaq, where travelers always found cool earthenware water and warm conversation.",
                "One autumn afternoon, Allahdino sold a corner field to his neighbor Karim so he could arrange his daughter's wedding. A week later, while clearing weeds beside the old embankment, Karim struck a sealed clay pot buried beneath the roots — brimming with forgotten silver coins.",
                "Instead of hiding the treasure, Karim walked straight to the Otaq at sunset. 'Brother Allahdino,' he said, placing the jar between them, 'I bought only the soil to grow grain, not this pot of silver. It belongs to your family.'",
                "Allahdino smiled softly and pushed the clay jar back toward Karim. 'I sold you the field and everything resting beneath it. If I took this silver, my conscience would never sleep soundly.' The villagers gathered in awe as both neighbors refused to claim wealth that didn't feel earned.",
                "At last, the Otaq elders offered a blessed judgment: the silver would deepen the village well and build a shaded travelers' shed beside the road. From that day forward, every weary passerby who drank cold water blessed both honest friends."
            ),
            paragraphsSd = listOf(
                "گهڻو اڳ مٽياري جي زرخيز زمينن وٽ الله ڏنو نالي هڪ نيڪ هاري رهندو هو. سندس بڙ جي وڻ هيٺيان اوطاق هميشه مسافرن لاءِ کليل رهندي هئي، جتي ٿڌي مٽيءَ جي پاڻي سان گڏ محبت ڀري ڪچهري ملندي هئي.",
                "هڪ ڏينهن الله ڏنو پنهنجي ڌيءَ جي شاديءَ لاءِ پنهنجي ٻنيءَ جو هڪ حصو پاڙيسري ڪريم کي وڪڻي ڇڏيو. هفتي کانپوءِ جڏهن ڪريم هر هلائي رهيو هو ته زمين اندر هڪ بند مٽڪو نڪتو جيڪو پراڻن چانديءَ جي سڪن سان ڀريل هو.",
                "ڪريم لالچ ڪرڻ بدران شام جو سڌو اوطاق تي آيو ۽ مٽڪو الله ڏني اڳيان رکي چيائين: 'ادا، مون توکان رڳو زمين خريد ڪئي هئي، هي خزانو تنهنجي خاندان جو حق آهي.'",
                "الله ڏني مرڪي مٽڪو واپس ڪريم ڏانهن ڌڪيو ۽ چيائين: 'مون ٻني ۽ ان اندر موجود هر شيءِ توکي وڪڻي ڇڏي هئي؛ مان اها دولت نٿو کڻي سگهان.' اوطاق جا سڀ ماڻهو ٻنهي دوستن جي ايمانداري ڏسي حيران رهجي ويا.",
                "آخرڪار بزرگن اهو مبارڪ فيصلو ڪيو ته ان چانديءَ مان ڳوٺ جو کوهه وڌيڪ اونهو ڪيو وڃي ۽ مسافرن لاءِ ڇانور وارو اوطاق ٺهرايو وڃي. اڄ به مسافر ٿڌو پاڻي پي ٻنهي سچن دوستن لاءِ دعائون ڪن ٿا."
            ),
            moralEn = "Honesty enriches the whole village far more than hidden gold ever could.",
            moralSd = "ايمانداري رڳو هڪ ماڻهوءَ کي نه، پر سڄي ڳوٺ ۽ نسلن کي برڪت ۽ سڪون ڏئي ٿي."
        ),
        OtaqStoryItem(
            id = "story_guest_at_dusk",
            titleEn = "The Lamp for the Late Traveler",
            titleSd = "رات جو مسافر ۽ اوطاق جو ڏيئو",
            regionEn = "Tharparkar, Sindh",
            regionSd = "ٿرپارڪر، سنڌ",
            narratorEn = "Otaq Elder — Sain Mehrab",
            narratorSd = "اوطاق جو بزرگ — سائين محراب",
            readingMinutes = 3,
            bannerDrawable = R.drawable.mohenjodaro_hero,
            paragraphsEn = listOf(
                "Across the rolling golden dunes of Tharparkar, evening winds swept sand across the caravan trail. In a modest mud-brick village stood a single mustard-oil lamp lit every night on the wooden porch of Mai Bhagi's family Otaq.",
                "Neighbors sometimes wondered why the family saved precious oil when no visitors arrived for days. Mai Bhagi's grandfather would always reply, 'A guest never knocks by appointment in the desert. If our lamp shines, a lost traveler finds hope before night swallows the dunes.'",
                "One chilly January night, heavy fog blinded the tracks. Three weary traders leading salt-laden camels followed a tiny trembling flame through the darkness until they reached the warm courtyard where hot millet bread (Bajhri) and sweet milk awaited them.",
                "In gratitude, one of the traders was a skilled well-digger from Umerkot. The very next morning, he stayed behind for two days to repair the village's broken pulley and reinforce the stone lip of their rainwater tank before continuing his journey."
            ),
            paragraphsSd = listOf(
                "ٿر جي سونهري ڀٽن تي جڏهن شام جي هوا واري اڏائيندي هئي ته هڪ ننڍڙي ڳوٺ جي اوطاق ٻاهران هر رات سرنهن جي تيل جو هڪ ڏيئو ٻرندو هو.",
                "پاڙيسرين ڪڏهن پڇيو ته تيل ڇو ضايع ٿا ڪيو، ته بزرگ مرڪي چوندو هو: 'ريگستان ۾ مهمان اطلاع ڏئي ناهي ايندو؛ اسان جو ڏيئو ٻرندو ته ڪو ڀٽڪيل مسافر ان جي روشنيءَ تي سهڻي پناهه ماڻي وٺندو.'",
                "هڪ ٿڌي جنوريءَ جي رات جڏهن گهاٽي ڌنڌ سبب رستا گم ٿي ويا، ته ٽي ٿڪيل مسافر پري کان چمڪندڙ انهيءَ ننڍڙي ڏيئي جي روشنيءَ پٺيان هلندا اوطاق تائين پهتا، جتي کين گرم ٻاجهريءَ جي ماني ۽ کير مليو.",
                "صبح جو هڪ مسافر، جيڪو عمرڪوٽ جو ماهر مستري هو، شڪراني طور ٻه ڏينهن ترسي ڳوٺ جي تلاءَ جي ٽٽل ڀت ۽ چرخي مرمت ڪري پوءِ روانو ٿيو."
            ),
            moralEn = "Small acts of hospitality light paths you may never see—and kindness always returns.",
            moralSd = "مهمان نوازيءَ جو هڪ ننڍڙو ڏيئو ٻئي جي زندگيءَ ۾ وڏو اجالو آڻيندو آهي ۽ نيڪي هميشه واپس موٽي ٿي."
        ),
        OtaqStoryItem(
            id = "story_alghozo_peace",
            titleEn = "Two Flutes, One Heart",
            titleSd = "الغوزي جا ٻه سر، هڪ دل",
            regionEn = "Sanghar, Sindh",
            regionSd = "سانگهڙ، سنڌ",
            narratorEn = "Folk Master — Ustad Qasim",
            narratorSd = "لوڪ فنڪار — استاد قاسم",
            readingMinutes = 4,
            bannerDrawable = R.drawable.sindhi_culture,
            paragraphsEn = listOf(
                "Two neighboring cousins in Sanghar stopped speaking after a heated misunderstanding over irrigation turn times. For months, silence hung heavy between their farms, turning shared mornings bitter.",
                "One full-moon evening during the autumn harvest, the Otaq invited an old Alghozo player from across the canal. Before playing a single note, he held up the twin bamboo flutes side by side for everyone to see.",
                "'Look closely,' the musician whispered. 'Neither reed alone can sing Sindhi folk melody. One breathes steady support while the other dances above it. If they fight over who is louder, the tune breaks.'",
                "As the twin flutes poured Sur Marui into the cool night air, tears softened the cousins' eyes. Before the final note faded, they crossed the courtyard, embraced with a shared Ajrak, and promised to guard their brotherhood like the two reeds of the Alghozo."
            ),
            paragraphsSd = listOf(
                "سانگهڙ ۾ ٻه سؤٽ پاڻيءَ جي واريءَ تي ٿيل غلط فهميءَ سبب ڪيترن ئي مهينن کان ناراض هئا ۽ سندن اوطاقن ۾ خاموشي ڇانيل هئي.",
                "هڪ چنڊ رات جڏهن واهه پاران هڪ بزرگ الغوزو وڄائڻ وارو اوطاق تي آيو، ته هن سر وڄائڻ کان اڳ الغوزي جون ٻئي بانسريون سڀني کي ڏيکاريون.",
                "هن چيو: 'ڏسو، اڪيلي هڪ نڙي ڪڏهن به سنڌي ڌن مڪمل نٿي وڄائي سگهي. هڪ مسلسل سهاري جو سر ڏئي ٿي ته ٻي مٿان مٺي تان وڄائي ٿي؛ جيڪڏهن ٻئي وڙهي پون ته سڄو راڳ ٽٽي پوي.'",
                "جيئن ئي الغوزي مان سر مارئي جي مٺڙي ڌن نڪتي، ٻنهي سؤٽن جون اکيون آليون ٿي ويون. راڳ ختم ٿيڻ کان اڳ ئي ٻئي ڀاڪر پائي ملي پيا ۽ اجرڪ جي ڇانوَ هيٺ دوباره ڀائيچارو قائم ڪيو."
            ),
            moralEn = "True harmony—in families and communities—grows when we support each other instead of competing.",
            moralSd = "خاندان ۽ معاشري جي حقيقي سونهن هڪٻئي جي مقابلي ۾ نه، پر هڪٻئي جو سهارو بڻجڻ ۾ آهي."
        )
    )

    val folkMusicTracks: List<FolkMusicTrack> = listOf(
        FolkMusicTrack(
            id = "track_ho_jamalo",
            titleEn = "Ho Jamalo",
            titleSd = "هو جمالو",
            artistOrTraditionEn = "Traditional Sindhi Celebration Anthem",
            artistOrTraditionSd = "روايتي سنڌي خوشيءَ جو ترانو",
            categoryEn = "Celebration • Chorus",
            categorySd = "خوشي ۽ جشن",
            instrumentEn = "Dhol • Yaktaro • Chorus",
            instrumentSd = "ڍول • يڪتارو • هم آواز",
            durationLabel = "04:12",
            rawResName = "lok_ho_jamalo",
            artworkDrawable = R.drawable.ajrak_pattern,
            backgroundEn = "Composed to honor the bravery of Jamalo Sheedi at Sukkur, 'Ho Jamalo' has become the joyful heartbeat of Sindhi weddings, festivals, and cultural parades worldwide. Whenever the first beat drops, hands rise in unity and circle dancing begins.",
            backgroundSd = "سکر جي بهادر نوجوان جمالي شيديءَ جي شان ۾ ڳايل هي گيت اڄ سڄي دنيا جي سنڌي شادين، ميلن ۽ ثقافتي ڏهاڙن جو شاندار ترانو آهي.",
            lyricsSd = "هو جمالو... منهنجو مٺڙو سنڌ،\nآيو مهل خوشين جي، گڏجي نچون سڀ هنڌ.",
            lyricsMeaningEn = "Ho Jamalo! Our beloved Sindh rejoices together — rise and dance in celebration wherever we gather."
        ),
        FolkMusicTrack(
            id = "track_lal_meri_pat",
            titleEn = "Lal Meri Pat (Dama Dam Mast Qalandar)",
            titleSd = "لال ميري پت (دم مست قلندر)",
            artistOrTraditionEn = "Sehwan Sufi Qawwali & Dhamal",
            artistOrTraditionSd = "سيوهڻ جو صوفياڻو قوالي ۽ ڌمال",
            categoryEn = "Sufi Dhamal",
            categorySd = "صوفياڻي ڌمال",
            instrumentEn = "Dhol • Harmonium • Ghungroo",
            instrumentSd = "ڍول • هارمونيم • گهنگهرو",
            durationLabel = "05:38",
            rawResName = "lok_mast_qalandar",
            artworkDrawable = R.drawable.historical_places,
            backgroundEn = "Revered across Sindh and the entire world, this timeless devotional anthem honors Hazrat Lal Shahbaz Qalandar (RA) of Sehwan Sharif. It carries a message of spiritual freedom, universal brotherhood, and joy echoing from the courtyard of Sehwan.",
            backgroundSd = "سيوهڻ شريف جي حضرت لعل شهباز قلندر رحه جي نسبت سان ڳايل هي روح پرور ڪلام پوري دنيا ۾ محبت، وحدت ۽ روحاني جوش جي علامت آهي.",
            lyricsSd = "لال ميري پت رکيو ڀلا، جهولي لعلڻ،\nسنڌڙي دا، سيوهڻ دا، سخي شهباز قلندر.",
            lyricsMeaningEn = "O beloved Lal of Sehwan, keep our honor safe — luminous saint of Sindh whose shrine welcomes every soul."
        ),
        FolkMusicTrack(
            id = "track_mor_tho_tillay_rana",
            titleEn = "Mor Tho Tillay Rana",
            titleSd = "مور ٿو ٽلي راڻا",
            artistOrTraditionEn = "Tharparkar Classic Folk Melody",
            artistOrTraditionSd = "ٿرپارڪر جو امر لوڪ گيت",
            categoryEn = "Desert Folk",
            categorySd = "ٿر جو لوڪ راڳ",
            instrumentEn = "Alghozo • Dholak • Boreendo",
            instrumentSd = "الغوزو • ڍولڪ • بوريندو",
            durationLabel = "03:54",
            rawResName = "lok_mor_tho_tillay",
            artworkDrawable = R.drawable.rilli_craft,
            backgroundEn = "Inspired by the breathtaking monsoon season of Tharparkar when peacocks dance on emerald dunes, this song paints the romance, rain-soaked fragrance, and poetic elegance of rural Sindh.",
            backgroundSd = "ٿر جي برساتن ۾ جڏهن مور پنهنجا رنگين پر پکيڙي نچندا آهن ته هي لوڪ گيت سنڌ جي سونهن، ساوڪ ۽ محبت جي منظرڪشي ڪري ٿو.",
            lyricsSd = "مور ٿو ٽلي راڻا، گجر وڳن ٿا گهاٽا،\nوسڪاري جي موسم ۾، چمڪن سنڌي واٽا.",
            lyricsMeaningEn = "The peacock struts gracefully, O Rana, while dense monsoon clouds gather and bless Sindh's golden trails."
        ),
        FolkMusicTrack(
            id = "track_momal_rano",
            titleEn = "Momal Rano",
            titleSd = "مومل راڻو",
            artistOrTraditionEn = "Classical Umerkot Ballad",
            artistOrTraditionSd = "عمرڪوٽ جو ڪلاسيڪل داستان",
            categoryEn = "Folk Ballad",
            categorySd = "لوڪ داستان",
            instrumentEn = "Surando • Danburo",
            instrumentSd = "سرندو • دنبورو",
            durationLabel = "04:45",
            rawResName = "lok_momal_rano",
            artworkDrawable = R.drawable.mohenjodaro_hero,
            backgroundEn = "Set around the legendary Kak Mahal near Umerkot, Momal Rano celebrates devotion, wisdom, and longing. Singers weave tender Surando notes alongside verses passed down from Shah Abdul Latif Bhittai's Sur Momal Rano.",
            backgroundSd = "عمرڪوٽ ويجهو ڪاڪ محل جي پسمنظر ۾ ڳايل مومل راڻي جو داستان وفا، سچي محبت ۽ انتظار جي لافاني ڪهاڻي بيان ڪري ٿو.",
            lyricsSd = "راڻا تنهنجي راهڙي، نهاريندي رات گذري،\nڪاڪ محل جي ڏيئي ۾، اڄ به آس رهي.",
            lyricsMeaningEn = "O Rano, night passes watching your road; even in the palace of Kak, the lamp of hope still glows."
        ),
        FolkMusicTrack(
            id = "track_sasui_punhun",
            titleEn = "Sasui Punhun Kalam",
            titleSd = "سسئي پنهون ڪلام",
            artistOrTraditionEn = "Bhambore Sufi Classic",
            artistOrTraditionSd = "ڀنڀور جو صوفياڻو ڪلام",
            categoryEn = "Sufi Kafi",
            categorySd = "صوفياڻي ڪافي",
            instrumentEn = "Danburo • Alghozo",
            instrumentSd = "دنبورو • الغوزو",
            durationLabel = "05:06",
            rawResName = "lok_sasui_punhun",
            artworkDrawable = R.drawable.shah_jo_risalo_bg,
            backgroundEn = "From the ancient port city of Bhambore echoes the ballad of Sasui, whose fearless journey across towering mountains symbolizes unwavering spiritual determination in Sindhi Sufi philosophy.",
            backgroundSd = "قديم شهر ڀنڀور جي پسمنظر ۾ سسئي جي همت ۽ سچي طلب جو هي ڪلام سنڌي تصوف ۾ ارادي جي پختگيءَ جي علامت آهي.",
            lyricsSd = "ڏونگر ڏکيا ڏيهه ۾، سسئي ساهه نه هار،\nسچي طلب سجن جي، توڙي رستا خار.",
            lyricsMeaningEn = "Though the mountain passes are harsh, Sasui never loses heart — sincere seeking conquers every thorn."
        ),
        FolkMusicTrack(
            id = "track_alghozo_dhun",
            titleEn = "Alghozo Evening Dhun",
            titleSd = "شام جي الغوزي جي ڌن",
            artistOrTraditionEn = "Instrumental Heritage",
            artistOrTraditionSd = "سازن جي مٺي ڌن",
            categoryEn = "Instrumental",
            categorySd = "موسيقيءَ جي ڌن",
            instrumentEn = "Twin Alghozo Flutes",
            instrumentSd = "جوڙي الغوزو",
            durationLabel = "03:20",
            rawResName = "otaq_folk",
            artworkDrawable = R.drawable.sindhi_culture,
            backgroundEn = "The mesmerizing double-flute Alghozo uses continuous circular breathing to weave an uninterrupted tapestry of melody—bringing the tranquil calm of Sindh's sunset fields straight to your heart.",
            backgroundSd = "الغوزي جا فنڪار ساهه جي خاص هنر سان بنا رڪاوٽ مٺي ڌن وڄائي سنڌ جي شام واري سڪون کي روح ۾ لاهي ڇڏيندا آهن.",
            lyricsSd = "سنڌوءَ جي لهرن تي، شام جو سڪون ڇانيل،\nالغوزي جي هڪ ڌن ۾، هزار يادون سمايل.",
            lyricsMeaningEn = "Peace settles across the ripples of the Indus at dusk — a single Alghozo melody carries a thousand timeless memories."
        )
    )

    fun findHeritageDetail(item: HeritageItemDoc): HeritageLongForm {
        val k = item.id.lowercase()
        val match = allHeritageDetails.firstOrNull { detail ->
            detail.id == k ||
                (k.contains("mohenjo") && detail.id == "mohenjo_daro") ||
                ((k.contains("makli") || k.contains("historical")) && detail.id == "makli_necropolis") ||
                (k.contains("ajrak") && detail.id == "artisan_ajrak") ||
                (k.contains("topi") && detail.id == "sindhi_topi") ||
                (k.contains("rilli") && detail.id == "artisan_rilli") ||
                ((k.contains("women") || k.contains("rural")) && detail.id == "artisan_rural_women") ||
                (k.contains("risalo") && detail.id == "risalo_sur_marui") ||
                (k.contains("embroidery") && detail.id == "artisan_embroidery") ||
                (k.contains("khes") && detail.id == "artisan_khes")
        }
        return match ?: HeritageLongForm(
            id = item.id.ifBlank { "heritage_item" },
            titleEn = item.titleEn.ifBlank { "Sindh Heritage" },
            titleSd = item.titleSd.ifBlank { "سنڌي ورثو" },
            locationEn = "Sindh, Pakistan",
            locationSd = "سنڌ، پاڪستان",
            eraEn = "Living Tradition",
            eraSd = "زنده روايت",
            categoryEn = item.section.ifBlank { "Heritage" },
            categorySd = "سنڌي ثقافت",
            fallbackDrawable = when {
                k.contains("risalo") -> R.drawable.shah_jo_risalo_bg
                k.contains("otaq") || k.contains("historical") -> R.drawable.historical_places
                k.contains("mehmani") || k.contains("ajrak") -> R.drawable.ajrak_pattern
                k.contains("wedding") || k.contains("rilli") -> R.drawable.rilli_craft
                else -> R.drawable.sindhi_culture
            },
            overviewEn = item.meaningEn.ifBlank { item.subtitleEn },
            overviewSd = item.meaningSd.ifBlank { item.subtitleSd },
            historyEn = "Preserved across Sindh's historic towns and villages, this treasured cultural tradition reflects generations of warmth, hospitality, and community storytelling.",
            historySd = "هي ثقافتي روايت سنڌ جي تاريخي شهرن ۽ ڳوٺن ۾ صدين کان محبت، مهمان نوازي ۽ ڀائيچاري جي علامت طور محفوظ آهي.",
            craftsmanshipEn = item.subtitleEn.ifBlank { "Handcrafted and practiced collectively by families across Sindh." },
            craftsmanshipSd = item.subtitleSd.ifBlank { "هيءَ روايت سنڌ جي گهرن ۽ اوطاقن ۾ خلوص سان نڀائي وڃي ٿي." },
            significanceEn = "Keeping living traditions alive strengthens identity, fosters peace, and connects youth with their proud Indus heritage.",
            significanceSd = "زنده روايتن کي محفوظ رکڻ سان نوجوان نسل پنهنجي شاندار سنڌو تهذيب سان جڙيل رهي ٿو.",
            didYouKnowEn = listOf(
                "This heritage entry can be updated live anytime through the Smart Sindh Admin Panel.",
                "Traditional gatherings often unite poetry, hospitality, and folk music under one roof."
            ),
            didYouKnowSd = listOf(
                "هي ثقافتي معلومات اسمارٽ سنڌ ايڊمن پينل ذريعي لائيو اپڊيٽ ڪري سگهجي ٿي.",
                "روايتي ميڙاڪن ۾ شاعري، مهمان نوازي ۽ لوڪ موسيقي گڏجي روح کي خوش ڪن ٿا."
            )
        )
    }
}
