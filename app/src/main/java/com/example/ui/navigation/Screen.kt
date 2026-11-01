package com.example.ui.navigation

sealed class Screen(val route: String, val title: String) {
  object Dashboard : Screen("dashboard", "Research Dashboard")
  object Introduction : Screen("introduction", "Study Introduction")
  object Registration : Screen("registration", "Participant Registration")
  object ParticipantList : Screen("participants", "Participant Records")
  object Prakriti : Screen("prakriti", "Prakriti Assessment")
  object OralHygiene : Screen("oral_hygiene", "Oral Hygiene Questionnaire")
  object DentalExam : Screen("dental_exam", "Dental Examination")
  object Verification : Screen("verification", "Data Verification")
  object Stats : Screen("stats", "Statistical Analysis")
  object ResultsReport : Screen("results", "Research Results & Dissertation")
  object Settings : Screen("settings", "Settings & Administration")
}
