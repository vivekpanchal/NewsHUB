package com.vivekpanchal.newshub.domain.model

/** Topics offered during onboarding; each one is also the search query behind its feed. */
object Categories {
    const val POLITICS = "Politics"
    const val SPORTS = "Sports"
    const val TECHNOLOGY = "Technology"
    const val ENTERTAINMENT = "Entertainment"
    const val SCIENCE = "Science"
    const val FASHION = "Fashion"
    const val TRAVEL = "Travel"
    const val STARTUPS = "Start Ups"

    val ALL: List<String> = listOf(
        POLITICS,
        ENTERTAINMENT,
        FASHION,
        SCIENCE,
        TECHNOLOGY,
        STARTUPS,
        TRAVEL,
        SPORTS,
    )

    val DEFAULT_CHOICES = listOf(TECHNOLOGY, STARTUPS, TRAVEL)
}
