package com.example.provincial.data

object ProvincialCatalog {
    val allSindhDistricts: List<SindhDistrictInfo> = listOf(
        SindhDistrictInfo("badin", "Badin", "بدين", "Banbhore", 24.6559, 68.8384),
        SindhDistrictInfo("dadu", "Dadu", "دادو", "Hyderabad", 26.7319, 67.7763),
        SindhDistrictInfo("ghotki", "Ghotki", "گھوٽڪي", "Sukkur", 28.0060, 69.3161),
        SindhDistrictInfo("hyderabad", "Hyderabad", "حيدرآباد", "Hyderabad", 25.3960, 68.3578),
        SindhDistrictInfo("jacobabad", "Jacobabad", "جيڪب آباد", "Larkana", 28.2769, 68.4514),
        SindhDistrictInfo("jamshoro", "Jamshoro", "ڄامشورو", "Hyderabad", 25.4361, 68.2802),
        SindhDistrictInfo("kambar_shahdadkot", "Qambar Shahdadkot", "قمبر شهدادڪوٽ", "Larkana", 27.5880, 68.0006),
        SindhDistrictInfo("karachi_central", "Karachi Central", "ڪراچي سينٽرل", "Karachi", 24.9313, 67.0374),
        SindhDistrictInfo("karachi_east", "Karachi East", "ڪراچي ايسٽ", "Karachi", 24.8920, 67.0747),
        SindhDistrictInfo("karachi_south", "Karachi South", "ڪراچي سائوٿ", "Karachi", 24.8607, 67.0011),
        SindhDistrictInfo("karachi_west", "Karachi West", "ڪراچي ويسٽ", "Karachi", 24.9180, 66.9600),
        SindhDistrictInfo("kashmore", "Kashmore", "ڪشمور", "Larkana", 28.4326, 69.5836),
        SindhDistrictInfo("khairpur", "Khairpur", "خيرپور", "Sukkur", 27.5295, 68.7592),
        SindhDistrictInfo("korangi", "Korangi", "ڪورنگي", "Karachi", 24.8358, 67.1310),
        SindhDistrictInfo("larkana", "Larkana", "لاڙڪاڻو", "Larkana", 27.5590, 68.2120),
        SindhDistrictInfo("malir", "Malir", "ملير", "Karachi", 24.8934, 67.2008),
        SindhDistrictInfo("matiari", "Matiari", "مٽياري", "Hyderabad", 25.5971, 68.4467),
        SindhDistrictInfo("mirpurkhas", "Mirpurkhas", "ميرپورخاص", "Mirpurkhas", 25.5276, 69.0159),
        SindhDistrictInfo("naushahro_feroze", "Naushahro Feroze", "نوشهرو فيروز", "SBA", 26.8401, 68.1227),
        SindhDistrictInfo("sanghar", "Sanghar", "سانگهڙ", "SBA", 26.0466, 68.9481),
        SindhDistrictInfo("sba", "Shaheed Benazirabad", "شهيد بينظير آباد", "SBA", 26.2442, 68.4100),
        SindhDistrictInfo("shikarpur", "Shikarpur", "شڪارپور", "Larkana", 27.9556, 68.6382),
        SindhDistrictInfo("sujawal", "Sujawal", "سجاول", "Banbhore", 24.6064, 68.0715),
        SindhDistrictInfo("sukkur", "Sukkur", "سکر", "Sukkur", 27.7052, 68.8574),
        SindhDistrictInfo("tando_allahyar", "Tando Allahyar", "ٽنڊو الهيار", "Hyderabad", 25.4605, 68.7195),
        SindhDistrictInfo("tando_ghulam_hyder", "Tando Ghulam Hyder", "ٽنڊو غلام حيدر", "Banbhore", 25.0604, 68.7982),
        SindhDistrictInfo("tando_muhammad_khan", "Tando Muhammad Khan", "ٽنڊو محمد خان", "Hyderabad", 25.1239, 68.5366),
        SindhDistrictInfo("tharparkar", "Tharparkar", "ٿرپارڪر", "Mirpurkhas", 24.7368, 69.7966),
        SindhDistrictInfo("thatta", "Thatta", "ٺٽو", "Banbhore", 24.7461, 67.9243),
        SindhDistrictInfo("umerkot", "Umerkot", "عمرڪوٽ", "Mirpurkhas", 25.3616, 69.7362)
    )

    fun findDistrict(name: String): SindhDistrictInfo =
        allSindhDistricts.firstOrNull {
            it.nameEn.equals(name, ignoreCase = true) || it.id.equals(name, ignoreCase = true)
        } ?: allSindhDistricts.first { it.id == "hyderabad" }

    val educationLevels = listOf(
        "Primary / Middle",
        "Matric",
        "Intermediate",
        "Bachelor / Graduate",
        "Master / M.Phil",
        "PhD / Research",
        "Vocational / Technical"
    )

    val interestTags = listOf(
        "Govt Jobs", "STS/SPSC/IBA Prep", "Teaching", "Agriculture",
        "Tech & IT", "Business", "Health & Blood", "Scholarships", "Sindh Heritage"
    )

    val emergencyContacts: List<HealthcareEntry> = listOf(
        HealthcareEntry("Sindh Rescue 1122 (Ambulance/Fire)", "All Sindh", "Emergency", "1122", "Provincial Emergency Service"),
        HealthcareEntry("Sindh Police Emergency", "All Sindh", "Emergency", "15", "24/7 Police Helpline"),
        HealthcareEntry("Fire Brigade", "All Sindh", "Emergency", "16", "Municipal Fire Response"),
        HealthcareEntry("Edhi Ambulance Service", "All Sindh", "Emergency", "115", "24/7 Welfare Ambulance"),
        HealthcareEntry("Chhipa Ambulance Service", "All Sindh", "Emergency", "1020", "Karachi & Sindh Welfare")
    )

    val hospitalsDirectory: List<HealthcareEntry> = listOf(
        HealthcareEntry("Dr. Ruth K. M. Pfau Civil Hospital", "Karachi South", "Government", "021-99215740", "Mission Road, Karachi"),
        HealthcareEntry("Jinnah Postgraduate Medical Centre (JPMC)", "Karachi East", "Government", "021-99201300", "Rafiqui Shaheed Road, Karachi"),
        HealthcareEntry("Indus Hospital & Health Network", "Korangi", "Private", "021-35112709", "Korangi Crossing, Karachi (Free Care)"),
        HealthcareEntry("Liaquat University Hospital (Civil)", "Hyderabad", "Government", "022-9210401", "Hospital Road, Hyderabad"),
        HealthcareEntry("Aga Khan Maternal & Child Care", "Hyderabad", "Private", "022-2780421", "Jamshoro Road, Hyderabad"),
        HealthcareEntry("Liaquat University Hospital (Jamshoro)", "Jamshoro", "Government", "022-9213305", "LUMHS Campus, Jamshoro"),
        HealthcareEntry("Indus Hospital Badin", "Badin", "Government", "0297-920042", "Civil Hospital Road, Badin"),
        HealthcareEntry("Chandka Medical College Hospital", "Larkana", "Government", "074-9410901", "Hospital Road, Larkana"),
        HealthcareEntry("Civil Hospital Sukkur", "Sukkur", "Government", "071-9310150", "Barrage Road, Sukkur"),
        HealthcareEntry("Peoples Medical University Hospital", "Shaheed Benazirabad", "Government", "0244-9370249", "Nawabshah"),
        HealthcareEntry("Civil Hospital Mirpurkhas", "Mirpurkhas", "Government", "0233-9290122", "Mirpurkhas City"),
        HealthcareEntry("District Headquarter Hospital Sanghar", "Sanghar", "Government", "0235-542130", "Sanghar City"),
        HealthcareEntry("District Headquarter Hospital Umerkot", "Umerkot", "Government", "0238-571012", "Umerkot City"),
        HealthcareEntry("Mithi Civil Hospital (DHQ)", "Tharparkar", "Government", "0232-261420", "Mithi, Tharparkar")
    )

    val firstAidGuides: List<Pair<String, String>> = listOf(
        "Heatstroke (لُو لڳڻ)" to "Move person to shade immediately, loosen clothing, apply cool wet cloths to neck/armpits, fan continuously, and offer sips of cool ORS if fully awake. Seek hospital care immediately if confused or unconscious.",
        "Snakebite (سپ جو ڏنگ)" to "Keep the person calm and still (movement spreads venom). Remove rings/watches near the bite. Do NOT cut, suck venom, or tie a tight tourniquet. Rush immediately to the nearest Civil Hospital for anti-venom.",
        "Bleeding Wound" to "Apply firm direct pressure with a clean cloth for 10+ minutes. Elevate limb if safe. Do not remove soaked cloth — add another layer on top and get emergency care for deep cuts.",
        "Minor Burns" to "Cool the burn under clean running cool (not ice-cold) water for 15–20 minutes. Do NOT apply toothpaste, butter, or oil. Cover loosely with clean non-stick cloth."
    )

    val vaccinationReminders: List<Pair<String, String>> = listOf(
        "At Birth" to "BCG, OPV-0, Hepatitis B (verify exact card with EPI Sindh vaccinator)",
        "6, 10 & 14 Weeks" to "Pentavalent, OPV, PCV, Rotavirus, IPV (at 14 weeks)",
        "9 & 15 Months" to "Measles-Rubella (MR-1 & MR-2) + Typhoid Conjugate Vaccine",
        "Adult / Maternal" to "Tetanus-Diphtheria (Td) during pregnancy & annual/seasonal advice from doctor."
    )

    val citizenServices: List<CitizenServiceGuide> = listOf(
        CitizenServiceGuide(
            id = "cnic",
            titleEn = "CNIC / Smart Card (NADRA)",
            titleSd = "شناختي ڪارڊ (نادرا)",
            department = "NADRA",
            officialUrl = "https://id.nadra.gov.pk/",
            stepsEn = listOf(
                "Create or sign in on Pak-ID portal or visit nearest NADRA Registration Centre (NRC).",
                "Provide biometrics, photograph, and parent/spouse CNIC details.",
                "Pay official fee via EasyPaisa/JazzCash/bank & track SMS token."
            ),
            stepsSd = listOf(
                "پهرين ويجهي نادرا سينٽر يا پاڪ آءِ ڊي پورٽل تي وڃو.",
                "والدين يا شادي شده هجڻ جي صورت ۾ گھر واري جو ڪارڊ ۽ ب فارم ڏيو.",
                "آفيشل فيس جمع ڪري ٽوڪن سنڀالي رکو."
            ),
            requiredDocs = listOf("CRC / B-Form (for first CNIC)", "Parent's valid CNIC", "Matric certificate (optional)", "Nikah Nama (if updating marital status)")
        ),
        CitizenServiceGuide(
            id = "birth_death",
            titleEn = "Birth / Death Registration",
            titleSd = "پيدائش / فوتگي سرٽيفڪيٽ",
            department = "Union Council / Sindh Local Govt",
            officialUrl = "https://www.sindh.gov.pk/",
            stepsEn = listOf(
                "Obtain hospital birth/death slip or witness verification.",
                "Submit application form at your local Union Council / Town Committee office.",
                "Collect computerized NADRA CRMS certificate after verification."
            ),
            stepsSd = listOf(
                "اسپتال جي پرچي يا تصديق وٺو.",
                "پنهنجي يونين ڪائونسل آفيس ۾ فارم جمع ڪرايو.",
                "تصديق بعد ڪمپيوٽرائيزڊ سرٽيفڪيٽ وصول ڪريو."
            ),
            requiredDocs = listOf("Hospital/Doctor slip", "Parents'/Applicant CNIC", "Witness CNIC (if home birth)", "Applicable UC challan")
        ),
        CitizenServiceGuide(
            id = "domicile_prc",
            titleEn = "Domicile & PRC (Form-D / C)",
            titleSd = "ڊوميسائيل ۽ پي آر سي",
            department = "Deputy Commissioner Office, Sindh",
            officialUrl = "https://www.sindh.gov.pk/",
            stepsEn = listOf(
                "Download/collect Domicile & PRC Form from Deputy Commissioner (DC) Office.",
                "Attach notarized affidavit, educational certificates, and residence proof.",
                "Deposit bank challan & submit file at DC/AC office counter for verification."
            ),
            stepsSd = listOf(
                "ڊي سي آفيس مان ڊوميسائيل ۽ پي آر سي جو فارم وٺو.",
                "تعليمي سندون، حلف نامو ۽ رهائش جو ثبوت لڳايو.",
                "بئنڪ چالان ڀري آفيس ۾ جمع ڪرايو."
            ),
            requiredDocs = listOf("CNIC & Father's CNIC", "Primary/Matric/Inter Certificates", "Utility bill / Voter list proof", "Rs. bank challan & photos")
        ),
        CitizenServiceGuide(
            id = "land_record",
            titleEn = "Land Record (Sindh Zameen / Fard)",
            titleSd = "زمين جو رڪارڊ / فارم VII",
            department = "Board of Revenue Sindh (LARMS)",
            officialUrl = "https://sindhzameen.gos.pk/",
            stepsEn = listOf(
                "Visit Sindh Zameen official portal or Taluka Peoples Service Centre.",
                "Search Deh/Tapo & Survey Number to view digitized record status.",
                "Request verified Form-VII / Mutation (Intiqal) through authorized counter."
            ),
            stepsSd = listOf(
                "سنڌ زمين پورٽل يا تعلقي سروس سينٽر تي وڃو.",
                "ديهه، تپو ۽ سروي نمبر ذريعي رڪارڊ ڏسو.",
                "فارم VII يا انتقال لاءِ سرڪاري ڪائونٽر تان درخواست ڏيو."
            ),
            requiredDocs = listOf("CNIC", "Survey / Block Number & Deh name", "Previous Form-VII or Sale Deed copy")
        ),
        CitizenServiceGuide(
            id = "property_reg",
            titleEn = "Property Registration & E-Stamping",
            titleSd = "ملڪيت جي رجسٽري ۽ اي اسٽامپ",
            department = "Board of Revenue / Sub-Registrar Sindh",
            officialUrl = "https://estamps.gos.pk/",
            stepsEn = listOf(
                "Generate official E-Stamp challan through Sindh E-Stamping portal.",
                "Pay stamp duty at authorized bank branch & verify barcode.",
                "Appear with buyer, seller & witnesses before Sub-Registrar for biometric registration."
            ),
            stepsSd = listOf(
                "اي اسٽامپ پورٽل تان سرڪاري چالان ٺاهيو.",
                "مقرر بئنڪ ۾ ڊيوٽي جمع ڪري تصديق ڪرايو.",
                "خريدار، وڪرو ڪندڙ ۽ شاهدن سان سب رجسٽرار وٽ بايوميٽرڪ ڪرايو."
            ),
            requiredDocs = listOf("CNICs of buyer, seller & 2 witnesses", "Original title deed / Form-VII", "Paid E-Stamp challan")
        ),
        CitizenServiceGuide(
            id = "driving_licence",
            titleEn = "Driving Licence (Sindh Police)",
            titleSd = "ڊرائيونگ لائسنس",
            department = "Driving License Branch Sindh Police",
            officialUrl = "https://dls.gos.pk/",
            stepsEn = listOf(
                "Apply online at dls.gos.pk or visit your District Driving License Branch.",
                "Get Learner Permit first, then appear for sign/driving test after waiting period.",
                "Pay bank fee & receive tracked smart driving licence."
            ),
            stepsSd = listOf(
                "dls.gos.pk تي آن لائن يا ضلعي لائسنس برانچ ۾ درخواست ڏيو.",
                "پهرين لرنر پرمٽ، پوءِ مقرر ڏينهن بعد ڊرائيونگ ٽيسٽ ڏيو.",
                "فيس ڀري سمارٽ لائسنس وصول ڪريو."
            ),
            requiredDocs = listOf("Valid CNIC", "Medical fitness form (if required)", "Bank fee receipt", "Existing Learner Permit (for permanent)")
        ),
        CitizenServiceGuide(
            id = "passport",
            titleEn = "Machine Readable Passport (MRP)",
            titleSd = "پاسپورٽ (DGIP)",
            department = "Directorate General of Immigration & Passports",
            officialUrl = "https://onlinemrp.dgip.gov.pk/",
            stepsEn = listOf(
                "Pay official passport fee via e-Payment / NBP challan.",
                "Visit Regional Passport Office or renew online via DGIP portal.",
                "Complete biometrics, photo & interview; track SMS collection notice."
            ),
            stepsSd = listOf(
                "اي پيمينٽ يا بئنڪ ذريعي پاسپورٽ جي سرڪاري فيس ڀريو.",
                "ريجنل پاسپورٽ آفيس وڃو يا آن لائن رينيو ڪريو.",
                "بايوميٽرڪ ۽ تصوير مڪمل ڪري ايس ايم ايس جو انتظار ڪريو."
            ),
            requiredDocs = listOf("Original valid CNIC / B-Form", "Fee payment receipt", "Previous passport (for renewal)", "NOC (for Govt employees)")
        )
    )

    val sindhUniversities: List<Pair<String, String>> = listOf(
        "University of Sindh (Jamshoro)" to "usindh.edu.pk • Annual admissions usually Sep–Nov",
        "Mehran UET (Jamshoro)" to "muet.edu.pk • Engineering, CS & Architecture",
        "University of Karachi (UoK)" to "uok.edu.pk • Morning & Evening BS/MS Programs",
        "NED University (Karachi)" to "neduet.edu.pk • Engineering & Computing",
        "LUMHS (Jamshoro)" to "lumhs.edu.pk • MBBS, BDS & Allied Health",
        "Shah Abdul Latif University (Khairpur)" to "salu.edu.pk • Arts, Sciences, Law & Business",
        "IBA Sukkur University" to "iba-suk.edu.pk • CS, BBA, Math & Education",
        "Quaid-e-Awam UET (Nawabshah)" to "quest.edu.pk • Engineering & IT",
        "Sindh Agriculture University (Tandojam)" to "sau.edu.pk • Agriculture, Vet & Food Sci"
    )

    val womenResources: List<WomenResourceItem> = listOf(
        WomenResourceItem(
            "Home-Based Business Ideas", "گھريلو ڪاروبار جا خيال", "Business",
            "Sindhi rilli & ajrak embroidery online, homemade spices/pickles, baking/tiffin service, tailoring boutique, mehndi/henna studio, and organic kitchen gardening.",
            "رلي ۽ اجرڪ جي آن لائن وڪري، مصالحا/آچار، گھريلو کاڌو، سِلائي ۽ بيوٽي سروس جا آسان موقعا.",
            "Tip: Use Business Hub's Invoice & Marketing Ideas generator to start small."
        ),
        WomenResourceItem(
            "Digital Skills & Freelancing Guide", "ڊجيٽل اسڪلز ۽ فري لانسنگ", "Skills",
            "Learn high-demand remote skills via free verified programs such as DigiSkills.pk (Graphic Design, Video Editing, Freelancing, E-Commerce, Virtual Assistant).",
            "DigiSkills.pk تان مفت آن لائن گرافڪ ڊيزائن، اي ڪامرس ۽ فري لانسنگ سکو.",
            "Official Free Portal: digiskills.pk"
        ),
        WomenResourceItem(
            "Women Legal Rights Awareness (Sindh)", "عورتن جا قانوني حق", "Legal Rights",
            "General awareness: Equal inheritance rights, protection against workplace harassment (ombudsman), free Nikah Nama review before signing, and protection against domestic abuse.",
            "وراثت جو حق، ڪم جي جاءِ تي تحفظ، ۽ گھريلو تشدد کان قانوني تحفظ بابت بنيادي ڄاڻ.",
            "Disclaimer: Educational overview only — consult a qualified lawyer or Sindh Ombudsperson."
        ),
        WomenResourceItem(
            "Verified Support Helplines", "تصديق ٿيل مددگار هيلپ لائينز", "Support",
            "Sindh Women Development Department, Provincial Ombudsman for Protection Against Harassment, and Sindh Police Women Helpdesks.",
            "سنڌ وومين ڊولپمينٽ ڊپارٽمينٽ ۽ پوليس وومين هيلپ ڊيسڪ تان محفوظ مدد.",
            "Emergency Police: 15 • Verify local helpdesk via sindh.gov.pk"
        )
    )

    val livestockGuides: List<LivestockGuide> = listOf(
        LivestockGuide(
            "cattle_buffalo", "Cattle & Buffalo (Dairy)", "ڳئون ۽ مينهن",
            "Ensure clean shade, fresh drinking water 24/7, balanced green fodder + dry bhosa + mineral mixture. Milk cleanly & store cool.",
            "صاف ڇانو، هر وقت صاف پاڻي، سائي گاهه سان گڏ منرل مڪسچر ۽ صاف کير ڏهڻ جو خيال رکو.",
            "Consult local Vet for seasonal FMD (Foot & Mouth) & HS (Gal Ghotu) schedules.",
            "Sudden stop in eating, bloat, high fever, blisters on mouth/hooves, or bloody diarrhea."
        ),
        LivestockGuide(
            "goat_sheep", "Goat & Sheep", "ٻڪري ۽ رڍ",
            "Keep sheds dry and elevated to prevent foot rot. Deworm regularly before monsoon & provide mineral salt licks.",
            "واڙو سڪل رکو، برسات کان اڳ پيٽ جي ڪيڙن جي دوا ۽ نمڪ ضرور ڏيو.",
            "Discuss PPR & Enterotoxemia vaccination schedule with Sindh Livestock Dept.",
            "Nasal discharge, severe cough, rapid diarrhea, or swollen joints."
        ),
        LivestockGuide(
            "poultry", "Poultry (Desi / Broiler)", "مرغيون / پولٽري",
            "Maintain dry litter, clean drinkers daily, steady ventilation against Sindh heatwaves, and strict biosecurity for visitors.",
            "بستر سڪل رکو، پاڻي جا برتن روز ڌوئو، گرمي ۾ هوا جو بندوبست ۽ ٻاهرين ماڻهن جي داخلا گھٽايو.",
            "Follow Newcastle (ND) / Gumboro vaccination program recommended by a vet.",
            "Droopy wings, sudden flock mortality, watery droppings, or gasping."
        )
    )

    val vetHospitals: List<HealthcareEntry> = listOf(
        HealthcareEntry("Sindh Agriculture University Vet Hospital", "Jamshoro", "Veterinary", "022-2765870", "Tandojam Campus"),
        HealthcareEntry("Civil Veterinary Hospital Hyderabad", "Hyderabad", "Veterinary", "Verify locally", "District Livestock Office, Hyderabad"),
        HealthcareEntry("Civil Veterinary Hospital Badin", "Badin", "Veterinary", "Verify locally", "Badin City"),
        HealthcareEntry("Civil Veterinary Hospital Larkana", "Larkana", "Veterinary", "Verify locally", "Larkana City"),
        HealthcareEntry("Civil Veterinary Hospital Sukkur", "Sukkur", "Veterinary", "Verify locally", "Sukkur City")
    )

    val labourRightsSummary: List<Pair<String, String>> = listOf(
        "Minimum Wage Verification" to "Minimum wage in Sindh is updated periodically by Sindh Labour & Human Resources Department. Always confirm the current official notification on labour.sindh.gov.pk rather than relying on rumors.",
        "Working Hours & Overtime" to "Standard statutory work hours and overtime pay rules apply under Sindh Factories & Shops Acts. Keep written attendance or payment records.",
        "Safety Gear (PPE)" to "Construction, electrical, welding, and factory workers should demand insulated gloves, helmets, masks, goggles, and safe scaffolding before starting work.",
        "Worker Social Security (SESSI)" to "Registered factory/establishment workers may qualify for Sindh Employees' Social Security Institution medical & injury coverage — ask your employer for registration card."
    )

    val phase3UpcomingModules: List<Triple<String, String, String>> = listOf(
        Triple("Tourism", "سياحت", "Coming in Phase 3"),
        Triple("Culture & Heritage", "ثقافت", "Use Heritage Explorer"),
        Triple("Sports", "راندين", "Coming in Phase 3"),
        Triple("Environment", "ماحوليات", "Coming in Phase 3"),
        Triple("Transport", "ٽرانسپورٽ", "Coming in Phase 3"),
        Triple("Marketplace", "مارڪيٽ پليس", "Coming in Phase 3"),
        Triple("Community Forum", "ڪميونٽي فورم", "Use Kisan Q&A now"),
        Triple("Volunteer Hub", "رضاڪار", "Coming in Phase 3"),
        Triple("Daily Life & Legal", "روزاني زندگي ۽ قانون", "Coming in Phase 3")
    )
}
