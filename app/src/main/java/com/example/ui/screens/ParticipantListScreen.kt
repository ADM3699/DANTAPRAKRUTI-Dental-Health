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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParticipantEntity
import com.example.ui.components.ResearchTopBar
import com.example.ui.navigation.Screen
import com.example.ui.theme.ClinicalGreen
import com.example.ui.theme.ClinicalOrange
import com.example.ui.theme.ClinicalRed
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
import com.example.ui.theme.SoftMintBorder
import com.example.ui.theme.SoftMintCard
import com.example.ui.theme.SoftMintCardLight
import com.example.ui.theme.SoftMintSurface
import com.example.ui.theme.VataBlue
import com.example.ui.theme.VataLight
import com.example.ui.viewmodel.ResearchViewModel

@Composable
fun ParticipantListScreen(
  viewModel: ResearchViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToScreen: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val participants by viewModel.allParticipants.collectAsState()
  val activeParticipant by viewModel.activeParticipant.collectAsState()

  var searchQuery by remember { mutableStateOf("") }
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabTitles = listOf("All (${participants.size})", "Datun (Group A)", "Toothbrush (Group B)", "Verified", "Draft / Incomplete")

  var participantToDelete by remember { mutableStateOf<ParticipantEntity?>(null) }
  var participantToEdit by remember { mutableStateOf<ParticipantEntity?>(null) }

  val filteredList = participants.filter { p ->
    val matchesSearch = p.id.contains(searchQuery, ignoreCase = true) ||
        p.name.contains(searchQuery, ignoreCase = true) ||
        p.village.contains(searchQuery, ignoreCase = true)

    val matchesTab = when (selectedTab) {
      0 -> true
      1 -> p.studyGroup == "GROUP_A"
      2 -> p.studyGroup == "GROUP_B"
      3 -> p.status == "VERIFIED"
      4 -> p.status != "VERIFIED"
      else -> true
    }
    matchesSearch && matchesTab
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Participant Records",
      subtitle = "Cohort Directory & Clinical Profiles",
      canNavigateBack = true,
      onNavigateBack = onNavigateBack,
      activeParticipantId = activeParticipant?.id
    )

    // Search and Filter Bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search by ID (e.g. DP-001), name or village...") },
        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = MutedOlive) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = ForestGreenPrimary,
          unfocusedBorderColor = SoftMintBorder
        ),
        singleLine = true
      )

      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        containerColor = PureWhite,
        contentColor = ForestGreenPrimary,
        edgePadding = 0.dp
      ) {
        tabTitles.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            text = {
              Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                )
              )
            }
          )
        }
      }
    }

    if (filteredList.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(32.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "No participant records found",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkCharcoalText)
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (searchQuery.isNotEmpty()) "Try a different search query" else "Click the button below to enroll the first participant (1/150).",
            style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive)
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { onNavigateToScreen(Screen.Registration) },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Participant")
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(filteredList, key = { it.id }) { p ->
          ParticipantCard(
            participant = p,
            isActive = activeParticipant?.id == p.id,
            onSelect = {
              viewModel.selectParticipant(p.id)
            },
            onOpenWorkflow = {
              viewModel.selectParticipant(p.id)
              onNavigateToScreen(Screen.Prakriti)
            },
            onDelete = {
              participantToDelete = p
            }
          )
        }
      }
    }
  }

  // Confirmation dialog for record deletion / withdrawal
  if (participantToDelete != null) {
    val p = participantToDelete!!
    AlertDialog(
      onDismissRequest = { participantToDelete = null },
      title = {
        Text(
          text = "Withdraw Participant ${p.id}?",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Research Data Protocol Warning:",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ClinicalRed)
          )
          Text(
            text = "Withdrawing ${p.name} (${p.id}) will completely remove their registration, Prakriti questionnaire responses, oral hygiene history, and dental clinical observations.",
            style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText)
          )
          Text(
            text = "This action updates the recruitment counter in accordance with good clinical practice (GCP).",
            style = MaterialTheme.typography.bodySmall.copy(color = MutedOlive)
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.deleteParticipant(p.id)
            participantToDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = ClinicalRed)
        ) {
          Text("Confirm Withdrawal")
        }
      },
      dismissButton = {
        TextButton(onClick = { participantToDelete = null }) {
          Text("Cancel", color = DarkCharcoalText)
        }
      }
    )
  }
}

@Composable
private fun ParticipantCard(
  participant: ParticipantEntity,
  isActive: Boolean,
  onSelect: () -> Unit,
  onOpenWorkflow: () -> Unit,
  onDelete: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onSelect),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isActive) SoftMintSurface else SoftMintCardLight
    ),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(
        if (isActive) ForestGreenPrimary else SoftMintBorder
      )
    )
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = participant.id,
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = FontFamily.Serif,
              fontWeight = FontWeight.Bold,
              color = ForestGreenPrimary
            )
          )
          Spacer(modifier = Modifier.width(8.dp))
          StatusBadge(status = participant.status)
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
          Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Withdraw",
            tint = MutedOlive,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "${participant.name} • ${participant.age} yrs • ${participant.sex} • ${participant.village}",
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.Medium,
          color = DarkCharcoalText
        )
      )

      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          // Study group pill
          val isDatun = participant.studyGroup == "GROUP_A"
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(SoftBlueGrey)
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = if (isDatun) "Group A: Datun" else "Group B: Toothbrush",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = DarkCharcoalText,
                fontSize = 11.sp
              )
            )
          }

          // Prakriti pill
          if (participant.prakritiConfirmed != "UNASSIGNED") {
            val (bgColor, textColor) = when (participant.prakritiConfirmed) {
              "VATA" -> Pair(VataLight, VataBlue)
              "PITTA" -> Pair(PittaLight, PittaAmber)
              "KAPHA" -> Pair(KaphaLight, KaphaSage)
              else -> Pair(SoftBlueGrey, DarkCharcoalText)
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(bgColor)
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Text(
                text = "Prakriti: ${participant.prakritiConfirmed}",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = textColor,
                  fontSize = 11.sp
                )
              )
            }
          }
        }

        Text(
          text = if (isActive) "Active Participant" else "Tap to Select",
          style = MaterialTheme.typography.labelSmall.copy(
            color = if (isActive) ForestGreenPrimary else MutedOlive,
            fontWeight = FontWeight.Bold
          )
        )
      }
    }
  }
}

@Composable
fun StatusBadge(status: String) {
  val (bgColor, textColor) = when (status) {
    "VERIFIED" -> Pair(Color(0xFFE8F5E9), ClinicalGreen)
    "INCOMPLETE" -> Pair(Color(0xFFFFF3E0), ClinicalOrange)
    else -> Pair(Color(0xFFECEFF1), DarkCharcoalText)
  }
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(4.dp))
      .background(bgColor)
      .padding(horizontal = 6.dp, vertical = 2.dp)
  ) {
    Text(
      text = status,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        color = textColor,
        fontSize = 10.sp
      )
    )
  }
}
