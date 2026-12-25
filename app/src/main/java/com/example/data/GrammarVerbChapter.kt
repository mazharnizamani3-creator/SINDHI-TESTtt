package com.example.data

object GrammarVerbChapter {
    val chapter: GrammarChapter = GrammarChapter(
        number = 4,
        titleEn = "The Verb",
        titleSd = "فعل (Verb)",
        subtitleEn = "Definition, Kinds, Forms, Transitive/Intransitive, Moods, Gerund, Participle, Infinitive, Modals, Phrasal Verbs & Animal Idioms",
        subtitleSd = "وصف، قسم، صورتون، متعدي/لازمي، كيفيت، اسم مصدر، صفت فعلي، مددي فعل، فقراتي فعل ۽ محاورا",
        topics = listOf(
            GrammarTopic(
                id = "ch4_verb_def",
                titleEn = "1. Definition & Main Kinds of Verb",
                titleSd = "فعل جي وصف ۽ مکيه قسم",
                definitionEn = "A Verb is a telling word that indicates an action/activity or a condition/state of a person or thing. Its two main kinds are Main Verb (Action/Principal Verb) and Auxiliary Verb (Helping Verb).",
                definitionSd = "فعل اهڙو لفظ آهي جيڪو جملي ۾ ڪنهن ماڻهو يا شيءِ جي ڪم (action) يا هئڻ/ٿيڻ جي حالت (condition) کي ظاهر ڪري. فعل جا ٻه مکيه قسم آهن: فعل خاص (Main Verb) ۽ فعل مددي (Auxiliary Verb).",
                bullets = listOf(
                    GrammarBullet(
                        labelEn = "Main Verb (Action / Principal)",
                        labelSd = "فعل خاص (Action Verb)",
                        detailEn = "Shows an action in a sentence (e.g., eat, ring, dance, go, climb).",
                        detailSd = "اهڙو لفظ جيڪو جملي ۾ ڪنهن ڪم (action) کي ظاهر ڪري."
                    ),
                    GrammarBullet(
                        labelEn = "Auxiliary Verb (Helping Verb)",
                        labelSd = "فعل مددي (Helping Verb)",
                        detailEn = "Helps the main verb or shows state: Present (is, am, are), Past (was, were), Future (shall be, will be).",
                        detailSd = "اهڙا فعل جيڪي هئڻ/ٿيڻ جي معنيٰ ڏين يا فعل خاص جي مدد ڪن."
                    )
                ),
                examples = listOf(
                    "I do work. — مان ڪم ڪيان ٿو.",
                    "She climbs. — هوءَ چڙهي ٿي.",
                    "Ali eats meal. — علي ماني کائي ٿو.",
                    "He is a doctor. — هو ڊاڪٽر آهي."
                )
            ),
            GrammarTopic(
                id = "ch4_verb_forms",
                titleEn = "2. Forms of Verb (Regular vs. Irregular)",
                titleSd = "فعل جون صورتون (قاعدي وارا ۽ بي قاعدي وارا)",
                definitionEn = "Every verb has 3 forms used to make tenses: First Form (Present), Second Form (Past), and Third Form (Past Participle).",
                definitionSd = "فعل جون ٽي صورتون هونديون آهن جيڪي زمان (Tense) ٺاهڻ لاءِ استعمال ٿينديون آهن: پهرين (Present)، ٻئي (Past) ۽ ٽئين (Past Participle).",
                table = GrammarTable(
                    headers = listOf("Type", "Rule", "Examples (1st → 2nd → 3rd)"),
                    rows = listOf(
                        listOf("Regular (Weak Verbs)", "Add -d or -ed (double final consonant if preceded by single vowel)", "Kill→Killed→Killed, Play→Played→Played, Love→Loved→Loved, Stop→Stopped→Stopped, Rub→Rubbed→Rubbed"),
                        listOf("Irregular (Strong Verbs)", "Change the vowel or spelling", "Awake→Awoke→Awaken, Catch→Caught→Caught, Give→Gave→Given, Go→Went→Gone, Sing→Sang→Sung, Speak→Spoke→Spoken, Write→Wrote→Written"),
                        listOf("Unchanged Verbs", "All 3 forms stay the same", "Bet→Bet→Bet, Burst→Burst→Burst, Cut→Cut→Cut, Let→Let→Let, Shut→Shut→Shut, Split→Split→Split")
                    )
                )
            ),
            GrammarTopic(
                id = "ch4_verb_types",
                titleEn = "3. Important Types of Verbs",
                titleSd = "فعل جا اهم قسم (Transitive, Intransitive & More)",
                definitionEn = "Verbs are also classified by whether they take an object, complement, preposition, or continuous form.",
                definitionSd = "فعل کي مفعول (object)، حرف جر (preposition) ۽ زمان استمراري جي استعمال موجب هيٺين قسمن ۾ ورهايو وڃي ٿو.",
                table = GrammarTable(
                    headers = listOf("Type", "Sindhi", "Rule & Example"),
                    rows = listOf(
                        listOf("Transitive Verb", "فعل متعدي", "Takes a direct object: 'I eat a mango.' / 'She drinks a syrup.'"),
                        listOf("Intransitive Verb", "فعل لازمي", "No direct object: 'I go.' / 'She comes.' / 'Ayaz laughs at me.'"),
                        listOf("Factitive Verb", "فعل اڻ پورو", "Needs another word after object to complete meaning: 'He made me fool.'"),
                        listOf("Copular / Linking", "فعل ڳنڍيندڙ", "Connects subject to noun/adjective complement: 'I am a boy.' / 'Food tastes nice.'"),
                        listOf("Ergative Verb", "ٻئي صورت وارو", "Used both transitively & intransitively: open, sell, change, meet, forget."),
                        listOf("Prepositional Verb", "حرف جر وارو", "Takes a fixed preposition: care for, look after, act upon, insist on, consist of."),
                        listOf("Finite Verb", "محدود فعل", "Limited by time, number, person & tense: is, am, are, was, were, go."),
                        listOf("Infinite Verb", "آزاد فعل", "Not limited by tense/person: to go, to sit, to play."),
                        listOf("Dynamic Verb", "چست/هلندڙ فعل", "Easily used in continuous tense: jumping, running, following."),
                        listOf("Stative Verb", "جمودار فعل", "Normally NOT used in continuous tense: belong, know, love, hate, own, understand.")
                    )
                )
            ),
            GrammarTopic(
                id = "ch4_mood",
                titleEn = "4. Mood (Condition of a Verb)",
                titleSd = "فعل جي كيفيت (Mood)",
                definitionEn = "Mood shows whether a verb expresses a fact, command, wish, question, or condition.",
                definitionSd = "جملي ۾ فعل ڪا حقيقت، حڪم، منع، سوال يا خواهش ڏسي ته ان کي فعل جي كيفيت (Mood) چئبو آهي.",
                table = GrammarTable(
                    headers = listOf("Mood", "Use", "Examples"),
                    rows = listOf(
                        listOf("Indicative Mood", "Fact, universal truth, question, negation, supposition", "God is one. / Am I a professor? / She is unhappy."),
                        listOf("Imperative Mood", "Command, exhortation, request, blessing", "Do it. / Help the needy. / Please leave me. / May God bless you!"),
                        listOf("Subjunctive Mood", "Wish, purpose, condition, doubt", "Would that I were the prime minister! / If you do not do it..."),
                        listOf("Infinitive Mood", "Points to action using 'to + verb'", "I want to go. / She likes to come.")
                    )
                ),
                notes = listOf(
                    GrammarBullet("Wish Rule", "خواهش جو قاعدو", "In Subjunctive 'wish' sentences, always use plural 'were' regardless of the subject: 'Would that she were mine!'", "خواهش ظاهر ڪرڻ لاءِ فاعل ڪهڙو به هجي، فعل جمع (were) رکجي ٿو.")
                )
            ),
            GrammarTopic(
                id = "ch4_gerund_participle_inf",
                titleEn = "5. Gerund, Participle & Infinitive",
                titleSd = "اسم مصدر (Gerund/Infinitive) ۽ صفت فعلي (Participle)",
                definitionEn = "Verbal nouns and verbal adjectives formed from verbs.",
                definitionSd = "فعل مان ٺهندڙ اسم (Gerund)، صفت (Participle) ۽ مصدر (Infinitive).",
                bullets = listOf(
                    GrammarBullet(
                        labelEn = "Gerund (Verb + ing as Noun)",
                        labelSd = "اسم مصدر (Gerund)",
                        detailEn = "Works as a noun (Verbal Noun): 'Smoking is a bad habit.' / 'I love shopping.' / 'I like swimming.'",
                        detailSd = "فعل پويان 'ing' لڳائڻ سان اسم (Noun) جو ڪم ڏئي ٿو."
                    ),
                    GrammarBullet(
                        labelEn = "Present Participle (Verb + ing)",
                        labelSd = "اسم حاليه",
                        detailEn = "Acts as an adjective or continuous tense: 'Smiling face is always attractive.' / 'Seeing her father, she ran.'",
                        detailSd = "فعل پويان 'ing' لڳائڻ سان صفت (Verbal Adjective) جو ڪم ڏئي ٿو."
                    ),
                    GrammarBullet(
                        labelEn = "Past Participle (3rd Form)",
                        labelSd = "اسم مفعول",
                        detailEn = "Used for past/passive meaning: 'A broken heart.' / 'Blinded by anger, he left.'",
                        detailSd = "فعل جي ٽئين صورت جيڪا صفت يا ماضي جو ڪم ڏئي ٿي."
                    ),
                    GrammarBullet(
                        labelEn = "Perfect Participle (Having + 3rd Form)",
                        labelSd = "اسم كامل",
                        detailEn = "Shows recently completed action: 'Having done his work, he went to school.'",
                        detailSd = "Having کان پوءِ فعل هميشه ٽئين صورت ۾ ايندو آهي."
                    ),
                    GrammarBullet(
                        labelEn = "Infinitive (to + 1st Form) & Bare Infinitive",
                        labelSd = "اسم مصدر (to سان ۽ بنا to)",
                        detailEn = "With 'to': 'To err is human.' Bare infinitive (NO 'to'): after let, make, see, hear, watch, need, dare, had better, would rather.",
                        detailSd = "انگريزي ۾ 'to' ۽ سنڌي ۾ 'ڻ' لڳائڻ سان مصدر ٺهي ٿو. ڪجهه فعلن (let, make, had better) سان 'to' ناهي لڳندو."
                    )
                )
            ),
            GrammarTopic(
                id = "ch4_modals",
                titleEn = "6. Modal & Auxiliary Verbs Usage",
                titleSd = "مددي فعلن (Modal Verbs) جو استعمال",
                definitionEn = "Key helping verbs used for future, duty, advice, permission, ability, necessity, and possibility.",
                definitionSd = "مستقبل، فرض، صلاح، اجازت، قابليت، مجبوري ۽ امڪان ظاهر ڪرڻ لاءِ اهم مددي فعل.",
                table = GrammarTable(
                    headers = listOf("Verb", "Primary Uses", "Example"),
                    rows = listOf(
                        listOf("Is / Am / Are", "Present state, continuous, passive, plan", "I am a student. / She is coming. / I am to leave."),
                        listOf("Was / Were", "Past state, continuous, passive, plan", "I was junior. / You were to come in time."),
                        listOf("Shall / Will", "Future (I/We = shall, others = will); reversed for threat/promise", "I shall be a painter. / I will definitely do it."),
                        listOf("Should / Ought to", "Duty, advice, obligation ('ought to' has stronger emphasis); Lest + should = متان", "You should work hard. / He works hard lest he should fail."),
                        listOf("Would", "Polite request, wish, past habit (like used to), optative", "Would you please give me your pen? / Would that I were premier!"),
                        listOf("Can / Could", "Present/past ability, permission, request, possibility", "I can run for 4 hours. / Could you wait for a moment?"),
                        listOf("Must / Have to", "Must = speaker's own duty/certainty; Have to = external obligation", "I must stop smoking. / I have to stop smoking (doctor's advice)."),
                        listOf("May / Might", "Permission, possibility, desire/wish, purpose (so that)", "May I come in? / May Sindh prosper! / It may rain."),
                        listOf("Used to", "Discontinued past habit", "He used to work for hours. / I am used to smoking."),
                        listOf("Need / Dare", "Necessity / courage (no s/ed/to in direct negative/question)", "Need not worry. / How dare you say it to me?")
                    )
                )
            ),
            GrammarTopic(
                id = "ch4_phrasal_idioms",
                titleEn = "7. Phrasal Verbs & Animal-Related Verbs/Idioms",
                titleSd = "فقراتي فعل (Phrasal Verbs) ۽ جانورن سان لاڳاپيل محاورا",
                definitionEn = "Two-word verbs (Verb + Adverb/Preposition) and common idioms derived from animals.",
                definitionSd = "فعل سان حرف جر يا ظرف لڳائي ٺهندڙ فقراتي فعل ۽ اهم انگريزي محاورا.",
                bullets = listOf(
                    GrammarBullet("Put off", "متائڻ / ملتوي ڪرڻ", "I have put off my idea.", "مون پنهنجو خيال متائي ڇڏيو آهي."),
                    GrammarBullet("Give up", "ڇڏي ڏيڻ", "She gave up smoking.", "هن سگريٽ نوشي ڇڏي ڏني."),
                    GrammarBullet("Pass away", "گذاري وڃڻ", "The great brothers passed away.", "عظيم ڀائر گذاري ويا."),
                    GrammarBullet("Break down", "خراب ٿي وڃڻ", "His health has broken down.", "هن جي صحت خراب ٿي وئي آهي."),
                    GrammarBullet("Break into", "کاٽ هڻڻ", "The thieves broke into his house.", "چورن هن جي گهر ۾ کاٽ هنيو."),
                    GrammarBullet("Let down", "مايوس ڪرڻ", "She will never let you down.", "هوءَ توکي ڪڏهن به مايوس نه ڪندي.")
                ),
                table = GrammarTable(
                    headers = listOf("Idiom", "Meaning (English)", "Sindhi (سنڌي)"),
                    rows = listOf(
                        listOf("Take the bull by the horns", "To face difficulty bravely", "مشڪل جو مقابلو ڪرڻ"),
                        listOf("Bear fruit", "To bring a good result", "ميوو جهلڻ / نتيجو آڻڻ"),
                        listOf("Cry wolf", "False alarm / pretension", "ڪوڙي واويلا ڪرڻ"),
                        listOf("A lion's share", "A very big share", "وڏو حصو"),
                        listOf("A dark horse", "An unexpected winner", "ڇپو رستم"),
                        listOf("Crocodile tears", "Insincere sorrow", "فرضي ڳوڙها"),
                        listOf("A black sheep", "A bad character person", "برو ماڻهو"),
                        listOf("A wild goose chase", "Attempting something impossible", "ناقابل حاصل شئي جو پيڇو"),
                        listOf("Fish out of water", "Uncomfortable / in trouble", "بي چين / پريشان"),
                        listOf("To smell a rat", "To suspect something wrong", "دال ۾ ڪجهه ڪارو آهي"),
                        listOf("Turn turtle", "To capsize / overturn", "اونڌو ٿيڻ")
                    )
                )
            )
        )
    )
}
