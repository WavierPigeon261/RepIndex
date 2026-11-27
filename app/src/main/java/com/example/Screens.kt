package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorderGray
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedGrayText
import com.example.ui.theme.OutlineGray
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceLow
import com.example.ui.theme.SurfaceVariantGray
import kotlin.math.roundToInt

// ============================================================================
// TAB 1: PLAN & MOVES
// ============================================================================

@Composable
fun PlanAndMovesScreen(
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                HeroSplitCard()
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                SectionHeaderRow(
                    title = stringResource(R.string.section_target_zones),
                    trailingText = "V-Taper Blueprint",
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                MonochromeCard {
                    WorkoutData.targetZones.forEachIndexed { index, zone ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PureBlack,
                                modifier = Modifier.size(24.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = zone.number.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = PureWhite,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = zone.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = zone.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CharcoalText,
                                )
                            }
                        }
                        if (index < WorkoutData.targetZones.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = CardBorderGray,
                            )
                        }
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                SectionHeaderRow(
                    title = stringResource(R.string.section_five_exercises),
                    trailingText = "15 Sets / Session",
                )
            }
        }

        items(WorkoutData.exercises, key = { it.id }) { exercise ->
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                ExerciseSummaryCard(
                    exercise = exercise,
                    onClick = { onExerciseClick(exercise) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroSplitCard() {
    MonochromeCard(cornerRadius = 20.dp) {
        MonochromeTagPill(text = "10-WEEK HOME PROGRAM", inverted = true)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.hero_title),
            style = MaterialTheme.typography.headlineMedium,
            color = PureBlack,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.hero_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = CharcoalText,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Mon-Sun Visual Split Pill Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WorkoutData.weeklySplit.forEach { day ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (day.isWorkoutDay) PureBlack else SurfaceLow,
                    border = if (day.isWorkoutDay) null else BorderStroke(1.dp, CardBorderGray),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = day.shortDay,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (day.isWorkoutDay) PureWhite else PureBlack,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (day.isWorkoutDay) "WORK" else "REST",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (day.isWorkoutDay) PureWhite.copy(alpha = 0.85f) else MutedGrayText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MonochromeTagPill(
                text = "MON / WED / FRI • ${stringResource(R.string.split_label_workout)}",
                inverted = true,
            )
            MonochromeTagPill(
                text = "TUE / THU / SAT / SUN • ${stringResource(R.string.split_label_rest)}",
                inverted = false,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SurfaceLow,
            border = BorderStroke(1.dp, CardBorderGray),
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = PureBlack,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.split_rest_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalText,
                )
            }
        }
    }
}

@Composable
private fun ExerciseSummaryCard(
    exercise: Exercise,
    onClick: () -> Unit,
) {
    MonochromeCard(
        modifier = Modifier.testTag("exercise_card_${exercise.id}"),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PureBlack,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "0${exercise.order}",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFamily,
                        color = PureWhite,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PureBlack,
                )
                Text(
                    text = exercise.targetMuscle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalText,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.tap_for_form_guide),
                tint = PureBlack,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MonochromeTagPill(text = exercise.repPrescription, inverted = true)
            MonochromeTagPill(text = stringResource(R.string.tap_for_form_guide), inverted = false)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.FitnessCenter,
                contentDescription = null,
                tint = CharcoalText,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Gear: ${exercise.homeGear}",
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalText,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Compact live animated preview directly on the card
        ExerciseFormDiagram(
            animationType = exercise.animationType,
            height = 128.dp,
            showPhaseHeader = true,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailBottomSheet(
    exercise: Exercise,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
        contentColor = PureBlack,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    MonochromeTagPill(text = "MOVE 0${exercise.order} • ${exercise.targetMuscle}", inverted = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureBlack,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = exercise.repPrescription,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = CharcoalText,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_exercise_sheet_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_close_sheet),
                        tint = PureBlack,
                    )
                }
            }

            Text(
                text = stringResource(R.string.sheet_form_demo),
                style = MaterialTheme.typography.labelLarge,
                color = PureBlack,
            )

            ExerciseFormDiagram(
                animationType = exercise.animationType,
                height = 240.dp,
                showPhaseHeader = true,
            )

            MonochromeCard(filledGray = true) {
                Text(
                    text = stringResource(R.string.sheet_home_gear),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureBlack,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = exercise.homeGear,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalText,
                )
            }

            MonochromeCard {
                Text(
                    text = stringResource(R.string.sheet_form_cues),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(10.dp))
                exercise.formCues.forEachIndexed { index, cue ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PureBlack,
                            modifier = Modifier.size(22.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = PureWhite,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = cue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureBlack,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            MonochromeCard(filledGray = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = PureBlack,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.sheet_mistakes_avoid),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                exercise.commonMistakes.forEach { mistake ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "×",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = PureBlack,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = mistake,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalText,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ============================================================================
// TAB 2: JARGON DECODER
// ============================================================================

@Composable
fun JargonDecoderScreen(
    query: String,
    terms: List<JargonTerm>,
    expandedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onToggleTerm: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .testTag("jargon_search_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.search_jargon_placeholder),
                    color = MutedGrayText,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = PureBlack,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_jargon_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = PureBlack,
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PureBlack,
                unfocusedBorderColor = OutlineGray,
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                cursorColor = PureBlack,
                focusedTextColor = PureBlack,
                unfocusedTextColor = PureBlack,
            ),
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (terms.isEmpty()) {
            Box(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                MonochromeCard(filledGray = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SearchOff,
                            contentDescription = null,
                            tint = PureBlack,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.jargon_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.jargon_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalText,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onQueryChange("") },
                            border = BorderStroke(1.dp, PureBlack),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureBlack),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("empty_clear_search_button"),
                        ) {
                            Text(stringResource(R.string.jargon_clear_button))
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(terms, key = { it.id }) { item ->
                    val isExpanded = item.id in expandedIds || query.isNotBlank()
                    MonochromeCard(
                        modifier = Modifier.testTag("jargon_card_${item.id}"),
                        onClick = { onToggleTerm(item.id) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                MonochromeTagPill(text = item.shortTag, inverted = false)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.term,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureBlack,
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = PureBlack,
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Text(
                                    text = item.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureBlack,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceLow,
                                    border = BorderStroke(1.dp, CardBorderGray),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.jargon_example_prefix),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PureBlack,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.example,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CharcoalText,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// TAB 3: PROTEIN & FUEL
// ============================================================================

@Composable
fun ProteinAndFuelScreen(
    uiState: RepIndexUiState,
    onSliderChange: (Float) -> Unit,
    onWeightTextChange: (String) -> Unit,
    onWeightInputCommit: () -> Unit,
    onFoodFilterSelect: (FoodFilter) -> Unit,
    onToggleGrowthRule: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Bodyweight Calculator Card
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                MonochromeCard(cornerRadius = 20.dp) {
                    Text(
                        text = stringResource(R.string.calc_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureBlack,
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.calc_weight_label),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = stringResource(R.string.calc_weight_range_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGrayText,
                            )
                        }
                        OutlinedTextField(
                            value = uiState.weightInputText,
                            onValueChange = onWeightTextChange,
                            modifier = Modifier
                                .width(104.dp)
                                .testTag("weight_text_input"),
                            singleLine = true,
                            suffix = {
                                Text(
                                    text = "kg",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                )
                            },
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    onWeightInputCommit()
                                    focusManager.clearFocus()
                                },
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PureBlack,
                                unfocusedBorderColor = OutlineGray,
                                cursorColor = PureBlack,
                            ),
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = uiState.bodyWeightKg,
                        onValueChange = onSliderChange,
                        valueRange = 35f..120f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weight_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = PureBlack,
                            activeTrackColor = PureBlack,
                            inactiveTrackColor = OutlineGray,
                        ),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Big Bold Monochrome Protein Output Banner
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureBlack,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = stringResource(R.string.calc_daily_protein_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite.copy(alpha = 0.78f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${uiState.dailyProteinGrams}g protein / day",
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = PureWhite,
                                modifier = Modifier.testTag("daily_protein_readout"),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${uiState.bodyWeightKg.roundToInt()} kg × 1.6g = ${uiState.dailyProteinGrams}g",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = PureWhite.copy(alpha = 0.72f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceLow,
                            border = BorderStroke(1.dp, CardBorderGray),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = stringResource(R.string.calc_per_meal_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGrayText,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${uiState.perMealProteinGrams}g / meal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = PureBlack,
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceLow,
                            border = BorderStroke(1.dp, CardBorderGray),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = stringResource(R.string.calc_surplus_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGrayText,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.calc_surplus_value),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = PureBlack,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Everyday Home Food Examples Card with All / Vegetarian / Eggetarian tabs
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                MonochromeCard {
                    Text(
                        text = stringResource(R.string.food_examples_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceLow)
                            .border(1.dp, CardBorderGray, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FoodFilterTab(
                            label = stringResource(R.string.food_filter_all),
                            selected = uiState.selectedFoodFilter == FoodFilter.ALL,
                            onClick = { onFoodFilterSelect(FoodFilter.ALL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("food_filter_all"),
                        )
                        FoodFilterTab(
                            label = stringResource(R.string.food_filter_veg),
                            selected = uiState.selectedFoodFilter == FoodFilter.VEGETARIAN,
                            onClick = { onFoodFilterSelect(FoodFilter.VEGETARIAN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("food_filter_vegetarian"),
                        )
                        FoodFilterTab(
                            label = stringResource(R.string.food_filter_egg),
                            selected = uiState.selectedFoodFilter == FoodFilter.EGGETARIAN,
                            onClick = { onFoodFilterSelect(FoodFilter.EGGETARIAN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("food_filter_eggetarian"),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    uiState.filteredFoods.forEachIndexed { index, food ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = food.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${food.serving} • ${food.note}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CharcoalText,
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PureBlack,
                            ) {
                                Text(
                                    text = "${food.proteinGrams}g",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                        if (index < uiState.filteredFoods.lastIndex) {
                            HorizontalDivider(color = CardBorderGray)
                        }
                    }
                }
            }
        }

        // 3 Non-Negotiable Growth Rules Checklist Card
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                MonochromeCard {
                    Text(
                        text = stringResource(R.string.growth_rules_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    WorkoutData.growthRules.forEachIndexed { index, rule ->
                        val checked = rule.id in uiState.checkedGrowthRules
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleGrowthRule(rule.id) }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .testTag("growth_rule_${rule.id}"),
                            verticalAlignment = Alignment.Top,
                        ) {
                            MonochromeCheckIndicator(checked = checked)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rule.number}. ${rule.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PureBlack,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = rule.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CharcoalText,
                                )
                            }
                        }
                        if (index < WorkoutData.growthRules.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = CardBorderGray,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun FoodFilterTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PureBlack else PureWhite.copy(alpha = 0f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) PureWhite else CharcoalText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}

// ============================================================================
// TAB 4: LIVE TRACKER & REST TIMER
// ============================================================================

@Composable
fun LiveTrackerScreen(
    uiState: RepIndexUiState,
    onSelectTimerPreset: (Int) -> Unit,
    onToggleTimerStartPause: () -> Unit,
    onResetTimer: () -> Unit,
    onStartSixtySecondRest: () -> Unit,
    onToggleSet: (String, Int) -> Unit,
    onResetSession: () -> Unit,
    onFinishAndLogWorkout: () -> Unit,
    onToggleCalendarSlot: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 1. Monochrome Rest Timer Card
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                RestTimerCard(
                    remainingSeconds = uiState.timerRemainingSeconds,
                    selectedPresetSeconds = uiState.timerTotalSeconds,
                    isRunning = uiState.isTimerRunning,
                    isFinishedAlert = uiState.timerFinishedAlert,
                    onSelectPreset = onSelectTimerPreset,
                    onToggleStartPause = onToggleTimerStartPause,
                    onReset = onResetTimer,
                )
            }
        }

        // 2. 10-Week Consistency Grid & Streak Card
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                TenWeekCalendarCard(
                    completedSlots = uiState.completedCalendarSlots,
                    currentStreak = uiState.currentStreak,
                    onToggleSlot = onToggleCalendarSlot,
                )
            }
        }

        // 3. 15-Set Session Checklist Header + Progress Bar
        item {
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                SessionChecklistHeaderCard(
                    completedCount = uiState.completedSetsCount,
                    onResetSession = onResetSession,
                    onFinishAndLog = onFinishAndLogWorkout,
                )
            }
        }

        // 4. Grouped Exercise Checklists (5 exercises × 3 sets = 15 sets)
        items(WorkoutData.exercises, key = { it.id }) { exercise ->
            Box(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                ExerciseSetChecklistCard(
                    exercise = exercise,
                    completedSets = uiState.completedSets,
                    onToggleSet = { setIndex -> onToggleSet(exercise.id, setIndex) },
                    onStartRest = onStartSixtySecondRest,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun RestTimerCard(
    remainingSeconds: Int,
    selectedPresetSeconds: Int,
    isRunning: Boolean,
    isFinishedAlert: Boolean,
    onSelectPreset: (Int) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formatted = "%02d:%02d".format(minutes, seconds)
    val presets = listOf(45 to "45s", 60 to "60s", 90 to "90s", 120 to "2m")

    MonochromeCard(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = PureBlack,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.timer_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (isFinishedAlert) {
                MonochromeTagPill(
                    text = stringResource(R.string.timer_done_badge),
                    inverted = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = if (isFinishedAlert) PureBlack else SurfaceLow,
            border = BorderStroke(1.dp, if (isFinishedAlert) PureBlack else CardBorderGray),
        ) {
            Text(
                text = formatted,
                style = MaterialTheme.typography.displayMedium,
                fontFamily = JetBrainsMonoFamily,
                color = if (isFinishedAlert) PureWhite else PureBlack,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .testTag("rest_timer_display"),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Presets Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { (presetSeconds, label) ->
                val isSelected = selectedPresetSeconds == presetSeconds
                Surface(
                    onClick = { onSelectPreset(presetSeconds) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("timer_preset_${presetSeconds}s"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) PureBlack else PureWhite,
                    border = BorderStroke(1.dp, if (isSelected) PureBlack else OutlineGray),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFamily,
                            color = if (isSelected) PureWhite else PureBlack,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onToggleStartPause,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("timer_start_pause_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PureBlack,
                    contentColor = PureWhite,
                ),
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(if (isRunning) R.string.timer_pause else R.string.timer_start),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("timer_reset_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PureBlack),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureBlack),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.timer_reset),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun TenWeekCalendarCard(
    completedSlots: Set<String>,
    currentStreak: Int,
    onToggleSlot: (Int, Int) -> Unit,
) {
    MonochromeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.calendar_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.calendar_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedGrayText,
                )
            }
            MonochromeTagPill(
                text = "${completedSlots.size}/30 • ${currentStreak}w/d streak".replace("w/d streak", "streak"),
                inverted = completedSlots.isNotEmpty(),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val dayLabels = listOf("M", "W", "F")
            for (week in 1..WorkoutData.TOTAL_WEEKS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "W$week",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText,
                        modifier = Modifier.width(30.dp),
                    )
                    for (session in 1..WorkoutData.SESSIONS_PER_WEEK) {
                        val key = WorkoutData.calendarSlotKey(week, session)
                        val done = key in completedSlots
                        Surface(
                            onClick = { onToggleSlot(week, session) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("calendar_slot_$key"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (done) PureBlack else SurfaceLow,
                            border = BorderStroke(1.dp, if (done) PureBlack else CardBorderGray),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (done) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Week $week ${dayLabels[session - 1]} completed",
                                        tint = PureWhite,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = dayLabels[session - 1],
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (done) PureWhite else PureBlack,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionChecklistHeaderCard(
    completedCount: Int,
    onResetSession: () -> Unit,
    onFinishAndLog: () -> Unit,
) {
    val progress by animateFloatAsState(
        targetValue = (completedCount / 15f).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "session_progress",
    )
    val percent = ((completedCount / 15f) * 100f).roundToInt()

    MonochromeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.checklist_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "$completedCount / 15 ($percent%)",
                style = MaterialTheme.typography.labelLarge,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = PureBlack,
                modifier = Modifier.testTag("session_progress_text"),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = PureBlack,
            trackColor = SurfaceVariantGray,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onFinishAndLog,
                modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = 48.dp)
                    .testTag("finish_log_workout_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PureBlack,
                    contentColor = PureWhite,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.checklist_finish_log),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            OutlinedButton(
                onClick = onResetSession,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("reset_session_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OutlineGray),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureBlack),
            ) {
                Text(
                    text = stringResource(R.string.checklist_reset_session),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ExerciseSetChecklistCard(
    exercise: Exercise,
    completedSets: Set<String>,
    onToggleSet: (Int) -> Unit,
    onStartRest: () -> Unit,
) {
    val completedForExercise = (1..exercise.setsCount).count { setNum ->
        WorkoutData.setKey(exercise.id, setNum) in completedSets
    }

    MonochromeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PureBlack,
                )
                Text(
                    text = "${exercise.targetMuscle} • ${exercise.shortRepBadge}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalText,
                )
            }
            MonochromeTagPill(
                text = "$completedForExercise/${exercise.setsCount}",
                inverted = completedForExercise == exercise.setsCount,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (setIndex in 1..exercise.setsCount) {
                val key = WorkoutData.setKey(exercise.id, setIndex)
                val isDone = key in completedSets
                Surface(
                    onClick = { onToggleSet(setIndex) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("set_checkbox_$key"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDone) PureBlack else SurfaceLow,
                    border = BorderStroke(1.dp, if (isDone) PureBlack else CardBorderGray),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Set $setIndex completed",
                                    tint = PureWhite,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "Set $setIndex",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isDone) PureWhite else PureBlack,
                            )
                        }
                        Text(
                            text = exercise.shortRepBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = if (isDone) PureWhite.copy(alpha = 0.85f) else MutedGrayText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (completedForExercise in 1 until exercise.setsCount) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onStartRest,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("start_60s_rest_${exercise.id}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PureBlack),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureBlack),
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.checklist_start_60s_rest),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun MonochromeCheckIndicator(checked: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (checked) PureBlack else PureWhite,
        border = BorderStroke(1.5.dp, if (checked) PureBlack else OutlineGray),
        modifier = Modifier.size(24.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Checked",
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
