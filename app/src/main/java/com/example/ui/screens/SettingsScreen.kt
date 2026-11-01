package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ResearchTopBar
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

@Composable
fun SettingsScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val config by viewModel.config.collectAsState()
  val context = LocalContext.current

  var showLoadCohortDialog by remember { mutableStateOf(false) }
  var showPurgeDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Settings & Administration",
      subtitle = "Study Protocol, Calibration & Database Management",
      canNavigateBack = true,
      onNavigateBack = onNavigateBack
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

      // Study Configuration Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "STUDY SPECIFICATION & CONFIGURATION",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MutedOlive,
                letterSpacing = 1.sp
              )
            )
            Text(
              text = config?.studyTitle ?: "DANTAPRAKRUTI Study",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )
            Spacer(modifier = Modifier.height(4.dp))
            ConfigItem(label = "Study Location", value = config?.researchLocation ?: "Mandi, HP")
            ConfigItem(label = "Study Duration", value = config?.studyDuration ?: "Three months")
            ConfigItem(label = "Ethical Clearance", value = config?.ethicalApprovalNumber ?: "IEC/AYU/MND/2026/042")
            ConfigItem(label = "Total Approved Target", value = "${config?.targetTotal ?: 150} participants")
            ConfigItem(label = "Group A Target (Datun)", value = "${config?.targetGroupA ?: 75} participants")
            ConfigItem(label = "Group B Target (Brush)", value = "${config?.targetGroupB ?: 75} participants")
            ConfigItem(label = "Subgroup Target (per cell)", value = "${config?.targetSubgroup ?: 25} participants (6 × 25 = 150)")
          }
        }
      }

      // Examiner & Calibration Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PureWhite),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "EXAMINER CALIBRATION & QUALITY ASSURANCE",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DarkCharcoalText
              )
            )
            ConfigItem(label = "Lead Research Examiner", value = config?.leadExaminer ?: "Postgraduate Scholar, MD (Ayu)")
            ConfigItem(label = "Inter-Examiner Reliability", value = "Cohen's Kappa (κ) = ${config?.calibrationKappa ?: 0.88} (Almost Perfect Agreement)")
            ConfigItem(label = "Calibration Standard", value = "Standardized against Senior Periodontist prior to study initiation")
          }
        }
      }

      // Academic Testing & Validation Controls
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PureWhite),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "COHORT SIMULATION & ACCEPTANCE TESTING",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DarkCharcoalText
              )
            )
            Text(
              text = "To verify all 18 functional acceptance criteria, hypothesis tests, 2-way ANOVA, and dissertation chapter generation immediately, an academic validation cohort (150 verified records in the exact 6x25 matrix) can be loaded.",
              style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive, lineHeight = 16.sp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(
                onClick = { showLoadCohortDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary),
                modifier = Modifier.weight(1f)
              ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Load Test Cohort (150)")
              }

              OutlinedButton(
                onClick = { showPurgeDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ClinicalRed),
                modifier = Modifier.weight(1f)
              ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = ClinicalRed)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Purge Database (0/150)")
              }
            }
          }
        }
      }

      // Data Security & Privacy Statement
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SoftBlueGrey),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
          ) {
            Icon(
              imageVector = Icons.Default.Security,
              contentDescription = null,
              tint = ForestGreenPrimary,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "100% Local Device Storage & Data Integrity",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "In compliance with research protocol instructions, all research data is persisted in a local Room SQLite database on this device. No research records or participant personal details are uploaded to external servers.",
                style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText, fontSize = 11.sp, lineHeight = 16.sp)
              )
            }
          }
        }
      }

      // App Metadata
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "DANTAPRAKRUTI v1.0 • Ayurvedic Dental Research Platform",
            style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive)
          )
          Text(
            text = "Where Prakriti Meets Oral Health • Mandi, Himachal Pradesh",
            style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive, fontSize = 10.sp)
          )
        }
      }
    }
  }

  // Load Cohort Confirmation
  if (showLoadCohortDialog) {
    AlertDialog(
      onDismissRequest = { showLoadCohortDialog = false },
      title = { Text("Load Academic Validation Cohort?") },
      text = {
        Text("This will load 150 verified research records with exact balanced distribution (25 per each of the 6 subgroups) to demonstrate full biostatistical analysis, ANOVA, and dissertation reporting.")
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.loadValidationDataset {
              Toast.makeText(context, "Academic Validation Cohort (150 records) loaded!", Toast.LENGTH_SHORT).show()
            }
            showLoadCohortDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
        ) {
          Text("Load Cohort")
        }
      },
      dismissButton = {
        TextButton(onClick = { showLoadCohortDialog = false }) {
          Text("Cancel", color = DarkCharcoalText)
        }
      }
    )
  }

  // Purge Confirmation
  if (showPurgeDialog) {
    AlertDialog(
      onDismissRequest = { showPurgeDialog = false },
      title = { Text("Purge All Records?", color = ClinicalRed) },
      text = {
        Text("Are you sure you want to completely erase all participant data? The database will reset to 0/150 participants.")
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.purgeAllData {
              Toast.makeText(context, "Database purged. Reset to fresh 0/150 state.", Toast.LENGTH_SHORT).show()
            }
            showPurgeDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = ClinicalRed)
        ) {
          Text("Purge All")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPurgeDialog = false }) {
          Text("Cancel", color = DarkCharcoalText)
        }
      }
    )
  }
}

@Composable
private fun ConfigItem(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive))
    Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = DarkCharcoalText))
  }
}
