package com.example.data

enum class EducationLevel(
    val label: String,
    val shortLabel: String,
    val subtitle: String
) {
    PRIMARY("Primary", "Primary", "Grades 1 – 6 / Std 1 – 8"),
    SECONDARY("Secondary", "Secondary", "Form 1 – 4 / High School"),
    COLLEGE("College", "College", "Certificate & Diploma"),
    UNIVERSITY("University", "University", "Undergraduate & Postgraduate");

    companion object {
        fun fromString(value: String): EducationLevel =
            entries.find { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: SECONDARY
    }
}

enum class ResourceType(
    val label: String,
    val shortLabel: String
) {
    PDF_BOOK("PDF Books", "Book"),
    SCHEME_OF_WORK("Schemes of Work", "Scheme"),
    LESSON_PLAN("Lesson Plans", "Lesson Plan"),
    NOTES("Study Notes", "Notes"),
    PAST_PAPER("Past Papers & Exams", "Past Paper");

    companion object {
        fun fromString(value: String): ResourceType =
            entries.find { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: NOTES
    }
}

enum class UserRole(val label: String) {
    STUDENT("Student"),
    TEACHER("Teacher"),
    ADMIN("Admin");

    companion object {
        fun fromString(value: String): UserRole =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: STUDENT
    }
}

enum class ResourceSort(val label: String) {
    LATEST("Newest First"),
    MOST_DOWNLOADED("Most Downloaded"),
    TITLE_ASC("Title (A–Z)")
}
