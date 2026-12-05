/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.metrolist.shared.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album_art
import com.metrolist.shared.generated.resources.eyes_free_brightness_level
import com.metrolist.shared.generated.resources.eyes_free_burn_in_protection
import com.metrolist.shared.generated.resources.eyes_free_burn_in_protection_desc
import com.metrolist.shared.generated.resources.eyes_free_dim_off
import com.metrolist.shared.generated.resources.eyes_free_dim_on
import com.metrolist.shared.generated.resources.eyes_free_double_tap_action
import com.metrolist.shared.generated.resources.eyes_free_exit
import com.metrolist.shared.generated.resources.eyes_free_exiting
import com.metrolist.shared.generated.resources.eyes_free_haptic_feedback
import com.metrolist.shared.generated.resources.eyes_free_haptic_feedback_desc
import com.metrolist.shared.generated.resources.eyes_free_hint_dim
import com.metrolist.shared.generated.resources.eyes_free_hint_double_tap
import com.metrolist.shared.generated.resources.eyes_free_hint_like
import com.metrolist.shared.generated.resources.eyes_free_hint_play_pause
import com.metrolist.shared.generated.resources.eyes_free_hint_seek_forward
import com.metrolist.shared.generated.resources.eyes_free_hint_skip
import com.metrolist.shared.generated.resources.eyes_free_hint_swipe_skip
import com.metrolist.shared.generated.resources.eyes_free_hint_swipe_volume
import com.metrolist.shared.generated.resources.eyes_free_hint_tap
import com.metrolist.shared.generated.resources.eyes_free_hint_volume
import com.metrolist.shared.generated.resources.eyes_free_hold_to_exit
import com.metrolist.shared.generated.resources.eyes_free_keep_screen_on
import com.metrolist.shared.generated.resources.eyes_free_liked
import com.metrolist.shared.generated.resources.eyes_free_next
import com.metrolist.shared.generated.resources.eyes_free_night_dim
import com.metrolist.shared.generated.resources.eyes_free_night_dim_desc
import com.metrolist.shared.generated.resources.eyes_free_options_button
import com.metrolist.shared.generated.resources.eyes_free_options_title
import com.metrolist.shared.generated.resources.eyes_free_paused
import com.metrolist.shared.generated.resources.eyes_free_playing
import com.metrolist.shared.generated.resources.eyes_free_previous
import com.metrolist.shared.generated.resources.eyes_free_seek_plus_10
import com.metrolist.shared.generated.resources.eyes_free_unliked
import com.metrolist.shared.generated.resources.eyes_free_volume_percent
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.ui.components.BlurredArtworkBackground
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.sliders.PlaybackProgressSlider
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.utils.toPolygonShape
import com.metrolist.shared.utils.formatDuration
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt

private const val HOLD_ACTIVATION_DELAY_MS = 350L
private const val HOLD_EXIT_DURATION_MS = 2_650L
private const val DOUBLE_TAP_WINDOW_MS = 260L
private const val HUD_AUTO_HIDE_MS = 1_150L
private const val VOLUME_HUD_AUTO_HIDE_MS = 950L
private const val SEEK_FORWARD_STEP_MS = 10_000L

private enum class DragAxis {
    NONE,
    HORIZONTAL,
    VERTICAL,
}

private enum class EyesFreeDoubleTapAction {
    LIKE,
    NIGHT_DIM,
    SEEK_FORWARD,
}

private data class EyesFreeActionHud(
    val id: Int,
    val icon: ImageVector,
    val label: String,
    val isLikeHighlight: Boolean = false,
    val showRipple: Boolean = false,
    val showFloatingHearts: Boolean = false,
    val showUnlikingHearts: Boolean = false,
    val slideDirection: Int = 0,
)

@Composable
internal fun EyesFreePlayerContent(
    canControlPlayback: Boolean,
    backHandlerEnabled: Boolean,
    currentSong: PlayerViewModel.SongUiModel?,
    isPlaying: Boolean,
    duration: Long,
    isLiked: Boolean,
    uiState: PlayerViewModel.PlayerUiState,
    onToggleLike: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val platform = LocalPlayerPlatform.current
    val playerSession = LocalPlayerSession.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val viewConfiguration = LocalViewConfiguration.current
    val coroutineScope = rememberCoroutineScope()

    var keepScreenOn by remember { mutableStateOf(true) }
    var burnInProtection by remember { mutableStateOf(true) }
    var hapticsEnabled by remember { mutableStateOf(true) }
    var nightDimEnabled by remember { mutableStateOf(false) }
    var dimBrightness by remember { mutableFloatStateOf(0.14f) }
    var doubleTapAction by remember { mutableStateOf(EyesFreeDoubleTapAction.LIKE) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    var showInitialHints by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(3_200L)
        showInitialHints = false
    }

    fun performHaptic(type: HapticFeedbackType) {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(type)
        }
    }

    platform.KeepScreenOnEffect(enabled = keepScreenOn)
    platform.WindowBrightnessEffect(brightnessFraction = if (nightDimEnabled) dimBrightness else null)

    NavigationBackHandler(enabled = backHandlerEnabled) {
        if (showOptionsSheet) {
            showOptionsSheet = false
        } else {
            onExit()
        }
    }

    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestIsLiked by rememberUpdatedState(isLiked)
    val latestCanControl by rememberUpdatedState(canControlPlayback)
    val latestUiState by rememberUpdatedState(uiState)
    val latestDuration by rememberUpdatedState(duration)
    val latestDoubleTapAction by rememberUpdatedState(doubleTapAction)
    val latestNightDim by rememberUpdatedState(nightDimEnabled)
    val latestOnToggleLike by rememberUpdatedState(onToggleLike)
    val latestOnExit by rememberUpdatedState(onExit)

    var positionMs by remember(currentSong?.id) {
        mutableStateOf(playerSession?.currentPositionMs()?.coerceAtLeast(0L) ?: 0L)
    }
    LaunchedEffect(currentSong?.id, isPlaying, playerSession) {
        while (true) {
            positionMs = playerSession?.currentPositionMs()?.coerceAtLeast(0L) ?: 0L
            delay(if (isPlaying) 250L else 600L)
        }
    }

    var burnInStep by remember { mutableIntStateOf(0) }
    LaunchedEffect(burnInProtection) {
        if (!burnInProtection) {
            burnInStep = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(30_000L)
            burnInStep = (burnInStep + 1) % 8
        }
    }
    val burnInShiftPx = with(density) { 5.dp.roundToPx() }
    val targetBurnInOffset =
        if (!burnInProtection) {
            IntOffset.Zero
        } else {
            when (burnInStep) {
                1 -> IntOffset(burnInShiftPx, 0)
                2 -> IntOffset(burnInShiftPx, burnInShiftPx)
                3 -> IntOffset(0, burnInShiftPx)
                4 -> IntOffset(-burnInShiftPx, burnInShiftPx)
                5 -> IntOffset(-burnInShiftPx, 0)
                6 -> IntOffset(-burnInShiftPx, -burnInShiftPx)
                7 -> IntOffset(0, -burnInShiftPx)
                else -> IntOffset.Zero
            }
        }
    val burnInOffset by animateIntOffsetAsState(
        targetValue = targetBurnInOffset,
        animationSpec = tween(durationMillis = 1_800),
        label = "EyesFreeBurnInOffset",
    )

    var previousSongId by remember { mutableStateOf(currentSong?.id) }
    LaunchedEffect(currentSong?.id) {
        val newId = currentSong?.id
        if (newId != null && previousSongId != null && newId != previousSongId) {
            performHaptic(HapticFeedbackType.TextHandleMove)
        }
        previousSongId = newId
    }

    var actionHud by remember { mutableStateOf<EyesFreeActionHud?>(null) }
    var hudGeneration by remember { mutableIntStateOf(0) }
    LaunchedEffect(hudGeneration) {
        if (hudGeneration > 0) {
            delay(HUD_AUTO_HIDE_MS)
            actionHud = null
        }
    }

    var volumeHudVisible by remember { mutableStateOf(false) }
    var isAdjustingVolume by remember { mutableStateOf(false) }
    var volumeFraction by remember { mutableFloatStateOf(platform.getMediaVolumeFraction() ?: 0.5f) }
    var volumeHudGeneration by remember { mutableIntStateOf(0) }
    LaunchedEffect(volumeHudGeneration, isAdjustingVolume) {
        if (volumeHudVisible && !isAdjustingVolume) {
            delay(VOLUME_HUD_AUTO_HIDE_MS)
            volumeHudVisible = false
        }
    }

    var holdExitProgress by remember { mutableFloatStateOf(0f) }
    var isHoldingToExit by remember { mutableStateOf(false) }

    val skipThresholdPx = with(density) { 72.dp.toPx() }
    val volumeFullSwipePx = with(density) { 260.dp.toPx() }

    fun showActionHud(
        icon: ImageVector,
        label: String,
        isLikeHighlight: Boolean = false,
        showRipple: Boolean = false,
        showFloatingHearts: Boolean = false,
        showUnlikingHearts: Boolean = false,
        slideDirection: Int = 0,
    ) {
        hudGeneration++
        actionHud =
            EyesFreeActionHud(
                id = hudGeneration,
                icon = icon,
                label = label,
                isLikeHighlight = isLikeHighlight,
                showRipple = showRipple,
                showFloatingHearts = showFloatingHearts,
                showUnlikingHearts = showUnlikingHearts,
                slideDirection = slideDirection,
            )
        volumeHudVisible = false
    }

    fun triggerPlayPause() {
        if (!latestCanControl) return
        val willPlay = !latestIsPlaying
        playerSession?.togglePlayPause()
        performHaptic(HapticFeedbackType.TextHandleMove)
        coroutineScope.launch {
            val label = getString(if (willPlay) Res.string.eyes_free_playing else Res.string.eyes_free_paused)
            showActionHud(
                icon = if (willPlay) MetrolistIcons.Rounded.PlayArrow else MetrolistIcons.Rounded.Pause,
                label = label,
                showRipple = true,
            )
        }
    }

    fun triggerSkipNext() {
        if (!latestCanControl) return
        val nextTitle = latestUiState.queueItems.getOrNull(latestUiState.currentQueueIndex + 1)?.title
        playerSession?.skipToNext()
        performHaptic(HapticFeedbackType.LongPress)
        coroutineScope.launch {
            val label =
                if (!nextTitle.isNullOrBlank()) {
                    getString(Res.string.eyes_free_next, nextTitle)
                } else {
                    getString(Res.string.next)
                }
            showActionHud(icon = MetrolistIcons.Rounded.SkipNext, label = label, slideDirection = 1)
        }
    }

    fun triggerSkipPrevious() {
        if (!latestCanControl) return
        val prevTitle = latestUiState.queueItems.getOrNull(latestUiState.currentQueueIndex - 1)?.title
        playerSession?.skipToPrevious()
        performHaptic(HapticFeedbackType.LongPress)
        coroutineScope.launch {
            val label =
                if (!prevTitle.isNullOrBlank()) {
                    getString(Res.string.eyes_free_previous, prevTitle)
                } else {
                    getString(Res.string.previous)
                }
            showActionHud(icon = MetrolistIcons.Rounded.SkipPrevious, label = label, slideDirection = -1)
        }
    }

    fun triggerDoubleTapAction() {
        performHaptic(HapticFeedbackType.LongPress)
        when (latestDoubleTapAction) {
            EyesFreeDoubleTapAction.LIKE -> {
                val willLike = !latestIsLiked
                latestOnToggleLike()
                coroutineScope.launch {
                    val label = getString(if (willLike) Res.string.eyes_free_liked else Res.string.eyes_free_unliked)
                    if (willLike) {
                        showActionHud(
                            icon = MetrolistIcons.Default.Favorite,
                            label = label,
                            isLikeHighlight = true,
                            showFloatingHearts = true,
                        )
                    } else {
                        showActionHud(
                            icon = MetrolistIcons.Outlined.FavoriteBorder,
                            label = label,
                            isLikeHighlight = false,
                            showUnlikingHearts = true,
                        )
                    }
                }
            }
            EyesFreeDoubleTapAction.NIGHT_DIM -> {
                val nextDim = !latestNightDim
                nightDimEnabled = nextDim
                coroutineScope.launch {
                    val label = getString(if (nextDim) Res.string.eyes_free_dim_on else Res.string.eyes_free_dim_off)
                    showActionHud(
                        icon = if (nextDim) MetrolistIcons.Outlined.DarkMode else MetrolistIcons.Outlined.LightMode,
                        label = label,
                    )
                }
            }
            EyesFreeDoubleTapAction.SEEK_FORWARD -> {
                if (!latestCanControl) return
                val current = playerSession?.currentPositionMs()?.coerceAtLeast(0L) ?: positionMs
                val maxPos = latestDuration.coerceAtLeast(current + SEEK_FORWARD_STEP_MS)
                val target = (current + SEEK_FORWARD_STEP_MS).coerceAtMost(maxPos)
                playerSession?.seekTo(target)
                positionMs = target
                coroutineScope.launch {
                    val label = getString(Res.string.eyes_free_seek_plus_10)
                    showActionHud(icon = MetrolistIcons.Outlined.FastForward, label = label)
                }
            }
        }
    }

    var pendingSingleTapJob by remember { mutableStateOf<Job?>(null) }

    val playPauseActionLabel = stringResource(if (isPlaying) Res.string.pause else Res.string.play)
    val nextActionLabel = stringResource(Res.string.next)
    val previousActionLabel = stringResource(Res.string.previous)
    val likeActionLabel = stringResource(Res.string.eyes_free_hint_like)
    val exitActionLabel = stringResource(Res.string.eyes_free_exit)

    val ambientTransition = rememberInfiniteTransition(label = "EyesFreeAmbient")
    val ambientGlowAlpha by ambientTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.28f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 3_200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "EyesFreeGlowAlpha",
    )

    val artworkScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.90f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "EyesFreeArtworkScale",
    )
    val artworkAlpha by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.72f,
        animationSpec = tween(durationMillis = 220),
        label = "EyesFreeArtworkAlpha",
    )
    val holdStageScale by animateFloatAsState(
        targetValue = if (isHoldingToExit) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "EyesFreeHoldStageScale",
    )
    val centerContentAlpha by animateFloatAsState(
        targetValue =
            when {
                actionHud != null || volumeHudVisible -> 0.22f
                isHoldingToExit -> 0.45f
                else -> 1f
            },
        animationSpec = tween(durationMillis = 180),
        label = "EyesFreeCenterAlpha",
    )
    val controlsVisible = !isPlaying || showInitialHints || showOptionsSheet

    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()
    val tintColor = MaterialTheme.colorScheme.primaryContainer
    val trackStrokeWidthPx = with(density) { 4.dp.toPx() }
    val waveStroke = remember(trackStrokeWidthPx) { Stroke(width = trackStrokeWidthPx, cap = StrokeCap.Round) }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color.Black)
                .semantics {
                    customActions =
                        listOf(
                            CustomAccessibilityAction(playPauseActionLabel) {
                                triggerPlayPause()
                                true
                            },
                            CustomAccessibilityAction(nextActionLabel) {
                                triggerSkipNext()
                                true
                            },
                            CustomAccessibilityAction(previousActionLabel) {
                                triggerSkipPrevious()
                                true
                            },
                            CustomAccessibilityAction(likeActionLabel) {
                                onToggleLike()
                                true
                            },
                            CustomAccessibilityAction(exitActionLabel) {
                                latestOnExit()
                                true
                            },
                        )
                }
                .pointerInput(skipThresholdPx, volumeFullSwipePx) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var dragAxis = DragAxis.NONE
                        var totalDx = 0f
                        var totalDy = 0f
                        var startVolume = platform.getMediaVolumeFraction() ?: volumeFraction
                        var lastVolumeStep = (startVolume * 10f).roundToInt()
                        var holdTriggeredExit = false
                        var holdStartedVisual = false

                        val holdJob =
                            coroutineScope.launch {
                                delay(HOLD_ACTIVATION_DELAY_MS)
                                holdStartedVisual = true
                                isHoldingToExit = true
                                val steps = 50
                                val stepDelay = HOLD_EXIT_DURATION_MS / steps
                                for (step in 1..steps) {
                                    delay(stepDelay)
                                    holdExitProgress = step.toFloat() / steps
                                }
                                holdTriggeredExit = true
                                isHoldingToExit = false
                                holdExitProgress = 0f
                                performHaptic(HapticFeedbackType.LongPress)
                                latestOnExit()
                            }

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                holdJob.cancel()
                                isHoldingToExit = false
                                holdExitProgress = 0f
                                if (isAdjustingVolume) {
                                    isAdjustingVolume = false
                                    volumeHudGeneration++
                                }

                                if (holdTriggeredExit) break

                                when (dragAxis) {
                                    DragAxis.HORIZONTAL -> {
                                        if (totalDx <= -skipThresholdPx) {
                                            triggerSkipNext()
                                        } else if (totalDx >= skipThresholdPx) {
                                            triggerSkipPrevious()
                                        }
                                    }
                                    DragAxis.VERTICAL -> Unit
                                    DragAxis.NONE -> {
                                        if (!holdStartedVisual) {
                                            val activeTapJob = pendingSingleTapJob
                                            if (activeTapJob != null && activeTapJob.isActive) {
                                                activeTapJob.cancel()
                                                pendingSingleTapJob = null
                                                triggerDoubleTapAction()
                                            } else {
                                                pendingSingleTapJob =
                                                    coroutineScope.launch {
                                                        delay(DOUBLE_TAP_WINDOW_MS)
                                                        pendingSingleTapJob = null
                                                        triggerPlayPause()
                                                    }
                                            }
                                        }
                                    }
                                }
                                break
                            }

                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y

                            if (dragAxis == DragAxis.NONE && (abs(totalDx) > touchSlop || abs(totalDy) > touchSlop)) {
                                holdJob.cancel()
                                isHoldingToExit = false
                                holdExitProgress = 0f
                                dragAxis =
                                    if (abs(totalDx) >= abs(totalDy)) {
                                        DragAxis.HORIZONTAL
                                    } else {
                                        startVolume = platform.getMediaVolumeFraction() ?: volumeFraction
                                        lastVolumeStep = (startVolume * 10f).roundToInt()
                                        isAdjustingVolume = true
                                        volumeHudVisible = true
                                        DragAxis.VERTICAL
                                    }
                            }

                            if (dragAxis == DragAxis.VERTICAL) {
                                change.consume()
                                val target = (startVolume - (totalDy / volumeFullSwipePx)).coerceIn(0f, 1f)
                                val applied = platform.setMediaVolumeFraction(target) ?: target
                                val step = (applied * 10f).roundToInt()
                                if (step != lastVolumeStep) {
                                    lastVolumeStep = step
                                    performHaptic(HapticFeedbackType.TextHandleMove)
                                }
                                volumeFraction = applied
                            } else if (dragAxis == DragAxis.HORIZONTAL) {
                                change.consume()
                            }
                        }
                    }
                },
    ) {
        BlurredArtworkBackground(
            url = currentSong?.displayThumbnail,
            blurRadiusPx = 120f,
            crossfade = true,
            modifier = Modifier.fillMaxSize().alpha(0.55f),
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    tintColor.copy(alpha = if (isPlaying) ambientGlowAlpha else 0.14f),
                                    Color.Black.copy(alpha = 0.80f),
                                    Color.Black.copy(alpha = 0.96f),
                                ),
                        ),
                    ),
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .offset { burnInOffset }
                    .padding(systemBarsPadding)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top hold-to-exit ring pill (visible only while holding)
            Box(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                HoldToExitPill(
                    visible = isHoldingToExit,
                    progress = holdExitProgress,
                )
            }

            // Center track info + non-interactive expressive wavy progress
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .graphicsLayer {
                            scaleX = holdStageScale
                            scaleY = holdStageScale
                            alpha = centerContentAlpha
                        },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedContent(
                    targetState = currentSong,
                    contentKey = { it?.id },
                    transitionSpec = {
                        (fadeIn(tween(260)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260)))
                            .togetherWith(fadeOut(tween(180)))
                    },
                    label = "EyesFreeTrackTransition",
                ) { song ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val artworkShape = RoundedCornerShape(28.dp)
                        AsyncImage(
                            url = song?.displayThumbnail,
                            contentDescription = stringResource(Res.string.album_art),
                            contentScale = ContentScale.Crop,
                            modifier =
                                Modifier
                                    .size(196.dp)
                                    .graphicsLayer {
                                        scaleX = artworkScale
                                        scaleY = artworkScale
                                        alpha = artworkAlpha
                                    }
                                    .shadow(20.dp, artworkShape, clip = false)
                                    .clip(artworkShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        )

                        Spacer(Modifier.height(28.dp))

                        Text(
                            text = song?.title ?: stringResource(Res.string.unknown),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(Modifier.height(6.dp))

                        val artistText =
                            song?.artists?.joinToString(", ") { it.name }.orEmpty().ifBlank {
                                stringResource(Res.string.unknown)
                            }
                        Text(
                            text = artistText,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                val progressFraction =
                    if (duration > 0L) (positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
                val activeTrackColor = Color.White
                val inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                PlaybackProgressSlider(
                    value = progressFraction,
                    valueProvider = { progressFraction },
                    onValueChange = {},
                    onValueChangeFinished = {},
                    enabled = false,
                    showThumb = false,
                    isPlaying = isPlaying,
                    animate = true,
                    colors =
                        SliderDefaults.colors(
                            thumbColor = activeTrackColor,
                            activeTrackColor = activeTrackColor,
                            inactiveTrackColor = inactiveTrackColor,
                            disabledThumbColor = activeTrackColor,
                            disabledActiveTrackColor = activeTrackColor,
                            disabledInactiveTrackColor = inactiveTrackColor,
                        ),
                    modifier = Modifier.fillMaxWidth().height(28.dp),
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatDuration(positionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.68f),
                    )
                    Text(
                        text = formatDuration(duration.coerceAtLeast(0L)),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.68f),
                    )
                }
            }

            // Bottom minimal gesture guide + options (fades out while playing)
            val doubleTapLabel =
                when (doubleTapAction) {
                    EyesFreeDoubleTapAction.LIKE -> stringResource(Res.string.eyes_free_hint_like)
                    EyesFreeDoubleTapAction.NIGHT_DIM -> stringResource(Res.string.eyes_free_hint_dim)
                    EyesFreeDoubleTapAction.SEEK_FORWARD -> stringResource(Res.string.eyes_free_hint_seek_forward)
                }
            val doubleTapIcon =
                when (doubleTapAction) {
                    EyesFreeDoubleTapAction.LIKE -> MetrolistIcons.Default.Favorite
                    EyesFreeDoubleTapAction.NIGHT_DIM -> MetrolistIcons.Outlined.DarkMode
                    EyesFreeDoubleTapAction.SEEK_FORWARD -> MetrolistIcons.Outlined.FastForward
                }

            Box(
                modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp).height(116.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                EyesFreeBottomControls(
                    visible = controlsVisible,
                    doubleTapIcon = doubleTapIcon,
                    doubleTapLabel = doubleTapLabel,
                    onOpenOptions = { showOptionsSheet = true },
                )
            }
        }

        // Expressive Scalloped Center HUD (Play/Pause, Skip, Like, Night Dim, Seek)
        AnimatedVisibility(
            visible = actionHud != null,
            enter =
                fadeIn(tween(150)) +
                    scaleIn(
                        initialScale = 0.72f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    ),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.88f, animationSpec = tween(200)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            actionHud?.let { hud ->
                EyesFreeActionHudContent(hud = hud)
            }
        }

        // Expressive Vertical Volume Pill HUD
        AnimatedVisibility(
            visible = volumeHudVisible,
            enter =
                fadeIn(tween(120)) +
                    scaleIn(
                        initialScale = 0.88f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    ),
            exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.92f, animationSpec = tween(200)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            val percent = (volumeFraction * 100f).roundToInt().coerceIn(0, 100)
            val animatedFill by animateFloatAsState(
                targetValue = volumeFraction.coerceIn(0f, 1f),
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh),
                label = "EyesFreeVolumeFill",
            )
            val pillScale by animateFloatAsState(
                targetValue = if (isAdjustingVolume) 1.04f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "EyesFreeVolumePillScale",
            )
            Box(
                modifier =
                    Modifier
                        .graphicsLayer {
                            scaleX = pillScale
                            scaleY = pillScale
                        }
                        .width(86.dp)
                        .height(228.dp)
                        .clip(RoundedCornerShape(43.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f)),
            ) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .fillMaxHeight(animatedFill.coerceAtLeast(0.08f))
                            .clip(RoundedCornerShape(43.dp))
                            .background(MaterialTheme.colorScheme.primary),
                )
                Text(
                    text = stringResource(Res.string.eyes_free_volume_percent, percent),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp),
                )
                Icon(
                    imageVector =
                        if (percent == 0) {
                            MetrolistIcons.AutoMirrored.Outlined.VolumeOff
                        } else {
                            MetrolistIcons.AutoMirrored.Outlined.VolumeUp
                        },
                    contentDescription = null,
                    tint =
                        if (animatedFill > 0.2f) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp).size(24.dp),
                )
            }
        }
    }

    if (showOptionsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showOptionsSheet = false },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    text = stringResource(Res.string.eyes_free_options_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(Res.string.eyes_free_night_dim),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(Res.string.eyes_free_night_dim_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = nightDimEnabled,
                        onCheckedChange = { nightDimEnabled = it },
                    )
                }

                AnimatedVisibility(visible = nightDimEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(Res.string.eyes_free_brightness_level),
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = stringResource(Res.string.eyes_free_volume_percent, (dimBrightness * 100).roundToInt()),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = dimBrightness,
                            onValueChange = { dimBrightness = it },
                            valueRange = 0.05f..1f,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.eyes_free_keep_screen_on),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Switch(
                        checked = keepScreenOn,
                        onCheckedChange = { keepScreenOn = it },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(Res.string.eyes_free_burn_in_protection),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(Res.string.eyes_free_burn_in_protection_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = burnInProtection,
                        onCheckedChange = { burnInProtection = it },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(Res.string.eyes_free_haptic_feedback),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(Res.string.eyes_free_haptic_feedback_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = { hapticsEnabled = it },
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(Res.string.eyes_free_double_tap_action),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = doubleTapAction == EyesFreeDoubleTapAction.LIKE,
                            onClick = { doubleTapAction = EyesFreeDoubleTapAction.LIKE },
                            label = { Text(stringResource(Res.string.eyes_free_hint_like)) },
                        )
                        FilterChip(
                            selected = doubleTapAction == EyesFreeDoubleTapAction.NIGHT_DIM,
                            onClick = { doubleTapAction = EyesFreeDoubleTapAction.NIGHT_DIM },
                            label = { Text(stringResource(Res.string.eyes_free_hint_dim)) },
                        )
                        FilterChip(
                            selected = doubleTapAction == EyesFreeDoubleTapAction.SEEK_FORWARD,
                            onClick = { doubleTapAction = EyesFreeDoubleTapAction.SEEK_FORWARD },
                            label = { Text(stringResource(Res.string.eyes_free_hint_seek_forward)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EyesFreeBottomControls(
    visible: Boolean,
    doubleTapIcon: ImageVector,
    doubleTapLabel: String,
    onOpenOptions: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 3 },
        exit = fadeOut(tween(420)) + slideOutVertically(tween(420)) { it / 3 },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GestureHintItem(
                        icon = MetrolistIcons.Rounded.PlayArrow,
                        title = stringResource(Res.string.eyes_free_hint_tap),
                        subtitle = stringResource(Res.string.eyes_free_hint_play_pause),
                        modifier = Modifier.weight(1f),
                    )
                    GestureHintItem(
                        icon = MetrolistIcons.Rounded.SkipNext,
                        title = stringResource(Res.string.eyes_free_hint_swipe_skip),
                        subtitle = stringResource(Res.string.eyes_free_hint_skip),
                        modifier = Modifier.weight(1f),
                    )
                    GestureHintItem(
                        icon = MetrolistIcons.AutoMirrored.Outlined.VolumeUp,
                        title = stringResource(Res.string.eyes_free_hint_swipe_volume),
                        subtitle = stringResource(Res.string.eyes_free_hint_volume),
                        modifier = Modifier.weight(1f),
                    )
                    GestureHintItem(
                        icon = doubleTapIcon,
                        title = stringResource(Res.string.eyes_free_hint_double_tap),
                        subtitle = doubleTapLabel,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.eyes_free_hold_to_exit),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.56f),
                )
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.12f),
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenOptions),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.Tune,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(Res.string.eyes_free_options_button),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldToExitPill(
    visible: Boolean,
    progress: Float,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.88f),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.88f),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 3.dp,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                )
                Text(
                    text = stringResource(Res.string.eyes_free_exiting),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun EyesFreeActionHudContent(hud: EyesFreeActionHud) {
    val badgeColor =
        if (hud.isLikeHighlight) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        }
    val iconTint =
        if (hud.isLikeHighlight) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        }

    var animated by remember(hud.id) { mutableStateOf(false) }
    LaunchedEffect(hud.id) {
        animated = true
    }

    val badgeRotation by animateFloatAsState(
        targetValue = if (animated) 0f else if (hud.slideDirection != 0) hud.slideDirection * 10f else -14f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "EyesFreeHudRotation",
    )
    val badgeSlideX by animateFloatAsState(
        targetValue = if (animated) 0f else hud.slideDirection * 64f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "EyesFreeHudSlideX",
    )
    val rippleScale by animateFloatAsState(
        targetValue = if (animated) 1.65f else 0.9f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "EyesFreeHudRippleScale",
    )
    val rippleAlpha by animateFloatAsState(
        targetValue = if (animated) 0f else 0.45f,
        animationSpec = tween(durationMillis = 520),
        label = "EyesFreeHudRippleAlpha",
    )
    val heartFloat by animateFloatAsState(
        targetValue = if (animated) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "EyesFreeFloatingHearts",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (hud.showRipple) {
                Box(
                    modifier =
                        Modifier
                            .size(124.dp)
                            .graphicsLayer {
                                scaleX = rippleScale
                                scaleY = rippleScale
                                alpha = rippleAlpha
                            }
                            .clip(CircleShape)
                            .background(badgeColor),
                )
            }

            if (hud.showFloatingHearts) {
                val heartAlpha = (1f - heartFloat).coerceIn(0f, 1f)
                val offsets = listOf(-56 to -92, 54 to -82, -72 to -42, 68 to -36)
                offsets.forEachIndexed { idx, (dx, dy) ->
                    Icon(
                        imageVector = MetrolistIcons.Default.Favorite,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier =
                            Modifier
                                .offset { IntOffset((dx * heartFloat).roundToInt(), (dy * heartFloat).roundToInt()) }
                                .size(if (idx % 2 == 0) 18.dp else 14.dp)
                                .alpha(heartAlpha),
                    )
                }
            }

            if (hud.showUnlikingHearts) {
                val unlikeAlpha = (1f - heartFloat).coerceIn(0f, 1f)
                val pull = 1f - heartFloat
                val offsets = listOf(-52 to -74, 52 to -74, -64 to 24, 64 to 24)
                offsets.forEachIndexed { idx, (dx, dy) ->
                    Icon(
                        imageVector = MetrolistIcons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier =
                            Modifier
                                .offset { IntOffset((dx * pull).roundToInt(), (dy * pull).roundToInt()) }
                                .size(if (idx % 2 == 0) 16.dp else 13.dp)
                                .alpha(unlikeAlpha),
                    )
                }
            }

            Box(
                modifier =
                    Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            translationX = badgeSlideX
                            rotationZ = badgeRotation
                        }
                        .clip(MaterialShapes.Cookie9Sided.toPolygonShape())
                        .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = hud.icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        ) {
            Text(
                text = hud.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 260.dp).padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun GestureHintItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.65f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
