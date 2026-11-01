package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ResearchTopBar
import com.example.ui.navigation.Screen
import com.example.ui.theme.ClinicalGreen
import com.example.ui.theme.ClinicalOrange
import com.example.ui.theme.ClinicalRed
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueGrey
import com.example.ui.viewmodel.ResearchViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VerificationScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToScreen: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val activeParticipant by viewModel.activeParticipant.collectAsState()
  val activePrakriti by viewModel.activePrakriti.collectAsState()
  val activeHygiene by viewModel.activeHygiene.collectAsState()
  val activeDental by viewModel.activeDental.collectAsState()
  val verifiedList by viewModel.verifiedParticipants.collectAsState()
  val allParticipants by viewModel.allParticipants.collectAsState()

  val p = activeParticipant

  // Audit checklist states
  val hasValidConsent = p?.informedConsentObtained == true
  val hasValidEligibility = p?.isEligible == true
  val isAgeInRange = (p?.age ?: 0) in 18..45
  val isPrakritiCompleted = activePrakriti?.isCompleted == true && p?.prakritiConfirmed in listOf("VATA", "PITTA", "KAPHA")
  val isHygieneCompleted = activeHygiene?.isCompleted == true
  val isPiComplete = activeDental?.isPiComplete == true
  val isGiComplete = activeDental?.isGiComplete == true
  val isFullyAudited = hasValidConsent && hasValidEligibility && isAgeInRange &&
      isPrakritiCompleted && isHygieneCompleted && isPiComplete && isGiComplete

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Data Verification",
      subtitle = "Quality Control & Protocol Audit Trail",
      canNavigateBack = true,
      onNavigateBack = onNavigateBack,
      activeParticipantId = activeParticipant?.id
    )

    if (p == null) {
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
            Text("Select Participant to Audit")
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

      // Cohort Quality Status Overview
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SoftBlueGrey),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "${allParticipants.size}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
              Text(text = "Enrolled", style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(text = "${verifiedList.size}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ClinicalGreen))
              Text(text = "Verified (Ready)", style = MaterialTheme.typography.labelSmall.copy(color = ClinicalGreen, fontWeight = FontWeight.Bold))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              val pending = allParticipants.size - verifiedList.size
              Text(text = "$pending", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ClinicalOrange))
              Text(text = "Draft/Incomplete", style = MaterialTheme.typography.labelSmall.copy(color = ClinicalOrange))
            }
          }
        }
      }

      // Record Audit Status Banner
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "AUDIT FOR PARTICIPANT",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MutedOlive)
                )
                Text(
                  text = "${p.id}: ${p.name}",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenPrimary
                  )
                )
              }
              StatusBadge(status = p.status)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Group: ${if (p.studyGroup == "GROUP_A") "Timur Datun" else "Toothbrush"} | Prakriti: ${p.prakritiConfirmed}",
              style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText)
            )
            if (p.verifiedAt != null) {
              val dateFormatted = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(p.verifiedAt))
              Text(
                text = "Verified Timestamp: $dateFormatted",
                style = MaterialTheme.typography.labelSmall.copy(color = ForestGreenPrimary)
              )
            }
          }
        }
      }

      // Verification Quality Checklist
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
              text = "Protocol Verification Checklist",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = DarkCharcoalText
              )
            )

            AuditCheckRow(
              title = "Informed Consent",
              desc = "Written consent signed and recorded",
              isPassed = hasValidConsent
            )
            AuditCheckRow(
              title = "Eligibility Criteria",
              desc = "Age 18–45, ≥ 20 teeth, no exclusion traits",
              isPassed = hasValidEligibility && isAgeInRange
            )
            AuditCheckRow(
              title = "Prakriti Assessment",
              desc = "19 mental & 22 physical items answered; confirmed dosha",
              isPassed = isPrakritiCompleted
            )
            AuditCheckRow(
              title = "Oral Hygiene Questionnaire",
              desc = "Cleaning technique, frequency, duration documented",
              isPassed = isHygieneCompleted
            )
            AuditCheckRow(
              title = "Plaque Index (Silness-Löe)",
              desc = "All 24 surfaces on 6 Ramfjord index teeth scored",
              isPassed = isPiComplete
            )
            AuditCheckRow(
              title = "Gingival Index (Löe-Silness)",
              desc = "All 24 surfaces on 6 Ramfjord index teeth scored",
              isPassed = isGiComplete
            )
          }
        }
      }

      // Verification Action
      item {
        if (isFullyAudited) {
          Button(
            onClick = {
              viewModel.updateParticipant(
                p.copy(
                  status = "VERIFIED",
                  verifiedAt = System.currentTimeMillis()
                )
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
          ) {
            Icon(imageVector = Icons.Default.Verified, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (p.status == "VERIFIED") "Record Verified (Click to Re-stamp)" else "Authorize & Verify for Statistical Analysis",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
          }
        } else {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = PaleSageBackground)
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "Record Cannot Be Verified Yet",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ClinicalOrange)
              )
              Text(
                text = "One or more checklist items are incomplete. In accordance with scientific research protocols, incomplete records are excluded from the primary statistical engine.",
                style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText, fontSize = 11.sp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AuditCheckRow(
  title: String,
  desc: String,
  isPassed: Boolean
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = if (isPassed) Icons.Default.CheckCircle else Icons.Default.Cancel,
      contentDescription = null,
      tint = if (isPassed) ClinicalGreen else ClinicalRed,
      modifier = Modifier.size(20.dp)
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.SemiBold,
          color = DarkCharcoalText
        )
      )
      Text(
        text = desc,
        style = MaterialTheme.typography.bodySmall.copy(
          color = MutedOlive,
          fontSize = 11.sp
        )
      )
    }
  }
}
