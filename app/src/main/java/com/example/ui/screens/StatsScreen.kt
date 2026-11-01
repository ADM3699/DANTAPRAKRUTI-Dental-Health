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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.domain.StatisticsEngine
import com.example.ui.components.ResearchTopBar
import com.example.ui.navigation.Screen
import com.example.ui.theme.ClinicalGreen
import com.example.ui.theme.ClinicalOrange
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueGrey
import com.example.ui.viewmodel.ResearchViewModel
import com.example.ui.viewmodel.StatsUiState
import java.util.Locale

@Composable
fun StatsScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToScreen: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val statsState by viewModel.statsState.collectAsState()

  LaunchedEffect(Unit) {
    viewModel.runStatisticalAnalysis()
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Statistical Analysis Engine",
      subtitle = "Biostatistical Hypothesis Testing (t-test, U-test, 2-Way ANOVA)",
      canNavigateBack = true,
      onNavigateBack = onNavigateBack
    )

    when (val state = statsState) {
      is StatsUiState.Initial, is StatsUiState.Loading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = ForestGreenPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = "Computing statistical models from genuine verified records...",
              style = MaterialTheme.typography.bodyMedium.copy(color = DarkCharcoalText)
            )
          }
        }
      }

      is StatsUiState.InsufficientData -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = ForestGreenPrimary,
                modifier = Modifier.width(36.dp).height(36.dp)
              )
              Text(
                text = "Scientific Safeguard Active",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ForestGreenPrimary
                )
              )
              Text(
                text = state.reason,
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = DarkCharcoalText,
                  lineHeight = 22.sp
                )
              )
              Text(
                text = "In strict accordance with biostatistical integrity standards, DANTAPRAKRUTI never simulates participants, invents p-values, or presents artificial conclusions when genuine verified clinical data is insufficient.",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive, fontSize = 11.sp)
              )

              Spacer(modifier = Modifier.height(4.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                  onClick = { onNavigateToScreen(Screen.Registration) },
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
                ) {
                  Text("Add Participants")
                }
                OutlinedButton(
                  onClick = { onNavigateToScreen(Screen.Settings) },
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkCharcoalText)
                ) {
                  Text("Settings / Demo Cohort")
                }
              }
            }
          }
        }
      }

      is StatsUiState.Success -> {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

          // Cohort Header Card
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(
                    text = "VERIFIED RESEARCH DATASET",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Bold,
                      color = MutedOlive,
                      letterSpacing = 1.sp
                    )
                  )
                  Text(
                    text = "Total Verified Cohort: N = ${state.verifiedCount}",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Serif,
                      fontWeight = FontWeight.Bold,
                      color = ForestGreenPrimary
                    )
                  )
                  Text(
                    text = "Group A (Datun): N = ${state.groupACount} | Group B (Toothbrush): N = ${state.groupBCount}",
                    style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText)
                  )
                }

                Button(
                  onClick = { onNavigateToScreen(Screen.ResultsReport) },
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
                ) {
                  Text("Results Chapter")
                }
              }
            }
          }

          // Primary Comparison: Plaque Index
          if (state.piComparison != null) {
            item {
              ComparisonCard(comparison = state.piComparison)
            }
          }

          // Primary Comparison: Gingival Index
          if (state.giComparison != null) {
            item {
              ComparisonCard(comparison = state.giComparison)
            }
          }

          // Factorial Two-Way ANOVA Table
          if (state.giAnova != null) {
            item {
              AnovaCard(anova = state.giAnova)
            }
          }

          // Secondary Analysis: Chi-Square Prakriti Balance
          if (state.chiSquare != null) {
            item {
              ChiSquareCard(chiSquare = state.chiSquare)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ComparisonCard(comparison: StatisticsEngine.TwoSampleComparison) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = comparison.outcomeName,
          style = MaterialTheme.typography.titleSmall.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary
          )
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (comparison.isStatisticallySignificant) Color(0xFFE8F5E9) else SoftBlueGrey)
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = if (comparison.isStatisticallySignificant) "p < 0.05 (Significant)" else "p ≥ 0.05 (Non-significant)",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = if (comparison.isStatisticallySignificant) ClinicalGreen else DarkCharcoalText
            )
          )
        }
      }

      // Group Descriptive Rows
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(PaleSageBackground, RoundedCornerShape(8.dp))
          .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text(text = "Group A: Timur Datun", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ForestGreenPrimary))
          Text(
            text = String.format(Locale.US, "Mean ± SD: %.3f ± %.3f", comparison.statsA.mean, comparison.statsA.sd),
            style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText)
          )
          Text(
            text = String.format(Locale.US, "Median (IQR): %.2f (%.2f)", comparison.statsA.median, comparison.statsA.iqr),
            style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive)
          )
        }

        Column {
          Text(text = "Group B: Toothbrush", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MutedOlive))
          Text(
            text = String.format(Locale.US, "Mean ± SD: %.3f ± %.3f", comparison.statsB.mean, comparison.statsB.sd),
            style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText)
          )
          Text(
            text = String.format(Locale.US, "Median (IQR): %.2f (%.2f)", comparison.statsB.median, comparison.statsB.iqr),
            style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive)
          )
        }
      }

      // Inferential Stats Summary
      Text(
        text = "Test Applied: ${comparison.testName} (Normality: ${if (comparison.isNormal) "Passed" else "Skewed"})",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, color = DarkCharcoalText)
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = String.format(Locale.US, "Statistic: %.3f", comparison.testStatistic),
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
        )
        Text(
          text = String.format(Locale.US, "p-value: %.4f", comparison.pValue),
          style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = FontWeight.Bold,
            color = if (comparison.isStatisticallySignificant) ClinicalGreen else DarkCharcoalText
          )
        )
        Text(
          text = String.format(Locale.US, "%s: %.3f", comparison.effectSizeName, comparison.effectSize),
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
        )
      }

      Text(
        text = String.format(Locale.US, "95%% Confidence Interval of Difference: [%.3f, %.3f]", comparison.ciLower, comparison.ciUpper),
        style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive)
      )
    }
  }
}

@Composable
private fun AnovaCard(anova: StatisticsEngine.TwoWayAnovaResult) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "FACTORIAL TWO-WAY ANOVA: METHOD × PRAKRITI",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          color = ForestGreenPrimary,
          letterSpacing = 0.5.sp
        )
      )
      Text(
        text = "Dependent Variable: ${anova.outcomeName}",
        style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive)
      )

      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(PaleSageBackground, RoundedCornerShape(4.dp))
          .padding(vertical = 6.dp, horizontal = 8.dp)
      ) {
        Text(text = "Source", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.5f))
        Text(text = "df", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.5f))
        Text(text = "F", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.8f))
        Text(text = "p-value", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.9f))
        Text(text = "η²p", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.8f))
      }

      AnovaRow(source = "Method (Datun vs Brush)", df = anova.dfMethod, f = anova.fMethod, p = anova.pMethod, eta = anova.etaMethod)
      AnovaRow(source = "Prakriti (V, P, K)", df = anova.dfPrakriti, f = anova.fPrakriti, p = anova.pPrakriti, eta = anova.etaPrakriti)
      AnovaRow(source = "Method × Prakriti", df = anova.dfInteraction, f = anova.fInteraction, p = anova.pInteraction, eta = anova.etaInteraction)
      AnovaRow(source = "Residual Error", df = anova.dfError, f = null, p = null, eta = null)
    }
  }
}

@Composable
private fun AnovaRow(
  source: String,
  df: Int,
  f: Double?,
  p: Double?,
  eta: Double?
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp, horizontal = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(text = source, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), modifier = Modifier.weight(1.5f))
    Text(text = "$df", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.5f))
    Text(text = if (f != null) String.format(Locale.US, "%.2f", f) else "—", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.8f))
    Text(
      text = if (p != null) String.format(Locale.US, "%.4f", p) else "—",
      style = MaterialTheme.typography.bodySmall.copy(
        fontWeight = if (p != null && p < 0.05) FontWeight.Bold else FontWeight.Normal,
        color = if (p != null && p < 0.05) ClinicalGreen else DarkCharcoalText
      ),
      modifier = Modifier.weight(0.9f)
    )
    Text(text = if (eta != null) String.format(Locale.US, "%.3f", eta) else "—", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.8f))
  }
}

@Composable
private fun ChiSquareCard(chiSquare: StatisticsEngine.ChiSquareResult) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = PureWhite),
    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "SECONDARY ANALYSIS: PRAKRITI BALANCE ACROSS GROUPS",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          color = DarkCharcoalText
        )
      )
      Text(
        text = String.format(
          Locale.US,
          "Pearson Chi-Square Test: χ²(%d) = %.3f, p = %.4f, Cramer's V = %.3f",
          chiSquare.df,
          chiSquare.chiSquare,
          chiSquare.pValue,
          chiSquare.cramersV
        ),
        style = MaterialTheme.typography.bodySmall.copy(
          fontWeight = FontWeight.Medium,
          color = ForestGreenPrimary
        )
      )
      Text(
        text = if (chiSquare.pValue >= 0.05) "Interpretation: Prakriti profiles are homogenously distributed between Group A and Group B, confirming balance across comparative arms." else "Interpretation: Differential Prakriti distribution observed between the two study arms.",
        style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive, fontSize = 11.sp)
      )
    }
  }
}
