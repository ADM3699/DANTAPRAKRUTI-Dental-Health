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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import com.example.domain.PrakritiQuestion
import com.example.domain.PrakritiQuestions
import com.example.ui.components.ResearchTopBar
import com.example.ui.navigation.Screen
import com.example.ui.theme.ClinicalGreen
import com.example.ui.theme.ClinicalOrange
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.KaphaLight
import com.example.ui.theme.KaphaSage
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PittaAmber
import com.example.ui.theme.PittaLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueGrey
import com.example.ui.theme.VataBlue
import com.example.ui.theme.VataLight
import com.example.ui.viewmodel.ResearchViewModel

@Composable
fun PrakritiScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToScreen: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val activeParticipant by viewModel.activeParticipant.collectAsState()
  val activePrakriti by viewModel.activePrakriti.collectAsState()

  val mentalAnswers = remember { mutableStateListOf<Int>() }
  val physicalAnswers = remember { mutableStateListOf<Int>() }

  var selectedTab by remember { mutableIntStateOf(0) }
  var researcherOverrideDosha by remember { mutableStateOf<String?>(null) }

  // Sync state with active participant's saved answers
  LaunchedEffect(activeParticipant?.id, activePrakriti) {
    mentalAnswers.clear()
    physicalAnswers.clear()

    if (activePrakriti != null) {
      val mList = activePrakriti!!.mentalAnswers.split(",").mapNotNull { it.trim().toIntOrNull() }
      if (mList.size == 19) {
        mentalAnswers.addAll(mList)
      } else {
        mentalAnswers.addAll(List(19) { -1 })
      }

      val pList = activePrakriti!!.physicalAnswers.split(",").mapNotNull { it.trim().toIntOrNull() }
      if (pList.size == 22) {
        physicalAnswers.addAll(pList)
      } else {
        physicalAnswers.addAll(List(22) { -1 })
      }
      researcherOverrideDosha = activeParticipant?.prakritiConfirmed
    } else {
      mentalAnswers.addAll(List(19) { -1 })
      physicalAnswers.addAll(List(22) { -1 })
    }
  }

  // Calculate live scores
  val scoreResult = remember(mentalAnswers.toList(), physicalAnswers.toList()) {
    PrakritiQuestions.calculateScores(mentalAnswers.toList(), physicalAnswers.toList())
  }

  val totalAnswered = mentalAnswers.count { it != -1 } + physicalAnswers.count { it != -1 }
  val progress = totalAnswered.toFloat() / 41f

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Prakriti Assessment",
      subtitle = "Ayurvedic Constitutional Profile (19 Mental + 22 Physical)",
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
          Text(
            text = "No Participant Selected",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Please select or register a participant before beginning the constitutional assessment.",
            style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive)
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { onNavigateToScreen(Screen.ParticipantList) },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
          ) {
            Text("Select Participant")
          }
        }
      }
      return
    }

    // Live Tally Banner
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(PaleSageBackground)
        .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Progress: $totalAnswered / 41 Answered",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary
          )
        )
        Text(
          text = if (scoreResult.isComplete) "Classification: ${scoreResult.dominantPrakriti}" else "Status: Draft",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = if (scoreResult.isComplete) ForestGreenPrimary else ClinicalOrange
          )
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = ForestGreenPrimary,
        trackColor = PureWhite
      )
      Spacer(modifier = Modifier.height(8.dp))

      // Dosha score capsules
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        DoshaCapsule(
          name = "Vata",
          mental = scoreResult.mentalVata,
          physical = scoreResult.physicalVata,
          total = scoreResult.totalVata,
          bgColor = VataLight,
          textColor = VataBlue,
          modifier = Modifier.weight(1f)
        )
        DoshaCapsule(
          name = "Pitta",
          mental = scoreResult.mentalPitta,
          physical = scoreResult.physicalPitta,
          total = scoreResult.totalPitta,
          bgColor = PittaLight,
          textColor = PittaAmber,
          modifier = Modifier.weight(1f)
        )
        DoshaCapsule(
          name = "Kapha",
          mental = scoreResult.mentalKapha,
          physical = scoreResult.physicalKapha,
          total = scoreResult.totalKapha,
          bgColor = KaphaLight,
          textColor = KaphaSage,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Section Tabs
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
            text = "1. Mental Dosha (19)",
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
            text = "2. Body Type (22)",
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
            text = "3. Summary & Review",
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
        // Section 1: Mental
        QuestionListSection(
          questions = PrakritiQuestions.mentalQuestions,
          answers = mentalAnswers,
          onSelectAnswer = { index, dosha ->
            mentalAnswers[index] = dosha
          },
          onNextTab = { selectedTab = 1 },
          onSaveDraft = {
            viewModel.savePrakriti(
              participantId = activeParticipant!!.id,
              mentalList = mentalAnswers.toList(),
              physicalList = physicalAnswers.toList()
            )
          }
        )
      }
      1 -> {
        // Section 2: Physical
        QuestionListSection(
          questions = PrakritiQuestions.physicalQuestions,
          answers = physicalAnswers,
          onSelectAnswer = { index, dosha ->
            physicalAnswers[index] = dosha
          },
          onNextTab = { selectedTab = 2 },
          onSaveDraft = {
            viewModel.savePrakriti(
              participantId = activeParticipant!!.id,
              mentalList = mentalAnswers.toList(),
              physicalList = physicalAnswers.toList()
            )
          }
        )
      }
      2 -> {
        // Section 3: Summary and Finalize
        SummaryAndReviewSection(
          participant = activeParticipant!!,
          scoreResult = scoreResult,
          researcherOverride = researcherOverrideDosha,
          onOverrideChange = { researcherOverrideDosha = it },
          onFinalize = {
            viewModel.savePrakriti(
              participantId = activeParticipant!!.id,
              mentalList = mentalAnswers.toList(),
              physicalList = physicalAnswers.toList(),
              overrideDosha = researcherOverrideDosha
            )
            onNavigateToScreen(Screen.OralHygiene)
          },
          onSaveDraft = {
            viewModel.savePrakriti(
              participantId = activeParticipant!!.id,
              mentalList = mentalAnswers.toList(),
              physicalList = physicalAnswers.toList()
            )
          }
        )
      }
    }
  }
}

@Composable
private fun QuestionListSection(
  questions: List<PrakritiQuestion>,
  answers: List<Int>,
  onSelectAnswer: (Int, Int) -> Unit,
  onNextTab: () -> Unit,
  onSaveDraft: () -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    itemsIndexed(questions, key = { _, q -> q.id }) { index, q ->
      val selectedDosha = if (index < answers.size) answers[index] else -1

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(
            if (selectedDosha != -1) ForestGreenPrimary else NeutralBorder
          )
        )
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Item ${q.id}. ${q.parameter}",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DarkCharcoalText
              ),
              modifier = Modifier.weight(1f)
            )
            if (selectedDosha != -1) {
              val doshaLabel = when (selectedDosha) {
                0 -> "Vata"
                1 -> "Pitta"
                2 -> "Kapha"
                else -> ""
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(PaleSageBackground)
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = doshaLabel,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenPrimary,
                    fontSize = 10.sp
                  )
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Option 0: Vata
          DoshaOptionRow(
            doshaName = "Vata",
            text = q.vataOption,
            isSelected = selectedDosha == 0,
            color = VataBlue,
            onClick = { onSelectAnswer(index, 0) }
          )

          Spacer(modifier = Modifier.height(6.dp))

          // Option 1: Pitta
          DoshaOptionRow(
            doshaName = "Pitta",
            text = q.pittaOption,
            isSelected = selectedDosha == 1,
            color = PittaAmber,
            onClick = { onSelectAnswer(index, 1) }
          )

          Spacer(modifier = Modifier.height(6.dp))

          // Option 2: Kapha
          DoshaOptionRow(
            doshaName = "Kapha",
            text = q.kaphaOption,
            isSelected = selectedDosha == 2,
            color = KaphaSage,
            onClick = { onSelectAnswer(index, 2) }
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedButton(
          onClick = onSaveDraft,
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkCharcoalText)
        ) {
          Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Save Draft")
        }

        Button(
          onClick = onNextTab,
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
private fun DoshaOptionRow(
  doshaName: String,
  text: String,
  isSelected: Boolean,
  color: Color,
  onClick: () -> Unit
) {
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
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    RadioButton(
      selected = isSelected,
      onClick = onClick,
      colors = RadioButtonDefaults.colors(selectedColor = ForestGreenPrimary)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Column {
      Text(
        text = "[$doshaName Column]",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = color,
          fontSize = 10.sp
        )
      )
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
          color = DarkCharcoalText,
          lineHeight = 16.sp
        )
      )
    }
  }
}

@Composable
private fun DoshaCapsule(
  name: String,
  mental: Int,
  physical: Int,
  total: Int,
  bgColor: Color,
  textColor: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(bgColor)
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    Column {
      Text(
        text = name,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = textColor
        )
      )
      Text(
        text = "Tot: $total",
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Bold,
          color = DarkCharcoalText,
          fontSize = 15.sp
        )
      )
      Text(
        text = "M:$mental | P:$physical",
        style = MaterialTheme.typography.labelSmall.copy(
          color = MutedOlive,
          fontSize = 9.sp
        )
      )
    }
  }
}

@Composable
private fun SummaryAndReviewSection(
  participant: com.example.data.model.ParticipantEntity,
  scoreResult: com.example.domain.PrakritiScoreResult,
  researcherOverride: String?,
  onOverrideChange: (String) -> Unit,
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
            text = "CONSTITUTIONAL SCORING BREAKDOWN",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = ForestGreenPrimary,
              letterSpacing = 0.5.sp
            )
          )
          Spacer(modifier = Modifier.height(12.dp))

          ScoreBreakdownRow(
            label = "Section I: Mental Subtotal (out of 19)",
            vata = scoreResult.mentalVata,
            pitta = scoreResult.mentalPitta,
            kapha = scoreResult.mentalKapha
          )
          Spacer(modifier = Modifier.height(8.dp))
          ScoreBreakdownRow(
            label = "Section II: Physical Subtotal (out of 22)",
            vata = scoreResult.physicalVata,
            pitta = scoreResult.physicalPitta,
            kapha = scoreResult.physicalKapha
          )
          Spacer(modifier = Modifier.height(8.dp))
          ScoreBreakdownRow(
            label = "COMBINED SCORE (Total out of 41)",
            vata = scoreResult.totalVata,
            pitta = scoreResult.totalPitta,
            kapha = scoreResult.totalKapha,
            isBold = true
          )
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Constitutional Classification Determination",
            style = MaterialTheme.typography.titleSmall.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = ForestGreenPrimary
            )
          )

          if (!scoreResult.isComplete) {
            Text(
              text = "Assessment is currently incomplete (${scoreResult.totalVata + scoreResult.totalPitta + scoreResult.totalKapha}/41 answered). Complete all questions to finalize classification.",
              style = MaterialTheme.typography.bodySmall.copy(color = ClinicalOrange)
            )
          } else {
            Text(
              text = "Calculated Dominant Dosha: ${scoreResult.dominantPrakriti}",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )

            if (scoreResult.dominantPrakriti == "TIED") {
              Text(
                text = "Notice: A score tie was detected between dominant doshas. In accordance with Ayurvedic constitutional research methodology, the researcher must review clinical presentation and confirm the primary classification below.",
                style = MaterialTheme.typography.bodySmall.copy(color = ClinicalOrange, lineHeight = 16.sp)
              )
            }

            Text(
              text = "Confirmed Study Classification (Target: 25 per Subgroup):",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("VATA", "PITTA", "KAPHA").forEach { dosha ->
                val isSelected = (researcherOverride ?: scoreResult.dominantPrakriti) == dosha
                val (color, lightColor) = when (dosha) {
                  "VATA" -> Pair(VataBlue, VataLight)
                  "PITTA" -> Pair(PittaAmber, PittaLight)
                  else -> Pair(KaphaSage, KaphaLight)
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) lightColor else PureWhite)
                    .border(
                      1.5.dp,
                      if (isSelected) color else NeutralBorder,
                      RoundedCornerShape(8.dp)
                    )
                    .clickable { onOverrideChange(dosha) }
                    .padding(vertical = 10.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = dosha,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = if (isSelected) color else DarkCharcoalText
                    )
                  )
                }
              }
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
          onClick = onFinalize,
          enabled = scoreResult.isComplete,
          modifier = Modifier
            .weight(1.5f)
            .testTag("finalize_prakriti_button"),
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
        ) {
          Icon(imageVector = Icons.Default.Check, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Verify & Continue")
        }
      }
    }
  }
}

@Composable
private fun ScoreBreakdownRow(
  label: String,
  vata: Int,
  pitta: Int,
  kapha: Int,
  isBold: Boolean = false
) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
        color = if (isBold) ForestGreenPrimary else DarkCharcoalText
      )
    )
    Spacer(modifier = Modifier.height(4.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(PureWhite, RoundedCornerShape(6.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "Vata: $vata",
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
          color = VataBlue
        )
      )
      Text(
        text = "Pitta: $pitta",
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
          color = PittaAmber
        )
      )
      Text(
        text = "Kapha: $kapha",
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
          color = KaphaSage
        )
      )
    }
  }
}
