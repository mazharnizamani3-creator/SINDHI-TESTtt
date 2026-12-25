package com.example.data

object OpportunityCatalog {

    val jobCategories = listOf(
        "All",
        "BPS / Govt",
        "Teaching",
        "Police",
        "Health / Vaccinator",
        "Private"
    )

    val scholarshipCategories = listOf(
        "All",
        "HEC",
        "National",
        "Provincial",
        "Need-based"
    )

    val internshipCategories = listOf(
        "All",
        "Tech / IT",
        "Govt / Public",
        "Graduate"
    )

    /**
     * Verified official Sindh & Pakistan career, scholarship, and internship portals
     * used as offline-safe defaults and merged with live Firestore records.
     */
    val defaultOpportunities: List<OpportunityDoc> = listOf(
        OpportunityDoc(
            id = "spsc_bps_jobs",
            type = "JOB",
            category = "BPS / Govt",
            titleEn = "SPSC Provincial BPS-16 & BPS-17 Advertisements",
            titleSd = "سنڌ پبلڪ سروس ڪميشن گريڊ 16 ۽ 17 جون نوڪريون",
            organizationEn = "Sindh Public Service Commission (SPSC)",
            organizationSd = "سنڌ پبلڪ سروس ڪميشن حيدرآباد",
            locationEn = "All Sindh",
            locationSd = "سڄي سنڌ",
            lastDate = "Check active ads",
            applyUrl = "https://spsc.gos.pk/",
            detailsEn = "Official portal for verified BPS-16, BPS-17 and higher provincial government posts, syllabi, roll number slips, and test schedules across Sindh.",
            detailsSd = "صوبائي سرڪاري عهدن جا تصديق ٿيل اشتهار، نصاب، رول نمبر سلپس ۽ امتحانن جو شيڊول صرف SPSC جي اصل ويب سائيٽ تي چيڪ ڪريو.",
            featured = true,
            active = true
        ),
        OpportunityDoc(
            id = "sts_pst_jest_jobs",
            type = "JOB",
            category = "Teaching",
            titleEn = "PST, JEST & EST Teaching Recruitment Portal",
            titleSd = "پرائمري، جونيئر ۽ ايليمينٽري استادن (PST / JEST) جون نوڪريون",
            organizationEn = "IBA Sukkur Testing Service (STS)",
            organizationSd = "آءِ بي اي سکر ٽيسٽنگ سروس",
            locationEn = "Sukkur & All Sindh",
            locationSd = "سکر ۽ سڄي سنڌ",
            lastDate = "Check active ads",
            applyUrl = "https://apply.sts.net.pk/",
            detailsEn = "Apply online and download admit cards for School Education & Literacy Department teaching posts (PST, JEST, EST) and graduate screening tests.",
            detailsSd = "اسڪول ايجوڪيشن کاتي جي استادن جي ڀرتين (PST، JEST، EST) ۽ اسڪريننگ ٽيسٽن لاءِ آن لائين اپلائي ۽ رول نمبر سلپ ڊائون لوڊ ڪريو.",
            featured = true,
            active = true
        ),
        OpportunityDoc(
            id = "sindh_police_jobs",
            type = "JOB",
            category = "Police",
            titleEn = "Sindh Police Constable, Lady Constable & ASI",
            titleSd = "سنڌ پوليس ڪانسٽيبل، ليڊي ڪانسٽيبل ۽ ASI ڀرتي",
            organizationEn = "Sindh Police Department",
            organizationSd = "سنڌ پوليس کاتو",
            locationEn = "Karachi, Hyderabad & Ranges",
            locationSd = "ڪراچي، حيدرآباد ۽ سڀ رينج",
            lastDate = "Verify on portal",
            applyUrl = "https://www.sindhpolice.gov.pk/",
            detailsEn = "Official notifications for police constable, driver constable, lady constable, and ASI recruitment drives including physical and written test updates.",
            detailsSd = "سنڌ پوليس جي نئين ڀرتين، جسماني ٽيسٽ، لکت واري امتحان ۽ ميرٽ لسٽن بابت سرڪاري اطلاع.",
            featured = false,
            active = true
        ),
        OpportunityDoc(
            id = "health_vaccinator_jobs",
            type = "JOB",
            category = "Health / Vaccinator",
            titleEn = "EPI Vaccinator & Health Department Careers",
            titleSd = "صحت کاتي ۽ ويڪسينيٽر جون آساميون",
            organizationEn = "Sindh Health Department / EPI",
            organizationSd = "صحت کاتو حڪومت سنڌ",
            locationEn = "Districts across Sindh",
            locationSd = "سنڌ جا سمورا ضلعا",
            lastDate = "Verify on portal",
            applyUrl = "https://sindhhealth.gov.pk/",
            detailsEn = "Track official Sindh Health Department, EPI Vaccinator, dispenser, and paramedical recruitment announcements by district.",
            detailsSd = "ويڪسينيٽر، ڊسپينسر ۽ ٻين طبي عملي جي ضلعي وار ڀرتين جا سرڪاري اشتهار چيڪ ڪريو.",
            featured = false,
            active = true
        ),
        OpportunityDoc(
            id = "private_career_guide",
            type = "JOB",
            category = "Private",
            titleEn = "Verified Private Sector & Banking Careers",
            titleSd = "پرائيويٽ سيڪٽر، بئنڪنگ ۽ ٽيليڪام نوڪريون",
            organizationEn = "State Bank & Private Employers",
            organizationSd = "بئنڪنگ ۽ خانگي ادارا",
            locationEn = "Karachi / Hyderabad / Remote",
            locationSd = "ڪراچي / حيدرآباد / ريموٽ",
            lastDate = "Rolling intake",
            applyUrl = "https://www.sbp.org.pk/careers/",
            detailsEn = "Explore trainee officer, management trainee, customer support, and verified entry-level private opportunities including State Bank careers.",
            detailsSd = "ٽريني آفيسر، بئنڪنگ، مئنيجمينٽ ٽريني ۽ خانگي ادارن ۾ تازو گريجوئيٽ نوجوانن لاءِ روزگار جا موقعا.",
            featured = false,
            active = true
        ),
        OpportunityDoc(
            id = "hec_scholarships",
            type = "SCHOLARSHIP",
            category = "HEC",
            titleEn = "HEC National & Overseas Scholarships",
            titleSd = "ايڇ اي سي قومي ۽ پرڏيهي اسڪالرشپس",
            organizationEn = "Higher Education Commission (HEC)",
            organizationSd = "هائير ايجوڪيشن ڪميشن پاڪستان",
            locationEn = "Pakistan & Abroad",
            locationSd = "پاڪستان ۽ ٻاهرين ملڪ",
            lastDate = "Seasonal calls",
            applyUrl = "https://www.hec.gov.pk/english/scholarshipsgrants/Pages/default.aspx",
            detailsEn = "Official undergraduate, graduate, doctoral, and overseas merit scholarships managed directly by HEC Pakistan.",
            detailsSd = "انڊر گريجوئيٽ، ماسٽرز، پي ايڇ ڊي ۽ پرڏيهي اعليٰ تعليم لاءِ ميرٽ ۽ سرڪاري اسڪالرشپس.",
            featured = true,
            active = true
        ),
        OpportunityDoc(
            id = "sef_provincial_scholarship",
            type = "SCHOLARSHIP",
            category = "Provincial",
            titleEn = "Sindh Education Foundation Student Scholarships",
            titleSd = "سنڌ ايجوڪيشن فائونڊيشن اسڪالرشپ پروگرام",
            organizationEn = "Sindh Education Foundation (SEF)",
            organizationSd = "سنڌ ايجوڪيشن فائونڊيشن",
            locationEn = "Sindh Province",
            locationSd = "صوبو سنڌ",
            lastDate = "Seasonal calls",
            applyUrl = "https://www.sef.org.pk/",
            detailsEn = "Official provincial education scholarships, school excellence grants, and teacher training initiatives across Sindh.",
            detailsSd = "سنڌ جي شاگردن لاءِ تعليمي وظيفا، اسڪالرشپ پروگرام ۽ اسڪول سڌاري جا موقعا.",
            featured = false,
            active = true
        ),
        OpportunityDoc(
            id = "hec_need_based",
            type = "SCHOLARSHIP",
            category = "Need-based",
            titleEn = "HEC Need-Based & Merit Support Program",
            titleSd = "ضرورتمند ۽ قابل شاگردن لاءِ نيڊ بيسڊ اسڪالرشپ",
            organizationEn = "HEC / Public Universities",
            organizationSd = "ايڇ اي سي ۽ سرڪاري يونيورسٽيون",
            locationEn = "All Public Universities",
            locationSd = "سموريون سرڪاري يونيورسٽيون",
            lastDate = "Check university office",
            applyUrl = "https://scholarship.hec.gov.pk/",
            detailsEn = "Financial aid covering tuition fees and living stipends for deserving undergraduate students admitted to public universities in Sindh and Pakistan.",
            detailsSd = "سرڪاري يونيورسٽين ۾ داخل ضرورتمند شاگردن لاءِ ٽيوشن فيس ۽ ماهوار وظيفي جي سهولت.",
            featured = false,
            active = true
        ),
        OpportunityDoc(
            id = "national_talent_scholarship",
            type = "SCHOLARSHIP",
            category = "National",
            titleEn = "Pakistan Bait-ul-Mal & National Talent Grants",
            titleSd = "پاڪستان بيت المال ۽ قومي تعليمي وظيفا",
            organizationEn = "Pakistan Bait-ul-Mal",
            organizationSd = "پاڪستان بيت المال",
            locationEn = "All Pakistan",
            locationSd = "سڄو پاڪستان",
            lastDate = "Open year-round",
            applyUrl = "https://www.pbm.gov.pk/",
            detailsEn = "National student financial assistance and educational stipends for eligible college and university learners.",
            detailsSd = "ڪاليج ۽ يونيورسٽي جي مستحق شاگردن لاءِ قومي مالي مدد ۽ تعليمي وظيفا.",
            featured = false,
            active = true
        ),
        OpportunityDoc(
            id = "digiskills_internship",
            type = "INTERNSHIP",
            category = "Tech / IT",
            titleEn = "DigiSkills Free Digital Training & Freelancing",
            titleSd = "ڊجي اسڪلز مفت ڊجيٽل ٽريننگ ۽ عملي مهارتون",
            organizationEn = "Ministry of IT & Telecom / Ignite",
            organizationSd = "وزارت آءِ ٽي ۽ ٽيليڪام",
            locationEn = "Online / Nationwide",
            locationSd = "آن لائين / سڄي ملڪ مان",
            lastDate = "Quarterly batches",
            applyUrl = "https://digiskills.pk/",
            detailsEn = "Free certified courses in freelancing, web development, graphic design, and SEO that help students qualify for paid remote internships.",
            detailsSd = "فري لانسنگ، گرافڪ ڊيزائن، ويب ڊولپمينٽ ۽ ڊجيٽل مارڪيٽنگ جا مفت سرٽيفائيڊ ڪورسز.",
            featured = true,
            active = true
        ),
        OpportunityDoc(
            id = "pseb_it_internship",
            type = "INTERNSHIP",
            category = "Tech / IT",
            titleEn = "PSEB Tech Destination Internship Program",
            titleSd = "سافٽ ويئر ايڪسپورٽ بورڊ آءِ ٽي انٽرنشپ",
            organizationEn = "Pakistan Software Export Board (PSEB)",
            organizationSd = "پاڪستان سافٽ ويئر ايڪسپورٽ بورڊ",
            locationEn = "Karachi / Hyderabad / Remote",
            locationSd = "ڪراچي / حيدرآباد / ريموٽ",
            lastDate = "Verify active batches",
            applyUrl = "https://pseb.org.pk/",
            detailsEn = "Structured internships placing IT and Computer Science graduates with registered software houses across Pakistan.",
            detailsSd = "آءِ ٽي ۽ ڪمپيوٽر سائنس گريجوئيٽس لاءِ رجسٽرڊ سافٽ ويئر هائوسز ۾ عملي انٽرنشپ جا موقعا.",
            featured = false,
            active = true
        ),
        OpportunityDoc(
            id = "sbp_summer_internship",
            type = "INTERNSHIP",
            category = "Graduate",
            titleEn = "SBP Summer Internship & Public Policy Track",
            titleSd = "اسٽيٽ بئنڪ سمر انٽرنشپ پروگرام",
            organizationEn = "State Bank of Pakistan",
            organizationSd = "اسٽيٽ بئنڪ آف پاڪستان",
            locationEn = "Karachi & Regional Offices",
            locationSd = "ڪراچي ۽ ريجنل آفيسون",
            lastDate = "Annual summer call",
            applyUrl = "https://www.sbp.org.pk/careers/",
            detailsEn = "Paid internship opportunities for final-year undergraduate and master's students in economics, finance, IT, and management.",
            detailsSd = "فنانس، اڪنامڪس، آءِ ٽي ۽ مئنيجمينٽ جي آخري سال جي شاگردن لاءِ معاوضي واري انٽرنشپ.",
            featured = false,
            active = true
        )
    )
}
