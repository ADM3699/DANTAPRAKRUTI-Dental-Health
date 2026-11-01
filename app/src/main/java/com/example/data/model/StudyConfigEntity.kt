package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_config")
data class StudyConfigEntity(
  @PrimaryKey
  val id: Int = 1,
  val studyTitle: String = "Twig vs Bristle: A Comparative Cross-Sectional Assessment of Gingival Health Among Timur (Zanthoxylum armatum) Datun and Toothbrush Users Across Prakriti Profiles in Mandi, Himachal Pradesh",
  val researchLocation: String = "Mandi district, Himachal Pradesh, India",
  val studyDuration: String = "Three months",
  val targetTotal: Int = 150,
  val targetGroupA: Int = 75,
  val targetGroupB: Int = 75,
  val targetSubgroup: Int = 25,
  val leadExaminer: String = "Postgraduate Research Scholar, MD (Ayurveda)",
  val calibrationKappa: Double = 0.88,
  val ethicalApprovalNumber: String = "IEC/AYU/MND/2026/042"
)
