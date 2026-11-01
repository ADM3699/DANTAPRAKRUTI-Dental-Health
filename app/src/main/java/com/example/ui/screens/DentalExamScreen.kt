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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DentalIndices
import com.example.domain.IndexTooth
import com.example.domain.ToothSurface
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
fun DentalExamScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToScreen: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val activeParticipant by viewModel.activeParticipant.collectAsState()
  val activeDental by viewModel.activeDental.collectAsState()

  val piScores = remember { mutableStateListOf<Int>() }
  val giScores = remember { mutableStateListOf<Int>() }

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Plaque Index, 1: Gingival Index, 2: Summary
  var showCriteriaDialog by remember { mutableStateOf<Boolean>(false) }
  var examinerName by remember { mutableStateOf("Lead Dental Examiner") }
  val examDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

  // Sync scores with database
  LaunchedEffect(activeParticipant?.id, activeDental) {
    piScores.clear()
    giScores.clear()
    if (activeDental != null) {
      examinerName = activeDental!!.examinerName
      val piList = activeDental!!.piScores.split(",").mapNotNull { it.trim().toIntOrNull() }
      if (piList.size == 24) {
        piScores.addAll(piList)
      } else {
        piScores.addAll(List(24) { -1 })
      }

      val giList = activeDental!!.giScores.split(",").mapNotNull { it.trim().toIntOrNull() }
      if (giList.size == 24) {
        giScores.addAll(giList)
      } else {
        giScores.addAll(List(24) { -1 })
      }
    } else {
      piScores.addAll(List(24) { -1 })
      giScores.addAll(List(24) { -1 })
    }
  }

  val piCalc = remember(piScores.toList()) {
    DentalIndices.calculateIndex(piScores.toList())
  }
  val giCalc = remember(giScores.toList()) {
    DentalIndices.calculateIndex(giScores.toList())
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Dental Examination",
      subtitle = "Ramfjord Index Teeth (16, 21, 24, 36, 41, 44)",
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

    // Live Index Mean Summary Banner
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(PaleSageBackground)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "PLAQUE INDEX (PI)",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MutedOlive)
        )
        Text(
          text = if (piCalc.isComplete) String.format(Locale.US, "Mean: %.3f", piCalc.overallMean) else "${piCalc.completedCount}/24 Recorded",
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            color = if (piCalc.isComplete) ForestGreenPrimary else ClinicalOrange
          )
        )
      }

      Column {
        Text(
          text = "GINGIVAL INDEX (GI)",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MutedOlive)
        )
        Text(
          text = if (giCalc.isComplete) String.format(Locale.US, "Mean: %.3f", giCalc.overallMean) else "${giCalc.completedCount}/24 Recorded",
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            color = if (giCalc.isComplete) ForestGreenPrimary else ClinicalOrange
          )
        )
      }

      IconButton(
        onClick = { showCriteriaDialog = true },
        modifier = Modifier
          .size(36.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(PureWhite)
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = "Index Scoring Criteria",
          tint = ForestGreenPrimary,
          modifier = Modifier.size(20.dp)
        )
      }
    }

    // Tabs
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
            text = "Plaque Index (${piCalc.completedCount}/24)",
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
            text = "Gingival Index (${giCalc.completedCount}/24)",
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
            text = "Clinical Summary",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
            )
          )
        }
      )
    }

    // Tab Contents
    when (selectedTab) {
      0 -> {
        // Plaque Index
        TeethGridList(
          indexName = "Plaque Index (Silness-Löe)",
          indexDescription = "Score 0 (No plaque) to Score 3 (Abundant soft matter)",
          scores = piScores,
          calculation = piCalc,
          onScoreChange = { index, score ->
            piScores[index] = score
          },
          onProceed = { selectedTab = 1 },
          onSaveDraft = {
            viewModel.saveDentalExam(
              participantId = activeParticipant!!.id,
              date = examDate,
              examiner = examinerName,
              piScores = piScores.toList(),
              giScores = giScores.toList()
            )
          }
        )
      }
      1 -> {
        // Gingival Index
        TeethGridList(
          indexName = "Gingival Index (Löe-Silness)",
          indexDescription = "Score 0 (Normal) to Score 3 (Severe inflammation / spontaneous bleeding)",
          scores = giScores,
          calculation = giCalc,
          onScoreChange = { index, score ->
            giScores[index] = score
          },
          onProceed = { selectedTab = 2 },
          onSaveDraft = {
            viewModel.saveDentalExam(
              participantId = activeParticipant!!.id,
              date = examDate,
              examiner = examinerName,
              piScores = piScores.toList(),
              giScores = giScores.toList()
            )
          }
        )
      }
      2 -> {
        // Examination Summary
        DentalSummarySection(
          participant = activeParticipant!!,
          piCalc = piCalc,
          giCalc = giCalc,
          examinerName = examinerName,
          onExaminerChange = { examinerName = it },
          onFinalize = {
            viewModel.saveDentalExam(
              participantId = activeParticipant!!.id,
              date = examDate,
              examiner = examinerName,
              piScores = piScores.toList(),
              giScores = giScores.toList()
            )
            onNavigateToScreen(Screen.Verification)
          },
          onSaveDraft = {
            viewModel.saveDentalExam(
              participantId = activeParticipant!!.id,
              date = examDate,
              examiner = examinerName,
              piScores = piScores.toList(),
              giScores = giScores.toList()
            )
          }
        )
      }
    }
  }

  // Scoring Criteria Reference Dialog
  if (showCriteriaDialog) {
    AlertDialog(
      onDismissRequest = { showCriteriaDialog = false },
      title = {
        Text(
          text = "Clinical Indices Diagnostic Criteria",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
        )
      },
      text = {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          item {
            Text(
              text = "SILNESS-LÖE PLAQUE INDEX (1964):",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
            )
            DentalIndices.plaqueIndexCriteria.forEach { (score, desc) ->
              Text(text = desc, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = DarkCharcoalText))
            }
          }
          item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "LÖE-SILNESS GINGIVAL INDEX (1963):",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ClinicalRed)
            )
            DentalIndices.gingivalIndexCriteria.forEach { (score, desc) ->
              Text(text = desc, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = DarkCharcoalText))
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showCriteriaDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
        ) {
          Text("Understood")
        }
      }
    )
  }
}

@Composable
private fun TeethGridList(
  indexName: String,
  indexDescription: String,
  scores: List<Int>,
  calculation: DentalIndices.IndexCalculation,
  onScoreChange: (Int, Int) -> Unit,
  onProceed: () -> Unit,
  onSaveDraft: () -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Column {
        Text(
          text = indexName,
          style = MaterialTheme.typography.titleSmall.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary
          )
        )
        Text(
          text = indexDescription,
          style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive)
        )
      }
    }

    itemsIndexed(DentalIndices.ramfjordTeeth) { toothIdx, tooth ->
      val toothMean = if (toothIdx < calculation.toothMeans.size) calculation.toothMeans[toothIdx] else -1.0
      val toothComplete = toothMean >= 0.0

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(
            if (toothComplete) ForestGreenPrimary else NeutralBorder
          )
        )
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Tooth ${tooth.fdiNumber}: ${tooth.name}",
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = DarkCharcoalText
                )
              )
              Text(
                text = "${tooth.jaw} • ${tooth.side}",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive, fontSize = 11.sp)
              )
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(if (toothComplete) PaleSageBackground else SoftBlueGrey)
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = if (toothComplete) String.format(Locale.US, "Mean: %.2f", toothMean) else "Incomplete",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = if (toothComplete) ForestGreenPrimary else ClinicalOrange,
                  fontSize = 11.sp
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Four Surfaces: Mesial, Distal, Buccal, Lingual
          DentalIndices.surfaces.forEachIndexed { surfIdx, surface ->
            val globalIdx = DentalIndices.getSurfaceIndex(toothIdx, surfIdx)
            val currentScore = if (globalIdx < scores.size) scores[globalIdx] else -1

            SurfaceScoreSelector(
              surface = surface,
              currentScore = currentScore,
              onSelectScore = { score ->
                onScoreChange(globalIdx, score)
              }
            )
            if (surfIdx < DentalIndices.surfaces.size - 1) {
              Spacer(modifier = Modifier.height(6.dp))
            }
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedButton(
          onClick = onSaveDraft,
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkCharcoalText)
        ) {
          Text("Save Draft")
        }

        Button(
          onClick = onProceed,
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
        ) {
          Text("Proceed Next")
        }
      }
    }
  }
}

@Composable
private fun SurfaceScoreSelector(
  surface: ToothSurface,
  currentScore: Int,
  onSelectScore: (Int) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(SoftBlueGrey)
      .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = "${surface.displayName} (${surface.code})",
      style = MaterialTheme.typography.bodySmall.copy(
        fontWeight = FontWeight.Medium,
        color = DarkCharcoalText
      ),
      modifier = Modifier.width(110.dp)
    )

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf(0, 1, 2, 3).forEach { scoreVal ->
        val isSelected = currentScore == scoreVal
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) ForestGreenPrimary else PureWhite)
            .border(
              1.dp,
              if (isSelected) ForestGreenPrimary else NeutralBorder,
              RoundedCornerShape(6.dp)
            )
            .clickable { onSelectScore(scoreVal) },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "$scoreVal",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = if (isSelected) PureWhite else DarkCharcoalText
            )
          )
        }
      }
    }
  }
}

@Composable
private fun DentalSummarySection(
  participant: com.example.data.model.ParticipantEntity,
  piCalc: DentalIndices.IndexCalculation,
  giCalc: DentalIndices.IndexCalculation,
  examinerName: String,
  onExaminerChange: (String) -> Unit,
  onFinalize: () -> Unit,
  onSaveDraft: () -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "PARTICIPANT-LEVEL INDEX SCORES",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = ForestGreenPrimary,
              letterSpacing = 1.sp
            )
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text(text = "Silness-Löe Plaque Index", style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive))
              Text(
                text = if (piCalc.isComplete) String.format(Locale.US, "%.3f", piCalc.overallMean) else "Incomplete",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ForestGreenPrimary,
                  fontSize = 24.sp
                )
              )
              Text(text = "${piCalc.completedCount}/24 surfaces scored", style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
            }

            Column {
              Text(text = "Löe-Silness Gingival Index", style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive))
              Text(
                text = if (giCalc.isComplete) String.format(Locale.US, "%.3f", giCalc.overallMean) else "Incomplete",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Serif,
                  fontWeight = FontWeight.Bold,
                  color = ForestGreenPrimary,
                  fontSize = 24.sp
                )
              )
              Text(text = "${giCalc.completedCount}/24 surfaces scored", style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
            }
          }
        }
      }
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "TOOTH-WISE CLINICAL MEAN MATRIX",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
          )

          // Table Header
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(PaleSageBackground, RoundedCornerShape(4.dp))
              .padding(8.dp)
          ) {
            Text(text = "Index Tooth", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.5f))
            Text(text = "Plaque Index", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
            Text(text = "Gingival Index", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
          }

          DentalIndices.ramfjordTeeth.forEachIndexed { idx, tooth ->
            val pMean = if (idx < piCalc.toothMeans.size && piCalc.toothMeans[idx] >= 0) String.format(Locale.US, "%.2f", piCalc.toothMeans[idx]) else "—"
            val gMean = if (idx < giCalc.toothMeans.size && giCalc.toothMeans[idx] >= 0) String.format(Locale.US, "%.2f", giCalc.toothMeans[idx]) else "—"

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = "Tooth ${tooth.fdiNumber}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1.5f))
              Text(text = pMean, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
              Text(text = gMean, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }

    item {
      val isFullyComplete = piCalc.isComplete && giCalc.isComplete
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedButton(
          onClick = onSaveDraft,
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkCharcoalText)
        ) {
          Text("Save Draft")
        }

        Button(
          onClick = onFinalize,
          enabled = isFullyComplete,
          modifier = Modifier
            .weight(1.5f)
            .testTag("finalize_dental_button"),
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
        ) {
          Icon(imageVector = Icons.Default.Check, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Save & Verify Record")
        }
      }
    }
  }
}
