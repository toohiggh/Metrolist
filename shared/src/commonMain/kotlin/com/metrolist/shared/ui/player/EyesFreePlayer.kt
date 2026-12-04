/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album_art
import com.metrolist.shared.generated.resources.eyes_free_exiting
import com.metrolist.shared.generated.resources.eyes_free_exit
import com.metrolist.shared.generated.resources.eyes_free_hint_double_tap
import com.metrolist.shared.generated.resources.eyes_free_hint_like
import com.metrolist.shared.generated.resources.eyes_free_hint_play_pause
import com.metrolist.shared.generated.resources.eyes_free_hint_skip
import com.metrolist.shared.generated.resources.eyes_free_hint_swipe_skip
import com.metrolist.shared.generated.resources.eyes_free_hint_swipe_volume
import com.metrolist.shared.generated.resources.eyes_free_hint_tap
import com.metrolist.shared.generated.resources.eyes_free_hint_volume
import com.metrolist.shared.generated.resources.eyes_free_hold_to_exit
import com.metrolist.shared.generated.resources.eyes_free_liked
import com.metrolist.shared.generated.resources.eyes_free_next
import com.metrolist.shared.generated.resources.eyes_free_paused
import com.metrolist.shared.generated.resources.eyes_free_playing
import com.metrolist.shared.generated.resources.eyes_free_previous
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
import com.metrolist.shared.ui.components.sliders.WavyProgress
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
private const val HUD_AUTO_HIDE_MS = 1_100L
private const val VOLUME_HUD_AUTO_HIDE_MS = 950L

private enum class DragAxis {
    NONE,
    HORIZONTAL,
    VERTICAL,
}

private data class EyesFreeActionHud(
    val icon: ImageVector,
    val label: String,
    val isLikeHighlight: Boolean = false,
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

    platform.KeepScreenOnEffect(enabled = true)

    NavigationBackHandler(enabled = backHandlerEnabled) {
        onExit()
    }

    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestIsLiked by rememberUpdatedState(isLiked)
    val latestCanControl by rememberUpdatedState(canControlPlayback)
    val latestUiState by rememberUpdatedState(uiState)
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
    var hasInteracted by remember { mutableStateOf(false) }

    val skipThresholdPx = with(density) { 72.dp.toPx() }
    val volumeFullSwipePx = with(density) { 260.dp.toPx() }

    fun showActionHud(
        icon: ImageVector,
        label: String,
        isLikeHighlight: Boolean = false,
    ) {
        actionHud = EyesFreeActionHud(icon = icon, label = label, isLikeHighlight = isLikeHighlight)
        hudGeneration++
        volumeHudVisible = false
    }

    fun triggerPlayPause() {
        if (!latestCanControl) return
        val willPlay = !latestIsPlaying
        playerSession?.togglePlayPause()
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        hasInteracted = true
        coroutineScope.launch {
            val label = getString(if (willPlay) Res.string.eyes_free_playing else Res.string.eyes_free_paused)
            showActionHud(
                icon = if (willPlay) MetrolistIcons.Rounded.PlayArrow else MetrolistIcons.Rounded.Pause,
                label = label,
            )
        }
    }

    fun triggerSkipNext() {
        if (!latestCanControl) return
        val nextTitle = latestUiState.queueItems.getOrNull(latestUiState.currentQueueIndex + 1)?.title
        playerSession?.skipToNext()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        hasInteracted = true
        coroutineScope.launch {
            val label =
                if (!nextTitle.isNullOrBlank()) {
                    getString(Res.string.eyes_free_next, nextTitle)
                } else {
                    getString(Res.string.next)
                }
            showActionHud(icon = MetrolistIcons.Rounded.SkipNext, label = label)
        }
    }

    fun triggerSkipPrevious() {
        if (!latestCanControl) return
        val prevTitle = latestUiState.queueItems.getOrNull(latestUiState.currentQueueIndex - 1)?.title
        playerSession?.skipToPrevious()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        hasInteracted = true
        coroutineScope.launch {
            val label =
                if (!prevTitle.isNullOrBlank()) {
                    getString(Res.string.eyes_free_previous, prevTitle)
                } else {
                    getString(Res.string.previous)
                }
            showActionHud(icon = MetrolistIcons.Rounded.SkipPrevious, label = label)
        }
    }

    fun triggerToggleLike() {
        val willLike = !latestIsLiked
        latestOnToggleLike()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        hasInteracted = true
        coroutineScope.launch {
            val label = getString(if (willLike) Res.string.eyes_free_liked else Res.string.eyes_free_unliked)
            showActionHud(
                icon = MetrolistIcons.Default.Favorite,
                label = label,
                isLikeHighlight = true,
            )
        }
    }

    var pendingSingleTapJob by remember { mutableStateOf<Job?>(null) }

    val playPauseActionLabel = stringResource(if (isPlaying) Res.string.pause else Res.string.play)
    val nextActionLabel = stringResource(Res.string.next)
    val previousActionLabel = stringResource(Res.string.previous)
    val likeActionLabel = stringResource(Res.string.eyes_free_hint_like)
    val exitActionLabel = stringResource(Res.string.eyes_free_exit)

    val centerContentAlpha by animateFloatAsState(
        targetValue = if (actionHud != null || volumeHudVisible) 0.28f else 1f,
        animationSpec = tween(durationMillis = 180),
        label = "EyesFreeCenterAlpha",
    )
    val guideAlpha by animateFloatAsState(
        targetValue = if (hasInteracted) 0.48f else 0.92f,
        animationSpec = tween(durationMillis = 400),
        label = "EyesFreeGuideAlpha",
    )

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
                                triggerToggleLike()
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
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
                                                triggerToggleLike()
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
                                        isAdjustingVolume = true
                                        volumeHudVisible = true
                                        hasInteracted = true
                                        DragAxis.VERTICAL
                                    }
                            }

                            if (dragAxis == DragAxis.VERTICAL) {
                                change.consume()
                                val target = (startVolume - (totalDy / volumeFullSwipePx)).coerceIn(0f, 1f)
                                val applied = platform.setMediaVolumeFraction(target) ?: target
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
                                    tintColor.copy(alpha = 0.24f),
                                    Color.Black.copy(alpha = 0.82f),
                                    Color.Black.copy(alpha = 0.96f),
                                ),
                        ),
                    ),
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(systemBarsPadding)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top subtle hold-to-exit status (only visible while holding)
            Box(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = isHoldingToExit,
                    enter = fadeIn() + scaleIn(initialScale = 0.9f),
                    exit = fadeOut() + scaleOut(targetScale = 0.9f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(
                                progress = { holdExitProgress },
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

            // Center track info + non-interactive expressive wavy progress
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .alpha(centerContentAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val artworkShape = RoundedCornerShape(28.dp)
                AsyncImage(
                    url = currentSong?.displayThumbnail,
                    contentDescription = stringResource(Res.string.album_art),
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .size(196.dp)
                            .shadow(18.dp, artworkShape, clip = false)
                            .clip(artworkShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                )

                Spacer(Modifier.height(28.dp))

                Text(
                    text = currentSong?.title ?: stringResource(Res.string.unknown),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(6.dp))

                val artistText =
                    currentSong?.artists?.joinToString(", ") { it.name }.orEmpty().ifBlank {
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

                Spacer(Modifier.height(28.dp))

                val progressFraction =
                    if (duration > 0L) (positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
                WavyProgress(
                    progress = { progressFraction },
                    amplitude = if (isPlaying) 1f else 0f,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.White.copy(alpha = 0.22f),
                    stroke = waveStroke,
                    gapSize = 6.dp,
                    moving = isPlaying,
                    thumbRadius = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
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

            // Bottom gesture hint capsule + subtle hold-to-exit caption
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp).alpha(guideAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.56f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Top,
                    ) {
                        GestureHintItem(
                            title = stringResource(Res.string.eyes_free_hint_tap),
                            subtitle = stringResource(Res.string.eyes_free_hint_play_pause),
                            modifier = Modifier.weight(1f),
                        ) {
                            TapHintGlyph(color = Color.White)
                        }
                        GestureHintItem(
                            title = stringResource(Res.string.eyes_free_hint_swipe_skip),
                            subtitle = stringResource(Res.string.eyes_free_hint_skip),
                            modifier = Modifier.weight(1f),
                        ) {
                            SwipeHorizontalGlyph(color = Color.White)
                        }
                        GestureHintItem(
                            title = stringResource(Res.string.eyes_free_hint_swipe_volume),
                            subtitle = stringResource(Res.string.eyes_free_hint_volume),
                            modifier = Modifier.weight(1f),
                        ) {
                            SwipeVerticalGlyph(color = Color.White)
                        }
                        GestureHintItem(
                            title = stringResource(Res.string.eyes_free_hint_double_tap),
                            subtitle = stringResource(Res.string.eyes_free_hint_like),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Default.Favorite,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(Res.string.eyes_free_hold_to_exit),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.52f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Expressive Scalloped Center HUD (Play/Pause, Skip, Like)
        AnimatedVisibility(
            visible = actionHud != null,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.85f, animationSpec = tween(180)),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.9f, animationSpec = tween(200)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            actionHud?.let { hud ->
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(124.dp)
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
        }

        // Expressive Vertical Volume Pill HUD
        AnimatedVisibility(
            visible = volumeHudVisible,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.92f, animationSpec = tween(150)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            val percent = (volumeFraction * 100f).roundToInt().coerceIn(0, 100)
            val animatedFill by animateFloatAsState(
                targetValue = volumeFraction.coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 70),
                label = "EyesFreeVolumeFill",
            )
            Box(
                modifier =
                    Modifier
                        .width(86.dp)
                        .height(228.dp)
                        .clip(RoundedCornerShape(43.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)),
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
}

@Composable
private fun GestureHintItem(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                color = Color.White.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TapHintGlyph(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        drawCircle(
            color = color,
            radius = size.minDimension * 0.42f,
            style = Stroke(width = 1.75.dp.toPx()),
        )
        drawCircle(
            color = color,
            radius = size.minDimension * 0.18f,
        )
    }
}

@Composable
private fun SwipeHorizontalGlyph(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val strokePx = 1.75.dp.toPx()
        val cy = size.height / 2f
        val left = size.width * 0.15f
        val right = size.width * 0.85f
        val head = size.width * 0.22f
        drawLine(color, Offset(left, cy), Offset(right, cy), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(left, cy), Offset(left + head, cy - head), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(left, cy), Offset(left + head, cy + head), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(right, cy), Offset(right - head, cy - head), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(right, cy), Offset(right - head, cy + head), strokeWidth = strokePx, cap = StrokeCap.Round)
    }
}

@Composable
private fun SwipeVerticalGlyph(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val strokePx = 1.75.dp.toPx()
        val cx = size.width / 2f
        val top = size.height * 0.15f
        val bottom = size.height * 0.85f
        val head = size.height * 0.22f
        drawLine(color, Offset(cx, top), Offset(cx, bottom), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, top), Offset(cx - head, top + head), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, top), Offset(cx + head, top + head), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, bottom), Offset(cx - head, bottom - head), strokeWidth = strokePx, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, bottom), Offset(cx + head, bottom - head), strokeWidth = strokePx, cap = StrokeCap.Round)
    }
}
