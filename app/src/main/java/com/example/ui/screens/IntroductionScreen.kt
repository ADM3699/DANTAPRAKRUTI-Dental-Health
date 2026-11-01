package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ResearchTopBar
import com.example.ui.theme.DarkCharcoalText
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.MutedOlive
import com.example.ui.theme.NeutralBorder
import com.example.ui.theme.PaleSageBackground
import com.example.ui.theme.PureWhite

@Composable
fun IntroductionScreen(
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(PureWhite)
  ) {
    ResearchTopBar(
      title = "Research Introduction",
      subtitle = "Scientific Rationale & Study Protocol",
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

      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = PaleSageBackground),
          border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(NeutralBorder))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "RESEARCH STUDY TITLE",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MutedOlive,
                letterSpacing = 1.sp
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Twig vs Bristle: A Comparative Cross-Sectional Assessment of Gingival Health Among Timur (Zanthoxylum armatum) Datun and Toothbrush Users Across Prakriti Profiles in Mandi, Himachal Pradesh.",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary,
                lineHeight = 22.sp
              )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
              Column {
                Text(text = "Location", style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
                Text(text = "Mandi district, HP", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = DarkCharcoalText))
              }
              Column {
                Text(text = "Duration", style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
                Text(text = "3 Months", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = DarkCharcoalText))
              }
              Column {
                Text(text = "Study Design", style = MaterialTheme.typography.labelSmall.copy(color = MutedOlive))
                Text(text = "Comparative Cross-Sectional", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = DarkCharcoalText))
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
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = "ACADEMIC RATIONALE",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )

            AcademicParagraph(
              "Oral health is an essential component of general health and quality of life. Dental plaque accumulation remains a principal factor in the development of gingival inflammation, making effective mechanical plaque control fundamental to periodontal health."
            )

            AcademicParagraph(
              "Although toothbrushing is widely recognised as the standard method of daily oral hygiene, traditional chewing sticks continue to be used in several Indian communities. In the Himalayan region, Timur (Zanthoxylum armatum DC.) is traditionally used as a datun for oral cleansing."
            )

            AcademicParagraph(
              "Ayurveda describes Dantadhavana as an important component of Dinacharya, emphasising the role of daily oral hygiene in maintaining health. The traditional use of plant-based cleansing materials provides an important opportunity for scientific investigation through contemporary dental assessment methods."
            )

            AcademicParagraph(
              "Prakriti, the Ayurvedic constitutional classification encompassing Vata, Pitta and Kapha, represents another important dimension of individual variation. Exploring its relationship with oral hygiene practices, plaque accumulation and gingival health may provide preliminary insights into constitution-related patterns of periodontal health."
            )

            AcademicParagraph(
              "DANTAPRAKRUTI has been conceptualised as a structured research platform to document these variables systematically. It integrates participant enrolment, Prakriti assessment, oral hygiene history, clinical examination using the Silness-Löe Plaque Index and Löe-Silness Gingival Index, and statistical analysis."
            )

            AcademicParagraph(
              "The platform aims to support scientific documentation of traditional oral hygiene practices while exploring potential associations between Prakriti profiles and oral health outcomes."
            )

            // Note on scientific safeguard
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(8.dp),
              colors = CardDefaults.cardColors(containerColor = PaleSageBackground)
            ) {
              Text(
                text = "Scientific Safeguard Note: The above statements represent the research rationale and theoretical hypothesis under investigation, not established clinical findings. DANTAPRAKRUTI does not assert superiority of Timur over toothbrushes or predictive determinism of Prakriti prior to empirical statistical evaluation.",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = MutedOlive,
                  lineHeight = 16.sp,
                  fontSize = 11.sp
                ),
                modifier = Modifier.padding(12.dp)
              )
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
              text = "CLINICAL INDICES & METHODOLOGY",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
              )
            )
            Text(
              text = "• Ramfjord Index Teeth: 16 (Maxillary R 1st Molar), 21 (Maxillary L Central Incisor), 24 (Maxillary L 1st Premolar), 36 (Mandibular L 1st Molar), 41 (Mandibular R Central Incisor), 44 (Mandibular R 1st Premolar).",
              style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText, lineHeight = 18.sp)
            )
            Text(
              text = "• Surfaces Assessed: 4 surfaces per index tooth (Mesial, Distal, Buccal, Lingual) yielding 24 clinical observations per participant.",
              style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText, lineHeight = 18.sp)
            )
            Text(
              text = "• Plaque Index (Silness & Löe, 1964): Measures thickness of plaque deposits at gingival margin on a 0–3 ordinal scale.",
              style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText, lineHeight = 18.sp)
            )
            Text(
              text = "• Gingival Index (Löe & Silness, 1963): Measures qualitative changes and bleeding on probing in the marginal gingiva on a 0–3 ordinal scale.",
              style = MaterialTheme.typography.bodySmall.copy(color = DarkCharcoalText, lineHeight = 18.sp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AcademicParagraph(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.bodyMedium.copy(
      color = DarkCharcoalText,
      lineHeight = 22.sp
    )
  )
}
