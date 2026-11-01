package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "participants")
data class ParticipantEntity(
  @PrimaryKey
  val id: String, // e.g. "DP-001"
  val name: String,
  val age: Int,
  val sex: String, // "Male", "Female", "Other"
  val village: String,
  val locality: String = "Mandi, Himachal Pradesh",
  val contact: String = "",
  val recruitmentLocation: String = "Ayurvedic Hospital / Community Camp, Mandi",
  val recruitmentDate: String,
  val studyGroup: String, // "GROUP_A" (Timur Datun), "GROUP_B" (Toothbrush)
  val isEligible: Boolean = true,
  val exclusionReason: String = "",
  val informedConsentObtained: Boolean = true,
  val prakritiConfirmed: String = "UNASSIGNED", // "VATA", "PITTA", "KAPHA", "UNASSIGNED"
  val status: String = "DRAFT", // "DRAFT", "INCOMPLETE", "VERIFIED"
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
  val verifiedAt: Long? = null,
  val examinerNotes: String = ""
)
