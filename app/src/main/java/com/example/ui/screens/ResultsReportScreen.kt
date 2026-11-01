package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ReportGenerator
import com.example.ui.components.ResearchTopBar
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueGrey
import com.example.ui.viewmodel.ResearchViewModel
import com.example.ui.viewmodel.StatsUiState
import kotlinx.coroutines.launch

@Composable
fun ResultsReportScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val statsState by viewModel.statsState.collectAsState()
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  var selectedTab by remember { mutableIntStateOf(0) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Results & Reports",
      subtitle = "Academic Dissertation Chapter & Data Export",
      canNavigateBack = true,
      onNavigateBack = onNavigateBack
    )

    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      containerColor = PureWhite,
      contentColor = ForestGreenPrimary,
      edgePadding = 16.dp
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = {
          Text(
            text = "Dissertation Chapter",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
            )
          )
        }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = {
          Text(
            text = "Export Datasets & SPSS",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
            )
          )
        }
      )
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = {
          Text(
            text = "Data Dictionary",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
            )
          )
        }
      )
    }

    when (val state = statsState) {
      is StatsUiState.Success -> {
        when (selectedTab) {
          0 -> {
            // Dissertation Chapter viewer
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              item {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "ACADEMIC CHAPTER GENERATOR",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Bold,
                      color = MutedOlive,
                      letterSpacing = 1.sp
                    )
                  )

                  Button(
                    onClick = {
                      val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                      cm.setPrimaryClip(ClipData.newPlainText("Dissertation Chapter", state.dissertationChapter))
                      Toast.makeText(context, "Full dissertation chapter copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
                  ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Chapter")
                  }
                }
              }

              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
                  border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
                ) {
                  Text(
                    text = state.dissertationChapter,
                    style = MaterialTheme.typography.bodySmall.copy(
                      fontFamily = FontFamily.Monospace,
                      color = DarkCharcoalText,
                      lineHeight = 18.sp,
                      fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(16.dp)
                  )
                }
              }
            }
          }

          1 -> {
            // Data Export
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              item {
                Text(
                  text = "RESEARCH DATA EXPORT FORMATS",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MutedOlive,
                    letterSpacing = 1.sp
                  )
                )
              }

              item {
                ExportOptionCard(
                  title = "1. Anonymised Research Dataset (CSV)",
                  desc = "Excludes participant names, contact numbers, and village identifiers. Preserves research ID, age, sex, group, Prakriti scores, PI and GI means for peer-reviewed journal submission.",
                  buttonText = "Copy Anonymised CSV",
                  onAction = {
                    coroutineScope.launch {
                      val csv = viewModel.getExportData(anonymisedOnly = true)
                      val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                      cm.setPrimaryClip(ClipData.newPlainText("Anonymised Dataset", csv))
                      Toast.makeText(context, "Anonymised CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                  }
                )
              }

              item {
                ExportOptionCard(
                  title = "2. Complete Raw Clinical Dataset (CSV)",
                  desc = "Full investigator-level dataset containing complete participant demographics, 41-item Prakriti scores, oral hygiene details, and all 24 individual Ramfjord surface scores for PI and GI.",
                  buttonText = "Copy Full Dataset CSV",
                  onAction = {
                    coroutineScope.launch {
                      val csv = viewModel.getExportData(anonymisedOnly = false)
                      val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                      cm.setPrimaryClip(ClipData.newPlainText("Full Dataset", csv))
                      Toast.makeText(context, "Full Dataset CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                  }
                )
              }

              item {
                ExportOptionCard(
                  title = "3. SPSS Syntax (.SPS) File",
                  desc = "Automated IBM SPSS Statistics syntax for one-click independent t-test, factorial two-way ANOVA, and Bonferroni post-hoc tests.",
                  buttonText = "Copy SPSS Syntax",
                  onAction = {
                    val spss = ReportGenerator.generateSpssSyntax()
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("SPSS Syntax", spss))
                    Toast.makeText(context, "SPSS Syntax copied to clipboard!", Toast.LENGTH_SHORT).show()
                  }
                )
              }
            }
          }

          2 -> {
            // Data Dictionary
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              item {
                Text(
                  text = "CLINICAL RESEARCH DATA DICTIONARY",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MutedOlive,
                    letterSpacing = 1.sp
                  )
                )
              }

              item {
                DataDictionaryCard(
                  variable = "Research_ID",
                  type = "String / Categorical",
                  description = "Unique sequential participant identifier (e.g., DP-001 through DP-150)."
                )
              }
              item {
                DataDictionaryCard(
                  variable = "Study_Group",
                  type = "Nominal (2 categories)",
                  description = "GROUP_A: Habitual Timur (Zanthoxylum armatum) datun user; GROUP_B: Habitual toothbrush user."
                )
              }
              item {
                DataDictionaryCard(
                  variable = "Prakriti",
                  type = "Nominal (3 categories)",
                  description = "Ayurvedic constitutional profile (VATA, PITTA, KAPHA) assessed using 41-item validated proforma."
                )
              }
              item {
                DataDictionaryCard(
                  variable = "PI_Mean",
                  type = "Continuous (Scale: 0.000–3.000)",
                  description = "Participant-level arithmetic mean of 24 surfaces on 6 Ramfjord index teeth (16, 21, 24, 36, 41, 44) using Silness-Löe Plaque Index."
                )
              }
              item {
                DataDictionaryCard(
                  variable = "GI_Mean",
                  type = "Continuous (Scale: 0.000–3.000)",
                  description = "Participant-level arithmetic mean of 24 surfaces on 6 Ramfjord index teeth using Löe-Silness Gingival Index."
                )
              }
            }
          }
        }
      }

      else -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "Results Chapter Unavailable",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "The dissertation chapter requires verified participant records. Please verify records or load the validation cohort in Settings.",
              style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExportOptionCard(
  title: String,
  desc: String,
  buttonText: String,
  onAction: () -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
          fontFamily = FontFamily.Serif,
          fontWeight = FontWeight.Bold,
          color = ForestGreenPrimary
        )
      )
      Text(
        text = desc,
        style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText, lineHeight = 18.sp)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = onAction,
        colors = ButtonDefaults.buttonColors(containerColor = PaleSageBackground, contentColor = ForestGreenPrimary)
      ) {
        Icon(imageVector = Icons.Default.Download, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(buttonText, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
      }
    }
  }
}

@Composable
private fun DataDictionaryCard(
  variable: String,
  type: String,
  description: String
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(8.dp),
    colors = CardDefaults.cardColors(containerColor = PaleSageBackground)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(text = variable, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ForestGreenPrimary))
        Text(text = type, style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = description, style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText))
    }
  }
}
