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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParticipantEntity
import com.example.ui.components.ResearchTopBar
import com.example.ui.theme.ClinicalOrange
import com.example.ui.theme.ClinicalRed
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ResearchViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RegistrationScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  onRegistrationSuccess: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  var participantId by remember { mutableStateOf("") }
  var name by remember { mutableStateOf("") }
  var ageText by remember { mutableStateOf("") }
  var sex by remember { mutableStateOf("Male") }
  var village by remember { mutableStateOf("") }
  var locality by remember { mutableStateOf("Mandi, Himachal Pradesh") }
  var contact by remember { mutableStateOf("") }
  var recruitmentLocation by remember { mutableStateOf("Ayurvedic Hospital Mandi") }
  val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

  var studyGroup by remember { mutableStateOf("GROUP_A") } // GROUP_A (Datun), GROUP_B (Toothbrush)

  // Inclusion criteria checks
  var incAge by remember { mutableStateOf(true) }
  var incExclusiveHabit by remember { mutableStateOf(true) }
  var incTeethCount by remember { mutableStateOf(true) }
  var incInformedConsent by remember { mutableStateOf(false) }

  // Exclusion criteria checks (all must be false to be eligible)
  var excSmoking by remember { mutableStateOf(false) }
  var excTobaccoBetel by remember { mutableStateOf(false) }
  var excPeriodontitis by remember { mutableStateOf(false) }
  var excDiabetesSystemic by remember { mutableStateOf(false) }
  var excRecentMeds by remember { mutableStateOf(false) }
  var excPregnancy by remember { mutableStateOf(false) }
  var excOrthoAppliance by remember { mutableStateOf(false) }
  var excRecentScaling by remember { mutableStateOf(false) }
  var excDualUse by remember { mutableStateOf(false) }

  var exclusionReason by remember { mutableStateOf("") }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    participantId = viewModel.getNextId()
  }

  // Derive eligibility
  val ageNum = ageText.toIntOrNull() ?: 0
  val isAgeValid = ageNum in 18..45
  val hasAnyExclusion = excSmoking || excTobaccoBetel || excPeriodontitis ||
      excDiabetesSystemic || excRecentMeds || excPregnancy || excOrthoAppliance ||
      excRecentScaling || excDualUse
  val isEligible = isAgeValid && incExclusiveHabit && incTeethCount && !hasAnyExclusion

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Participant Enrolment",
      subtitle = "Guided Registration & Eligibility Screener",
      canNavigateBack = true,
      onNavigateBack = onNavigateBack
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

      // Identification Header Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text(
                text = "ASSIGNED RESEARCH IDENTIFIER",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = MutedOlive,
                  letterSpacing = 1.sp
                )
              )
              Text(
                text = participantId.ifEmpty { "Generating..." },
                style = MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ForestGreenPrimary,
                  fontSize = 24.sp
                )
              )
            }
            Text(
              text = "Date: $today",
              style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText)
            )
          }
        }
      }

      // Demographic & Personal Details
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PureWhite),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Text(
              text = "1. Personal Information",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )

            OutlinedTextField(
              value = name,
              onValueChange = { name = it },
              label = { Text("Participant Full Name / Initials") },
              modifier = Modifier.fillMaxWidth().testTag("participant_name_input"),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestGreenPrimary,
                unfocusedBorderColor = NeutralBorder
              )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it },
                label = { Text("Age (18–45 yrs)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("participant_age_input"),
                isError = ageText.isNotEmpty() && !isAgeValid,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = ForestGreenPrimary,
                  unfocusedBorderColor = NeutralBorder
                )
              )

              Column(modifier = Modifier.weight(1.5f)) {
                Text(text = "Sex", style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  listOf("Male", "Female").forEach { option ->
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier
                        .clickable { sex = option }
                        .padding(end = 8.dp)
                    ) {
                      RadioButton(
                        selected = sex == option,
                        onClick = { sex = option },
                        colors = RadioButtonDefaults.colors(selectedColor = ForestGreenPrimary)
                      )
                      Text(text = option, style = MaterialTheme.typography.bodySmall)
                    }
                  }
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              OutlinedTextField(
                value = village,
                onValueChange = { village = it },
                label = { Text("Village / Ward") },
                modifier = Modifier.weight(1f).testTag("participant_village_input"),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = ForestGreenPrimary,
                  unfocusedBorderColor = NeutralBorder
                )
              )
              OutlinedTextField(
                value = locality,
                onValueChange = { locality = it },
                label = { Text("District / Locality") },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = ForestGreenPrimary,
                  unfocusedBorderColor = NeutralBorder
                )
              )
            }

            OutlinedTextField(
              value = contact,
              onValueChange = { contact = it },
              label = { Text("Contact Number (Optional for audit trail)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.fillMaxWidth(),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestGreenPrimary,
                unfocusedBorderColor = NeutralBorder
              )
            )

            OutlinedTextField(
              value = recruitmentLocation,
              onValueChange = { recruitmentLocation = it },
              label = { Text("Recruitment Site / Camp") },
              modifier = Modifier.fillMaxWidth(),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestGreenPrimary,
                unfocusedBorderColor = NeutralBorder
              )
            )
          }
        }
      }

      // Study Group Assignment
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PureWhite),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Text(
              text = "2. Study Group Assignment (Target: 75 each)",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )

            // Group A Selection
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (studyGroup == "GROUP_A") PaleSageBackground else PureWhite)
                .border(1.dp, if (studyGroup == "GROUP_A") ForestGreenPrimary else NeutralBorder, RoundedCornerShape(8.dp))
                .clickable { studyGroup = "GROUP_A" }
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = studyGroup == "GROUP_A",
                onClick = { studyGroup = "GROUP_A" },
                colors = RadioButtonDefaults.colors(selectedColor = ForestGreenPrimary)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "Group A: Timur Datun User",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
                )
                Text(
                  text = "Exclusive daily Zanthoxylum armatum chewing stick for ≥ 6 months. No toothbrush use.",
                  style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive, fontSize = 11.sp)
                )
              }
            }

            // Group B Selection
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (studyGroup == "GROUP_B") PaleSageBackground else PureWhite)
                .border(1.dp, if (studyGroup == "GROUP_B") ForestGreenPrimary else NeutralBorder, RoundedCornerShape(8.dp))
                .clickable { studyGroup = "GROUP_B" }
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = studyGroup == "GROUP_B",
                onClick = { studyGroup = "GROUP_B" },
                colors = RadioButtonDefaults.colors(selectedColor = ForestGreenPrimary)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "Group B: Toothbrush User",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
                )
                Text(
                  text = "Exclusive daily commercial toothbrush user for ≥ 6 months. No chewing stick use.",
                  style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive, fontSize = 11.sp)
                )
              }
            }
          }
        }
      }

      // Eligibility Assessment Checklist
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PureWhite),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "3. Eligibility Assessment Checklist",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )

            Text(
              text = "INCLUSION CRITERIA (ALL REQUIRED)",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
            )
            CheckItem("Age 18–45 years verified", incAge) { incAge = it }
            CheckItem("Exclusive habit (Datun or Toothbrush) for at least 6 months", incExclusiveHabit) { incExclusiveHabit = it }
            CheckItem("At least 20 natural teeth present including all index teeth (16, 21, 24, 36, 41, 44)", incTeethCount) { incTeethCount = it }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "EXCLUSION CRITERIA (CHECK IF PRESENT - DISQUALIFIES)",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ClinicalRed)
            )
            CheckItem("Smoking habit", excSmoking, isExclusion = true) { excSmoking = it }
            CheckItem("Tobacco or betel nut chewing", excTobaccoBetel, isExclusion = true) { excTobaccoBetel = it }
            CheckItem("Periodontitis with clinical attachment loss", excPeriodontitis, isExclusion = true) { excPeriodontitis = it }
            CheckItem("Diabetes or systemic chronic illness", excDiabetesSystemic, isExclusion = true) { excDiabetesSystemic = it }
            CheckItem("Recent antibiotics / anti-inflammatory / antiseptic mouthwash (past 1 month)", excRecentMeds, isExclusion = true) { excRecentMeds = it }
            CheckItem("Pregnancy or lactation", excPregnancy, isExclusion = true) { excPregnancy = it }
            CheckItem("Orthodontic appliances or extensive prosthesis", excOrthoAppliance, isExclusion = true) { excOrthoAppliance = it }
            CheckItem("Professional scaling within previous 3 months", excRecentScaling, isExclusion = true) { excRecentScaling = it }
            CheckItem("Dual use of both datun and toothbrush", excDualUse, isExclusion = true) { excDualUse = it }

            if (hasAnyExclusion || !isAgeValid) {
              Spacer(modifier = Modifier.height(6.dp))
              OutlinedTextField(
                value = exclusionReason,
                onValueChange = { exclusionReason = it },
                label = { Text("Documented Reason for Exclusion") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = ClinicalRed,
                  unfocusedBorderColor = NeutralBorder
                )
              )
            }
          }
        }
      }

      // Informed Consent Confirmation
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = if (incInformedConsent) PaleSageBackground else PureWhite),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { incInformedConsent = !incInformedConsent }
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Checkbox(
              checked = incInformedConsent,
              onCheckedChange = { incInformedConsent = it },
              colors = CheckboxDefaults.colors(checkedColor = ForestGreenPrimary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Written Informed Consent Obtained",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
              )
              Text(
                text = "The participant has been fully briefed on study procedures, voluntary participation, and rights in the local language.",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive, fontSize = 11.sp)
              )
            }
          }
        }
      }

      // Error message if any
      if (errorMessage != null) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = ClinicalRed)
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = errorMessage!!, style = MaterialTheme.typography.bodySmall.copy(color = ClinicalRed))
            }
          }
        }
      }

      // Final Enrolment Button
      item {
        Button(
          onClick = {
            if (name.isBlank()) {
              errorMessage = "Participant name or identifier cannot be blank."
              return@Button
            }
            if (!isAgeValid) {
              errorMessage = "Participant age must be between 18 and 45 years."
              return@Button
            }
            if (!incInformedConsent) {
              errorMessage = "Enrolment strictly requires verified written informed consent."
              return@Button
            }
            if (hasAnyExclusion) {
              errorMessage = "Participant presents with active exclusion criteria and cannot be enrolled."
              return@Button
            }

            val newParticipant = ParticipantEntity(
              id = participantId,
              name = name.trim(),
              age = ageNum,
              sex = sex,
              village = village.trim().ifEmpty { "Mandi" },
              locality = locality.trim(),
              contact = contact.trim(),
              recruitmentLocation = recruitmentLocation.trim(),
              recruitmentDate = today,
              studyGroup = studyGroup,
              isEligible = isEligible,
              exclusionReason = if (!isEligible) exclusionReason else "",
              informedConsentObtained = incInformedConsent,
              prakritiConfirmed = "UNASSIGNED",
              status = "DRAFT"
            )

            viewModel.registerParticipant(
              participant = newParticipant,
              onSuccess = { enrolledId ->
                onRegistrationSuccess(enrolledId)
              },
              onError = { err ->
                errorMessage = err
              }
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("submit_participant_button"),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isEligible && incInformedConsent) ForestGreenPrimary else MutedOlive
          ),
          enabled = isEligible && incInformedConsent && name.isNotBlank()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Confirm & Enrol Participant ($participantId)",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CheckItem(
  label: String,
  checked: Boolean,
  isExclusion: Boolean = false,
  onCheckedChange: (Boolean) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!checked) }
      .padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Checkbox(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = CheckboxDefaults.colors(
        checkedColor = if (isExclusion) ClinicalRed else ForestGreenPrimary
      )
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(
        color = if (isExclusion && checked) ClinicalRed else DarkCharcoalText
      )
    )
  }
}
