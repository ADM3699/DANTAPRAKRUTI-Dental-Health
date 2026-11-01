package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DentalExamScreen
import com.example.ui.screens.IntroductionScreen
import com.example.ui.screens.OralHygieneScreen
import com.example.ui.screens.ParticipantListScreen
import com.example.ui.screens.PrakritiScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.ResultsReportScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.VerificationScreen
import com.example.ui.theme.DantaprakrutiTheme
import com.example.ui.viewmodel.ResearchViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      DantaprakrutiTheme {
        DantaprakrutiApp()
      }
    }
  }
}

@Composable
fun DantaprakrutiApp(viewModel: ResearchViewModel = viewModel()) {
  val navigationStack = remember { mutableStateListOf<Screen>(Screen.Dashboard) }
  val currentScreen = navigationStack.lastOrNull() ?: Screen.Dashboard
  val snackbarHostState = remember { SnackbarHostState() }
  val userMessage by viewModel.userMessage.collectAsState()

  LaunchedEffect(userMessage) {
    userMessage?.let {
      snackbarHostState.showSnackbar(it)
      viewModel.clearUserMessage()
    }
  }

  // Handle system back button
  BackHandler(enabled = navigationStack.size > 1) {
    if (navigationStack.size > 1) {
      navigationStack.removeAt(navigationStack.lastIndex)
    }
  }

  val navigateTo: (Screen) -> Unit = { screen ->
    navigationStack.add(screen)
  }

  val navigateBack: () -> Unit = {
    if (navigationStack.size > 1) {
      navigationStack.removeAt(navigationStack.lastIndex)
    }
  }

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding(),
    snackbarHost = { SnackbarHost(snackbarHostState) }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (currentScreen) {
        is Screen.Dashboard -> {
          DashboardScreen(
            viewModel = viewModel,
            onNavigate = navigateTo
          )
        }
        is Screen.Introduction -> {
          IntroductionScreen(
            onNavigateBack = navigateBack
          )
        }
        is Screen.Registration -> {
          RegistrationScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack,
            onRegistrationSuccess = { newId ->
              navigationStack.removeAt(navigationStack.lastIndex) // Pop registration
              navigationStack.add(Screen.Prakriti) // Move directly to Prakriti assessment
            }
          )
        }
        is Screen.ParticipantList -> {
          ParticipantListScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack,
            onNavigateToScreen = navigateTo
          )
        }
        is Screen.Prakriti -> {
          PrakritiScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack,
            onNavigateToScreen = navigateTo
          )
        }
        is Screen.OralHygiene -> {
          OralHygieneScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack,
            onNavigateToScreen = navigateTo
          )
        }
        is Screen.DentalExam -> {
          DentalExamScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack,
            onNavigateToScreen = navigateTo
          )
        }
        is Screen.Verification -> {
          VerificationScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack,
            onNavigateToScreen = navigateTo
          )
        }
        is Screen.Stats -> {
          StatsScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack,
            onNavigateToScreen = navigateTo
          )
        }
        is Screen.ResultsReport -> {
          ResultsReportScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack
          )
        }
        is Screen.Settings -> {
          SettingsScreen(
            viewModel = viewModel,
            onNavigateBack = navigateBack
          )
        }
      }
    }
  }
}
