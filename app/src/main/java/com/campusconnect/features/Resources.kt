package com.campusconnect.features

val library = Feature("resources", "Resources",
    listOf(Field("title", "Title"), Field("body", "Description"), Field("link", "File link (https)"),
        Field("course", "Course"), Field("type", "Type", listOf("Notes", "Past paper", "Summary"))),
    listOf("course", "type"))
