package com.example.arithmiticpracticecodex.ui

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.model.PracticeSummary
import com.example.arithmiticpracticecodex.model.SessionStatus
import com.example.arithmiticpracticecodex.ui.navigation.AppDestination
import com.example.arithmiticpracticecodex.ui.screens.HomeScreen
import com.example.arithmiticpracticecodex.ui.screens.ModeDetailScreen
import com.example.arithmiticpracticecodex.ui.screens.PracticeScreen
import com.example.arithmiticpracticecodex.ui.screens.ProgressScreen
import com.example.arithmiticpracticecodex.ui.screens.SummaryScreen
import com.example.arithmiticpracticecodex.viewmodel.AppViewModel

@Composable
fun ArithmeticPracticeApp() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: AppViewModel = viewModel(factory = AppViewModel.provideFactory(application))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTitle by remember { mutableStateOf("Arithmetic Hero") }

    LaunchedEffect(uiState.practice.sessionSummary, uiState.practice.status) {
        val summary = uiState.practice.sessionSummary
        if (summary != null && uiState.practice.status == SessionStatus.COMPLETED) {
            if (navController.currentDestination?.route != AppDestination.Summary.route) {
                navController.navigate(AppDestination.Summary.route)
            }
        }
    }

    AppScaffold(
        navController = navController,
        snackbarHostState = snackbarHostState,
        currentTitle = currentTitle,
    ) { modifier ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = modifier
        ) {
            addHomeDestination(
                navController = navController,
                viewModel = viewModel,
                onTitleChange = { currentTitle = it }
            )
            addModeDetailDestination(
                navController = navController,
                viewModel = viewModel,
                onTitleChange = { currentTitle = it }
            )
            addPracticeDestination(
                navController = navController,
                viewModel = viewModel,
                onTitleChange = { currentTitle = it }
            )
            addSummaryDestination(
                navController = navController,
                viewModel = viewModel,
                onTitleChange = { currentTitle = it }
            )
            addProgressDestination(
                navController = navController,
                viewModel = viewModel,
                onTitleChange = { currentTitle = it }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    currentTitle: String,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentTitle) },
                navigationIcon = {
                    if (navController.previousBackStackEntry != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}

private fun NavGraphBuilder.addHomeDestination(
    navController: NavHostController,
    viewModel: AppViewModel,
    onTitleChange: (String) -> Unit
) {
    composable(AppDestination.Home.route) {
        onTitleChange("Arithmetic Hero")
        val state = viewModel.uiState.collectAsStateWithLifecycle().value.home
        HomeScreen(
            state = state,
            onModeSelected = { mode ->
                viewModel.prepareMode(mode.id)
                navController.navigate(AppDestination.ModeDetail.createRoute(mode.id))
            },
            onOpenProgress = { navController.navigate(AppDestination.Progress.route) },
            onQuickPlay = { mode ->
                viewModel.prepareMode(mode.id)
                viewModel.startSession()
                navController.navigate(AppDestination.Practice.route)
            }
        )
    }
}

private fun NavGraphBuilder.addModeDetailDestination(
    navController: NavHostController,
    viewModel: AppViewModel,
    onTitleChange: (String) -> Unit
) {
    composable(AppDestination.ModeDetail.route) { backStackEntry ->
        val modeId = backStackEntry.arguments?.getString(AppDestination.ModeDetail.MODE_ID_KEY)
        if (modeId != null) {
            onTitleChange("Mode Lab")
            val state = viewModel.uiState.collectAsStateWithLifecycle().value.practice
            ModeDetailScreen(
                mode = GameMode.byId(modeId),
                practiceState = state,
                onUpdateQuestionTarget = viewModel::adjustQuestionGoal,
                onToggleOperation = viewModel::toggleOperation,
                onToggleNegatives = viewModel::toggleAllowNegatives,
                onToggleComboTimer = viewModel::toggleComboTimer,
                onStart = {
                    viewModel.startSession()
                    navController.navigate(AppDestination.Practice.route)
                }
            )
        } else {
            navController.popBackStack()
        }
    }
}

private fun NavGraphBuilder.addPracticeDestination(
    navController: NavHostController,
    viewModel: AppViewModel,
    onTitleChange: (String) -> Unit
) {
    composable(AppDestination.Practice.route) {
        onTitleChange("Play")
        val practice = viewModel.uiState.collectAsStateWithLifecycle().value.practice
        PracticeScreen(
            practiceState = practice,
            onAnswer = viewModel::submitAnswer,
            onSkip = viewModel::skipQuestion,
            onEnd = { viewModel.finishSession(PracticeSummary.EndReason.MANUAL_EXIT) },
            onAbandon = {
                viewModel.finishSession(PracticeSummary.EndReason.MANUAL_EXIT)
                navController.popBackStack()
            }
        )
    }
}

private fun NavGraphBuilder.addSummaryDestination(
    navController: NavHostController,
    viewModel: AppViewModel,
    onTitleChange: (String) -> Unit
) {
    composable(AppDestination.Summary.route) {
        onTitleChange("Session Summary")
        val appState = viewModel.uiState.collectAsStateWithLifecycle().value
        val practice = appState.practice
        val globalScore = appState.home.progress.globalScore
        SummaryScreen(
            globalScore = globalScore,
            summary = practice.sessionSummary,
            onPlayAgain = {
                val modeId = practice.settings?.mode?.id ?: GameMode.Classic.id
                viewModel.prepareMode(modeId)
                viewModel.startSession()
                navController.navigate(AppDestination.Practice.route) {
                    popUpTo(AppDestination.ModeDetail.route) { inclusive = false }
                }
            },
            onReturnHome = {
                viewModel.resetSession()
                navController.popBackStack(AppDestination.Home.route, false)
            }
        )
    }
}

private fun NavGraphBuilder.addProgressDestination(
    navController: NavHostController,
    viewModel: AppViewModel,
    onTitleChange: (String) -> Unit
) {
    composable(AppDestination.Progress.route) {
        onTitleChange("Progress")
        val state = viewModel.uiState.collectAsStateWithLifecycle().value.home
        ProgressScreen(
            state = state,
            onBack = { navController.popBackStack() }
        )
    }
}

