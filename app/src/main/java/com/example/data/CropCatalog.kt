package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class SindhCropInfo(
    val id: String,
    val nameSd: String,
    val nameEn: String,
    val seasonSd: String,
    val seasonEn: String,
    @DrawableRes val localDrawableRes: Int? = null,
    val imageUrl: String = "",
    val soilSd: String,
    val soilEn: String,
    val waterSd: String,
    val waterEn: String,
    val summarySd: String,
    val summaryEn: String,
    val accentColorHex: Long,
    val commonDiseases: List<DiseaseScanReport> = emptyList()
)

data class DiseaseScanReport(
    val diseaseNameSd: String,
    val diseaseNameEn: String,
    val confidenceLabel: String = "",
    val similarDiseases: List<String> = emptyList(),
    val identificationDetailsSd: String,
    val identificationDetailsEn: String,
    val impactLossSd: String,
    val impactLossEn: String,
    val mainCauseSd: String,
    val mainCauseEn: String,
    val treatmentPesticidesSd: String,
    val treatmentPesticidesEn: String,
    val organicPreventionSd: String,
    val organicPreventionEn: String,
    val cropNameEn: String = "",
    val cropNameSd: String = ""
)

object SindhCropCatalog {

    val defaultCrops: List<SindhCropInfo> = listOf(
        SindhCropInfo(
            id = "okra",
            nameSd = "ڀينڊي",
            nameEn = "Okra (Bhindi)",
            seasonSd = "خريف ۽ بهار (فيبروري – جولاءِ)",
            seasonEn = "Kharif & Spring (Feb – Jul)",
            localDrawableRes = R.drawable.img_crop_okra_1798216167518,
            soilSd = "زورآور لوم ۽ هلڪي وارياسي مٽي جنهن ۾ پاڻي نڪاسي سٺي هجي.",
            soilEn = "Fertile well-drained loamy or sandy-loam soil.",
            waterSd = "گرمي ۾ هر 4 کان 6 ڏينهن بعد هلڪو پاڻي.",
            waterEn = "Light irrigation every 4–6 days during warm weather.",
            summarySd = "ڀينڊي سنڌ جي اهم سبزي آهي جيڪا گرم موسم ۾ تيزي سان پيداوار ڏئي ٿي.",
            summaryEn = "Okra is a high-value Sindh vegetable thriving in warm climates with quick harvest cycles.",
            accentColorHex = 0xFF15803D,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "پيلا رڳن وارو وائرس (YVMV)",
                    diseaseNameEn = "Yellow Vein Mosaic Virus (YVMV)",
                    similarDiseases = listOf("Nitrogen Deficiency (نائٽروجن جي کوٽ)", "Spider Mite Yellowing (جؤرن جو حملو)", "Leafhopper Burn (ساوِي ماڪوڙي جو نقصان)"),
                    identificationDetailsSd = "پنن جون رڳون پيليون ٿي وينديون آهن ۽ پنن جو رنگ ڦڪو پئجي ويندو آهي. ڀينڊيون ننڍيون ۽ سخت رهجي وڃن ٿيون.",
                    identificationDetailsEn = "Veins turn bright yellow forming a net pattern across leaves; pods remain stunted, pale, and tough.",
                    impactLossSd = "شروعاتي حملي جي صورت ۾ 50٪ کان 80٪ تائين پيداوار جو نقصان ٿي سگهي ٿو.",
                    impactLossEn = "Early-stage infection can reduce marketable yield by 50% to 80%.",
                    mainCauseSd = "اڇي مک (Whitefly) ذريعي پکڙجندڙ وائرس، خاص طور تي گرم ۽ خشک موسم ۾.",
                    mainCauseEn = "Viral infection transmitted primarily by whiteflies (Bemisia tabaci).",
                    treatmentPesticidesSd = "اڇي مک کي روڪڻ لاءِ اميڊاڪلوپرڊ (Imidacloprid) 200ml يا ايسيٽاميپرڊ (Acetamiprid) زرعي ماهر جي صلاح سان استعمال ڪريو.",
                    treatmentPesticidesEn = "Control whitefly vectors using Imidacloprid or Acetamiprid at label-recommended dosage.",
                    organicPreventionSd = "نيم جي تيل (Neem Oil) جو اسپري هفتي ۾ هڪ ڀيرو ڪريو، پيلا چپچپا ٽريپ لڳايو ۽ متاثر ٻوٽا فوري ڪڍي تلف ڪريو.",
                    organicPreventionEn = "Spray Neem Oil weekly, install yellow sticky traps, plant resistant hybrids, and rogue out infected plants early.",
                    cropNameSd = "ڀينڊي",
                    cropNameEn = "Okra"
                )
            )
        ),
        SindhCropInfo(
            id = "wheat",
            nameSd = "ڪڻڪ",
            nameEn = "Wheat (Gandum)",
            seasonSd = "ربيع (نومبر – اپريل)",
            seasonEn = "Rabi (Nov – Apr)",
            localDrawableRes = R.drawable.img_crop_wheat_1798216168444,
            soilSd = "پڪي لوم ۽ دريائي زرخيز مٽي (pH 6.5–7.8).",
            soilEn = "Clay-loam alluvial soil with balanced drainage.",
            waterSd = "تاجي پاڙ، سڪي وقت، ۽ داڻي ڀرڻ وقت 4–5 ضروري پاڻي.",
            waterEn = "4–5 critical irrigations: crown root, tillering, booting, and grain filling.",
            summarySd = "سنڌ جو سڀ کان وڏو اناج فصل جيڪو ملڪ جي خوراڪي ضرورت پوري ڪري ٿو.",
            summaryEn = "Sindh's primary winter staple crop essential for regional food security.",
            accentColorHex = 0xFFD97706,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "پيلو/ڀورو ڪنگي روڳ",
                    diseaseNameEn = "Wheat Yellow / Stripe Rust",
                    similarDiseases = listOf("Leaf Rust (پنن جو ڳاڙهو زنگ)", "Nitrogen Deficiency", "Septoria Leaf Blotch"),
                    identificationDetailsSd = "پنن تي پيلن داڻن جهڙيون لائينون ٺهي وينديون آهن جن کي آڱر لائڻ سان زرد پائوڊر لڳي ٿو.",
                    identificationDetailsEn = "Bright yellow-orange pustules arranged in narrow parallel stripes along leaf blades.",
                    impactLossSd = "سنگين حملي ۾ داڻا سُڪي ويندا آهن ۽ 30٪ کان 60٪ تائين پيداوار گهٽجي ٿي.",
                    impactLossEn = "Severe outbreaks shrivel grain and can cut yields by 30% to 60%.",
                    mainCauseSd = "ٿڌي ۽ نمي واري موسم ۾ فنگس (Puccinia striiformis) هوا ذريعي پکڙجي ٿي.",
                    mainCauseEn = "Airborne fungus thriving in cool (10–20°C), humid, dewy mornings.",
                    treatmentPesticidesSd = "پروپيڪونازول (Propiconazole) يا ٽيبيوڪونازول (Tebuconazole) 200ml في ايڪڙ جي حساب سان اسپري ڪريو.",
                    treatmentPesticidesEn = "Apply Propiconazole or Tebuconazole fungicide promptly upon detecting early pustules.",
                    organicPreventionSd = "مزاحمتي ٻج (جهڙوڪ TD-1, Akbar-19) پوکيو، گهڻي يوريا کان بچو ۽ ٻوٽن جي وچ ۾ هوا لاءِ فاصلو رکو.",
                    organicPreventionEn = "Use rust-resistant certified seed, avoid excessive nitrogen fertilizer, and clear volunteer wheat weeds.",
                    cropNameSd = "ڪڻڪ",
                    cropNameEn = "Wheat"
                )
            )
        ),
        SindhCropInfo(
            id = "cotton",
            nameSd = "ڪپھ",
            nameEn = "Cotton (Kapas)",
            seasonSd = "خريف (اپريل – آڪٽوبر)",
            seasonEn = "Kharif (Apr – Oct)",
            localDrawableRes = R.drawable.img_crop_cotton_1798216167468,
            soilSd = "اونهي زرخيز لوم مٽي جيڪا گرمي ۽ پاڻي سٺي نموني برداشت ڪري.",
            soilEn = "Deep fertile loam soil with strong root aeration.",
            waterSd = "هر 12 کان 15 ڏينهن بعد، گلن ۽ ٽينڊن وقت پاڻي نه روڪيو.",
            waterEn = "Irrigate every 12–15 days, avoiding moisture stress during flowering and boll set.",
            summarySd = "سنڌ جو اڇو سون، جيڪو ٽيڪسٽائيل صنعت جو بنيادي سهارو آهي.",
            summaryEn = "Known as Sindh's white gold, supporting farmers and Pakistan's textile economy.",
            accentColorHex = 0xFF0284C7,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "گلابي ٻوريو (Pink Bollworm)",
                    diseaseNameEn = "Cotton Pink Bollworm",
                    similarDiseases = listOf("American Bollworm (آمريڪي ٻوريو)", "Spotted Bollworm", "Whitefly Leaf Curl (CLCuV)"),
                    identificationDetailsSd = "گل روزيٽ (بند گلابي) شڪل جا ٿي ويندا آهن ۽ ٽينڊي اندر گلابي رنگ جو ڪيڙو داڻا کائي ٿو.",
                    identificationDetailsEn = "Rosette-shaped twisted flowers and small exit holes in bolls revealing pinkish larvae inside.",
                    impactLossSd = "وقت سر روڪ نه ٿئي ته 40٪ کان 70٪ ٽينڊا خراب ٿي سگهن ٿا.",
                    impactLossEn = "Unchecked infestations damage 40% to 70% of developing cotton bolls and ruin lint quality.",
                    mainCauseSd = "بقايا ٻوٽن ۽ ٻج ۾ لڪيل پيءُ/مادي پروانن مان پيدا ٿيندڙ ڪيڙو.",
                    mainCauseEn = "Overwintering larvae surviving inside crop residue and unheated seed stocks.",
                    treatmentPesticidesSd = "گاما سائيھيلوٿرن يا ٽرائيزوفوس (Triazophos) جو اسپري فيرومون ٽريپ جي نتيجن موجب ڪريو.",
                    treatmentPesticidesEn = "Time targeted insecticide sprays (e.g., Triazophos or Emamectin benzoate) using pheromone trap thresholds.",
                    organicPreventionSd = "فصل کانپوءِ ٻوٽن جا ٻارها تلف ڪريو، فيرومون ٽريپ لڳايو ۽ ٽرائيڪوگراما (Trichogramma) دوست ڪيڙا ڇڏيو.",
                    organicPreventionEn = "Install pheromone traps, release Trichogramma bio-control cards, and destroy leftover stalks after harvest.",
                    cropNameSd = "ڪپھ",
                    cropNameEn = "Cotton"
                )
            )
        ),
        SindhCropInfo(
            id = "rice",
            nameSd = "ساريون / چانور",
            nameEn = "Rice (Chawal)",
            seasonSd = "خريف (جون – نومبر)",
            seasonEn = "Kharif (Jun – Nov)",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7b/Green_rice_field.jpg/800px-Green_rice_field.jpg",
            soilSd = "پڪي چڪني مٽي جيڪا پاڻي روڪي سگهي.",
            soilEn = "Heavy clay soil capable of holding standing water.",
            waterSd = "نرسري منتقلي کانپوءِ 2 کان 3 انچ مسلسل پاڻي.",
            waterEn = "Maintain 2–3 inches shallow water depth during vegetative growth.",
            summarySd = "لاڙڪاڻو، شڪارپور ۽ بدين سنڌ جا وڏا سارين جا علائقا آهن.",
            summaryEn = "Major kharif grain crop across Larkana, Shikarpur, Badin, and Sujawal.",
            accentColorHex = 0xFF0F766E,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "چانورن جو بلاسٽ (Rice Blast)",
                    diseaseNameEn = "Rice Blast Disease",
                    similarDiseases = listOf("Brown Spot (ڀورا داغ)", "Bacterial Leaf Blight", "Sheath Blight"),
                    identificationDetailsSd = "پنن تي اک جي شڪل (هيرا/ڊائمنڊ) جا راک رنگا داغ جن جا ڪنارا ڀورا هوندا آهن.",
                    identificationDetailsEn = "Spindle or diamond-shaped gray-centered lesions with dark brown borders on leaves and necks.",
                    impactLossSd = "ڳچي واري حملي ۾ سنگ خالي رهجي وڃن ٿا ۽ 30٪–50٪ نقصان ٿئي ٿو.",
                    impactLossEn = "Neck blast causes unfilled panicles and 30%–50% yield loss.",
                    mainCauseSd = "وڌيڪ نائٽروجن ۽ نمي سبب فنگس (Magnaporthe oryzae).",
                    mainCauseEn = "Fungal pathogen aggravated by excessive urea, high humidity, and prolonged dew.",
                    treatmentPesticidesSd = "ٽرائي سائيڪلازول (Tricyclazole) يا ايزوڪسي اسٽروبن جو اسپري زرعي هدايتن مطابق.",
                    treatmentPesticidesEn = "Apply Tricyclazole or Azoxystrobin fungicide at early booting if lesions spread.",
                    organicPreventionSd = "ٻج کي صاف پاڻي ۽ ٽرائيڪوڊرما سان علاج ڪريو، نائٽروجن متوازن ڏيو ۽ ٻني سڪائڻ جي واري رکو.",
                    organicPreventionEn = "Practice balanced fertilization, use resistant varieties, and alternate wetting and drying (AWD).",
                    cropNameSd = "چانور",
                    cropNameEn = "Rice"
                )
            )
        ),
        SindhCropInfo(
            id = "melon",
            nameSd = "گدرو / خربوزو",
            nameEn = "Melon (Gidro)",
            seasonSd = "بهار ۽ گرمي (فيبروري – مئي)",
            seasonEn = "Spring & Summer (Feb – May)",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/28/Cantaloupes.jpg/800px-Cantaloupes.jpg",
            soilSd = "هلڪي وارياسي لوم مٽي جنهن ۾ گوبر جي ڀاڻ شامل هجي.",
            soilEn = "Well-drained sandy loam enriched with organic compost.",
            waterSd = "هر 5 کان 7 ڏينهن بعد، ميوو پچڻ وقت پاڻي گهٽايو.",
            waterEn = "Every 5–7 days; reduce watering near ripening for maximum sweetness.",
            summarySd = "سنڌ جا گدرا پنهنجي مٺاس ۽ خوشبو سبب پوري پاڪستان ۾ مشهور آهن.",
            summaryEn = "Sweet Sindh melons thrive on sunny beds with strong market demand in summer.",
            accentColorHex = 0xFFEA580C,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "پائوڊري ملڊيو (اڇو ڦڦوند)",
                    diseaseNameEn = "Powdery Mildew",
                    similarDiseases = listOf("Downy Mildew", "Red Pumpkin Beetle", "Fruit Fly"),
                    identificationDetailsSd = "ولين جي پنن تي اڇي اٽي جهڙو پائوڊر جمي وڃي ٿو، جنهن سان پن سُڪي ڀورڙا ٿي وڃن ٿا.",
                    identificationDetailsEn = "White talcum-like powdery spots covering upper leaf surfaces leading to premature drying.",
                    impactLossSd = "ميوي جو مٺاس گهٽجي ٿو ۽ 25٪ کان 45٪ پيداوار متاثر ٿئي ٿي.",
                    impactLossEn = "Reduces fruit sweetness, sunburn protection, and marketable yield by 25%–45%.",
                    mainCauseSd = "گرم ڏينهن ۽ ٿڌين راتين ۾ فنگس (Podosphaera xanthii).",
                    mainCauseEn = "Airborne fungus favored by dense shade and fluctuating day/night humidity.",
                    treatmentPesticidesSd = "سلفر (Wettable Sulfur) يا ڊائيفيناڪونازول (Difenoconazole) جو هلڪو اسپري.",
                    treatmentPesticidesEn = "Apply wettable sulfur or Difenoconazole fungicide during cooler morning hours.",
                    organicPreventionSd = "کٽي لسي (1 ليٽر + 10 ليٽر پاڻي) يا بيڪنگ سوڊا جو هلڪو اسپري ۽ متاثر پنن کي هٽايو.",
                    organicPreventionEn = "Spray diluted neem oil or baking-soda water mix; avoid overhead sprinkler wetting.",
                    cropNameSd = "گدرو",
                    cropNameEn = "Melon"
                )
            )
        ),
        SindhCropInfo(
            id = "mustard",
            nameSd = "سرنهن",
            nameEn = "Mustard (Sarson)",
            seasonSd = "ربيع (آڪٽوبر – مارچ)",
            seasonEn = "Rabi (Oct – Mar)",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3c/Mustard_fields_in_Punjab.jpg/800px-Mustard_fields_in_Punjab.jpg",
            soilSd = "وچولي کان هلڪي لوم مٽي جيڪا سڪل موسم به سهي وڃي.",
            soilEn = "Medium to light loam with moderate fertility.",
            waterSd = "رڳو 2 کان 3 پاڻي، گلن ۽ ڦرين ٺهڻ وقت اهم.",
            waterEn = "Low water crop: 2–3 irrigations at flowering and pod development.",
            summarySd = "تيل ڏيندڙ فصل، گهٽ خرچ ۽ گهٽ پاڻي ۾ به بهترين آمدني.",
            summaryEn = "Low-input winter oilseed crop bringing strong returns and vibrant yellow fields.",
            accentColorHex = 0xFFCA8A04,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "سرنهن جو ماحو / ايفڊ (Aphid)",
                    diseaseNameEn = "Mustard Aphid (Lipaphis erysimi)",
                    similarDiseases = listOf("Alternaria Blight", "White Rust", "Sawfly Larvae"),
                    identificationDetailsSd = "نرم ٽارين ۽ گلن تي ننڍڙا ساوَا ڪارا جيت ڌنڊا بڻائي رس چوسيندا آهن.",
                    identificationDetailsEn = "Clusters of tiny pale-green soft-bodied insects sucking sap from tender shoots and pods.",
                    impactLossSd = "ڦريون خالي رهجي وڃن ٿيون ۽ 30٪ کان 70٪ تيل ۽ داڻا ضايع ٿين ٿا.",
                    impactLossEn = "Causes flower drop, curled pods, and 30%–70% oilseed yield loss if unchecked.",
                    mainCauseSd = "بادل واري نم موسم ۾ فيبروري–مارچ دوران تيز واڌ ويجهه.",
                    mainCauseEn = "Rapid pest buildup during cool, cloudy late-winter weather.",
                    treatmentPesticidesSd = "ايسيٽاميپرڊ (Acetamiprid) يا اميڊاڪلوپرڊ شام جو اسپري ڪريو (مکيون بچائڻ لاءِ).",
                    treatmentPesticidesEn = "Spray Acetamiprid in late afternoon to protect honeybee pollinators.",
                    organicPreventionSd = "نيم جي تيل + صابڻ وارو پاڻي اسپري ڪريو ۽ اڳواٽ (آڪٽوبر) پوک ڪري حملي کان بچو.",
                    organicPreventionEn = "Sow early, encourage ladybird beetles, and apply neem-soap solution on infested tips.",
                    cropNameSd = "سرنهن",
                    cropNameEn = "Mustard"
                )
            )
        ),
        SindhCropInfo(
            id = "sugarcane",
            nameSd = "ڪمند",
            nameEn = "Sugarcane (Ganna)",
            seasonSd = "بهار ۽ خزان (فيبروري / سيپٽمبر)",
            seasonEn = "Spring & Autumn (Feb / Sep)",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e5/Sugarcane_field.jpg/800px-Sugarcane_field.jpg",
            soilSd = "اونهي، طاقتور ۽ چڱي نڪاسي واري لوم مٽي.",
            soilEn = "Deep rich alluvial soil with good drainage.",
            waterSd = "هر 7 کان 10 ڏينهن گرمين ۾؛ سيءَ ۾ 15 کان 20 ڏينهن بعد.",
            waterEn = "Every 7–10 days in summer; every 15–20 days in winter.",
            summarySd = "ٽنڊو محمد خان، بدين ۽ ماتياري سنڌ جا اهم ڪمند وارا ضلعا آهن.",
            summaryEn = "Key cash crop for Tando Muhammad Khan, Badin, Matiari, and Ghotki sugar mills.",
            accentColorHex = 0xFF059669,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "ڳاڙهو سڙڻ / ريڊ راٽ (Red Rot)",
                    diseaseNameEn = "Sugarcane Red Rot",
                    similarDiseases = listOf("Top Borer (مٿيون ٻوريو)", "Smut (ڪاري روڳ)", "Wilt"),
                    identificationDetailsSd = "ڪمند کي ڊگهو چيربو ته اندران ڳاڙهو ۽ اڇن لائينن وارو ٿيندو ۽ شراب جھڙي کٽي بوءِ ايندي.",
                    identificationDetailsEn = "Internal stalk turns dull red with white cross-bands and emits a sour alcoholic odor.",
                    impactLossSd = "رس جي مٺاس گهٽجي ٿي ۽ پوري ايڪڙ جو وزن 40٪ تائين ڪري پوي ٿو.",
                    impactLossEn = "Severe cane rot destroys sugar recovery and lowers weight by up to 40%.",
                    mainCauseSd = "بيمار ٻج (پوريون) ۽ ٻني ۾ بيٺل اضافي پاڻي.",
                    mainCauseEn = "Seed-borne fungal infection spread by waterlogging and infected cuttings.",
                    treatmentPesticidesSd = "پوکڻ کان اڳ ٻج کي ٿايوفينيٽ ميٿائيل (Thiophanate-methyl) پاڻي ۾ ٻوڙي پوکيو.",
                    treatmentPesticidesEn = "Dip seed setts in Thiophanate-methyl fungicide solution before planting.",
                    organicPreventionSd = "صرف صحتمند ٻج چونڊيو، فصل جي گردش (Crop Rotation) اپنايو ۽ بيٺل پاڻي فوري ڪڍو.",
                    organicPreventionEn = "Plant disease-free setts, rotate with legumes/wheat, and improve field drainage.",
                    cropNameSd = "ڪمند",
                    cropNameEn = "Sugarcane"
                )
            )
        ),
        SindhCropInfo(
            id = "onion",
            nameSd = "بصر",
            nameEn = "Onion (Piyaz)",
            seasonSd = "ربيع ۽ خريف (سيپٽمبر – جنوري)",
            seasonEn = "Rabi & Kharif (Sep – Jan)",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1b/Onions_in_a_field.jpg/800px-Onions_in_a_field.jpg",
            soilSd = "هلڪي وارياسي ۽ زرخيز مٽي جيڪا بصر کي وڌڻ لاءِ نرم رهي.",
            soilEn = "Loose fertile sandy-loam soil for uniform bulb formation.",
            waterSd = "هر 7 ڏينهن بعد هلڪو پاڻي؛ پچڻ کان 2 هفتا اڳ پاڻي بند ڪريو.",
            waterEn = "Light irrigation weekly; stop 2 weeks before harvest for better storage life.",
            summarySd = "ٽنڊو الهيار، ميرپورخاص ۽ ٽنڊو غلام حيدر سنڌ جي بصر جو مرڪز آهن.",
            summaryEn = "Famous Sindhi red onion crop powering markets across Tando Allahyar and Mirpurkhas.",
            accentColorHex = 0xFF9333EA,
            commonDiseases = listOf(
                DiseaseScanReport(
                    diseaseNameSd = "جامني داغ (Purple Blotch)",
                    diseaseNameEn = "Purple Blotch of Onion",
                    similarDiseases = listOf("Thrips Damage (ٿرپس)", "Downy Mildew", "Tip Burn"),
                    identificationDetailsSd = "بصر جي نالن (پنن) تي جامني-ڀورا داغ پون ٿا جن سان پن ٽٽي ڪري پون ٿا.",
                    identificationDetailsEn = "Water-soaked lesions turning purple-brown with yellow halos causing leaf dieback.",
                    impactLossSd = "بصر جي سائيز ننڍي رهجي وڃي ٿي ۽ 30٪–50٪ پيداوار گهٽجي ٿي.",
                    impactLossEn = "Shrinks bulb size and causes 30%–50% storage and harvest losses.",
                    mainCauseSd = "وڌيڪ ماڪ/نمي ۽ ٿرپس جي زخمن مان داخل ٿيندڙ فنگس (Alternaria porri).",
                    mainCauseEn = "Fungal pathogen entering leaves through thrips feeding scars in humid weather.",
                    treatmentPesticidesSd = "مينڪوزيب (Mancozeb) يا ايزوڪسي اسٽروبن 10–12 ڏينهن جي وقفي سان اسپري ڪريو.",
                    treatmentPesticidesEn = "Rotate Mancozeb or Azoxystrobin sprays alongside thrips management every 10–12 days.",
                    organicPreventionSd = "نالن ۾ هوا جو گذر رکو، فالتو پاڻي نه بيهاريو ۽ پوک کان اڳ ٽرائيڪوڊرما استعمال ڪريو.",
                    organicPreventionEn = "Avoid excessive overhead irrigation, space rows evenly, and rotate crops every 2–3 seasons.",
                    cropNameSd = "بصر",
                    cropNameEn = "Onion"
                )
            )
        )
    )
}
