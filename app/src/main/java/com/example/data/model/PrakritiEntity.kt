package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prakriti_assessments")
data class PrakritiEntity(
  @PrimaryKey
  val participantId: String,
  val mentalAnswers: String, // 19 comma-separated integers (0=Vata, 1=Pitta, 2=Kapha, -1=unanswered)
  val physicalAnswers: String, // 22 comma-separated integers (0=Vata, 1=Pitta, 2=Kapha, -1=unanswered)
  val mentalVata: Int = 0,
  val mentalPitta: Int = 0,
  val mentalKapha: Int = 0,
  val physicalVata: Int = 0,
  val physicalPitta: Int = 0,
  val physicalKapha: Int = 0,
  val totalVata: Int = 0,
  val totalPitta: Int = 0,
  val totalKapha: Int = 0,
  val dominantPrakriti: String = "INCOMPLETE", // "VATA", "PITTA", "KAPHA", "TIED", "INCOMPLETE"
  val isCompleted: Boolean = false,
  val isVerified: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis()
)
