package com.example.data

import androidx.compose.ui.graphics.Color

enum class WeatherAlertType {
    SEVERE_COLD_FROST,   // <= 5°C — Ajrak Red (#A94339) HIGH priority
    EXTREME_HEATWAVE,    // >= 40°C — Deep Ajrak Red / Burnt Orange HIGH priority
    RAIN_EXPECTED,       // Rain probability >= 60% or expected next 3-6h — Deep Teal/Emerald-Blue
    COLD_WARNING         // 6°C - 10°C — Warm Gold / Amber
}

data class WeatherPrecautionSection(
    val titleEn: String,
    val titleSd: String,
    val pointsEn: List<String>,
    val pointsSd: List<String>
)

data class ActiveWeatherAlert(
    val type: WeatherAlertType,
    val cityName: String,
    val tempC: Double,
    val rainProbPercent: Int,
    val headlineEn: String,
    val headlineSd: String,
    val summaryEn: String,
    val summarySd: String,
    val bannerColor: Color,
    val badgeText: String,
    val isHighPriority: Boolean,
    val humans: WeatherPrecautionSection,
    val livestock: WeatherPrecautionSection,
    val crops: WeatherPrecautionSection
)

object WeatherAlertEngine {

    private val ajrakRed = Color(0xFFA94339)
    private val deepHeatOrange = Color(0xFFB5371B)
    private val warmGoldAmber = Color(0xFFC27A12)
    private val deepTealRain = Color(0xFF0E6375)

    fun evaluate(
        weather: WeatherData?,
        cityFallback: String = "Sindh"
    ): ActiveWeatherAlert? {
        weather ?: return null
        val temp = weather.temperatureC
        val city = weather.cityName.ifBlank { cityFallback }
        val rainProb = maxOf(
            weather.next6HoursRainProbMax,
            weather.dailyForecast.firstOrNull()?.precipitationProbMax ?: 0
        )
        val hasRainCode = weather.weatherCode in RAIN_WEATHER_CODES ||
            weather.next6HoursWeatherCodes.any { it in RAIN_WEATHER_CODES }

        return when {
            temp <= 5.0 -> ActiveWeatherAlert(
                type = WeatherAlertType.SEVERE_COLD_FROST,
                cityName = city,
                tempC = temp,
                rainProbPercent = rainProb,
                headlineEn = "SEVERE COLD & FROST ALERT (≤5°C) — $city",
                headlineSd = "شديد سردي ۽ ڪوري جو الرٽ (≤5°C) — $city",
                summaryEn = "Current ${temp.toInt()}°C. Protect crops from frost, shelter livestock, and keep children & elders warm.",
                summarySd = "هاڻوڪو گرمي پد ${temp.toInt()}°C آهي. ڪوري کان فصلن، مال مويشين، ٻارن ۽ بزرگن جي حفاظت ڪريو.",
                bannerColor = ajrakRed,
                badgeText = "SEVERE",
                isHighPriority = true,
                humans = WeatherPrecautionSection(
                    titleEn = "Humans & Family Care",
                    titleSd = "انسانن ۽ خاندان جي حفاظت",
                    pointsEn = listOf(
                        "Dress children, elderly, and patients in layered warm wool clothing and cover ears/head.",
                        "Limit outdoor travel before sunrise and late at night to avoid hypothermia and respiratory strain.",
                        "Ensure safe ventilation if using wood or gas heaters indoors."
                    ),
                    pointsSd = listOf(
                        "ٻارن، بزرگن ۽ مريضن کي گرم ڪپڙا پارايو ۽ مٿو ۽ ڪن ڍڪي رکو.",
                        "صبح سوير ۽ رات جو دير تائين بلاضرورت ٻاهر نڪرڻ کان پاسو ڪريو.",
                        "ڪمري اندر هيٽر يا باهه ٻارڻ وقت هوا جي گذر جو خاص خيال رکو."
                    )
                ),
                livestock = WeatherPrecautionSection(
                    titleEn = "Livestock Protection",
                    titleSd = "مال مويشين جي سنڀال",
                    pointsEn = listOf(
                        "Move buffaloes, cows, and goats into wind-protected dry sheds lined with dry straw.",
                        "Provide lukewarm drinking water and high-energy fodder such as cottonseed cake and hay.",
                        "Cover newborn calves overnight with burlap sacks or blankets."
                    ),
                    pointsSd = listOf(
                        "مينهن، ڳئون ۽ ٻڪرين کي تيز ٿڌي هوا کان بچيل خشڪ ڇانوَ ۾ رکو ۽ هيٺ سڪل گاهه وڇايو.",
                        "جانورن کي هلڪو نيم گرم پاڻي ۽ طاقتور چارو (کلي ۽ سڪل گاهه) ڏيو.",
                        "ننڍڙن ڦرن ۽ بچڙن کي رات جو ڪمبل يا ٻوريءَ سان ڍڪي رکو."
                    )
                ),
                crops = WeatherPrecautionSection(
                    titleEn = "Frost Crop Protection",
                    titleSd = "ڪوري کان فصلن جي بچاءَ",
                    pointsEn = listOf(
                        "Apply light evening irrigation to wheat, mustard, and vegetables to keep soil heat trapped overnight.",
                        "Cover tender nurseries, tomato, and chili beds with thin plastic sheets or straw mulch.",
                        "Create gentle smoke around windward field edges just before dawn during heavy frost."
                    ),
                    pointsSd = listOf(
                        "ڪڻڪ، سرنهن ۽ ڀاڄين کي شام جو هلڪو پاڻي ڏيو ته جيئن زمين ۾ گرمائش برقرار رهي.",
                        "ننڍن ٻج گھرن، ٽماٽن ۽ مرچن جي فصلن کي پلاسٽڪ يا پرالي سان ڍڪي رکو.",
                        "سخت ڪوري واري صبح کان اڳ کيت جي ڪناري تي هلڪو دونهون ڪري فصل بچايو."
                    )
                )
            )

            temp >= 40.0 -> ActiveWeatherAlert(
                type = WeatherAlertType.EXTREME_HEATWAVE,
                cityName = city,
                tempC = temp,
                rainProbPercent = rainProb,
                headlineEn = "EXTREME HEATWAVE ALERT (≥40°C) — $city",
                headlineSd = "شديد گرمي ۽ لُو جو الرٽ (≥40°C) — $city",
                summaryEn = "Current ${temp.toInt()}°C. Stay hydrated, avoid 12 PM–4 PM sun, and irrigate crops early/late.",
                summarySd = "هاڻوڪو گرمي پد ${temp.toInt()}°C آهي. پاڻي وڌيڪ پيئو، 12 کان 4 وڳي تائين اُس کان بچو.",
                bannerColor = deepHeatOrange,
                badgeText = "HEATWAVE",
                isHighPriority = true,
                humans = WeatherPrecautionSection(
                    titleEn = "Heatstroke Prevention (Loo)",
                    titleSd = "لُو ۽ هيٽ اسٽروڪ کان بچاءُ",
                    pointsEn = listOf(
                        "Avoid direct sun exposure between 12:00 PM and 4:00 PM; wear a light cotton cap or damp Ajrak.",
                        "Drink plenty of clean water, lemon water, or ORS even before feeling thirsty.",
                        "Seek shade immediately if experiencing dizziness, nausea, or heavy fatigue."
                    ),
                    pointsSd = listOf(
                        "منجهند 12 کان شام 4 وڳي تائين سڌي اُس ۾ نڪرڻ کان پرهيز ڪريو ۽ هلڪا سوتي ڪپڙا پائيو.",
                        "اُڃ لڳڻ کان اڳ به وقفو وقفو سان صاف پاڻي، ليمون پاڻي يا او آر ايس پيئو.",
                        "چڪر اچڻ، الٽي يا شديد ٿڪ محسوس ٿيڻ تي فورن ڇانوَ ۾ آرام ڪريو."
                    )
                ),
                livestock = WeatherPrecautionSection(
                    titleEn = "Livestock Heat Care",
                    titleSd = "مال مويشين کي گرمي کان بچاءُ",
                    pointsEn = listOf(
                        "Keep fresh, shaded drinking water available all day and bathe buffaloes twice daily.",
                        "Tie cattle under dense trees or ventilated sheds; avoid working animals during peak afternoon.",
                        "Shift grazing hours to early morning before 9:00 AM and cool evening."
                    ),
                    pointsSd = listOf(
                        "جانورن لاءِ سڄو ڏينهن صاف ۽ ڇانوَ وارو پاڻي موجود رکو ۽ مينهن کي ڏينهن ۾ ٻه ڀيرا ڌوئو.",
                        "مال کي وڻن جي گهاٽي ڇانوَ ۾ ٻڌو ۽ سخت اُس ۾ مشقت وارو ڪم نه وٺو.",
                        "چرڻ جو وقت صبح سوير يا شام جي ٿڌي وقت ۾ مقرر ڪريو."
                    )
                ),
                crops = WeatherPrecautionSection(
                    titleEn = "Crop Watering & Mulch",
                    titleSd = "فصلن جي آبپاشي ۽ حفاظت",
                    pointsEn = listOf(
                        "Irrigate cotton, rice nurseries, and vegetables ONLY in early morning or evening — never peak noon.",
                        "Use dry straw mulch around plant roots to reduce rapid soil moisture evaporation.",
                        "Postpone foliar pesticide sprays during extreme heat to prevent leaf burn."
                    ),
                    pointsSd = listOf(
                        "ڪپهه، سارين جي پنيڙي ۽ ڀاڄين کي صرف صبح سوير يا شام جو پاڻي ڏيو.",
                        "زمين ۾ نمي بچائڻ لاءِ ٻوٽن جي پاڙن وٽ سڪل گاهه (mulching) رکو.",
                        "شديد گرميءَ دوران دوائن جي اسپري کان پاسو ڪريو ته جيئن پن سڙي نه وڃن."
                    )
                )
            )

            rainProb >= 60 || hasRainCode -> ActiveWeatherAlert(
                type = WeatherAlertType.RAIN_EXPECTED,
                cityName = city,
                tempC = temp,
                rainProbPercent = rainProb.coerceAtLeast(60),
                headlineEn = "Rain Expected Soon — $city",
                headlineSd = "برسات جو امڪان — $city",
                summaryEn = "Rain chance ${rainProb.coerceAtLeast(60)}% in the next 3–6 hours. Cover grain, clear drainage & pause sprays.",
                summarySd = "ايندڙ 3 کان 6 ڪلاڪن ۾ برسات جو امڪان آهي. اناج ڍڪي رکو ۽ نيڪال جا رستا صاف ڪريو.",
                bannerColor = deepTealRain,
                badgeText = "RAIN ALERT",
                isHighPriority = false,
                humans = WeatherPrecautionSection(
                    titleEn = "Thunderstorm & Safety",
                    titleSd = "برسات ۽ کنوڻ کان حفاظت",
                    pointsEn = listOf(
                        "Stay indoors during lightning; avoid standing under tall isolated trees or near electric poles.",
                        "Drive carefully on slippery roads and keep emergency torches and phones charged.",
                        "Stay away from low-lying flooded drains and weak mud walls."
                    ),
                    pointsSd = listOf(
                        "کنوڻ ۽ طوفان دوران گهر اندر رهو ۽ بجليءَ جي ٿنڀن يا اڪيلي وڻ هيٺ نه بيهو.",
                        "ڦِرندڙ رستن تي احتياط سان ڊرائيونگ ڪريو ۽ فون ۽ ٽارچ چارج رکو.",
                        "پاڻي جمع ٿيندڙ هنڌن ۽ ڪمزور ڀتين کان پري رهو."
                    )
                ),
                livestock = WeatherPrecautionSection(
                    titleEn = "Livestock Shelter",
                    titleSd = "مال مويشين لاءِ محفوظ جڳهه",
                    pointsEn = listOf(
                        "Bring animals under dry, well-drained roofs before rain starts.",
                        "Move stored dry fodder and straw stacks onto elevated wooden pallets or cover with tarpaulins.",
                        "Avoid tying cattle near metallic poles or open tin fences during lightning."
                    ),
                    pointsSd = listOf(
                        "برسات شروع ٿيڻ کان اڳ جانورن کي خشڪ ۽ محفوظ ڇت هيٺ وٺي وڃو.",
                        "سڪل چارو ۽ پرالي مٿانهين هنڌ تي رکو يا ترپال سان چڱي طرح ڍڪي ڇڏيو.",
                        "کنوڻ دوران مال کي لوهي ٿنڀن يا کليل لوڙهن وٽ نه ٻڌو."
                    )
                ),
                crops = WeatherPrecautionSection(
                    titleEn = "Harvest & Drainage Care",
                    titleSd = "فصل ۽ اناج جي حفاظت",
                    pointsEn = listOf(
                        "Immediately cover harvested crops, wheat bags, and cotton stacks with waterproof tarpaulins.",
                        "Postpone fertilizer application and pesticide spraying until dry weather returns.",
                        "Clear field drainage channels so standing rainwater does not damage roots."
                    ),
                    pointsSd = listOf(
                        "ڪٽيل فصل، ڪڻڪ جون ٻوريون ۽ ڪپهه جي ڍيرن کي فورن ترپال سان ڍڪي رکو.",
                        "موسم صاف ٿيڻ تائين ڀاڻ وجھڻ ۽ اسپري ڪرڻ ملتوي ڪريو.",
                        "زمينن جي نيڪال جا نالا صاف ڪريو ته جيئن بيٺل پاڻي پاڙن کي نقصان نه پهچائي."
                    )
                )
            )

            temp in 5.01..10.0 -> ActiveWeatherAlert(
                type = WeatherAlertType.COLD_WARNING,
                cityName = city,
                tempC = temp,
                rainProbPercent = rainProb,
                headlineEn = "Cold Weather Warning (≤10°C) — $city",
                headlineSd = "ٿڌي موسم جي خبرداري (≤10°C) — $city",
                summaryEn = "Current ${temp.toInt()}°C. Wear warm clothing, protect tender saplings & limit early morning exposure.",
                summarySd = "هاڻوڪو گرمي پد ${temp.toInt()}°C آهي. گرم ڪپڙا پائيو ۽ ننڍڙن ٻوٽن جي سنڀال ڪريو.",
                bannerColor = warmGoldAmber,
                badgeText = "COLD",
                isHighPriority = false,
                humans = WeatherPrecautionSection(
                    titleEn = "Warm Clothing & Health",
                    titleSd = "گرم ڪپڙا ۽ صحت",
                    pointsEn = listOf(
                        "Wear warm sweaters, shawls, or jackets especially during early mornings and late evenings.",
                        "Protect infants, elderly family members, and asthma patients from cold winds.",
                        "Choose warm soups, herbal tea, and balanced nutritious meals."
                    ),
                    pointsSd = listOf(
                        "خاص طور صبح سوير ۽ شام جو گرم سوئيٽر، شال يا جيڪٽ پائيو.",
                        "ننڍن ٻارن، بزرگن ۽ ساهه جي مريضن کي ٿڌي هوا کان بچايو.",
                        "گرم سوپ، چانهه ۽ غذائيت ڀريو طعام استعمال ڪريو."
                    )
                ),
                livestock = WeatherPrecautionSection(
                    titleEn = "Nighttime Shelter",
                    titleSd = "رات جو سياري جو بچاءُ",
                    pointsEn = listOf(
                        "Block direct cold drafts inside animal sheds using gunny curtains at night.",
                        "Keep bedding areas dry and clean to prevent joint stiffness and pneumonia.",
                        "Offer fresh water during midday warmth rather than icy water before dawn."
                    ),
                    pointsSd = listOf(
                        "رات جو مال جي وٿاڻ جي درين تي ٽاٽ يا پردا لڳائي تيز هوا بند ڪريو.",
                        "جانورن جي وهڻ جي جڳهه خشڪ رکو ته جيئن نمونيا کان محفوظ رهن.",
                        "صبح سوير جي برف جهڙي پاڻيءَ بدران نيم گرم يا منجهند جو پاڻي ڏيو."
                    )
                ),
                crops = WeatherPrecautionSection(
                    titleEn = "Tender Saplings & Seedlings",
                    titleSd = "ننڍن ٻوٽن جي حفاظت",
                    pointsEn = listOf(
                        "Cover delicate vegetable saplings and nurseries overnight if temperature drops closer to 5°C.",
                        "Monitor wheat and mustard fields early in the morning for early frost signs.",
                        "Apply irrigation strategically during sunny midday hours to keep roots comfortable."
                    ),
                    pointsSd = listOf(
                        "جيڪڏهن گرمي پد 5 ڊگريءَ جي ويجهو اچي ته ڀاڄين جي پنيڙيءَ کي رات جو ڍڪي ڇڏيو.",
                        "صبح جو ڪڻڪ ۽ سرنهن جي فصل جو جائزو وٺي ڪوري جي نشانين تي نظر رکو.",
                        "ننڍن ٻوٽن کي سج واري وقت هلڪو پاڻي ڏيو."
                    )
                )
            )

            else -> null // Normal weather (11°C - 39°C and dry) -> hide banner
        }
    }

    val RAIN_WEATHER_CODES = setOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
}
