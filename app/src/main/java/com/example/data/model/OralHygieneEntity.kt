package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "oral_hygiene_records")
data class OralHygieneEntity(
  @PrimaryKey
  val participantId: String,
  val cleaningMethod: String, // "TIMUR_DATUN", "TOOTHBRUSH"
  val frequencyPerDay: String = "Once daily",
  val habitDuration: String = ">5 years",
  val sessionDuration: String = "5–10 minutes",
  val technique: String = "Chewing and massaging with twig fibers",
  val dentifriceUsed: String = "Fresh twig sap/fibers",
  val datunPreparation: String = "Freshly harvested twig",
  val toothbrushBristle: String = "N/A - Datun user",
  val additionalPractices: String = "Tongue scraper",
  val dietaryHabit: String = "Vegetarian",
  val sweetSnackingFrequency: String = "Rarely",
  val isCompleted: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis()
)
