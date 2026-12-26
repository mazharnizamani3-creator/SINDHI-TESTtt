package com.example.data

import com.example.R

enum class CropFilterCategory(val labelEn: String, val labelSd: String) {
    ALL("All", "سڀ"),
    MELON("Melon / Watermelon", "گدرو / هنداڻو"),
    COTTON("Cotton", "ڪپهه"),
    TOMATO_CHILLI("Tomato / Chilli", "ٽماٽر / مرچ"),
    WHEAT("Wheat", "ڪڻڪ"),
    RICE("Rice", "ڌان"),
    MANGO("Mango", "انب"),
    SUGARCANE("Sugarcane", "ڪمند"),
    ONION("Onion", "بصر")
}

enum class DiseaseCureStatus {
    NO_DIRECT_CURE,
    CONTROLLABLE
}

data class CropDiseaseEntry(
    val id: String,
    val cropEn: String,
    val cropSd: String,
    val categories: List<CropFilterCategory>,
    val nameEn: String,
    val nameSd: String,
    val status: DiseaseCureStatus,
    val statusLabelEn: String,
    val statusLabelSd: String,
    val shortSymptomEn: String,
    val shortSymptomSd: String,
    val keySymptomsEn: List<String>,
    val keySymptomsSd: List<String>,
    val causeAndSpreadEn: String,
    val causeAndSpreadSd: String,
    val warningNoteEn: String? = null,
    val warningNoteSd: String? = null,
    val actionStepsEn: List<String>,
    val actionStepsSd: List<String>,
    val fieldPhotoResIds: List<Int> = emptyList(),
    val fieldPhotoCaptionEn: String? = null,
    val fieldPhotoCaptionSd: String? = null
)

object CropDiseaseCatalog {

    val allDiseases: List<CropDiseaseEntry> = listOf(
        CropDiseaseEntry(
            id = "melon_mosaic_virus",
            cropEn = "Melon / Cucumber / Watermelon",
            cropSd = "گدرو / کيڙو / هنداڻو",
            categories = listOf(CropFilterCategory.MELON),
            nameEn = "Mosaic Virus (CMV / WMV / ZYMV)",
            nameSd = "موزيڪ وائرس (پتي تي داغ ۽ گُنگهاڻ)",
            status = DiseaseCureStatus.NO_DIRECT_CURE,
            statusLabelEn = "No Direct Cure — Don't Waste Money on Sprays",
            statusLabelSd = "سڌو علاج ناهي — دوائن تي خرچ نه ڪريو",
            shortSymptomEn = "Leaf crinkling, dark green blisters, yellow-green mosaic pattern, and vein clearing.",
            shortSymptomSd = "پنن جو سڪڙجڻ، گهاٽا سائي رنگ جا ڦوڪا (ببلز) ۽ پيلو-سائو نقشو.",
            keySymptomsEn = listOf(
                "Young leaves curl, crinkle, and look rough or distorted.",
                "Raised dark green blisters appear between lighter yellow-green veins (vein clearing).",
                "Vines slow down, internodes shorten, and fruit becomes small, bumpy, or bitter.",
                "Noticeable patchy mosaic mottling visible clearly in morning sunlight."
            ),
            keySymptomsSd = listOf(
                "ننڍا نوان پن مڙي، سڪڙجي ۽ خراب شڪل اختيار ڪري وٺن ٿا.",
                "هلڪي پيلي-سائي نسَن جي وچ ۾ گهاٽا سائي رنگ جا اُڀريل ڦوڪا نظر اچن ٿا.",
                "ولين جي واڌ رڪجي وڃي ٿي ۽ ميوو ننڍو، ڳنڍين وارو يا ڪڙو ٿي پوي ٿو.",
                "صبح جي روشني ۾ پنن تي سائي ۽ پيلي رنگ جو موزيڪ نقشو صاف ڏسڻ ۾ اچي ٿو."
            ),
            causeAndSpreadEn = "Virus (CMV, WMV, or ZYMV) spread mainly by sucking insects — especially Aphids (Tela) and Whitefly. It also spreads mechanically on hands, tools, and clothes when touching an infected plant and then a healthy plant.",
            causeAndSpreadSd = "هي هڪ وائرس (CMV / WMV / ZYMV) آهي، جيڪو خاص طور تي رس چوسيندڙ جيتن جھڙوڪ تيلي (Aphids) ۽ سفيد مَک (Whitefly) ذريعي پکڙجي ٿو. بيمار ٻوٽي کي هٿ لائڻ کان پوءِ صحتمند ٻوٽي کي ڇهڻ سان هٿن ۽ اوزارن ذريعي به پکڙجي ٿو.",
            warningNoteEn = "No fungicide, tonic, vitamin, or costly virus spray can cure a plant once it is infected with Mosaic Virus. Do NOT waste money buying fake 'virus cure' bottles — focus strictly on stopping spread to healthy vines.",
            warningNoteSd = "هڪ دفعو موزيڪ وائرس لڳڻ کان پوءِ ڪو به فنگسائڊ، ٽانڪ، وٽامن يا مهانگو اسپري ٻوٽي کي ٺيڪ نٿو ڪري سگهي. جعلي 'وائرس ختم ڪندڙ' دوائن تي پئسا ضايع نه ڪريو — صرف صحتمند ٻوٽن کي بچائڻ تي ڌيان ڏيو.",
            actionStepsEn = listOf(
                "Roguing: Immediately uproot severely infected young plants, place them in a sack, and bury/burn them away from the field.",
                "Handwashing: Wash hands with soap water and clean pruning knives with diluted bleach/detergent after handling sick vines.",
                "Yellow Sticky Traps: Install 8–10 yellow sticky traps per acre at canopy height to catch Aphids and Whitefly early.",
                "Vector Control: Manage Aphids (Tela) and Whitefly on surrounding weeds and healthy border rows using recommended low-cost neem extract or approved targeted insecticide.",
                "Weed Control: Clear wild cucurbit weeds and grassy bunds around the field where viruses survive.",
                "Next Season: Use certified virus-free seed, reflective silver mulch if affordable, and insect-net nurseries."
            ),
            actionStepsSd = listOf(
                "بيمار ٻوٽا ڪڍڻ (Roguing): سخت بيمار ننڍن ٻوٽن کي فوراً پاڙان پٽي ٻوري ۾ وجهي ٻني کان پري دفن يا ساڙي ڇڏيو.",
                "هٿ ڌوئڻ: بيمار ول کي هٿ لائڻ کان پوءِ صابڻ سان هٿ ڌوئو ۽ اوزار صاف ڪري پوءِ صحتمند ٻوٽن کي ڇهو.",
                "پيلا چپڪندڙ ڦند (Yellow Sticky Traps): تيلي ۽ سفيد مَک پڪڙڻ لاءِ في ايڪڙ 8 کان 10 پيلا چپڪندڙ ٽريپ لڳايو.",
                "جيتن جو ڪنٽرول: ٻني جي ڀرپاسي وارين جڙين ٻوٽين ۽ صحتمند قطارن تي تيلي ۽ سفيد مَک جي روڪٿام لاءِ نم جو عرق يا ماهرن جي مشوري سان گهٽ خرچ واري جيت مار دوا استعمال ڪريو.",
                "گند گاهه جي صفائي: ٻني جي ٻنن ۽ آس پاس مان جنگلي گاهه صاف ڪريو جتي وائرس لڪيل رهي ٿو.",
                "ايندڙ فصل لاءِ: هميشه تصديق ٿيل صاف ٻج استعمال ڪريو ۽ جتي ممڪن هجي نرسري تي جيت روڪ جاري (Net) لڳايو."
            ),
            fieldPhotoResIds = listOf(
                R.drawable.melon_mosaic_field,
                R.drawable.melon_mosaic_field_2
            ),
            fieldPhotoCaptionEn = "Real Sindh field photos: dark green blisters, leaf crinkling & vein clearing on melon leaves",
            fieldPhotoCaptionSd = "سنڌ جي ٻني جون اصل تصويرون: گدري جي پنن تي گهاٽا سائي رنگ جا ڦوڪا، سڪڙجڻ ۽ نسَن جو چمڪڻ"
        ),
        CropDiseaseEntry(
            id = "cotton_leaf_curl_virus",
            cropEn = "Cotton",
            cropSd = "ڪپهه",
            categories = listOf(CropFilterCategory.COTTON),
            nameEn = "Cotton Leaf Curl Virus (CLCuV)",
            nameSd = "پتي مڙڻ جو وائرس (CLCuV)",
            status = DiseaseCureStatus.NO_DIRECT_CURE,
            statusLabelEn = "No Direct Cure — Don't Waste Money on Sprays",
            statusLabelSd = "سڌو علاج ناهي — دوائن تي خرچ نه ڪريو",
            shortSymptomEn = "Upward leaf curling, thickened green veins on the underside, and tiny leaf-like outgrowths (enations).",
            shortSymptomSd = "پنن جو مٿي طرف مڙڻ، هيٺيان نسَن جو ٿلهو ٿيڻ ۽ ننڍا پتي جھڙا اُڀار (اينيشن).",
            keySymptomsEn = listOf(
                "Leaves curl upward or downward into a cup shape.",
                "Veins on the lower surface turn dark green and become noticeably swollen/thickened.",
                "Small leafy cup-shaped growths (enations) appear under the leaf veins.",
                "Plants stay stunted with fewer bolls and poor lint quality."
            ),
            keySymptomsSd = listOf(
                "پن مٿي يا هيٺ طرف پيالي وانگر مڙي وڃن ٿا.",
                "پتي جي هيٺين حصي تي نسون گهاٽيون سايون ۽ ٿلهيون ٿي پون ٿيون.",
                "نسن جي هيٺان ننڍا پتي جهڙا پيالا (Enations) ٺهي پون ٿا.",
                "ٻوٽا قد ۾ ننڍا رهجي وڃن ٿا ۽ ٽينڊن جو تعداد گهٽجي وڃي ٿو."
            ),
            causeAndSpreadEn = "Begomovirus transmitted exclusively by Whitefly (Bemisia tabaci). Hot, dry weather and dense weed growth dramatically accelerate whitefly buildup.",
            causeAndSpreadSd = "هي بيگو مو وائرس آهي جيڪو خاص طور تي سفيد مَک (Whitefly) ذريعي پکڙجي ٿو. گرم خشڪ موسم ۽ ٻني جي چوڌاري گند گاهه سفيد مَک کي تيزي سان وڌائين ٿا.",
            warningNoteEn = "No spray, urea boost, or tonic can reverse curled cotton leaves once infected. Repeated indiscriminate insecticide sprays also kill beneficial insects and make whiteflies resistant.",
            warningNoteSd = "وائرس لڳڻ کان پوءِ ڪو به اسپري، اضافي يوريا يا ٽانڪ مڙيل پنن کي سڌو نٿو ڪري سگهي. بي دڙڪ اسپري سان دوست جيت مري وڃن ٿا ۽ سفيد مَک وڌيڪ طاقتور ٿي وڃي ٿي.",
            actionStepsEn = listOf(
                "Early Sowing & Tolerant Varieties: Sow CLCuV-tolerant varieties recommended by Sindh Agriculture Department early in the season.",
                "Whitefly Management: Monitor underside of leaves weekly; spray only when whitefly reaches Economic Threshold Level (5 adults/leaf).",
                "Weed Sanitation: Destroy alternate host weeds (like Datura, Okra remnants, and wild herbs) along field bunds and water channels.",
                "Balanced Fertilizer: Avoid excessive nitrogen (urea), which makes leaves soft and attractive to whiteflies — balance with potassium.",
                "Remove Early Sick Plants: Rogue heavily stunted infected plants during the first 30–40 days to cut inoculum."
            ),
            actionStepsSd = listOf(
                "اڳي پوکائي ۽ قوت مدافعت وارو ٻج: سنڌ زراعت کاتي جا تجويز ڪيل CLCuV برداشت ڪندڙ ٻج وقت سر پوکيو.",
                "سفيد مَک جو ڪنٽرول: هفتيوار پنن جي هيٺيان چڪاس ڪريو ۽ صرف مقرر حد (5 بالغ سفيد مَکيون في پن) تي پہنچڻ تي اسپري ڪريو.",
                "گند گاهه جي صفائي: ٻني جي ٻنن ۽ واهن جي ڪنارن مان متبادل ميزبان گاهه ۽ ڀنڊي جا باقيات صاف ڪريو.",
                "متوازن ڀاڻ: وڌيڪ يوريا کان پرهيز ڪريو ڇو ته اهو پنن کي نرم ڪري سفيد مَک کي سڏي ٿو — پوٽاش جو توازن رکو.",
                "شروعاتي بيمار ٻوٽا ڪڍڻ: پهرين 30 کان 40 ڏينهن اندر سخت متاثر ٻوٽا پٽي ٻاهر ڪريو."
            )
        ),
        CropDiseaseEntry(
            id = "tomato_chilli_leaf_curl",
            cropEn = "Tomato & Chilli",
            cropSd = "ٽماٽر ۽ مرچ",
            categories = listOf(CropFilterCategory.TOMATO_CHILLI),
            nameEn = "Leaf Curl Virus (ToLCV)",
            nameSd = "مرچ ۽ ٽماٽر جو پتي مڙڻ",
            status = DiseaseCureStatus.NO_DIRECT_CURE,
            statusLabelEn = "No Direct Cure — Don't Waste Money on Sprays",
            statusLabelSd = "سڌو علاج ناهي — دوائن تي خرچ نه ڪريو",
            shortSymptomEn = "Severe yellowing, upward curling of leaves, bushy stunted plants, and flower drop.",
            shortSymptomSd = "پنن جو پيلو ٿيڻ، مٿي مڙڻ، ٻوٽي جو ٻوڙي جيان سڪڙجڻ ۽ گلن جو ڪِرڻ.",
            keySymptomsEn = listOf(
                "Leaf edges curl sharply upward or crinkle inward; leaf size becomes tiny.",
                "Margins and areas between veins turn pale yellow or chlorotic.",
                "Plants stop growing taller, look bushy, and drop flowers without setting fruit.",
                "Early nursery infection can cause up to 80–100% yield loss."
            ),
            keySymptomsSd = listOf(
                "پنن جا ڪنارا تيزي سان مٿي مڙي وڃن ٿا ۽ پنن جي سائيز تمام ننڍي رهجي وڃي ٿي.",
                "پنن جا ڪنارا ۽ نسن جي وچ وارو حصو پيلو ٿي وڃي ٿو.",
                "ٻوٽي جي واڌ بيهي وڃي ٿي، ٻوٽو ٻوڙي وانگر لڳي ٿو ۽ گل ڦل بڻجڻ کان اڳ ڪري پون ٿا.",
                "جيڪڏهن نرسري ۾ وائرس لڳي ته 80 کان 100 سيڪڙو پيداوار ضايع ٿي سگهي ٿي."
            ),
            causeAndSpreadEn = "Viral complex spread mainly by Whitefly (and leaf distortion worsened by Thrips/Mites). Infected nurseries are the #1 source of field outbreaks in Sindh.",
            causeAndSpreadSd = "هي وائرس خاص طور تي سفيد مَک (Whitefly) ذريعي پکڙجي ٿو (جڏهن ته ٿرپس ۽ جُوئن سبب پن وڌيڪ خراب ٿين ٿا). سنڌ ۾ بيمار نرسري پکيڙ جو سڀ کان وڏو سبب آهي.",
            warningNoteEn = "No medicine can cure a leaf-curl-infected chilli or tomato plant. Never confuse viral curling with simple nutrient deficiency — save your money by stopping vectors before infection.",
            warningNoteSd = "مرچ يا ٽماٽر جي وائرس متاثر ٻوٽي جو ڪو به اسپري علاج ناهي. وائرس کي خوراڪي کوٽ سمجهي مهانگن ٽانڪن تي پئسا ضايع نه ڪريو.",
            actionStepsEn = listOf(
                "Insect-Net Nurseries: Cover chilli/tomato seedbeds with 40–50 mesh fine insect net right from sowing to transplanting.",
                "Yellow & Blue Sticky Traps: Use 10–12 traps per acre to catch Whitefly (yellow) and Thrips (blue) early.",
                "Rogue Infected Plants: Pull out any curling plants immediately after transplanting before whiteflies feed and spread it.",
                "Border Crops: Plant 2–3 tall rows of maize/sorghum around the field border to slow incoming whiteflies.",
                "Distinguish Mites/Thrips: If leaves curl sharply downward (boat-like) without yellowing mosaic, consult an extension officer for mite/thrips management."
            ),
            actionStepsSd = listOf(
                "نرسري تي جاري (Insect Net): پوک کان منتقلي تائين نرسري کي بارڪ جيت روڪ جاري (40–50 ميش) سان ڍڪيو.",
                "پيلا ۽ نيرن رنگ جا ٽريپ: في ايڪڙ 10 کان 12 پيلا (سفيد مَک لاءِ) ۽ نيرن رنگ جا (ٿرپس لاءِ) چپڪندڙ ڦند لڳايو.",
                "بيمار ٻوٽا ڪڍڻ: چوڪي لڳائڻ کان پوءِ جيڪو به ٻوٽو مڙيل نظر اچي، فوراً پٽي تلف ڪريو.",
                "سرحدي فصل: ٻني جي چوڌاري مڪئي يا جوئر جون 2–3 قطارون لڳايو ته جيئن سفيد مَک اندر اچڻ کان رڪجي.",
                "جُوئن/ٿرپس جو فرق: جيڪڏهن پن هيٺ طرف ٻيڙي وانگر مڙن ته ماهرن کان چڪاس ڪرايو ڇو ته اهو جُوئن يا ٿرپس جو حملو ٿي سگهي ٿو."
            )
        ),
        CropDiseaseEntry(
            id = "wheat_yellow_leaf_rust",
            cropEn = "Wheat",
            cropSd = "ڪڻڪ",
            categories = listOf(CropFilterCategory.WHEAT),
            nameEn = "Yellow / Leaf Rust",
            nameSd = "زرد / پتي جو ڪُٽو",
            status = DiseaseCureStatus.CONTROLLABLE,
            statusLabelEn = "Treatable / Controllable",
            statusLabelSd = "علاج / ڪنٽرول ممڪن آهي",
            shortSymptomEn = "Yellow or orange powdery stripes/pustules along wheat leaves that rub off on fingers.",
            shortSymptomSd = "ڪڻڪ جي پنن تي پيلو يا نارنگي پائوڊر جھڙيون لڪيرون جيڪي آڱرين تي لڳن ٿيون.",
            keySymptomsEn = listOf(
                "Bright yellow to orange powdery pustules arranged in neat stripes parallel to leaf veins.",
                "Rubbing a leaf leaves dusty yellow/orange rust powder on your fingers.",
                "Cool, foggy mornings and dew spread rust rapidly across Sindh wheat belts.",
                "Severe infection dries leaves early, leaving shriveled lightweight grains."
            ),
            keySymptomsSd = listOf(
                "پنن جي نسَن سان گڏ سڌين لڪيرن ۾ پيلو يا نارنگي پائوڊر جيان داغ نظر اچن ٿا.",
                "متاثر پتي کي آڱر سان گسائڻ تي پيلو/نارنگي رنگ آڱر تي لڳي وڃي ٿو.",
                "ٿڌيون صبحون، ڪُوهيڙو ۽ ماڪ ڪُٽي جي بيماري کي تيزي سان پکڙين ٿا.",
                "وڌيڪ حملي جي صورت ۾ پن وقت کان اڳ سڪي وڃن ٿا ۽ داڻو سڪڙيل/هلڪو رهجي وڃي ٿو."
            ),
            causeAndSpreadEn = "Fungal disease (Puccinia striiformis / Puccinia triticina). Spores travel hundreds of kilometers by wind and multiply quickly in cool humid weather (10–20°C).",
            causeAndSpreadSd = "هي هڪ فنگس جي بيماري (Puccinia) آهي، جنهن جا ذرڙا هوا ذريعي سَوين ڪلوميٽر سفر ڪن ٿا ۽ ٿڌي گهميل موسم (10–20 ڊگري) ۾ تيزي سان وڌن ٿا.",
            actionStepsEn = listOf(
                "Resistant Varieties: Always prioritize PARC / Sindh Agriculture approved rust-resistant wheat seeds next season.",
                "Early Scouting: Inspect lower leaves weekly starting mid-January through March, especially near shaded trees and canal banks.",
                "Timely Fungicide Only When Needed: If rust appears early on flag leaves or susceptible plots before grain fill, apply a recommended triazole fungicide (e.g., Propiconazole or Tebuconazole) at extension-approved dosage.",
                "Skip Late Sprays: Do NOT spray fungicide once grain is already hard-dough stage — it wastes money with no yield gain."
            ),
            actionStepsSd = listOf(
                "مضبوط ٻج: هميشه سنڌ زراعت کاتي جي تصديق ٿيل ڪُٽي خلاف مزاحمت رکندڙ ڪڻڪ جو ٻج پوکيو.",
                "وقت سر چڪاس: جنوري جي وچ کان مارچ تائين هفتيوار وڻن جي ڇانو ۽ واهن جي ڪنارن وارن حصن جي چڪاس ڪريو.",
                "ضرورت تي فنگسائڊ: جيڪڏهن جھنڊي پتي (Flag Leaf) تي شروعاتي حملو نظر اچي ته صرف ماهر جي مشوري سان تجويز ڪيل فنگسائڊ (جهڙوڪ Propiconazole يا Tebuconazole) مناسب مقدار ۾ استعمال ڪريو.",
                "دير سان اسپري کان بچو: جڏهن داڻو سخت ٿي چڪو هجي ته اسپري نه ڪريو — ان مان صرف خرچ وڌندو آهي."
            )
        ),
        CropDiseaseEntry(
            id = "rice_bacterial_leaf_blight",
            cropEn = "Rice",
            cropSd = "ڌان (چانور)",
            categories = listOf(CropFilterCategory.RICE),
            nameEn = "Bacterial Leaf Blight (BLB)",
            nameSd = "ڌان جو پتي سڪڻ (BLB)",
            status = DiseaseCureStatus.NO_DIRECT_CURE,
            statusLabelEn = "No Direct Cure — Don't Waste Money on Sprays",
            statusLabelSd = "سڌو علاج ناهي — دوائن تي خرچ نه ڪريو",
            shortSymptomEn = "Water-soaked yellow streaks starting from leaf tips and margins, drying into wavy straw-colored edges.",
            shortSymptomSd = "پتي جي چوٽي ۽ ڪنارن کان پاڻي ڀريل پيليون لڪيرون جيڪي پوءِ لهريدار سڪي وڃن ٿيون.",
            keySymptomsEn = listOf(
                "Water-soaked yellowish lesions start at leaf tips/margins and move downward.",
                "Edges turn wavy pale-yellow then dry gray-white (resembling burning/drought).",
                "In morning dew, tiny yellowish bacterial ooze droplets may appear on leaf cuts.",
                "Worse after heavy rainstorms, strong winds, and high urea application."
            ),
            keySymptomsSd = listOf(
                "پتي جي نوڪ ۽ ڪنارن کان آليون پيليون لڪيرون شروع ٿي هيٺ طرف وڌن ٿيون.",
                "ڪنارا لهريدار پيلا ٿي پوءِ اڇي-ڀوري رنگ جا سڪي وڃن ٿا.",
                "صبح جي ماڪ ۾ پتي جي داغن تي هلڪا پيلا بئڪٽيريا جا ڦڙا نظر اچي سگهن ٿا.",
                "تيز برسات، هوا ۽ وڌيڪ يوريا ڀاڻ کان پوءِ هي بيماري تيزي سان وڌي ٿي."
            ),
            causeAndSpreadEn = "Bacteria (Xanthomonas oryzae) entering through wind-damaged leaf tips and cuts. Spreads fast through splashing rain, standing infected irrigation water, and excess nitrogen.",
            causeAndSpreadSd = "هي بئڪٽيريا (Xanthomonas oryzae) جي بيماري آهي، جيڪا هوا سان ڦاٽل پنن جي ذريعي داخل ٿئي ٿي. برساتي ڦڙن، بيٺل پاڻي ۽ وڌيڪ نائٽروجن (يوريا) سان تيزي سان پکڙجي ٿي.",
            warningNoteEn = "No chemical fungicide cures Bacterial Leaf Blight in the field. Avoid spending money on unnecessary fungicide sprays against a bacterial outbreak.",
            warningNoteSd = "عام فنگسائڊ اسپري سان ڌان جو پتي سڪڻ (بئڪٽيريا جي بيماري) ٺيڪ نٿو ٿئي. فنگسائڊ دوائن تي پئسا ضايع نه ڪريو.",
            actionStepsEn = listOf(
                "Stop Excess Urea: Do NOT top-dress heavy nitrogen/urea during active outbreak; apply balanced potash (MOP/SOP) to strengthen leaf tissue.",
                "Proper Drainage: Drain excess stagnant water temporarily if practical to slow bacterial movement from field to field.",
                "Weed & Stubble Control: Clear wild rice grasses along water channels and plow under infected stubble after harvest.",
                "Resistant Seed Next Season: Plant BLB-tolerant rice varieties recommended for Upper and Lower Sindh."
            ),
            actionStepsSd = listOf(
                "يوريا بند ڪريو: حملي دوران وڌيڪ يوريا بلڪل نه ڏيو؛ پنن کي مضبوط ڪرڻ لاءِ متوازن پوٽاش استعمال ڪريو.",
                "پاڻي جي نيڪال: جتي ممڪن هجي، وڌيڪ بيٺل پاڻي عارضي طور نيڪال ڪريو ته جيئن بيماري ٻين ٻنين ۾ نه پکڙجي.",
                "گند گاهه ۽ بُسي جي صفائي: واھن تان جهنگلي ڌان جا گاهه صاف ڪريو ۽ ڪٽائي کان پوءِ بيمار باقيات دفن/هر ڏئي هٽايو.",
                "ايندڙ فصل لاءِ مزاحمتي ٻج: مٿين ۽ هيٺين سنڌ لاءِ تجويز ڪيل BLB برداشت ڪندڙ ڌان جو ٻج استعمال ڪريو."
            )
        ),
        CropDiseaseEntry(
            id = "mango_malformation_sudden_death",
            cropEn = "Mango",
            cropSd = "انب",
            categories = listOf(CropFilterCategory.MANGO),
            nameEn = "Mango Malformation / Sudden Death",
            nameSd = "انب جو گُڇو / اوچتو سڪڻ",
            status = DiseaseCureStatus.CONTROLLABLE,
            statusLabelEn = "Treatable / Controllable",
            statusLabelSd = "علاج / ڪنٽرول ممڪن آهي",
            shortSymptomEn = "Compact cauliflower-like flower bunches failing to set fruit, gum oozing, and sudden branch dieback.",
            shortSymptomSd = "گلن جا گُڇا گوبي وانگر سخت ٿي وڃڻ، کير/گوند وهڻ ۽ ٽارين جو اوچتو سڪڻ.",
            keySymptomsEn = listOf(
                "Floral malformation turns panicles into dense, stubby, compact green bunches that never produce normal mangoes.",
                "Sudden death (dieback) shows gum oozing from trunk/bark, dark staining inside wood, and whole branches rapidly wilting while dried leaves stay attached.",
                "Bark beetle pinholes often appear on stressed trunks."
            ),
            keySymptomsSd = listOf(
                "گلن جي بيماري (Malformation) ۾ ٻور گوبي وانگر گهاٽي سائي گُڇي ۾ تبديل ٿي وڃي ٿو ۽ ميوو نٿو ٺهي.",
                "اوچتو سڪڻ (Sudden Death) ۾ ٿڙ مان گوند نڪري ٿو، ڪاٺي اندر کان ڪاري ٿئي ٿي ۽ سڪل پنن سميت سڄيون ٽاريون سڪي وڃن ٿيون.",
                "ڪمزور ٿڙن تي بارڪ بيٽل (ڪِيڙن) جا ننڍا سوراخ پڻ نظر اچن ٿا."
            ),
            causeAndSpreadEn = "Fungal pathogens (Fusarium mangiferae for malformation; Ceratocystis fimbriata / Lasiodiplodia for sudden death), spread by pruning tools, bark beetles, and flood irrigation splashing trunk wounds.",
            causeAndSpreadSd = "هي فنگس جي بيماريون آهن، جيڪي اڻ ڌوتل ڪٽڻ وارن اوزارن، ٿڙ جي ڪيڙي (Bark Beetle) ۽ ٻوڏي آبپاشي ذريعي زخمي ٿڙن مان پکڙجن ٿيون.",
            actionStepsEn = listOf(
                "Prune Below Infection: Cut malformed panicles and dying branches 15–20 cm (6–8 inches) below visible dark wood or symptom line.",
                "Burn Prunings: Remove and burn cut infected branches outside the orchard immediately.",
                "Disinfect Tools: Wipe pruning saws/shears with bleach solution or spirit between every single tree.",
                "Seal Wounds & Avoid Trunk Water: Paint large cut ends with Bordeaux paste and build small soil rings so flood water does not directly touch tree trunks.",
                "Orchard Hygiene: Control bark beetles and avoid deep plowing near root zones that wounds roots."
            ),
            actionStepsSd = listOf(
                "15–20 سينٽي ميٽر هيٺان ڪٽائي: بيمار گُڇن ۽ سڪندڙ ٽارين کي متاثر حصي کان 15–20 سينٽي ميٽر هيٺ صاف ڪاٺي تائين ڪٽيو.",
                "ڪٽيل ٽاريون ساڙيو: ڪٽيل بيمار ٽارين کي باغ کان ٻاهر کڻي فوراً ساڙي ڇڏيو.",
                "اوزارن جي صفائي: هر وڻ کان پوءِ آري ۽ قينچي کي بليچ يا اسپرٽ سان صاف ڪريو.",
                "زخمن تي پيسٽ ۽ پاڻي کان بچاءُ: ڪٽيل هنڌن تي بورڊيڪس پيسٽ لڳايو ۽ ٿڙ جي چوڌاري مٽي جو گهيرو ٺاهيو ته سڌو پاڻي ٿڙ کي نه لڳي.",
                "باغ جي صفائي: ٿڙ جي ڪيڙي جو ڪنٽرول رکو ۽ پاڙن جي ويجهو اونهي هر کان بچو."
            )
        ),
        CropDiseaseEntry(
            id = "sugarcane_red_rot",
            cropEn = "Sugarcane",
            cropSd = "ڪمند",
            categories = listOf(CropFilterCategory.SUGARCANE),
            nameEn = "Red Rot",
            nameSd = "ڪمند جو ڳاڙهو سڙڻ",
            status = DiseaseCureStatus.NO_DIRECT_CURE,
            statusLabelEn = "No Direct Cure — Don't Waste Money on Sprays",
            statusLabelSd = "سڌو علاج ناهي — دوائن تي خرچ نه ڪريو",
            shortSymptomEn = "Reddened internal stalk crossed with white horizontal bands and a sour/alcohol-like smell.",
            shortSymptomSd = "ڪمند جي اندرين ڀاڱي جو ڳاڙهو ٿيڻ، اڇيون پٽيون ۽ کٽو/بدبودار واس اچڻ.",
            keySymptomsEn = listOf(
                "Third or fourth leaf from the top turns yellow and dries along margins.",
                "Splitting the cane stalk lengthwise reveals reddened tissue interrupted by white transverse spots/bands.",
                "Affected stalks emit a distinct sour, fermented (alcohol-like) odor.",
                "Hollow cavities with grayish mold form in late stages."
            ),
            keySymptomsSd = listOf(
                "چوٽي کان ٽيون يا چوٿون پن پيلو ٿي ڪنارن کان سڪڻ لڳندو آهي.",
                "ڪمند کي ڊيگهه ۾ چيرڻ تي اندر ڳاڙهو رنگ ۽ اڇيون آڏيون پٽيون صاف نظر اچن ٿيون.",
                "متاثر ڪمند مان کٽو/سڙيل شراب جهڙو بدبودار واس ايندو آهي.",
                "وڌيڪ بيماري ۾ اندر خالي خال ۽ ڀورو فنگس ٺهي پوندو آهي."
            ),
            causeAndSpreadEn = "Fungal disease (Colletotrichum falcatum) carried primarily inside infected seed setts and surviving in crop debris and irrigation water.",
            causeAndSpreadSd = "هي فنگس (Colletotrichum falcatum) جي بيماري آهي، جيڪا خاص طور تي بيمار ٻج (پُورين) جي اندر هوندي آهي ۽ باقيات يا آبپاشي جي پاڻي سان پکڙجي ٿي.",
            warningNoteEn = "No foliar spray can reach or cure Red Rot deep inside sugarcane stalks. Never keep ratoon crops from an infected field or sell/reuse setts from it.",
            warningNoteSd = "ڪو به مٿان وارو اسپري ڪمند جي اندرين ڳاڙهي سڙڻ کي ختم نٿو ڪري سگهي. متاثر ٻني جو مُونڍو (Ratoon) نه رکو ۽ نه وري ان مان ٻج کڻو.",
            actionStepsEn = listOf(
                "Uproot & Burn Clumps: Dig out whole diseased clumps carefully and burn them immediately outside the field.",
                "Never Reuse Infected Seed: Select clean, disease-free seed setts from healthy nurseries only; inspect cut ends for any redness.",
                "Avoid Water Runoff: Prevent irrigation water from flowing out of an infected block into healthy cane fields.",
                "Crop Rotation: Rotate heavily infected land with non-host crops (like wheat, berseem, or legumes) for 1–2 years."
            ),
            actionStepsSd = listOf(
                "بيمار ٻوڙا پٽي ساڙيو: متاثر ڪمند جا پورا ٻوڙا پاڙان پٽي ٻني کان ٻاهر ساڙي ڇڏيو.",
                "بيمار ٻج بلڪل استعمال نه ڪريو: صرف صحتمند نرسري مان صاف پُوريون چونڊيو ۽ ڪٽيل ڪنارا چيڪ ڪريو ته ڳاڙها نه هجن.",
                "پاڻي جي روڪٿام: بيمار پلاٽ مان پاڻي صحتمند ڪمند جي پلاٽ ڏانهن نه وڃڻ ڏيو.",
                "فصل جي ڦيري: سخت متاثر زمين تي 1 کان 2 سال ٻيو فصل (جهڙوڪ ڪڻڪ، برسيم يا داليون) پوکيو."
            )
        ),
        CropDiseaseEntry(
            id = "fusarium_wilt",
            cropEn = "Melon / Chilli / Tomato",
            cropSd = "گدرو / مرچ / ٽماٽر",
            categories = listOf(CropFilterCategory.MELON, CropFilterCategory.TOMATO_CHILLI),
            nameEn = "Fusarium Wilt",
            nameSd = "سڪڙو / فنگس (Fusarium Wilt)",
            status = DiseaseCureStatus.NO_DIRECT_CURE,
            statusLabelEn = "No Direct Cure — Don't Waste Money on Sprays",
            statusLabelSd = "سڌو علاج ناهي — دوائن تي خرچ نه ڪريو",
            shortSymptomEn = "Sudden drooping and yellowing often starting on one side/branch of the plant, even when soil is wet.",
            shortSymptomSd = "زمين آلي هجڻ باوجود ٻوٽي يا هڪ پاسي جي شاخ جو اوچتو پيلو ٿي مرجهائجي وڃڻ.",
            keySymptomsEn = listOf(
                "Lower leaves yellow and droop first — frequently on just one side of the plant or single runner/vine.",
                "Plants wilt harshly in midday sun and briefly recover at night before dying completely.",
                "Cutting the base of the stem near soil shows brown discolored vascular rings inside the tissue."
            ),
            keySymptomsSd = listOf(
                "هيٺيان پن پهرين پيلا ٿي جهڪي وڃن ٿا — گهڻو ڪري ٻوٽي يا ول جي هڪ پاسي کان شروعات ٿئي ٿي.",
                "منجهند جي اس ۾ ٻوٽو مرجهائجي وڃي ٿو ۽ رات جو ٿورو ٺيڪ لڳندو آهي، پر آخر سڪي مري وڃي ٿو.",
                "ٿڙ کي زمين وٽان ڪٽي ڏسڻ سان اندر ناسي/ڀوري رنگ جون رڳون نظر اچن ٿيون."
            ),
            causeAndSpreadEn = "Soil-borne fungus (Fusarium oxysporum) that blocks water vessels inside the stem and survives for years in soil, especially under waterlogging and warm roots.",
            causeAndSpreadSd = "هي مٽي ۾ رهندڙ فنگس (Fusarium oxysporum) آهي، جيڪو ٻوٽي اندر پاڻي جون ناليون بند ڪري ڇڏي ٿو. هي فنگس خاص طور تي پاڻي بيهڻ واري زمين ۾ ڪيترن سالن تائين زنده رهي ٿو.",
            warningNoteEn = "Once a plant is wilting from Fusarium inside its stem vessels, foliar sprays CANNOT cure it. Stop dumping expensive random drenches on dead/dying plants and focus on soil prevention.",
            warningNoteSd = "هڪ دفعو فنگس ٿڙ جي نالين ۾ پهچي وڃي ته مٿان وارن اسپرن سان ٻوٽو ٻيهر زنده نٿو ٿي سگهي. سڪندڙ ٻوٽن تي مهانگو خرچ بند ڪريو ۽ زمين جي بچاءُ تي ڌيان ڏيو.",
            actionStepsEn = listOf(
                "Avoid Waterlogging: Grow on raised beds with crisp furrow drainage so standing water never sits around the stem base.",
                "Pre-Sowing Seed Treatment: Treat seeds with Trichoderma bio-fungicide or recommended protective seed treatment before sowing.",
                "Crop Rotation: Rotate away from melon/chilli/tomato in infected fields for 3+ years (use cereals or fodder).",
                "Remove Dead Vines: Pull out wilted plants carefully without shaking contaminated soil onto healthy ridges."
            ),
            actionStepsSd = listOf(
                "پاڻي بيهڻ نه ڏيو: فصل هميشه اُچن بنڊن (Raised Beds) تي پوکيو ته جيئن پاڻي ٿڙ وٽ نه بيهي.",
                "پوک کان اڳ ٻج جو علاج: ٻج پوکڻ کان اڳ ٽرائيڪوڊرما (Trichoderma) يا ماهرن جي تجويز ڪيل محفوظ دوا سان ٻج کي علاج ڪريو.",
                "فصلن جي ڦيري: بيمار ٻني ۾ گدرو، مرچ يا ٽماٽر گهٽ ۾ گهٽ 3 سال ٻيهر نه پوکيو — ڪڻڪ يا چارو پوکيو.",
                "سڪل ٻوٽا ڪڍڻ: مري ويل ٻوٽا احتياط سان پٽي باھ ڏيو ته متاثر مٽي صحتمند قطارن تي نه پوي."
            )
        ),
        CropDiseaseEntry(
            id = "onion_purple_blotch",
            cropEn = "Onion",
            cropSd = "بصر",
            categories = listOf(CropFilterCategory.ONION),
            nameEn = "Purple Blotch",
            nameSd = "بصر جو جامني داغ",
            status = DiseaseCureStatus.CONTROLLABLE,
            statusLabelEn = "Treatable / Controllable",
            statusLabelSd = "علاج / ڪنٽرول ممڪن آهي",
            shortSymptomEn = "Small water-soaked spots turning purplish-brown with a bright yellow halo on onion leaves.",
            shortSymptomSd = "بصر جي پنن تي ننڍا آلا داغ جيڪي جامني-ناسي ٿي پويان پيلي گهيري سان نظر اچن ٿا.",
            keySymptomsEn = listOf(
                "Small sunken white/water-soaked specks enlarge into purple or dark brown oval blotches.",
                "A prominent yellow halo surrounds active purple lesions.",
                "Leaves weaken, bend over, and dry from tips down, reducing bulb size and storage life."
            ),
            keySymptomsSd = listOf(
                "ننڍا اڇا/آلا داغ وڏا ٿي جامني يا گهاٽي ناسي رنگ جا ڊگها نشان بڻجي وڃن ٿا.",
                "داغن جي چوڌاري پيلي رنگ جو گهيرو صاف نظر اچي ٿو.",
                "پن ڪمزور ٿي ٽٽي/جهڪي پون ٿا ۽ نوڪ کان سڪي وڃن ٿا، جنهن سان بصر جو ڳنڍو ننڍو رهجي وڃي ٿو."
            ),
            causeAndSpreadEn = "Fungus (Alternaria porri) favored by high humidity, morning dew, dense planting, and thrips leaf wounds in Sindh onion belts.",
            causeAndSpreadSd = "هي فنگس (Alternaria porri) جي بيماري آهي، جيڪا گهميل هوا، صبح جي ماڪ، گهاٽي پوکائي ۽ ٿرپس جي زخمن سبب تيزي سان پکڙجي ٿي.",
            actionStepsEn = listOf(
                "Proper Spacing & Airflow: Avoid overcrowding plants so dew dries quickly in the morning sun.",
                "Good Drainage & Balanced Irrigation: Irrigate cleanly without leaving soggy standing pools; avoid late-evening overhead wetting.",
                "Control Thrips: Thrips create entry wounds for Purple Blotch — keeping thrips low prevents outbreaks.",
                "Preventive Fungicide in Humid Weather: When prolonged fog/humidity persists, consult extension staff for a protective fungicide (with sticker/spreader so spray sticks to waxy onion leaves)."
            ),
            actionStepsSd = listOf(
                "مناسب وٿي ۽ هوا: ٻوٽا گهاٽا نه پوکيو ته جيئن صبح جي اس سان ماڪ جلدي سڪي وڃي.",
                "نيڪال ۽ صحيح آبپاشي: ٻني ۾ پاڻي بيهڻ نه ڏيو ۽ شام جو دير سان پاڻي لڳائڻ کان بچو.",
                "ٿرپس جو ڪنٽرول: ٿرپس پنن تي زخم ڪن ٿا جتان فنگس داخل ٿئي ٿي — ٿرپس کي قابو ۾ رکو.",
                "گهميل موسم ۾ حفاظتي اسپري: لگاتار ڪُوهيڙي يا گهم ۾ ماهر جي مشوري سان حفاظتي فنگسائڊ استعمال ڪريو (چپڪڻ وارو اسٽيڪر ملايو ڇو ته بصر جا پن لَسڻا هوندا آهن)."
            )
        )
    )
}
