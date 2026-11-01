package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dental_examinations")
data class DentalExaminationEntity(
  @PrimaryKey
  val participantId: String,
  val examinationDate: String,
  val examinerName: String = "Lead Dental Examiner",
  val piScores: String, // 24 comma-separated integers (0, 1, 2, 3 or -1 if unrecorded)
  val giScores: String, // 24 comma-separated integers (0, 1, 2, 3 or -1 if unrecorded)
  val piMean: Double = 0.0,
  val giMean: Double = 0.0,
  val isPiComplete: Boolean = false,
  val isGiComplete: Boolean = false,
  val isVerified: Boolean = false,
  val verifiedAt: Long? = null,
  val updatedAt: Long = System.currentTimeMillis()
)
