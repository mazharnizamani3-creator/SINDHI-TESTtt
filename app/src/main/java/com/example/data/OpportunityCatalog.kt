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
     * Live-only system: all Jobs, Scholarships, and Internships are published
     * exclusively by the verified Admin via Firebase Firestore. Zero fake items.
     */
    val defaultOpportunities: List<OpportunityDoc> = emptyList()
}
