package com.campusconnect.features

val questions = Feature("questions", "Questions",
    listOf(Field("title", "Question"), Field("body", "Details"), Field("course", "Course"),
        Field("status", "Status", listOf("Open", "Solved"))),
    listOf("course", "status"), "answers")
val answers = Feature("answers", "Answers", listOf(Field("title", "Answer")))
