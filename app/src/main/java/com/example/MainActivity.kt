package com.example

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalDining
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.CardBorderGray
import com.example.ui.theme.MutedGrayText
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RepIndexTheme
import com.example.ui.theme.SurfaceVariantGray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.White.toArgb(),
                Color.White.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.White.toArgb(),
                Color.White.toArgb(),
            ),
        )
        setContent {
            RepIndexTheme {
                RepIndexApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepIndexApp(
    viewModel: WorkoutViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = uiState.selectedExerciseForSheet == null && uiState.selectedTab != AppTab.PLAN_MOVES) {
        viewModel.selectTab(AppTab.PLAN_MOVES)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TrackerFeedbackEvent.TimerCompleted -> {
                    triggerRestCompletedBeepAndVibration(context)
                }
                is TrackerFeedbackEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(context.getString(event.messageResId))
                }
            }
        }
    }

    val destinations = remember {
        listOf(
            NavDestination(
                tab = AppTab.PLAN_MOVES,
                labelResId = R.string.tab_plan_moves,
                selectedIcon = Icons.Filled.FitnessCenter,
                unselectedIcon = Icons.Outlined.FitnessCenter,
                testTag = "nav_tab_plan_moves",
            ),
            NavDestination(
                tab = AppTab.JARGON_DECODER,
                labelResId = R.string.tab_jargon_decoder,
                selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                testTag = "nav_tab_jargon_decoder",
            ),
            NavDestination(
                tab = AppTab.PROTEIN_FUEL,
                labelResId = R.string.tab_protein_fuel,
                selectedIcon = Icons.Filled.LocalDining,
                unselectedIcon = Icons.Outlined.LocalDining,
                testTag = "nav_tab_protein_fuel",
            ),
            NavDestination(
                tab = AppTab.LIVE_TRACKER,
                labelResId = R.string.tab_live_tracker,
                selectedIcon = Icons.Filled.CheckCircle,
                unselectedIcon = Icons.Outlined.CheckCircle,
                testTag = "nav_tab_live_tracker",
            ),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Box {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.top_bar_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureBlack,
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = PureWhite,
                            titleContentColor = PureBlack,
                        ),
                    )
                    HorizontalDivider(
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
                        color = CardBorderGray,
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    Box {
                        NavigationBar(
                            containerColor = PureWhite,
                            contentColor = PureBlack,
                            tonalElevation = 0.dp,
                        ) {
                            destinations.forEach { dest ->
                                val selected = uiState.selectedTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    modifier = Modifier.testTag(dest.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelResId),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelResId),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureBlack,
                                        selectedTextColor = PureBlack,
                                        unselectedIconColor = MutedGrayText,
                                        unselectedTextColor = MutedGrayText,
                                        indicatorColor = SurfaceVariantGray,
                                    ),
                                )
                            }
                        }
                        HorizontalDivider(
                            modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter),
                            color = CardBorderGray,
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = PureWhite,
                        contentColor = PureBlack,
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelResId),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelResId),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureBlack,
                                    selectedTextColor = PureBlack,
                                    unselectedIconColor = MutedGrayText,
                                    unselectedTextColor = MutedGrayText,
                                    indicatorColor = SurfaceVariantGray,
                                ),
                            )
                        }
                    }
                    VerticalDivider(color = CardBorderGray)
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.selectedTab) {
                        AppTab.PLAN_MOVES -> PlanAndMovesScreen(
                            onExerciseClick = viewModel::openExerciseSheet,
                        )
                        AppTab.JARGON_DECODER -> JargonDecoderScreen(
                            query = uiState.jargonQuery,
                            terms = uiState.filteredJargonTerms,
                            expandedIds = uiState.expandedJargonIds,
                            onQueryChange = viewModel::updateJargonQuery,
                            onToggleTerm = viewModel::toggleJargonExpanded,
                        )
                        AppTab.PROTEIN_FUEL -> ProteinAndFuelScreen(
                            uiState = uiState,
                            onSliderChange = viewModel::updateWeightFromSlider,
                            onWeightTextChange = viewModel::updateWeightFromText,
                            onWeightInputCommit = viewModel::commitWeightTextIfNeeded,
                            onFoodFilterSelect = viewModel::selectFoodFilter,
                            onToggleGrowthRule = viewModel::toggleGrowthRule,
                        )
                        AppTab.LIVE_TRACKER -> LiveTrackerScreen(
                            uiState = uiState,
                            onSelectTimerPreset = viewModel::selectTimerPreset,
                            onToggleTimerStartPause = viewModel::toggleTimerStartPause,
                            onResetTimer = viewModel::resetTimer,
                            onStartSixtySecondRest = viewModel::startSixtySecondRest,
                            onToggleSet = viewModel::toggleSetCompletion,
                            onResetSession = viewModel::resetSessionSets,
                            onFinishAndLogWorkout = viewModel::finishAndLogWorkout,
                            onToggleCalendarSlot = viewModel::toggleCalendarSlot,
                        )
                    }
                }
            }
        }
    }

    val selectedExercise = uiState.selectedExerciseForSheet
    if (selectedExercise != null) {
        ExerciseDetailBottomSheet(
            exercise = selectedExercise,
            onDismiss = viewModel::closeExerciseSheet,
        )
    }
}

private fun triggerRestCompletedBeepAndVibration(context: Context) {
    // Subtle audio beep
    runCatching {
        val toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
        Handler(Looper.getMainLooper()).postDelayed(
            { runCatching { toneGenerator.release() } },
            400L,
        )
    }

    // Haptic vibration
    runCatching {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 140, 80, 180), -1),
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(250L)
            }
        }
    }
}
