package com.example.kisan.data

object KisanCatalog {
    val dailyTips: List<Pair<String, String>> = listOf(
        "صبح جو سوير يا شام جو پاڻي ڏيو ته جيئن بخارات گھٽ ٿين ۽ ٻوٽا سٺو نمو ڪن." to "Irrigate early morning or late evening to cut evaporation loss and improve root uptake.",
        "جيت مار دوا اسپري ڪرڻ کان اڳ هوا جي رفتار ۽ برسات جو امڪان ضرور چيڪ ڪريو." to "Always check wind speed and rain forecast before spraying pesticides or foliar feeds.",
        "زمين جي مٽيءَ جي جانچ سال ۾ هڪ ڀيرو ڪرايو ته جيئن اضافي ڀاڻ تي خرچ بچي سگهي." to "Test your soil once a year to avoid overspending on unnecessary fertilizers.",
        "آرگينڪ ملچنگ (سڪل پتن جو تهه) زمين جي نمي کي 40 سيڪڙو وڌيڪ محفوظ رکي ٿي." to "Organic mulching with dry crop residue preserves soil moisture longer in Sindh heat.",
        "فصل جي ڦيرڦار (Crop Rotation) سان جيتن ۽ فنگل بيمارين جو خطرو گھٽجي ٿو." to "Rotate crops between Rabi and Kharif to naturally suppress soil-borne pests and diseases.",
        "ڊرپ ايپيگيشن سان 40 کان 60 سيڪڙو پاڻي بچي سگهي ٿو ۽ پيداوار وڌي ٿي." to "Drip irrigation saves 40–60% water while boosting yields in orchards and vegetables."
    )

    fun todayTip(): Pair<String, String> {
        val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        return dailyTips[day % dailyTips.size]
    }

    val cropCalendars: List<CropCalendarEntry> = listOf(
        CropCalendarEntry(
            id = "cotton",
            nameEn = "Cotton",
            nameSd = "ڪپهه",
            season = "Kharif",
            sowingWindow = "Mid-April to May",
            harvestingWindow = "September to November",
            growthStagesEn = listOf("Germination (0–15 days)", "Squaring (35–45 days)", "Flowering & Boll Set (55–90 days)", "Boll Opening & Picking (120–165 days)"),
            growthStagesSd = listOf("اڀرڻ (0–15 ڏينهن)", "ڪونپلون (35–45 ڏينهن)", "گل ۽ ٽينڊا (55–90 ڏينهن)", "چونڊائي (120–165 ڏينهن)"),
            irrigationScheduleEn = "First irrigation 30–35 days after sowing; subsequent every 12–15 days. Stop 25 days before last picking.",
            irrigationScheduleSd = "پهريون پاڻي 30–35 ڏينهن بعد، پوءِ هر 12–15 ڏينهن تي. آخري چونڊائي کان 25 ڏينهن اڳ پاڻي بند ڪريو.",
            fertilizerGuideEn = "Basal: DAP/SSP + SOP as per soil test. Split Nitrogen (Urea) at squaring & flowering.",
            fertilizerGuideSd = "پوک وقت ڊي اي پي/ايس او پي مٽي جي جانچ موجب. يوريا ٻن يا ٽن قسطن ۾ گلن وقت ڏيو.",
            pestReminderEn = "Scout weekly for Whitefly, Pink Bollworm, Jassid & Mealybug. Avoid broad-spectrum sprays early.",
            pestReminderSd = "هر هفتي اڇي مک، گلابي سنڊي ۽ جيسيڊ لاءِ معائنو ڪريو. شروع ۾ سخت اسپري کان بچو.",
            waterReqMm = "700–1,000 mm",
            seedRatePerAcreKg = 7.0,
            expectedYieldPerAcreMaunds = 22.0
        ),
        CropCalendarEntry(
            id = "wheat",
            nameEn = "Wheat",
            nameSd = "ڪڻڪ",
            season = "Rabi",
            sowingWindow = "November (best: 1–25 Nov in Sindh)",
            harvestingWindow = "Late March to April",
            growthStagesEn = listOf("Crown Root Initiation (21 days)", "Tillering (35–45 days)", "Booting / Heading (70–85 days)", "Grain Filling & Maturity (110–135 days)"),
            growthStagesSd = listOf("پاڙن جي شروعات (21 ڏينهن)", "شاخون نڪرڻ (35–45 ڏينهن)", "سنگا نڪرڻ (70–85 ڏينهن)", "داڻو ڀرجڻ ۽ لابارو (110–135 ڏينهن)"),
            irrigationScheduleEn = "4–5 key irrigations: 21 days (CRI), tillering, booting, milking, and dough stage.",
            irrigationScheduleSd = "4 کان 5 اهم پاڻي: 21 ڏينهن، شاخن، سنگن، کير واري حالت ۽ پچڻ وقت.",
            fertilizerGuideEn = "Full Phosphorus & Potash at sowing; Nitrogen split between first and second irrigation.",
            fertilizerGuideSd = "پوک وقت پورو فاسفورس ۽ پوٽاش، جڏهن ته نائٽروجن پهرين ۽ ٻئي پاڻي تي ورهائي ڏيو.",
            pestReminderEn = "Monitor for Yellow/Leaf Rust & Aphids in Feb–Mar. Choose rust-resistant STBB/ARI varieties.",
            pestReminderSd = "فيبروري-مارچ ۾ زرد ڪنگي (Rust) ۽ تيلي (Aphid) تي نظر رکو.",
            waterReqMm = "350–450 mm",
            seedRatePerAcreKg = 50.0,
            expectedYieldPerAcreMaunds = 38.0
        ),
        CropCalendarEntry(
            id = "rice",
            nameEn = "Rice",
            nameSd = "ساريون / چانور",
            season = "Kharif",
            sowingWindow = "Nursery: May • Transplant: June–July",
            harvestingWindow = "October to November",
            growthStagesEn = listOf("Nursery Raising (25–30 days)", "Transplanting & Tillering", "Panicle Initiation", "Grain Filling & Harvest"),
            growthStagesSd = listOf("ٻج جو نرسري (25–30 ڏينهن)", "لڳائڻ ۽ شاخون", "بالي ٺهڻ", "داڻو ڀرجڻ ۽ لابارو"),
            irrigationScheduleEn = "Maintain 2–3 inches standing water during early tillering; practice AWD (Alternate Wetting & Drying) to save water.",
            irrigationScheduleSd = "شروعاتي شاخن وقت 2–3 انچ پاڻي رکو، پوءِ پاڻي بچائڻ لاءِ وقفي وقفي سان (AWD) پاڻي ڏيو.",
            fertilizerGuideEn = "Apply DAP + Zinc Sulfate early; split Urea at transplanting, active tillering & panicle stage.",
            fertilizerGuideSd = "شروع ۾ ڊي اي پي ۽ زنڪ سلفٽ ڏيو؛ يوريا کي ٽن قسطن ۾ ورهايو.",
            pestReminderEn = "Watch for Stem Borer, Leaf Folder & Bacterial Leaf Blight.",
            pestReminderSd = "سوني سنڊي، پن ويڙهيندڙ جيت ۽ پتن جي ساڙي کان خبردار رهو.",
            waterReqMm = "1,200–1,600 mm",
            seedRatePerAcreKg = 8.0,
            expectedYieldPerAcreMaunds = 45.0
        ),
        CropCalendarEntry(
            id = "sugarcane",
            nameEn = "Sugarcane",
            nameSd = "ڪمند",
            season = "Perennial",
            sowingWindow = "Sep–Oct (Autumn) or Feb–Mar (Spring)",
            harvestingWindow = "November to March",
            growthStagesEn = listOf("Germination (30–45 days)", "Tillering (60–120 days)", "Grand Growth (120–270 days)", "Ripening & Harvest"),
            growthStagesSd = listOf("اڀرڻ (30–45 ڏينهن)", "شاخون (60–120 ڏينهن)", "وڏي واڌ ويجهه", "پچڻ ۽ ڪٽائي"),
            irrigationScheduleEn = "Every 7–10 days in summer heat; every 15–20 days in winter. Avoid waterlogging.",
            irrigationScheduleSd = "گرمي ۾ هر 7–10 ڏينهن، سردي ۾ هر 15–20 ڏينهن. پاڻي بيهڻ کان بچايو.",
            fertilizerGuideEn = "Balanced NPK with farmyard manure during land prep; top-dress Nitrogen before earthing up.",
            fertilizerGuideSd = "زمين جي تياري وقت ديسي ڀاڻ ۽ اين پي ڪي، ۽ مٽي چاڙهڻ کان اڳ نائٽروجن.",
            pestReminderEn = "Inspect for Top Borer, Stem Borer & Red Rot. Use disease-free seed setts.",
            pestReminderSd = "مٿئين سوراخ ڪندڙ سنڊي ۽ لال سڙي لاءِ جانچ ڪريو. صحتمند ٻج استعمال ڪريو.",
            waterReqMm = "1,500–2,000 mm",
            seedRatePerAcreKg = 1600.0,
            expectedYieldPerAcreMaunds = 750.0
        ),
        CropCalendarEntry(
            id = "mango",
            nameEn = "Mango",
            nameSd = "انب",
            season = "Perennial",
            sowingWindow = "Planting: Feb–Mar or Aug–Sep",
            harvestingWindow = "May to August (Sindhri peak: May–Jun)",
            growthStagesEn = listOf("Dormancy & Budding (Dec–Jan)", "Flowering (Feb–Mar)", "Fruit Set & Sizing (Apr–May)", "Harvest & Post-Harvest Pruning"),
            growthStagesSd = listOf("ٻور جي تياري (ڊسمبر–جنوري)", "ٻور نڪرڻ (فيبروري–مارچ)", "ميوي جي واڌ (اپريل–مئي)", "چونڊائي ۽ ڇانگائي"),
            irrigationScheduleEn = "Stop irrigation before flowering stress; resume regularly once pea-sized fruit sets. Use drip or ring basin.",
            irrigationScheduleSd = "ٻور کان اڳ پاڻي روڪيو، مٽر جيترو ميوو ٺهڻ بعد باقاعده ڏيو. ڊرپ سسٽم بهتر آهي.",
            fertilizerGuideEn = "Post-harvest organic FYM + balanced NPK; foliar Zinc/Boron before flowering.",
            fertilizerGuideSd = "چونڊائي کان پوءِ ديسي ڀاڻ ۽ اين پي ڪي، ۽ ٻور کان اڳ زنڪ ۽ بوران.",
            pestReminderEn = "Scout for Mango Hopper, Powdery Mildew, Fruit Fly & Anthracnose.",
            pestReminderSd = "انب جي مهو (Hopper)، اڇي ڦڦوند، ميوو مک ۽ ڪاري داغ تي نظر رکو.",
            waterReqMm = "800–1,200 mm",
            seedRatePerAcreKg = 15.0,
            expectedYieldPerAcreMaunds = 160.0
        ),
        CropCalendarEntry(
            id = "banana",
            nameEn = "Banana",
            nameSd = "ڪيلو",
            season = "Perennial",
            sowingWindow = "Feb–Mar or Aug–Sep",
            harvestingWindow = "11–13 months after planting",
            growthStagesEn = listOf("Vegetative Growth", "Shooting / Flowering", "Bunch Development", "Harvest"),
            growthStagesSd = listOf("واڌ ويجهه", "گل نڪرڻ", "ڳوڙهي جي واڌ", "ڪٽائي"),
            irrigationScheduleEn = "High moisture loving; light frequent irrigation every 5–7 days in summer. Never allow drought stress.",
            irrigationScheduleSd = "نمي وڌيڪ گھرجي؛ گرمي ۾ هر 5–7 ڏينهن تي هلڪو پاڻي ڏيو.",
            fertilizerGuideEn = "Rich Potassium (SOP) + organic compost + split Urea monthly during active growth.",
            fertilizerGuideSd = "پوٽاش (ايس او پي)، ديسي ڀاڻ ۽ يوريا ماهوار ورهائي ڏيو.",
            pestReminderEn = "Monitor closely for Bunchy Top Virus (BBTV) & Panama Wilt. Use tissue-culture clean suckers.",
            pestReminderSd = "بنچي ٽاپ وائرس ۽ سڪي وڃڻ جي بيماري کان بچاءُ لاءِ صاف ٻج/ٽشو ڪلچر استعمال ڪريو.",
            waterReqMm = "1,400–1,800 mm",
            seedRatePerAcreKg = 10.0,
            expectedYieldPerAcreMaunds = 300.0
        ),
        CropCalendarEntry(
            id = "tomato",
            nameEn = "Tomato",
            nameSd = "ٽماٽر",
            season = "Rabi",
            sowingWindow = "Aug–Oct (Sindh main crop)",
            harvestingWindow = "Nov to March",
            growthStagesEn = listOf("Nursery (25–30 days)", "Transplant & Flowering", "Fruiting", "Multiple Pickings"),
            growthStagesSd = listOf("نرسري (25–30 ڏينهن)", "لڳائڻ ۽ گل", "ميوو ٺهڻ", "چونڊائي"),
            irrigationScheduleEn = "Every 5–7 days on raised beds/drip; avoid overhead leaf wetting to stop blight.",
            irrigationScheduleSd = "هر 5–7 ڏينهن تي پٽين يا ڊرپ ذريعي پاڻي ڏيو، پتن تي پاڻي نه وجھو.",
            fertilizerGuideEn = "Basal Phosphorus + Calcium/Boron foliar spray to avoid blossom-end rot.",
            fertilizerGuideSd = "فاسفورس، ڪيلشيم ۽ بوران ڏيو ته جيئن ميوي جو سڙڻ رڪجي.",
            pestReminderEn = "Watch for Late/Early Blight, Leaf Curl Virus & Fruit Borer.",
            pestReminderSd = "پتن جي ساڙي، مروڙي وائرس ۽ ميوي جي سنڊي تي نظر رکو.",
            waterReqMm = "450–600 mm",
            seedRatePerAcreKg = 0.2,
            expectedYieldPerAcreMaunds = 200.0
        ),
        CropCalendarEntry(
            id = "onion",
            nameEn = "Onion",
            nameSd = "بصر",
            season = "Rabi",
            sowingWindow = "Aug–Sep (early) or Oct–Nov (main)",
            harvestingWindow = "Jan to April",
            growthStagesEn = listOf("Nursery (40–45 days)", "Transplant & Leaf Growth", "Bulb Initiation", "Neck Fall & Curing"),
            growthStagesSd = listOf("نرسري (40–45 ڏينهن)", "لڳائڻ ۽ پن", "بصر جي ڳوڙهي", "پچڻ ۽ خشڪ ڪرڻ"),
            irrigationScheduleEn = "Light frequent irrigation every 7–10 days; stop 15 days before harvest for better storage life.",
            irrigationScheduleSd = "هر 7–10 ڏينهن تي هلڪو پاڻي؛ لاباري کان 15 ڏينهن اڳ بند ڪريو.",
            fertilizerGuideEn = "NPK + Sulfur for pungency & shelf life. Avoid excess late Nitrogen.",
            fertilizerGuideSd = "سٺي رکواري لاءِ سلفر ۽ متوازن اين پي ڪي ڏيو.",
            pestReminderEn = "Scout for Thrips & Purple Blotch fungal disease.",
            pestReminderSd = "ٿرپس ۽ جامني داغ جي بيماري لاءِ معائنو ڪريو.",
            waterReqMm = "400–550 mm",
            seedRatePerAcreKg = 3.5,
            expectedYieldPerAcreMaunds = 180.0
        ),
        CropCalendarEntry(
            id = "chili",
            nameEn = "Chili",
            nameSd = "مرچ",
            season = "Kharif",
            sowingWindow = "Nursery: Feb–Mar • Transplant: Mar–Apr",
            harvestingWindow = "July to October",
            growthStagesEn = listOf("Nursery", "Vegetative & Flowering", "Green/Red Fruit Set", "Picking & Drying"),
            growthStagesSd = listOf("نرسري", "گل نڪرڻ", "ساوا/ڳاڙها مرچ", "چونڊائي ۽ سڪائڻ"),
            irrigationScheduleEn = "Light irrigation every 6–8 days on ridges. Ensure strong drainage to avoid root rot.",
            irrigationScheduleSd = "هر 6–8 ڏينهن تي هلڪو پاڻي ۽ پاڻي نيڪال جو سٺو بندوبست رکو.",
            fertilizerGuideEn = "Balanced NPK + micronutrients (Zinc/Boron). Dry harvested pods cleanly off bare soil.",
            fertilizerGuideSd = "متوازن اين پي ڪي ۽ زنڪ/بوران؛ مرچ صاف جاءِ تي سڪايو ته جيئن افلاٽاڪسن نه ٿئي.",
            pestReminderEn = "Check for Leaf Curl Virus, Mites, Aphids & Root/Collar Rot.",
            pestReminderSd = "مروڙي وائرس، مائيٽس ۽ پاڙن جي سڙي کان بچايو.",
            waterReqMm = "550–700 mm",
            seedRatePerAcreKg = 0.5,
            expectedYieldPerAcreMaunds = 45.0
        )
    )

    val dailyQuizPool: List<KisanQuizQuestion> = listOf(
        KisanQuizQuestion(
            "What is the best time of day to irrigate crops in Sindh summers?",
            "سنڌ جي گرمين ۾ فصلن کي پاڻي ڏيڻ جو بهترين وقت ڪهڙو آهي؟",
            listOf("Midday 12–2 PM", "Early morning or late evening", "During strong dust storms", "Only at midnight in winter"),
            1
        ),
        KisanQuizQuestion(
            "Which irrigation method saves 40–60% of water for orchards & vegetables?",
            "ڪهڙي آبپاشي طريقي سان 40–60٪ پاڻي بچي ٿو؟",
            listOf("Open flood irrigation", "Drip irrigation", "Standing water all season", "Over-flooding canals"),
            1
        ),
        KisanQuizQuestion(
            "When should pesticide spraying be postponed?",
            "اسپري ڪرڻ ڪهڙي صورت ۾ ملتوي ڪجي؟",
            listOf("Calm clear morning", "When rain or strong wind is expected", "After dry soil check", "At cool sunset"),
            1
        ),
        KisanQuizQuestion(
            "Which disease commonly affects wheat in February–March in Sindh?",
            "فيبروري-مارچ ۾ ڪڻڪ کي عام طور ڪهڙي بيماري لڳي ٿي؟",
            listOf("Pink bollworm", "Yellow/Leaf Rust", "Bunchy Top", "Red Rot"),
            1
        ),
        KisanQuizQuestion(
            "What helps improve soil moisture retention naturally?",
            "زمين ۾ نمي برقرار رکڻ لاءِ ڇا مددگار آهي؟",
            listOf("Burning crop stubble", "Organic mulching & compost", "Excessive urea only", "Deep flooding"),
            1
        ),
        KisanQuizQuestion(
            "Why should chilies be dried on clean tarps instead of bare soil?",
            "مرچن کي مٽي بدران صاف پلاسٽڪ يا چادر تي ڇو سڪائڻ گھرجي؟",
            listOf("To lower weight", "To prevent aflatoxin fungus & boost quality", "To slow drying", "To fade color"),
            1
        )
    )

    fun dailyQuizForToday(): List<KisanQuizQuestion> {
        val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        return (0..2).map { dailyQuizPool[(day + it) % dailyQuizPool.size] }
    }

    val academyGuides: List<KisanAcademyGuide> = listOf(
        KisanAcademyGuide(
            id = "soil_health",
            category = "Soil Health",
            titleEn = "Healthy Soil & Annual Soil Testing",
            titleSd = "زمين جي صحت ۽ سالياني مٽي جانچ",
            summaryEn = "Learn how balanced organic matter, pH, and zinc transform crop yields while cutting fertilizer bills.",
            summarySd = "مٽيءَ جي جانچ ۽ ديسي ڀاڻ سان خرچ گھٽائي پيداوار وڌائڻ جا آسان طريقا.",
            keyStepsEn = listOf(
                "Collect soil samples from 8–10 spots in a zig-zag pattern (0–6 inches deep).",
                "Mix in a clean bucket, remove roots, and send 500 g to your nearest Soil Testing Lab.",
                "Apply Urea/DAP based on lab results instead of guesswork."
            ),
            keyStepsSd = listOf(
                "ٻني جي 8–10 مختلف هنڌن تان مٽي جا نمونا گڏ ڪريو.",
                "مٽي صاف ڪري 500 گرام ويجھي ليبارٽري موڪليو.",
                "رپورٽ موجب ڀاڻ ڏئي غير ضروري خرچ بچايو."
            )
        ),
        KisanAcademyGuide(
            id = "organic_farming",
            category = "Organic",
            titleEn = "Organic Farming & Bio-Pesticides",
            titleSd = "آرگينڪ فارمنگ ۽ ديسي جيت مار دوا",
            summaryEn = "Practical neem-oil sprays, compost making, and crop rotation to protect beneficial insects.",
            summarySd = "نم جي تيل جو اسپري، ديسي ڀاڻ ۽ فائديمند جيتن جي حفاظت.",
            keyStepsEn = listOf(
                "Use neem extract (30–40 ml per liter water + mild soap) for early sucking pests.",
                "Compost animal manure + crop residue for 60–90 days before field application.",
                "Leave flowering border plants to attract ladybirds & lacewings."
            ),
            keyStepsSd = listOf(
                "شروعاتي جيتن لاءِ نم جو تيل استعمال ڪريو.",
                "ديسي ڀاڻ کي 60–90 ڏينهن گلائي پوءِ ٻني ۾ وجهو.",
                "فائديمند جيتن لاءِ ٻني جي ڪناري تي گلدار ٻوٽا لڳايو."
            )
        ),
        KisanAcademyGuide(
            id = "drip_water",
            category = "Water",
            titleEn = "Drip Irrigation & Water-Saving Guide",
            titleSd = "ڊرپ آبپاشي ۽ پاڻي بچائڻ جا طريقا",
            summaryEn = "High-efficiency moisture delivery ideal for Sindh orchards (Mango, Banana) and vegetables.",
            summarySd = "باغن ۽ سبزين لاءِ 40–60٪ پاڻي بچائڻ وارو جديد طريقو.",
            keyStepsEn = listOf(
                "Filter canal/tube-well water properly before it enters drip lines.",
                "Deliver water directly to the root zone to cut weed growth & evaporation.",
                "Flush lateral pipes monthly to prevent clogging from silt."
            ),
            keyStepsSd = listOf(
                "ڊرپ پائپن کان اڳ فلٽر ضرور لڳايو.",
                "پاڻي سڌو پاڙن وٽ ڏيو ته گاهه گھٽ ۽ پيداوار وڌي.",
                "هر مهيني پائپ صاف ڪريو."
            )
        ),
        KisanAcademyGuide(
            id = "modern_machinery",
            category = "Machinery",
            titleEn = "Laser Land Leveling & Modern Drills",
            titleSd = "ليزر لينڊ ليولنگ ۽ جديد زرعي مشينري",
            summaryEn = "How leveling fields saves 25–30% irrigation water and improves uniform germination.",
            summarySd = "زمين برابر ڪرڻ سان 25–30٪ پاڻي بچي ٿو ۽ ٻج برابر اڀري ٿو.",
            keyStepsEn = listOf(
                "Laser leveling eliminates high dry spots and low waterlogged patches.",
                "Zero-tillage drills allow timely wheat sowing immediately after rice harvest.",
                "Check provincial subsidy programs through your District Agriculture Office."
            ),
            keyStepsSd = listOf(
                "ليزر ليولنگ سان سڄي ٻني ۾ پاڻي برابر پهچي ٿو.",
                "زيرو ٽليج ڊرل سان ساريون ڪپڻ کان پوءِ وقت تي ڪڻڪ پوکي سگهجي ٿي.",
                "سبسڊي لاءِ ضلعي زراعت آفيس سان رابطو ڪريو."
            )
        )
    )

    data class OfficialSupportResource(
        val titleEn: String,
        val titleSd: String,
        val descriptionEn: String,
        val descriptionSd: String,
        val actionInfo: String
    )

    val officialSupportResources: List<OfficialSupportResource> = listOf(
        OfficialSupportResource(
            "Benazir Hari Card (Sindh Govt)",
            "بينظير هاري ڪارڊ",
            "Official farmer registry & subsidy card program by Government of Sindh. Verify eligibility and status only through official Sindh Agriculture portals or your District Office.",
            "سنڌ حڪومت جو هارين لاءِ سرڪاري ڪارڊ پروگرام. تصديق فقط سرڪاري زراعت آفيس مان ڪريو.",
            "Visit District Agriculture Extension Office or official portal: sindhagriculture.gov.pk"
        ),
        OfficialSupportResource(
            "Sindh Agriculture Helpline",
            "سنڌ زراعت هيلپ لائين",
            "Confirm current toll-free advisory timings through your local Agriculture Extension officer or official department website.",
            "مقامي زراعت آفيس يا سرڪاري ويب سائيٽ تان هيلپ لائين جا وقت تصديق ڪريو.",
            "Official Portal: sindhagriculture.gov.pk"
        ),
        OfficialSupportResource(
            "Soil & Water Testing Laboratories",
            "مٽي ۽ پاڻي ٽيسٽنگ ليبارٽريون",
            "Government Agriculture Research Institute (ARI) Tandojam and district soil testing labs help check salinity, pH, NPK, and tube-well water quality.",
            "ٽنڊوڄام ريسرچ انسٽيٽيوٽ ۽ ضلعي ليبارٽرين ۾ مٽي ۽ پاڻي جي معيار جي جانچ ڪرايو.",
            "ARI Tandojam • District Labs: Hyderabad, Badin, Mirpurkhas, Larkana, Sukkur"
        ),
        OfficialSupportResource(
            "Subsidies & Machinery Schemes",
            "سبسڊي ۽ زرعي مشينري اسڪيمون",
            "Check live Admin-posted official announcements for solar tube-well, drip irrigation, laser leveler, and certified seed subsidy updates.",
            "سولر، ڊرپ آبپاشي، ليزر ليولر ۽ تصديق ٿيل ٻج بابت تازيون سرڪاري اعلان هتي چيڪ ڪريو.",
            "Note: Smart Sindh only publishes verified official updates."
        )
    )
}
