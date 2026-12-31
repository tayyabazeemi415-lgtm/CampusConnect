package com.campusconnect.features

val issues = Feature("issues", "Community issues",
    listOf(Field("title", "Issue"), Field("body", "Details"),
        Field("category", "Category", listOf("Facilities", "IT", "Library", "Transport")),
        Field("status", "Status", listOf("Open", "In progress", "Resolved"), adminOnly = true)),
    listOf("category", "status"))
