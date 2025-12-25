package com.atb.smartattendance.ui.navigation

/**
 * Navigation routes for the app.
 */
sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object SubjectList : Screen("subjects")
    object SubjectDetail : Screen("subject/{subjectId}") {
        fun createRoute(subjectId: Long) = "subject/$subjectId"
    }
    object AddSubject : Screen("add_subject")
    object EditSubject : Screen("edit_subject/{subjectId}") {
        fun createRoute(subjectId: Long) = "edit_subject/$subjectId"
    }
    object Analytics : Screen("analytics")
    object Timetable : Screen("timetable")
    object Settings : Screen("settings")
    object Simulator : Screen("simulator/{subjectId}") {
        fun createRoute(subjectId: Long) = "simulator/$subjectId"
    }
}
