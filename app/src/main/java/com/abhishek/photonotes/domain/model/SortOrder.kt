package com.abhishek.photonotes.domain.model

enum class SortOrder(val label: String) {
    DATE_DESC("Newest First"),   // default — latest createdAt on top
    DATE_ASC("Oldest First"),    // oldest createdAt on top
    NAME_ASC("Name A → Z"),      // alphabetical ascending by note text
    NAME_DESC("Name Z → A")      // alphabetical descending by note text
}
