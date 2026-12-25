package com.example.data

/**
 * Structured bilingual Sindhi-English Grammar notes repository.
 * Currently populated with Chapter 1 (Language & Grammar) and Chapter 2 (Noun)
 * from Glitter Gold English Grammar (pp. 17–56), designed cleanly so Chapter 3+
 * (Pronoun, Verb, Adjective, etc.) can be appended directly to [grammarChapters].
 */
data class GrammarChapter(
    val number: Int,
    val titleEn: String,
    val titleSd: String,
    val subtitleEn: String,
    val subtitleSd: String,
    val topics: List<GrammarTopic>
)

data class GrammarTopic(
    val id: String,
    val titleEn: String,
    val titleSd: String,
    val definitionEn: String,
    val definitionSd: String,
    val bullets: List<GrammarBullet> = emptyList(),
    val table: GrammarTable? = null,
    val notes: List<GrammarBullet> = emptyList(),
    val examples: List<String> = emptyList()
)

data class GrammarBullet(
    val labelEn: String,
    val labelSd: String,
    val detailEn: String,
    val detailSd: String
)

data class GrammarTable(
    val headers: List<String>,
    val rows: List<List<String>>
)

object GrammarNotesRepository {

    val grammarChapters: List<GrammarChapter> = listOf(
        // ============================================================
        // CHAPTER 1 — LANGUAGE & GRAMMAR (pp. 17–22)
        // ============================================================
        GrammarChapter(
            number = 1,
            titleEn = "Language & Grammar",
            titleSd = "ٻولي ۽ گريمر",
            subtitleEn = "Foundations: Letters, Vowels, Words, Sentences, Phrases, Clauses & Syllables",
            subtitleSd = "بنياد: اکر، حرف علت، لفظ، جملا، فقرا، مختصر جملا ۽ پد",
            topics = listOf(
                GrammarTopic(
                    id = "ch1_language",
                    titleEn = "1. Language",
                    titleSd = "ٻولي (Language)",
                    definitionEn = "Language is a tool of communication used to share thoughts, ideas, and feelings through sounds, letters, words, and sentences. It also includes Body Language (Kinesics — gestures and facial expressions).",
                    definitionSd = "ٻولي ڳالهه ٻولهه جو ذريعو آهي جنهن وسيلي انسان پنهنجا خيال، جذبات ۽ معلومات آوازن، اکرن، لفظن ۽ جملن ذريعي پهچائي ٿو. ان ۾ جسم جي حرڪت و سڪنات (Body Language / Kinesics) پڻ شامل آهي.",
                    examples = listOf(
                        "Grammar is essential to master any language correctly.",
                        "Gestures and expressions form Body Language (Kinesics)."
                    )
                ),
                GrammarTopic(
                    id = "ch1_grammar",
                    titleEn = "2. Grammar",
                    titleSd = "گريمر (Grammar)",
                    definitionEn = "Grammar is the backbone of a language — the art of putting the right words at the right places according to standard rules and regulations.",
                    definitionSd = "گريمر ٻولي جي ڪرنگهي جي هڏي آهي، يعني صحيح لفظن کي قاعدن ۽ قانونن موجب صحيح جڳهه تي رکڻ جو فن.",
                    examples = listOf(
                        "Rules & Regulations (قاعدا ۽ قانون) keep speech and writing accurate."
                    )
                ),
                GrammarTopic(
                    id = "ch1_letters",
                    titleEn = "3. Letter & Alphabet",
                    titleSd = "اکر ۽ الفابيٽ (Letter)",
                    definitionEn = "A letter is the smallest unit/member of an alphabet representing a sound. English has 26 letters (5 Vowels + 21 Consonants), while Sindhi has 52 letters.",
                    definitionSd = "اکر الفابيٽ جو سڀ کان ننڍو حصو آهي جيڪو هڪ آواز ڏيکاري ٿو. انگريزي ۾ 26 اکر (5 حرف علت + 21 حرف صحيح) ۽ سنڌي ۾ 52 اکر آهن.",
                    bullets = listOf(
                        GrammarBullet(
                            labelEn = "Vowel Letters (5)",
                            labelSd = "حرف علت / لازمي (5)",
                            detailEn = "a, e, i, o, u — almost no standard word forms without them.",
                            detailSd = "a, e, i, o, u — تقريبن ڪو به لفظ انهن کان سواءِ نٿو ٺهي."
                        ),
                        GrammarBullet(
                            labelEn = "Consonant Letters (21)",
                            labelSd = "حرف صحيح / عام (21)",
                            detailEn = "b, c, d, f, g, h, j, k, l, m, n, p, q, r, s, t, v, w, x, y, z.",
                            detailSd = "باقي سڀ 21 اکر حرف صحيح آهن."
                        ),
                        GrammarBullet(
                            labelEn = "Semi-Vowel ('y')",
                            labelSd = "اڌ حرف علت ('y')",
                            detailEn = "'y' acts as a vowel sound in words like Sky and Fly.",
                            detailSd = "'y' ڪيترن لفظن جهڙوڪ Sky ۽ Fly ۾ حرف علت جو آواز ڏئي ٿو."
                        )
                    )
                ),
                GrammarTopic(
                    id = "ch1_word",
                    titleEn = "4. Word",
                    titleSd = "لفظ (Word)",
                    definitionEn = "A meaningful combination of letters is called a word.",
                    definitionSd = "اکرن جي با معنى ميلاپ کي لفظ چئبو آهي.",
                    examples = listOf(
                        "M + U + H + A + M + M + A + D = Muhammad",
                        "C + H + A + I + R = Chair (ڪرسي)",
                        "B + O + O + K = Book (ڪتاب)"
                    )
                ),
                GrammarTopic(
                    id = "ch1_sentence",
                    titleEn = "5. Sentence & Its Parts",
                    titleSd = "جملو ۽ ان جا حصا (Sentence)",
                    definitionEn = "A group of words arranged properly that gives complete meaning is a sentence.",
                    definitionSd = "لفظن جو اهڙو گروپ جيڪو مڪمل معنى ڏئي ان کي جملو چئبو آهي.",
                    bullets = listOf(
                        GrammarBullet("Subject", "فاعل", "The doer of the action (e.g., Ali).", "ڪم ڪندڙ شخص يا شيءِ."),
                        GrammarBullet("Verb", "فعل", "The action itself (e.g., goes).", "ڪم يا عمل جو لفظ."),
                        GrammarBullet("Object", "مفعول", "The receiver of the action (e.g., to school).", "جنهن تي ڪم ڪيو وڃي.")
                    ),
                    notes = listOf(
                        GrammarBullet("Exception 1", "چوٽ 1", "A single letter can be a word: 'I' (مان).", "اڪيلو اکر 'I' مڪمل لفظ آهي."),
                        GrammarBullet("Exception 2", "چوٽ 2", "A single word can be a full sentence: 'Go.' (implied 'you'); 'Yes / No' answering a question.", "اڪيلو لفظ 'Go.' يا جواب ۾ 'Yes / No' پڻ مڪمل جملو ٿي سگهي ٿو.")
                    ),
                    examples = listOf(
                        "Ali goes to school. — علي اسڪول وڃي ٿو.",
                        "Sonu plays a game. — سونو راند کيڏي ٿو."
                    )
                ),
                GrammarTopic(
                    id = "ch1_phrase_clause",
                    titleEn = "6. Phrase vs. Clause",
                    titleSd = "فقرو (Phrase) ۽ مختصر جملو (Clause)",
                    definitionEn = "A Phrase makes partial sense with NO verb. A Clause is part of a longer sentence containing its own Subject and Predicate.",
                    definitionSd = "فقرو (Phrase) اڌ معنى ڏئي ٿو ۽ ان ۾ فعل (Verb) ناهي هوندو، جڏهن ته مختصر جملو (Clause) وڏي جملي جو حصو آهي جنهن ۾ پنهنجو فاعل ۽ فعل هوندو آهي.",
                    table = GrammarTable(
                        headers = listOf("Type", "Key Rule", "Example"),
                        rows = listOf(
                            listOf("Phrase (فقرو)", "No verb; partial meaning", "Under the tree / On the moon / A five rupee note"),
                            listOf("Clause (مختصر جملو)", "Has Subject + Predicate", "Ali has a chain [which is made of gold]."),
                            listOf("Clause Example 2", "Dependent clause", "She broke a gift [which Shumaila gave her].")
                        )
                    )
                ),
                GrammarTopic(
                    id = "ch1_syllable",
                    titleEn = "7. Syllable",
                    titleSd = "پد / اکر جز (Syllable)",
                    definitionEn = "A sounding unit of a word heard at once during pronunciation.",
                    definitionSd = "لفظ جي آواز جو اهو حصو جيڪو هڪ ئي ساهه/ڀيري ۾ پڙهيو يا ٻڌو وڃي.",
                    table = GrammarTable(
                        headers = listOf("Kind", "Meaning", "Examples"),
                        rows = listOf(
                            listOf("Mono-Syllable", "هڪ پد (1)", "Pen, See, Pan, Jam"),
                            listOf("Di-Syllable", "ٻه پد (2)", "Ex-pert, Jamm-er, Dimm-er"),
                            listOf("Tri-Syllable", "ٽي پد (3)", "Re-mem-ber, Synd-i-cate, Faith-ful-ness"),
                            listOf("Poly-Syllable", "گھڻ پد (4+)", "A-rrange-ment, A-rith-me-tic, Sword-s-man-ship")
                        )
                    )
                )
            )
        ),

        // ============================================================
        // CHAPTER 2 — NOUN (pp. 24–56)
        // ============================================================
        GrammarChapter(
            number = 2,
            titleEn = "The Noun",
            titleSd = "اسم (Noun)",
            subtitleEn = "Kinds, Mass & Countable, Diminutive, Compound, Gender, Number, Case & Apostrophe 's",
            subtitleSd = "اسم جا قسم، ڳڻڻ لائق/اڻ ڳڻڻ لائق، اسم تصغير، مرڪب، جنس، عدد، حالت ۽ اپاسٽرافي",
            topics = listOf(
                GrammarTopic(
                    id = "ch2_parts_of_speech",
                    titleEn = "1. The 8 Parts of Speech",
                    titleSd = "ڳالهائڻ جا اٺ لفظ (Parts of Speech)",
                    definitionEn = "Words are grouped into eight categories according to their grammatical function.",
                    definitionSd = "انگريزي گريمر ۾ استعمال موجب لفظن کي 8 حصن ۾ ورهايو ويو آهي.",
                    table = GrammarTable(
                        headers = listOf("#", "English", "Sindhi (سنڌي)"),
                        rows = listOf(
                            listOf("1", "Noun", "اسم"),
                            listOf("2", "Pronoun", "ضمير"),
                            listOf("3", "Verb", "فعل"),
                            listOf("4", "Adjective", "صفت"),
                            listOf("5", "Adverb", "ظرف"),
                            listOf("6", "Preposition", "حرف جر"),
                            listOf("7", "Conjunction", "حرف جملو"),
                            listOf("8", "Interjection", "حرف ندا")
                        )
                    )
                ),
                GrammarTopic(
                    id = "ch2_noun_kinds",
                    titleEn = "2. Definition & 5 Kinds of Noun",
                    titleSd = "اسم جي وصف ۽ ان جا 5 قسم",
                    definitionEn = "A Noun is the name of a person (Ali, Rubab, Zain), place (School, Karachi), thing (Pen, Chair, Pot), or animal (Dog, Cat, Horse).",
                    definitionSd = "ڪنهن به شخص، جاءِ، شيءِ يا جانور جي نالي کي اسم (Noun) چئبو آهي.",
                    table = GrammarTable(
                        headers = listOf("Kind", "Sindhi", "Examples"),
                        rows = listOf(
                            listOf("Proper Noun", "اسم خاص", "Zain, Karachi, Hyderabad, Taj Mahal, Bible"),
                            listOf("Common Noun", "اسم عام", "Boy, Girl, School, Hotel, Pen"),
                            listOf("Collective Noun", "اسم جمع", "Army, Family, Fleet, Group, Bunch"),
                            listOf("Abstract Noun", "اسم ذات", "Wisdom (سياڻپ), Honesty (ايمانداري), Truthfulness, Air"),
                            listOf("Material Noun", "اسم جنس", "Rice (چانور), Gold (سون), Milk (کير), Iron (لوهه)")
                        )
                    ),
                    notes = listOf(
                        GrammarBullet("Note 1–3", "ڪيپيٽل اکر", "Proper Nouns are always capitalized anywhere in a sentence. Common Nouns capitalize only at the start of a sentence.", "اسم خاص هميشه وڏي اکر سان لکبو آهي، جڏهن ته اسم عام صرف جملي جي شروعات ۾."),
                        GrammarBullet("Note 4", "شاعري", "Every new line of English poetry begins with a capital letter.", "انگريزي شاعري جي هر نئين سٽ وڏي اکر سان شروع ٿيندي آهي."),
                        GrammarBullet("Note 5", "Multitude Noun", "Collective Noun takes singular verb ('The committee is happy'). When denoting individual members, use plural ('The committee are divided').", "اجتماعي اسم واحد فعل کڻندو آهي پر جڏهن فرد مراد هجن تڏهن جمع فعل لڳندو آهي."),
                        GrammarBullet("Note 6", "'The' + Proper", "Adding 'the' turns a Proper Noun into a Common Noun: Shah Latif is 'the Shakespeare' of Sindh.", "Proper Noun کان اڳ 'the' لڳائڻ سان اهو Common Noun بڻجي وڃي ٿو."),
                        GrammarBullet("Note 7–8", "Abstract & Action", "Sciences/Arts (Chemistry, Music) are Abstract Nouns. Some verbs work as nouns: 'One more drink', 'Let him give a go'.", "علم/فن جا نالا Abstract Nouns آهن. ڪجهه فعل اسم طور به ڪم اچن ٿا.")
                    )
                ),
                GrammarTopic(
                    id = "ch2_mass_countable",
                    titleEn = "3. Mass, Countable & Uncountable Nouns",
                    titleSd = "ڳڻڻ لائق ۽ اڻ ڳڻڻ لائق اسم",
                    definitionEn = "Countable nouns can be counted and take plurals and articles (a/an/the). Uncountable/Mass nouns are measured or weighed, do NOT take plural -s or a/an.",
                    definitionSd = "Countable اسمن کي ڳڻي سگهجي ٿو ۽ جمع ٺهي سگهي ٿو. Uncountable/Mass اسم ماپيا يا توريا ويندا آهن، انهن سان a/an يا جمع 's' ناهي لڳندو (مثال: 'Milks' غلط آهي).",
                    table = GrammarTable(
                        headers = listOf("Category", "Examples", "Quantifier Phrase"),
                        rows = listOf(
                            listOf("Liquids", "water, oil, gasoline", "a glass of water / three liters of oil"),
                            listOf("Materials", "coal, steel, wood, gold", "a block of wood / a piece of steel"),
                            listOf("Food", "bread, butter, sugar, wheat", "a pound of butter / a loaf of bread"),
                            listOf("Ideas", "love, advice, knowledge", "a piece of advice")
                        )
                    ),
                    examples = listOf(
                        "Exception: 'I like 2 sugars' (= 2 teaspoons of sugar).",
                        "Countable: Boy, Pen, Book, Chair, Door, School."
                    )
                ),
                GrammarTopic(
                    id = "ch2_diminutive",
                    titleEn = "4. Diminutive Noun",
                    titleSd = "اسم تصغير (Diminutive Noun)",
                    definitionEn = "Shows smallness using English suffixes (-let, -ling, -ock, -et, -icle) and Sindhi endings (ڙو، ڙي، ڙا).",
                    definitionSd = "ننڍڙائي ظاهر ڪرڻ لاءِ انگريزي ۾ (-let, -ling) ۽ سنڌي ۾ (ڙو، ڙي، ڙا) لڳايو وڃي ٿو.",
                    table = GrammarTable(
                        headers = listOf("Base Word", "Diminutive", "Sindhi (سنڌي)"),
                        rows = listOf(
                            listOf("Book", "Booklet", "ڪتابڙو"),
                            listOf("Leaf", "Leaflet", "پنڙو"),
                            listOf("Duck", "Duckling", "بدڪڙي"),
                            listOf("Dear", "Darling", "پيارڙي / پيارڙو"),
                            listOf("Flower", "Floweret", "گلڙو"),
                            listOf("Grain", "Granule", "انڙو"),
                            listOf("Hill", "Hillock", "ٽڪرڙي"),
                            listOf("Crown", "Coronet", "تاجڙو"),
                            listOf("Cock", "Cockerel", "ڪڪڙو"),
                            listOf("Lock", "Locket", "تالڙو"),
                            listOf("Ice", "Icicle", "برفڙي"),
                            listOf("Part", "Particle", "بابڙو"),
                            listOf("Man", "Manikin", "ماڻهڙو")
                        )
                    )
                ),
                GrammarTopic(
                    id = "ch2_compound",
                    titleEn = "5. Compound Noun (11 Patterns)",
                    titleSd = "اسم مرڪب جا 11 طريقا",
                    definitionEn = "Two or more words joined together to form a single noun.",
                    definitionSd = "ٻه يا وڌيڪ لفظ گڏجي هڪ نئون اسم ٺاهيندا آهن.",
                    table = GrammarTable(
                        headers = listOf("Pattern", "Examples"),
                        rows = listOf(
                            listOf("Noun + Noun", "English Book, Table Cover"),
                            listOf("Adjective + Noun", "Black Shirt, Large Coat"),
                            listOf("Verb + Noun", "Play Ball, Show Room"),
                            listOf("Noun + Preposition", "Father-in-law, Sister-in-law"),
                            listOf("Gerund + Noun", "Dining Room, Shopping Centre"),
                            listOf("Noun + Gerund", "Back biting, Brain washing"),
                            listOf("Noun + Adjective", "War-torn, Knight-errant"),
                            listOf("Adverb + Noun", "Under-world, Over-time"),
                            listOf("Adverb + Verb", "Out burst, Over throw"),
                            listOf("Pronoun + Noun", "She-devil, He-goat"),
                            listOf("Noun + Adverb", "Run-away, Go-between")
                        )
                    )
                ),
                GrammarTopic(
                    id = "ch2_gender",
                    titleEn = "6. Gender & 6 Feminine Rules",
                    titleSd = "جنس (Gender) ۽ مؤنث ٺاهڻ جا 6 قاعدا",
                    definitionEn = "Four kinds of Gender: Masculine (مذڪر), Feminine (مؤنث), Neuter (بي جان), and Common (عام).",
                    definitionSd = "جنس جا 4 قسم آهن: مذڪر (Boy, King)، مؤنث (Girl, Queen)، بي جان (Pen, Paper) ۽ جنس عام (Friend, Student, Teacher).",
                    table = GrammarTable(
                        headers = listOf("Rule", "Masculine → Feminine"),
                        rows = listOf(
                            listOf("1. Add +ess", "Poet→Poetess, Host→Hostess, Lion→Lioness, Heir→Heiress, Priest→Priestess"),
                            listOf("2. Drop vowel +ess", "Actor→Actress, Tiger→Tigress, Emperor→Empress, Prince→Princess, Waiter→Waitress"),
                            listOf("3. Drop syllable +ess", "Master→Mistress, Duke→Duchess, Governor→Governess, Abbot→Abbess"),
                            listOf("4. -ine / -trix / -a", "Hero→Heroine, Testator→Testatrix, Administrator→Administratrix, Signor→Signora"),
                            listOf("5. Prefix/Suffix word", "Land-lord→Land-lady, Step father→Step mother, He-cat→She-cat, Bull calf→Cow calf"),
                            listOf("6. Irregular", "Brother→Sister, Dog→Bitch, Cock→Hen, Horse→Mare, Monk→Nun, Nephew→Niece, Wizard→Witch, Mr→Mrs")
                        )
                    ),
                    notes = listOf(
                        GrammarBullet("Power vs Beauty", "مذڪر/مؤنث علامتون", "Strength/power (Time, Sun, Death) take 'his'. Softness/beauty (Nature, Earth, Moon) take 'her'.", "طاقت وارين شين لاءِ مذڪر (his) ۽ خوبصورتي/نرمي لاءِ مؤنث (her) استعمال ٿيندو آهي."),
                        GrammarBullet("Countries & Ships", "ملڪ ۽ جهاز", "Nations, ships & trains use 'She' (e.g., Pakistan, Tez Gam).", "ملڪ، بحري جهاز ۽ ٽرينن لاءِ مؤنث (She) لڳندو آهي."),
                        GrammarBullet("Gender-Neutral", "جديد غير جانبدار لفظ", "Salesman/woman→Sales assistant; Chairman→Chairperson; Head master/mistress→Head teacher; Spokesman→Spokesperson.", "جديد انگريزي ۾ غير جانبدار اصطلاح ترجيح ڏنا وڃن ٿا.")
                    )
                ),
                GrammarTopic(
                    id = "ch2_number",
                    titleEn = "7. Number (Singular & Plural — 19 Rules)",
                    titleSd = "عدد — واحد ۽ جمع (19 قاعدا)",
                    definitionEn = "Key rules governing how singular nouns form plurals, including irregular, foreign, compound, and meaning-changing nouns.",
                    definitionSd = "واحد مان جمع ٺاهڻ جا اهم 19 قاعدا، جن ۾ غير باقاعده، ٻاهرين ٻولين جا جمع ۽ معنى بدلائيندڙ جمع شامل آهن.",
                    table = GrammarTable(
                        headers = listOf("Rule", "Examples"),
                        rows = listOf(
                            listOf("1. Add +s", "Moon→Moons, Sun→Suns, Home→Homes, Hand→Hands"),
                            listOf("2. End s/ss/sh/ch/x/z +es", "Bench→Benches, Box→Boxes, Glass→Glasses, Brush→Brushes, Tax→Taxes"),
                            listOf("3. End 'o' +es / Exc. +s", "Potato→Potatoes, Mango→Mangoes, Hero→Heroes (Exc: Piano→Pianos, Photo→Photos)"),
                            listOf("4. Consonant + y → ies", "Fly→Flies, Lady→Ladies, Story→Stories, Army→Armies"),
                            listOf("5. Vowel + y → +s", "Boy→Boys, Key→Keys, Play→Plays, Storey→Storeys"),
                            listOf("6. End f/fe → ves", "Calf→Calves, Life→Lives, Wife→Wives, Thief→Thieves, Knife→Knives, Wolf→Wolves"),
                            listOf("7. f/fe Exceptions +s", "Roof→Roofs, Scarf→Scarfs, Proof→Proofs, Chief→Chiefs, Grief→Griefs"),
                            listOf("8. Vowel change / +en", "Man→Men, Woman→Women, Tooth→Teeth, Foot→Feet, Ox→Oxen, Child→Children"),
                            listOf("9. Always plural tools", "Scissors, Spectacles, Goggles, Stairs, Trousers"),
                            listOf("10. Look plural, act sing.", "Politics, Ethics, News, Mathematics, Innings, Physics"),
                            listOf("11. Look sing., act plural", "People, Cattle, Swine, Gentry"),
                            listOf("12. Compound (+s main)", "Mothers-in-law, Fathers-in-law, Passers-by, Courts-martial, Commanders-in-chief"),
                            listOf("13. Foreign plurals", "Criterion→Criteria, Crisis→Crises, Erratum→Errata, Formula→Formulae, Thesis→Theses"),
                            listOf("14. Same sing. & plural", "Offspring, Furniture, Deer, Sheep, Hundred, Poetry, Dozen"),
                            listOf("15. Meaning changes", "Wood/Woods (ڪاٺ/جنگل), Iron/Irons (لوهه/ٻيڙيون), Air/Airs, Good/Goods (چڱائي/سامان), Letter/Letters (خط/ادب)")
                        )
                    ),
                    notes = listOf(
                        GrammarBullet("Extra Rule 1", "مقدار وارا عدد", "Numbers before counting words keep them singular: 'two dozen bananas', 'a 5 hundred note'. Without a number: 'dozens of vehicles'.", "اڳيان عدد هجي ته dozen/hundred واحد رهندو آهي."),
                        GrammarBullet("Extra Rule 2", "A vs The number of", "'A number of' takes a plural verb. 'The number of' takes a singular verb.", "'A number of' سان جمع فعل ۽ 'The number of' سان واحد فعل ايندو آهي.")
                    )
                ),
                GrammarTopic(
                    id = "ch2_case",
                    titleEn = "8. The Case & Pronoun Cases",
                    titleSd = "حالت (Case) ۽ ضميرن جون حالتون",
                    definitionEn = "Four grammatical cases: Nominative (Subjective/حالت فاعلي), Accusative (Objective/حالت مفعولي), Possessive (Genitive/حالت مالڪي), and Vocative (Addressal/حالت خطابي).",
                    definitionSd = "اسم ۽ ضمير جون 4 حالتون آهن: حالت فاعلي، حالت مفعولي، حالت اضافي/مالڪي ۽ حالت خطابي.",
                    table = GrammarTable(
                        headers = listOf("Subjective", "Objective", "Possessive"),
                        rows = listOf(
                            listOf("I (مان)", "Me (مون)", "Mine (منهنجو)"),
                            listOf("We (اسين)", "Us (اسان)", "Ours (اسانجو)"),
                            listOf("You (تون/توهان)", "You", "Yours"),
                            listOf("He (هو)", "Him", "His"),
                            listOf("She (هوءَ)", "Her", "Hers"),
                            listOf("It (هي/اهو)", "It", "Its"),
                            listOf("They (اهي)", "Them", "Theirs")
                        )
                    )
                ),
                GrammarTopic(
                    id = "ch2_apostrophe",
                    titleEn = "9. Uses of Apostrophe ('s) — 18 Rules",
                    titleSd = "اپاسٽرافي ('s) جا اهم استعمال",
                    definitionEn = "Rules governing possessive 's, plural apostrophes, lifeless nouns with 'of', contractions, and figures.",
                    definitionSd = "مالڪي ڏيکارڻ لاءِ اپاسٽرافي ('s) جا صحيح استعمال، غير جاندار شين لاءِ 'of' جو قاعدو ۽ مختصر شڪليون.",
                    table = GrammarTable(
                        headers = listOf("Usage", "Correct Example"),
                        rows = listOf(
                            listOf("1. Animate ownership", "Ali's hand, Rubab's book, Lion's paw"),
                            listOf("2. Personified objects", "nature's decision, joy's tears, death's door"),
                            listOf("3. Time / Weight / Space", "a day's time, a ton's weight, at arm's length, a stone's throw"),
                            listOf("4. Plural ending in 's'", "Boys' shoes, Babies' toys (vs Children's park, Men's wear)"),
                            listOf("5. Compound nouns", "President of Pakistan's orders, Father-in-law's bungalow"),
                            listOf("6. Joint possession", "Munir and Shabbir's house, Waseem and Naeem's bike"),
                            listOf("7. Lifeless things → 'of'", "Leg of table (NOT table's leg), Colour of coat"),
                            listOf("8. Possessive pronouns", "Yours faithfully (NEVER Your's)"),
                            listOf("9. Contractions & Let", "Don't, Isn't, Won't, I'll, It's, Let's go"),
                            listOf("10. With 'one' & reciprocals", "One should do one's duty. / each other's eyes"),
                            listOf("11. Letters & figures", "two M's and two S's / Three 3's are nine")
                        )
                    )
                )
            )
        ),
                
        // ============================================================
        // CHAPTER 3 — PRONOUN (Glitter Gold English Grammar, pp. 57–89)
        // ============================================================
        GrammarChapter(
            number = 3,
            titleEn = "The Pronoun",
            titleSd = "ضمير (Pronoun)",
            subtitleEn = "Definition, 12 Kinds, Personal Pronoun Uses, Key Differences & Placement Rules",
            subtitleSd = "ضمير جي تعريف، 12 قسم، ضمير خالص جا خاص استعمال، اهم فرق ۽ ترتيب جا اصول",
            topics = listOf(
                GrammarTopic(
                    id = "ch3_definition",
                    titleEn = "1. Definition of Pronoun",
                    titleSd = "ضمير جي تعريف",
                    definitionEn = "Pronoun is used in place of a noun. (Pro = Instead of, Noun = Name). It prevents the repetition of a noun.",
                    definitionSd = "اسم جي جاءِ تي ڪم ايندڙ لفظ کي ضمير (Pronoun) چئبو آهي.",
                    examples = listOf(
                        "Ali is my son. He is a very good boy. — علي منهنجو پٽ آهي. هو ڏاڍو سٺو ڇوڪر آهي."
                    )
                ),
                GrammarTopic(
                    id = "ch3_kinds_overview",
                    titleEn = "2. Kinds of Pronoun (12)",
                    titleSd = "ضمير جا 12 قسم",
                    definitionEn = "Pronouns are divided into 12 kinds according to their function in a sentence.",
                    definitionSd = "جملي ۾ استعمال موجب ضمير جا هيٺيان قسم آهن:",
                    table = GrammarTable(
                        headers = listOf("#", "English", "Sindhi (سنڌي)"),
                        rows = listOf(
                            listOf("1", "Personal Pronoun", "ضمير خالص"),
                            listOf("2", "Demonstrative Pronoun", "ضمير اشارو"),
                            listOf("3", "Interrogative Pronoun", "ضمير استفهام"),
                            listOf("4", "Indefinite Pronoun", "ضمير مبهم"),
                            listOf("5", "Relative Pronoun", "ضمير موصول"),
                            listOf("6", "Compound Relative Pronoun", "ضمير موصول مرڪب"),
                            listOf("7", "Distributive Pronoun", "ضمير تقسيم"),
                            listOf("8", "Reflexive Pronoun", "ضمير مشترك"),
                            listOf("9", "Emphatic Pronoun", "ضمير تاڪيدي"),
                            listOf("10", "Reciprocal Pronoun", "ضمير باهمي"),
                            listOf("11", "Generic Pronoun", "ضمير جنسي"),
                            listOf("12", "Conjunctive Pronoun", "ضمير عطفي")
                        )
                    )
                ),
                GrammarTopic(
                    id = "ch3_personal",
                    titleEn = "3. Personal Pronoun",
                    titleSd = "ضمير خالص",
                    definitionEn = "Pronouns which stand for persons. Total 7: I, we, you, he, she, it, they.",
                    definitionSd = "اهڙا ضمير جيڪي اسم جي جاءِ تي ڪم اچن. ڪل ست آهن: I, we, you, he, she, it, they.",
                    table = GrammarTable(
                        headers = listOf("Person", "Sindhi", "Pronouns & Meaning"),
                        rows = listOf(
                            listOf("1st Person (Speaking)", "ضمير متڪلم", "I (مان - Singular), We (اسين - Plural)"),
                            listOf("2nd Person (Spoken to)", "ضمير حاضر", "You (تون/توهان - Singular & Plural)"),
                            listOf("3rd Person (Spoken of)", "ضمير غائب", "He (هو), She (هوءَ), It (اهو), They (اهي)")
                        )
                    ),
                    examples = listOf(
                        "I work / We dance — مان ڪم ڪيان ٿو / اسين نچون ٿا.",
                        "You are good — تون سٺو آهين / توهان سٺا آهيو."
                    )
                ),
                GrammarTopic(
                    id = "ch3_demonstrative_interrogative",
                    titleEn = "4. Demonstrative & Interrogative Pronouns",
                    titleSd = "ضمير اشارو ۽ ضمير استفهام",
                    definitionEn = "Demonstrative points to a noun (this, that, these, those). Interrogative asks a question (who, whom, which, whose, what).",
                    definitionSd = "ضمير اشارو ڪنهن اسم طرف اشارو ڪري ٿو، ۽ ضمير استفهام سوال پڇڻ جي ڪم اچي ٿو.",
                    bullets = listOf(
                        GrammarBullet("Demonstrative", "ضمير اشارو", "This (near singular), That (far singular), These (near plural), Those (far plural).", "This ويجهي واحد، That پري واحد، These ويجهي جمع ۽ Those پري جمع لاءِ."),
                        GrammarBullet("Interrogative", "ضمير استفهام", "Who, Whom, Which, Whose, What.", "سوال پڇڻ لاءِ استعمال ٿيندا آهن.")
                    ),
                    examples = listOf(
                        "This is a book. / That is your camera.",
                        "These are my dreams. / Those are my issues.",
                        "Who are you? / Whose is this book? / Which was your idea?"
                    )
                ),
                GrammarTopic(
                    id = "ch3_indefinite_relative",
                    titleEn = "5. Indefinite, Relative & Compound Relative",
                    titleSd = "ضمير مبهم، موصول ۽ مرڪب موصول",
                    definitionEn = "Indefinite refers generally (somebody, some, anybody, no one). Relative connects to a noun mentioned before (who, whom, which, that). Compound Relative adds -ever / -soever (whoever, whatever, whichever).",
                    definitionSd = "ضمير مبهم عام حوالو ڏئي ٿو. ضمير موصول ٻن جملن کي پاڻ ۾ ملائي ٿو. مرڪب موصول ever/soever لڳائڻ سان ٺهي ٿو.",
                    examples = listOf(
                        "Somebody has stolen her heart. — ڪنهن ماڻهو هن جي دل چورائي ورتي آهي.",
                        "This is the man who saved my life. — هي اهو ئي شخص آهي جنهن منهنجي زندگي بچائي.",
                        "Whatever he says is true. — جيڪو ڪجهه هي چوي ٿو سچ آهي.",
                        "Whoever inflates is beaten. — جيڪو سيٽبو سو سٽبو."
                    )
                ),
                GrammarTopic(
                    id = "ch3_distributive_reciprocal",
                    titleEn = "6. Distributive & Reciprocal Pronouns",
                    titleSd = "ضمير تقسيم ۽ ضمير باهمي",
                    definitionEn = "Distributive treats persons/things individually (each, either, neither) and ALWAYS takes a SINGULAR verb. Reciprocal shows mutuality: 'Each other' (two) and 'One another' (more than two).",
                    definitionSd = "ضمير تقسيم فردن کي الگ الگ ليکي ٿو ۽ هميشه واحد فعل کڻندو آهي. ضمير باهمي پاڻ ۾ لاڳاپي کي ظاهر ڪري ٿو.",
                    examples = listOf(
                        "Either of these boys is lying. (Singular verb 'is')",
                        "Neither of the professors was in the auditorium. (Singular verb 'was')",
                        "Two girls are fighting with each other. — ٻه ڇوڪريون پاڻ ۾ وڙهي رهيون آهن.",
                        "All Muslims are brethren with one another. — سڀ مسلمان پاڻ ۾ ڀائر آهن."
                    )
                ),
                GrammarTopic(
                    id = "ch3_reflexive_emphatic",
                    titleEn = "7. Reflexive & Emphatic Pronouns",
                    titleSd = "ضمير مشترك ۽ ضمير تاڪيدي",
                    definitionEn = "Formed with -self / -selves (myself, yourself/selves, himself, herself, itself, themselves). Reflexive is the object of the verb; Emphatic sits right after the subject for emphasis.",
                    definitionSd = "ضمير مشترك ۾ فاعل پاڻ مفعول طور ڪم اچي ٿو، جڏهن ته ضمير تاڪيدي زور/تاڪيد لاءِ فاعل سان گڏ اچي ٿو.",
                    notes = listOf(
                        GrammarBullet("Important Rule", "اهم اصول", "Never start a sentence with an Emphatic Pronoun: 'Myself I did it' (Wrong) → 'I myself did it' (Correct).", "ضمير تاڪيدي جملي جي شروعات ۾ نه رکجي.")
                    ),
                    examples = listOf(
                        "Man loves himself. / Zeenat cooks herself. (Reflexive)",
                        "I myself have done it. / He himself had stolen my locket. (Emphatic)"
                    )
                ),
                GrammarTopic(
                    id = "ch3_generic_conjunctive",
                    titleEn = "8. Generic & Conjunctive Pronouns",
                    titleSd = "ضمير جنسي ۽ ضمير عطفي",
                    definitionEn = "Generic refers to a whole class of entities rather than one member. Conjunctive joins two sentences together like a conjunction (who, which).",
                    definitionSd = "ضمير جنسي پوري جنس/نسل لاءِ ڪم اچي ٿو، ۽ ضمير عطفي ٻن جملن کي پاڻ ۾ ڳنڍي ٿو.",
                    examples = listOf(
                        "Leopards are dangerous animals. (all leopards)",
                        "This is the man who broke my watch. — هي اهو ماڻهو آهي جنهن منهنجي گهڙي ڀڳي."
                    )
                ),
                GrammarTopic(
                    id = "ch3_special_uses",
                    titleEn = "9. Points to Ponder: Uses of I, You, He, She, It, One",
                    titleSd = "ضميرن جا خاص استعمال",
                    definitionEn = "Special grammar rules for Personal and Indefinite pronouns from Glitter Gold English Grammar.",
                    definitionSd = "انگريزي گريمر موجب خاص ضميرن جا اهم استعمال:",
                    bullets = listOf(
                        GrammarBullet("I & You", "I ۽ You", "'I' is always Capital. 'You' takes a plural verb. (Poetry uses thee/thy).", "I هميشه Capital لکبو ۽ You سان جمع فعل لڳندو."),
                        GrammarBullet("He", "He جو استعمال", "Masculine gender, Allah, death/strength, news agencies (e.g., BBC), or unknown gender.", "مرد، الله تعاليٰ، طاقت وارين شين ۽ خبر رسان ادارن لاءِ."),
                        GrammarBullet("She", "She جو استعمال", "Feminine gender, moon/beauty, nations/countries, trains/ships/cars, languages, courts, political parties.", "عورت، خوبصورتي، ملڪن، ٽرين/جهاز/گاڏي، ٻولين ۽ ڪورٽ لاءِ."),
                        GrammarBullet("It", "It جو استعمال", "Lifeless things, time, distance, weather, introductory subject, artificial passive object, emphasis, babies of unknown sex, animals/birds.", "بي جان شين، وقت، مفاصلي، موسم، تعارفي فاعل ۽ تاڪيد لاءِ."),
                        GrammarBullet("One", "One جو استعمال", "Always takes 'one's' (NOT his/their). 'One of' takes a PLURAL noun.", "One سان هميشه one's لڳندو آهي. 'One of' سان اسم جمع ايندو.")
                    ),
                    examples = listOf(
                        "It is 12 o'clock. / It is 200 km away from here.",
                        "One should do one's duty. (NOT his/their duty)",
                        "This academy is one of the best academies in the country."
                    )
                ),
                GrammarTopic(
                    id = "ch3_key_rules",
                    titleEn = "10. Key Differences & Placement of Pronouns",
                    titleSd = "اهم فرق ۽ ضميرن جي ترتيب",
                    definitionEn = "Essential exam rules for competitive tests.",
                    definitionSd = "امتحانن لاءِ ضميرن جا انتهائي اهم اصول:",
                    bullets = listOf(
                        GrammarBullet("What vs Which", "What ۽ Which", "'What' is general (number unknown). 'Which' is for selection (number limited).", "What عام معنيٰ لاءِ، Which محدود چونڊ لاءِ."),
                        GrammarBullet("Superlative + That", "Superlative سان That", "Use 'that' (not who/which) after superlative degrees or person + animal/thing.", "Superlative Degree يا انسان+جانور گڏ هجن ته 'that' لڳايو."),
                        GrammarBullet("Placement (Good)", "سٺي ڪم ۾ ترتيب", "Order: 2nd, 3rd, 1st → You, he and I went together.", "سٺي ڪم لاءِ ترتيب: You, he and I."),
                        GrammarBullet("Placement (Fault)", "ڏوهه/غلطي ۾ ترتيب", "Order: 1st, 3rd, 2nd → I, he and you committed a robbery.", "ڏوهه يا غلطي جي صورت ۾ ترتيب: I, he and you."),
                        GrammarBullet("No-one", "No-one جو اصول", "Never use 'of' after 'no-one'.", "No-one سان 'of' نه لڳندو آهي.")
                    ),
                    examples = listOf(
                        "Neither of my friends is true. (Correct) / are true (Incorrect)",
                        "Shakespeare is the most outstanding poet that ever lived.",
                        "Mr Bean and his doll that came on the stage..."
                    )
                )
            )
        ),
             GrammarVerbChapter.chapter

    )
}
     

