package com.campusconnect.features

data class Field(val key: String, val label: String, val options: List<String> = emptyList(), val adminOnly: Boolean = false)
data class Feature(val id: String, val title: String, val fields: List<Field>, val filters: List<String> = emptyList(), val child: String? = null)

val courses = Feature("courses", "Courses", listOf(Field("title", "Course code"), Field("body", "Course name")))
val allFeatures get() = listOf(feed, comments, library, questions, answers, issues, courses)
