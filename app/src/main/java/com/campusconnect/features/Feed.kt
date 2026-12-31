package com.campusconnect.features

val feed = Feature("posts", "Posts",
    listOf(Field("title", "Title"), Field("body", "Text"), Field("course", "Course"),
        Field("type", "Type", listOf("Discussion", "Announcement", "Help"))),
    listOf("course", "type"), "comments")
val comments = Feature("comments", "Comments", listOf(Field("title", "Comment")))
