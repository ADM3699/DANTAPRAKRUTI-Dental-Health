package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OralHygieneEntity
import com.example.ui.components.ResearchTopBar
import com.example.ui.navigation.Screen
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueGrey
import com.example.ui.viewmodel.ResearchViewModel

@Composable
fun OralHygieneScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToScreen: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val activeParticipant by viewModel.activeParticipant.collectAsState()
  val activeHygiene by viewModel.activeHygiene.collectAsState()

  val isDatun = activeParticipant?.studyGroup == "GROUP_A"

  var frequency by remember { mutableStateOf("Once daily") }
  var habitDuration by remember { mutableStateOf(">5 years") }
  var sessionDuration by remember { mutableStateOf("5–10 minutes") }
  var technique by remember { mutableStateOf(if (isDatun) "Chewing and massaging with twig fibers" else "Modified Bass") }
  var dentifrice by remember { mutableStateOf(if (isDatun) "Fresh twig sap/fibers" else "Fluoride toothpaste") }
  var datunPrep by remember { mutableStateOf(if (isDatun) "Freshly harvested twig" else "N/A - Toothbrush user") }
  var brushBristle by remember { mutableStateOf(if (isDatun) "N/A - Datun user" else "Soft") }
  var additionalPractice by remember { mutableStateOf("Tongue scraper") }
  var dietType by remember { mutableStateOf("Vegetarian") }
  var snackingFreq by remember { mutableStateOf("Rarely") }

  LaunchedEffect(activeParticipant?.id, activeHygiene) {
    if (activeHygiene != null) {
      frequency = activeHygiene!!.frequencyPerDay
      habitDuration = activeHygiene!!.habitDuration
      sessionDuration = activeHygiene!!.sessionDuration
      technique = activeHygiene!!.technique
      dentifrice = activeHygiene!!.dentifriceUsed
      datunPrep = activeHygiene!!.datunPreparation
      brushBristle = activeHygiene!!.toothbrushBristle
      additionalPractice = activeHygiene!!.additionalPractices
      dietType = activeHygiene!!.dietaryHabit
      snackingFreq = activeHygiene!!.sweetSnackingFrequency
    } else {
      technique = if (isDatun) "Chewing and massaging with twig fibers" else "Modified Bass"
      dentifrice = if (isDatun) "Fresh twig sap/fibers" else "Fluoride toothpaste"
      datunPrep = if (isDatun) "Freshly harvested twig" else "N/A - Toothbrush user"
      brushBristle = if (isDatun) "N/A - Datun user" else "Soft"
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Oral Hygiene Questionnaire",
      subtitle = "Cleaning Method, Frequency, Technique & Material",
      canNavigateBack = true,
      onNavigateBack = onNavigateBack,
      activeParticipantId = activeParticipant?.id
    )

    if (activeParticipant == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(32.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(text = "No Participant Selected", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.height(16.dp))
          Button(onClick = { onNavigateToScreen(Screen.ParticipantList) }) {
            Text("Select Participant")
          }
        }
      }
      return
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

      // Method Header Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "STUDY COHORT CLEANING METHOD",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MutedOlive,
                letterSpacing = 1.sp
              )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (isDatun) "Group A: Timur Datun (Zanthoxylum armatum)" else "Group B: Commercial Toothbrush",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )
            Text(
              text = "Documenting mechanical and adjunct oral hygiene parameters.",
              style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText)
            )
          }
        }
      }

      // Frequency per day
      item {
        SelectableQuestionCard(
          title = "1. Frequency of Cleaning per Day",
          options = listOf("Once daily", "Twice daily", "More than twice daily"),
          selectedOption = frequency,
          onSelect = { frequency = it }
        )
      }

      // Habit Duration
      item {
        SelectableQuestionCard(
          title = "2. Duration of Exclusive Habit",
          options = listOf("6–12 months", "1–3 years", "3–5 years", ">5 years"),
          selectedOption = habitDuration,
          onSelect = { habitDuration = it }
        )
      }

      // Session Duration
      item {
        SelectableQuestionCard(
          title = "3. Duration of Each Cleaning Session",
          options = listOf("<3 minutes", "3–5 minutes", "5–10 minutes", ">10 minutes"),
          selectedOption = sessionDuration,
          onSelect = { sessionDuration = it }
        )
      }

      // Technique
      item {
        val techOptions = if (isDatun) {
          listOf(
            "Chewing and massaging with twig fibers",
            "Chewing tip to brush, then vertical stroke",
            "Combined rotary stroke on teeth and gums"
          )
        } else {
          listOf(
            "Modified Bass technique",
            "Horizontal scrub technique",
            "Vertical roll stroke",
            "Combined circular (Fones) technique"
          )
        }
        SelectableQuestionCard(
          title = "4. Cleaning Technique Used",
          options = techOptions,
          selectedOption = technique,
          onSelect = { technique = it }
        )
      }

      // Dentifrice or Cleaning Material
      item {
        val dentifriceOptions = if (isDatun) {
          listOf(
            "Fresh twig sap/fibers (No adjuncts)",
            "Twig with Salt & Mustard Oil (Saindhava + Sarshapa taila)",
            "Twig with Herbal Tooth Powder (Danta Manjana)",
            "Twig with Wood Ash / Charcoal"
          )
        } else {
          listOf(
            "Fluoride commercial toothpaste",
            "Herbal commercial toothpaste",
            "Tooth powder (Manjana)",
            "Gel-based toothpaste"
          )
        }
        SelectableQuestionCard(
          title = "5. Dentifrice / Cleansing Adjunct Used",
          options = dentifriceOptions,
          selectedOption = dentifrice,
          onSelect = { dentifrice = it }
        )
      }

      // Method specific question
      item {
        if (isDatun) {
          SelectableQuestionCard(
            title = "6. Datun Harvesting & Preparation",
            options = listOf(
              "Freshly harvested green twig from tree",
              "Dried twigs soaked in water overnight",
              "Chewed until brush-like bristles form at tip",
              "Prepared freshly every morning"
            ),
            selectedOption = datunPrep,
            onSelect = { datunPrep = it }
          )
        } else {
          SelectableQuestionCard(
            title = "6. Toothbrush Bristle Stiffness",
            options = listOf("Soft", "Medium", "Hard", "Ultra-soft"),
            selectedOption = brushBristle,
            onSelect = { brushBristle = it }
          )
        }
      }

      // Additional Practices
      item {
        SelectableQuestionCard(
          title = "7. Additional Oral Hygiene Adjuncts",
          options = listOf(
            "Tongue scraper (Jihwa Nirlekhana)",
            "Warm saline rinse (Kavala)",
            "Oil pulling with sesame oil (Gandusha)",
            "Dental floss",
            "None (Exclusive single method)"
          ),
          selectedOption = additionalPractice,
          onSelect = { additionalPractice = it }
        )
      }

      // Dietary habits
      item {
        SelectableQuestionCard(
          title = "8. Dietary Pattern",
          options = listOf("Vegetarian", "Non-vegetarian", "Eggetarian / Lacto-vegetarian"),
          selectedOption = dietType,
          onSelect = { dietType = it }
        )
      }

      // Sweet snacking
      item {
        SelectableQuestionCard(
          title = "9. Sweet / Refined Carbohydrate Snacking",
          options = listOf("Rarely", "1–2 times per week", "Daily once", "Multiple times daily"),
          selectedOption = snackingFreq,
          onSelect = { snackingFreq = it }
        )
      }

      // Save and Proceed buttons
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = {
              val entity = OralHygieneEntity(
                participantId = activeParticipant!!.id,
                cleaningMethod = if (isDatun) "TIMUR_DATUN" else "TOOTHBRUSH",
                frequencyPerDay = frequency,
                habitDuration = habitDuration,
                sessionDuration = sessionDuration,
                technique = technique,
                dentifriceUsed = dentifrice,
                datunPreparation = datunPrep,
                toothbrushBristle = brushBristle,
                additionalPractices = additionalPractice,
                dietaryHabit = dietType,
                sweetSnackingFrequency = snackingFreq,
                isCompleted = true
              )
              viewModel.saveOralHygiene(entity)
            },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkCharcoalText)
          ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save Draft")
          }

          Button(
            onClick = {
              val entity = OralHygieneEntity(
                participantId = activeParticipant!!.id,
                cleaningMethod = if (isDatun) "TIMUR_DATUN" else "TOOTHBRUSH",
                frequencyPerDay = frequency,
                habitDuration = habitDuration,
                sessionDuration = sessionDuration,
                technique = technique,
                dentifriceUsed = dentifrice,
                datunPreparation = datunPrep,
                toothbrushBristle = brushBristle,
                additionalPractices = additionalPractice,
                dietaryHabit = dietType,
                sweetSnackingFrequency = snackingFreq,
                isCompleted = true
              )
              viewModel.saveOralHygiene(entity)
              onNavigateToScreen(Screen.DentalExam)
            },
            modifier = Modifier.weight(1.5f),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
          ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save & Dental Exam")
          }
        }
      }
    }
  }
}

@Composable
private fun SelectableQuestionCard(
  title: String,
  options: List<String>,
  selectedOption: String,
  onSelect: (String) -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          color = DarkCharcoalText
        )
      )

      options.forEach { option ->
        val isSelected = option == selectedOption
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) PaleSageBackground else SoftBlueGrey)
            .border(
              1.dp,
              if (isSelected) ForestGreenPrimary else NeutralBorder,
              RoundedCornerShape(8.dp)
            )
            .clickable { onSelect(option) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          RadioButton(
            selected = isSelected,
            onClick = { onSelect(option) },
            colors = RadioButtonDefaults.colors(selectedColor = ForestGreenPrimary)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = option,
            style = MaterialTheme.typography.bodySmall.copy(
              color = DarkCharcoalText,
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
          )
        }
      }
    }
  }
}
