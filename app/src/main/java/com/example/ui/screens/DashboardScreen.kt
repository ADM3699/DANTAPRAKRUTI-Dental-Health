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
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParticipantEntity
import com.example.ui.components.ResearchTopBar
import com.example.ui.navigation.Screen
import com.example.ui.theme.BotanicalAccent
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.KaphaSage
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PittaAmber
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueGrey
import com.example.ui.theme.SoftMintBorder
import com.example.ui.theme.SoftMintCard
import com.example.ui.theme.SoftMintCardLight
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.VataBlue
import com.example.ui.viewmodel.ResearchViewModel

@Composable
fun DashboardScreen(
  viewModel: ResearchViewModel,
  onNavigate: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val totalEnrolled by viewModel.enrolledCount.collectAsState()
  val groupACount by viewModel.groupACount.collectAsState()
  val groupBCount by viewModel.groupBCount.collectAsState()
  val participants by viewModel.allParticipants.collectAsState()
  val verifiedParticipants by viewModel.verifiedParticipants.collectAsState()
  val prakritiCount by viewModel.prakritiCompletedCount.collectAsState()
  val hygieneCount by viewModel.hygieneCompletedCount.collectAsState()
  val piCount by viewModel.piCompletedCount.collectAsState()
  val giCount by viewModel.giCompletedCount.collectAsState()
  val activeParticipant by viewModel.activeParticipant.collectAsState()

  // Calculate 6 subgroups dynamically from genuine records
  val eligibleList = participants.filter { it.isEligible }
  val datunVata = eligibleList.count { it.studyGroup == "GROUP_A" && it.prakritiConfirmed == "VATA" }
  val datunPitta = eligibleList.count { it.studyGroup == "GROUP_A" && it.prakritiConfirmed == "PITTA" }
  val datunKapha = eligibleList.count { it.studyGroup == "GROUP_A" && it.prakritiConfirmed == "KAPHA" }

  val brushVata = eligibleList.count { it.studyGroup == "GROUP_B" && it.prakritiConfirmed == "VATA" }
  val brushPitta = eligibleList.count { it.studyGroup == "GROUP_B" && it.prakritiConfirmed == "PITTA" }
  val brushKapha = eligibleList.count { it.studyGroup == "GROUP_B" && it.prakritiConfirmed == "KAPHA" }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "DANTAPRAKRUTI",
      subtitle = "Ayurvedic Dental Research | Mandi, HP",
      canNavigateBack = false,
      onInfoClick = { onNavigate(Screen.Introduction) },
      activeParticipantId = activeParticipant?.id
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

      // Title & Subtitle Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SoftMintCard),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SoftMintBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Research Dashboard",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary,
                fontSize = 17.sp
              )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Twig vs Bristle: Gingival Health Across Prakriti Profiles.",
              style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = DarkCharcoalText
              )
            )
            Text(
              text = "Where Prakriti Meets Oral Health • Mandi, Himachal Pradesh",
              style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive)
            )

            // Active participant banner if selected
            if (activeParticipant != null) {
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(SoftMintCardLight)
                  .border(1.dp, SoftMintBorder, RoundedCornerShape(8.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column {
                  Text(
                    text = "Active: ${activeParticipant!!.id} - ${activeParticipant!!.name}",
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = ForestGreenPrimary
                    )
                  )
                  Text(
                    text = "Group: ${if (activeParticipant!!.studyGroup == "GROUP_A") "Timur Datun" else "Toothbrush"} | Prakriti: ${activeParticipant!!.prakritiConfirmed} | Status: ${activeParticipant!!.status}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = DarkCharcoalText)
                  )
                }
                Text(
                  text = "Switch",
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = ForestGreenPrimary,
                    fontWeight = FontWeight.Bold
                  ),
                  modifier = Modifier
                    .clickable { onNavigate(Screen.ParticipantList) }
                    .padding(4.dp)
                )
              }
            }
          }
        }
      }

      // Recruitment Progress Cards
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "RECRUITMENT PROGRESS",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = MutedOlive,
              letterSpacing = 1.sp
            )
          )

          // Total Participants Card
          RecruitmentTile(
            title = "TOTAL ENROLLED PARTICIPANTS",
            current = totalEnrolled,
            target = 150,
            color = ForestGreenPrimary,
            containerColor = SoftMintCardLight
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(modifier = Modifier.weight(1f)) {
              RecruitmentTile(
                title = "GROUP A: TIMUR DATUN",
                current = groupACount,
                target = 75,
                color = ForestGreenPrimary,
                containerColor = SoftMintCardLight
              )
            }
            Box(modifier = Modifier.weight(1f)) {
              RecruitmentTile(
                title = "GROUP B: TOOTHBRUSH",
                current = groupBCount,
                target = 75,
                color = MutedOlive,
                containerColor = SoftMintCardLight
              )
            }
          }
        }
      }

      // Six-Subgroup Matrix Table
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SoftMintCardLight),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SoftMintBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "SIX RESEARCH SUBGROUPS (TARGET: 25 EACH)",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = DarkCharcoalText,
                  letterSpacing = 0.5.sp
                )
              )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Table Header
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(SoftMintSurface, RoundedCornerShape(6.dp))
                .padding(vertical = 8.dp, horizontal = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Prakriti Profile",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText),
                modifier = Modifier.weight(1.2f)
              )
              Text(
                text = "Group A (Datun)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ForestGreenPrimary),
                modifier = Modifier.weight(1f)
              )
              Text(
                text = "Group B (Brush)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MutedOlive),
                modifier = Modifier.weight(1f)
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Subgroup Rows
            SubgroupRow(
              name = "Vata",
              datunCount = datunVata,
              brushCount = brushVata,
              dotColor = VataBlue
            )
            SubgroupRow(
              name = "Pitta",
              datunCount = datunPitta,
              brushCount = brushPitta,
              dotColor = PittaAmber
            )
            SubgroupRow(
              name = "Kapha",
              datunCount = datunKapha,
              brushCount = brushKapha,
              dotColor = KaphaSage
            )
          }
        }
      }

      // Clinical Workflow Progress
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SoftMintCard),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SoftMintBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "CLINICAL DATA PROGRESS",
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = DarkCharcoalText,
                letterSpacing = 0.5.sp
              )
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              ProgressStatColumn(label = "Prakriti", count = prakritiCount, total = totalEnrolled)
              ProgressStatColumn(label = "Hygiene", count = hygieneCount, total = totalEnrolled)
              ProgressStatColumn(label = "PI Exam", count = piCount, total = totalEnrolled)
              ProgressStatColumn(label = "GI Exam", count = giCount, total = totalEnrolled)
              ProgressStatColumn(label = "Verified", count = verifiedParticipants.size, total = totalEnrolled, highlight = true)
            }
          }
        }
      }

      // Main Action Tiles (6 Primary Modules)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "MAIN ACTION MODULES",
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = MutedOlive,
              letterSpacing = 1.sp
            )
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.Default.PersonAdd,
                title = "Add Participant",
                desc = "Register & check eligibility",
                onClick = { onNavigate(Screen.Registration) }
              )
            }
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.AutoMirrored.Filled.Assignment,
                title = "Prakriti Assessment",
                desc = "19 mental & 22 body items",
                onClick = { onNavigate(Screen.Prakriti) }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.Default.MedicalServices,
                title = "Dental Examination",
                desc = "6 Ramfjord index teeth (PI & GI)",
                onClick = { onNavigate(Screen.DentalExam) }
              )
            }
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.Default.Visibility,
                title = "Participant Records",
                desc = "Browse, edit & audit log",
                onClick = { onNavigate(Screen.ParticipantList) }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.Default.Analytics,
                title = "Analysis & Results",
                desc = "t-test, ANOVA & matrix",
                onClick = {
                  viewModel.runStatisticalAnalysis()
                  onNavigate(Screen.Stats)
                }
              )
            }
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.Default.Download,
                title = "Reports & Export",
                desc = "Dissertation & CSV/SPSS",
                onClick = { onNavigate(Screen.ResultsReport) }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.Default.CheckCircle,
                title = "Data Verification",
                desc = "Audit check Draft vs Verified",
                onClick = { onNavigate(Screen.Verification) }
              )
            }
            Box(modifier = Modifier.weight(1f)) {
              ActionTile(
                icon = Icons.Default.Settings,
                title = "Settings & Backup",
                desc = "Calibration & database dump",
                onClick = { onNavigate(Screen.Settings) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RecruitmentTile(
  title: String,
  current: Int,
  target: Int,
  color: Color,
  containerColor: Color
) {
  val progress = if (target > 0) minOf(1f, current.toFloat() / target.toFloat()) else 0f
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(10.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SoftMintBorder))
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          color = MutedOlive,
          fontSize = 11.sp
        )
      )
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "$current / $target",
          style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = DarkCharcoalText,
            fontSize = 20.sp
          )
        )
        Text(
          text = "${(progress * 100).toInt()}%",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            color = color
          )
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = color,
        trackColor = SoftMintSurface
      )
    }
  }
}

@Composable
private fun SubgroupRow(
  name: String,
  datunCount: Int,
  brushCount: Int,
  dotColor: Color
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp, horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      modifier = Modifier.weight(1.2f),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(10.dp)
          .clip(RoundedCornerShape(5.dp))
          .background(dotColor)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = name,
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.SemiBold,
          color = DarkCharcoalText
        )
      )
    }
    Text(
      text = "$datunCount / 25",
      style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.Bold,
        color = if (datunCount >= 25) ForestGreenPrimary else DarkCharcoalText
      ),
      modifier = Modifier.weight(1f)
    )
    Text(
      text = "$brushCount / 25",
      style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.Bold,
        color = if (brushCount >= 25) ForestGreenPrimary else DarkCharcoalText
      ),
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
private fun ProgressStatColumn(
  label: String,
  count: Int,
  total: Int,
  highlight: Boolean = false
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = "$count",
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Bold,
        color = if (highlight) ForestGreenPrimary else DarkCharcoalText
      )
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        color = if (highlight) ForestGreenPrimary else MutedOlive,
        fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
        fontSize = 11.sp
      )
    )
  }
}

@Composable
private fun ActionTile(
  icon: ImageVector,
  title: String,
  desc: String,
  onClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = SoftMintCardLight),
    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SoftMintBorder))
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(SoftMintSurface),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = ForestGreenPrimary,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          color = DarkCharcoalText,
          fontSize = 14.sp
        )
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = desc,
        style = MaterialTheme.typography.bodySmall.copy(
          color = MutedOlive,
          fontSize = 11.sp,
          lineHeight = 15.sp
        )
      )
    }
  }
}
