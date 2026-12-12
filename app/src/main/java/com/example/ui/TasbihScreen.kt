package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DhikrCatalog
import com.example.ui.components.CustomDhikrDialog
import com.example.ui.components.HeartVesselCanvas
import com.example.ui.components.LiquidAmbientBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.LiquidIconButton
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.theme.Amber400
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalLiquidPalette
import com.example.ui.theme.Slate400

@Composable
fun TasbihScreen(
    uiState: TasbihUiState,
    isDarkTheme: Boolean,
    onTapHeart: () -> Unit,
    onUndo: () -> Unit,
    onResetCurrentCount: () -> Unit,
    onResetToday: () -> Unit,
    onSelectDhikr: (Int) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onToggleTheme: () -> Unit,
    onUpdateCustomDhikr: (String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomDialog by remember { mutableStateOf(false) }
    var showResetRoundDialog by remember { mutableStateOf(false) }
    var showResetDayDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LiquidAmbientBackground()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWideLayout = maxWidth >= 640.dp
            val compactVertical = maxHeight < 700.dp

            if (isWideLayout) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 980.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    TopHeaderBar(
                        soundEnabled = uiState.soundEnabled,
                        vibrationEnabled = uiState.vibrationEnabled,
                        isDarkTheme = isDarkTheme,
                        onToggleSound = onToggleSound,
                        onToggleVibration = onToggleVibration,
                        onToggleTheme = onToggleTheme,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            DhikrSelectorCard(
                                uiState = uiState,
                                onSelectDhikr = onSelectDhikr,
                                onSelectTarget = onSelectTarget,
                                onEditCustom = { showCustomDialog = true },
                            )

                            ActionControlsRow(
                                canUndo = uiState.currentCount > 0,
                                canResetRound = uiState.currentCount > 0,
                                canResetDay = uiState.totalToday > 0 || uiState.rounds > 0,
                                onUndo = onUndo,
                                onResetRound = { showResetRoundDialog = true },
                                onResetDay = { showResetDayDialog = true },
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            StatsPillsRow(
                                rounds = uiState.rounds,
                                totalToday = uiState.totalToday,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            HeartCounterSection(
                                uiState = uiState,
                                heartMaxSize = 270.dp,
                                onTapHeart = onTapHeart,
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    TopHeaderBar(
                        soundEnabled = uiState.soundEnabled,
                        vibrationEnabled = uiState.vibrationEnabled,
                        isDarkTheme = isDarkTheme,
                        onToggleSound = onToggleSound,
                        onToggleVibration = onToggleVibration,
                        onToggleTheme = onToggleTheme,
                    )

                    Spacer(modifier = Modifier.height(if (compactVertical) 8.dp else 12.dp))

                    DhikrSelectorCard(
                        uiState = uiState,
                        onSelectDhikr = onSelectDhikr,
                        onSelectTarget = onSelectTarget,
                        onEditCustom = { showCustomDialog = true },
                    )

                    Spacer(modifier = Modifier.height(if (compactVertical) 10.dp else 14.dp))

                    StatsPillsRow(
                        rounds = uiState.rounds,
                        totalToday = uiState.totalToday,
                    )

                    Spacer(modifier = Modifier.height(if (compactVertical) 6.dp else 10.dp))

                    HeartCounterSection(
                        uiState = uiState,
                        heartMaxSize = if (compactVertical) 216.dp else 256.dp,
                        onTapHeart = onTapHeart,
                    )

                    Spacer(modifier = Modifier.height(if (compactVertical) 10.dp else 16.dp))

                    ActionControlsRow(
                        canUndo = uiState.currentCount > 0,
                        canResetRound = uiState.currentCount > 0,
                        canResetDay = uiState.totalToday > 0 || uiState.rounds > 0,
                        onUndo = onUndo,
                        onResetRound = { showResetRoundDialog = true },
                        onResetDay = { showResetDayDialog = true },
                    )
                }
            }
        }
    }

    if (showCustomDialog) {
        CustomDhikrDialog(
            initialArabic = uiState.customArabic,
            initialTranslit = uiState.customTranslit,
            initialMeaning = uiState.customMeaning,
            onDismiss = { showCustomDialog = false },
            onSave = { arabic, translit, meaning ->
                onUpdateCustomDhikr(arabic, translit, meaning)
                showCustomDialog = false
            },
        )
    }

    if (showResetRoundDialog) {
        ResetConfirmDialog(
            title = stringResource(R.string.reset_confirm_title),
            message = stringResource(R.string.reset_confirm_message),
            onDismiss = { showResetRoundDialog = false },
            onConfirm = {
                onResetCurrentCount()
                showResetRoundDialog = false
            },
        )
    }

    if (showResetDayDialog) {
        ResetConfirmDialog(
            title = stringResource(R.string.reset_today_confirm_title),
            message = stringResource(R.string.reset_today_confirm_message),
            onDismiss = { showResetDayDialog = false },
            onConfirm = {
                onResetToday()
                showResetDayDialog = false
            },
        )
    }
}

@Composable
private fun TopHeaderBar(
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    isDarkTheme: Boolean,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val palette = LocalLiquidPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LiquidGlassPill(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(42.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = stringResource(R.string.cd_app_emblem),
                        tint = palette.accentEmerald,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedText,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiquidIconButton(
                onClick = onToggleSound,
                testTag = "sound_toggle_button",
            ) {
                Icon(
                    imageVector = if (soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = stringResource(R.string.cd_toggle_sound),
                    tint = if (soundEnabled) MaterialTheme.colorScheme.onSurface else Slate400,
                    modifier = Modifier.size(20.dp),
                )
            }

            LiquidIconButton(
                onClick = onToggleVibration,
                testTag = "vibration_toggle_button",
            ) {
                Icon(
                    imageVector = if (vibrationEnabled) {
                        Icons.Outlined.Vibration
                    } else {
                        Icons.Rounded.Smartphone
                    },
                    contentDescription = stringResource(R.string.cd_toggle_vibration),
                    tint = if (vibrationEnabled) palette.accentEmerald else Slate400,
                    modifier = Modifier.size(20.dp),
                )
            }

            LiquidIconButton(
                onClick = onToggleTheme,
                testTag = "theme_toggle_button",
            ) {
                Icon(
                    imageVector = if (isDarkTheme) {
                        Icons.Outlined.LightMode
                    } else {
                        Icons.Outlined.DarkMode
                    },
                    contentDescription = stringResource(R.string.cd_toggle_theme),
                    tint = if (isDarkTheme) Amber400 else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun DhikrSelectorCard(
    uiState: TasbihUiState,
    onSelectDhikr: (Int) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onEditCustom: () -> Unit,
) {
    val palette = LocalLiquidPalette.current
    val active = uiState.activeDhikr
    var dhikrMenuExpanded by remember { mutableStateOf(false) }
    var targetMenuExpanded by remember { mutableStateOf(false) }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top label + Target picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.select_dhikr_label).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mutedText,
                )

                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.innerGlassSurface)
                            .border(1.dp, palette.innerGlassBorder, RoundedCornerShape(12.dp))
                            .clickable { targetMenuExpanded = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("target_dropdown_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.target_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedText,
                        )
                        Text(
                            text = if (uiState.target == 0) {
                                stringResource(R.string.target_open)
                            } else {
                                uiState.target.toString()
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = palette.mutedText,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    DropdownMenu(
                        expanded = targetMenuExpanded,
                        onDismissRequest = { targetMenuExpanded = false },
                    ) {
                        DhikrCatalog.targetOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (option == 0) {
                                            stringResource(R.string.target_open)
                                        } else {
                                            option.toString()
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                },
                                onClick = {
                                    onSelectTarget(option)
                                    targetMenuExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            // Preset selector row
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.innerGlassSurface)
                        .border(1.dp, palette.innerGlassBorder, RoundedCornerShape(16.dp))
                        .clickable { dhikrMenuExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("dhikr_dropdown_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = active.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = palette.mutedText,
                        modifier = Modifier.size(20.dp),
                    )
                }

                DropdownMenu(
                    expanded = dhikrMenuExpanded,
                    onDismissRequest = { dhikrMenuExpanded = false },
                ) {
                    DhikrCatalog.presets.forEach { preset ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            },
                            onClick = {
                                onSelectDhikr(preset.id)
                                dhikrMenuExpanded = false
                            },
                        )
                    }
                }
            }

            // Current Dhikr Inner Display Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.innerGlassSurface)
                    .border(1.dp, palette.innerGlassBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AnimatedContent(
                        targetState = active.arabic,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "dhikr_arabic_anim",
                    ) { arabicText ->
                        Text(
                            text = arabicText,
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                lineHeight = 40.sp,
                                textDirection = TextDirection.Rtl,
                            ),
                            color = palette.arabicText,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = active.transliteration,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = active.meaning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedText,
                        textAlign = TextAlign.Center,
                    )

                    if (active.isCustom) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accentEmerald.copy(alpha = 0.14f))
                                .clickable(onClick = onEditCustom)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("edit_custom_dhikr_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = palette.accentEmerald,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.edit_custom_button),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentEmerald,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsPillsRow(
    rounds: Int,
    totalToday: Int,
) {
    val palette = LocalLiquidPalette.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LiquidGlassPill {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.rounds_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedText,
                )
                Text(
                    text = rounds.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    color = palette.accentEmerald,
                    modifier = Modifier.testTag("rounds_value"),
                )
            }
        }

        LiquidGlassPill {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.total_today_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedText,
                )
                Text(
                    text = totalToday.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("total_today_value"),
                )
            }
        }
    }
}

@Composable
private fun HeartCounterSection(
    uiState: TasbihUiState,
    heartMaxSize: androidx.compose.ui.unit.Dp,
    onTapHeart: () -> Unit,
) {
    val palette = LocalLiquidPalette.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HeartVesselCanvas(
            waterProgress = uiState.waterProgress,
            isRoundComplete = uiState.isRoundComplete,
            tapBurstId = uiState.tapBurstId,
            onTap = onTapHeart,
            modifier = Modifier.height(heartMaxSize),
        )

        // Crisp Liquid Glass Counter Pill below the vessel apex
        LiquidGlassPill(
            modifier = Modifier.testTag("counter_readout"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = uiState.currentCount.toString(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (uiState.isRoundComplete) {
                        palette.accentEmerald
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                if (uiState.target > 0) {
                    Text(
                        text = "/ ${uiState.target}",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = palette.mutedText,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
            }
        }

        Text(
            text = if (uiState.isRoundComplete) {
                stringResource(R.string.heart_purified_hint)
            } else {
                stringResource(R.string.tap_heart_hint)
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (uiState.isRoundComplete) palette.accentEmerald else palette.mutedText,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ActionControlsRow(
    canUndo: Boolean,
    canResetRound: Boolean,
    canResetDay: Boolean,
    onUndo: () -> Unit,
    onResetRound: () -> Unit,
    onResetDay: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GlassActionButton(
            label = stringResource(R.string.undo_button),
            icon = Icons.AutoMirrored.Rounded.Undo,
            enabled = canUndo,
            onClick = onUndo,
            testTag = "undo_button",
            modifier = Modifier.weight(1f),
        )
        GlassActionButton(
            label = stringResource(R.string.reset_round_button),
            icon = Icons.Rounded.Refresh,
            enabled = canResetRound,
            onClick = onResetRound,
            testTag = "reset_round_button",
            modifier = Modifier.weight(1f),
        )
        GlassActionButton(
            label = stringResource(R.string.reset_today_button),
            icon = Icons.Rounded.RestartAlt,
            enabled = canResetDay,
            onClick = onResetDay,
            testTag = "reset_day_button",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun GlassActionButton(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidPalette.current
    val shape = RoundedCornerShape(18.dp)
    val contentAlpha = if (enabled) 1f else 0.42f

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = palette.pillSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(palette.pillBorder, palette.glassBorderBottom),
            ),
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
