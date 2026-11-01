package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResearchTopBar(
  title: String,
  subtitle: String? = "Ayurvedic Dental Research",
  canNavigateBack: Boolean = false,
  onNavigateBack: () -> Unit = {},
  onInfoClick: (() -> Unit)? = null,
  activeParticipantId: String? = null
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(PureWhite)
  ) {
    TopAppBar(
      title = {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary,
                fontSize = 18.sp
              )
            )
            if (activeParticipantId != null) {
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "[$activeParticipantId]",
                style = MaterialTheme.typography.labelMedium.copy(
                  color = ForestGreenPrimary,
                  fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                  .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.extraSmall
                  )
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
          if (subtitle != null) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodySmall.copy(
                color = MutedOlive,
                fontSize = 11.sp
              )
            )
          }
        }
      },
      navigationIcon = {
        if (canNavigateBack) {
          IconButton(onClick = onNavigateBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = DarkCharcoalText
            )
          }
        }
      },
      actions = {
        if (onInfoClick != null) {
          IconButton(onClick = onInfoClick) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = "Study Introduction & Rationale",
              tint = ForestGreenPrimary
            )
          }
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = PureWhite,
        scrolledContainerColor = PureWhite,
        titleContentColor = ForestGreenPrimary
      )
    )
    // Subtle separator line
    Spacer(
      modifier = Modifier
        .fillMaxWidth()
        .background(NeutralBorder)
        .padding(bottom = 1.dp)
    )
  }
}
