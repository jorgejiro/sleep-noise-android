package com.jjrapps.sleepnoise.ui.player

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jjrapps.sleepnoise.R
import com.jjrapps.sleepnoise.domain.model.NoiseType
import com.jjrapps.sleepnoise.domain.model.PlaybackPreferences
import com.jjrapps.sleepnoise.playback.PlaybackState
import com.jjrapps.sleepnoise.ui.common.animationsEnabled
import com.jjrapps.sleepnoise.ui.common.openDoNotDisturbAccessSettings
import com.jjrapps.sleepnoise.ui.common.rememberDoNotDisturbAccess
import com.jjrapps.sleepnoise.ui.common.iconRes
import com.jjrapps.sleepnoise.ui.common.nameRes
import com.jjrapps.sleepnoise.ui.common.shortNameRes
import com.jjrapps.sleepnoise.ui.common.taglineRes
import com.jjrapps.sleepnoise.ui.common.formatRemaining
import com.jjrapps.sleepnoise.ui.theme.SleepNoiseColors
import com.jjrapps.sleepnoise.ui.theme.SleepNoiseTheme
import com.jjrapps.sleepnoise.ui.timer.TimerSheet

/** Below this the ring would touch the 100 dp play button inside it. */
private val MinRingDiameter = 120.dp

@Composable
fun PlayerScreen(
    onOpenSettings: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.connect() }
    NotificationPermissionRequest()

    PlayerContent(
        state = state,
        onOpenSettings = onOpenSettings,
        onTogglePlay = viewModel::togglePlay,
        onSelectNoise = viewModel::selectNoise,
        onVolumeChange = viewModel::setVolume,
        onTimerChange = viewModel::setTimer
    )

    DoNotDisturbPrompt(
        playing = state.isPlaying,
        preferences = preferences,
        onAsked = { viewModel.markDoNotDisturbAsked() }
    )
}

/**
 * Shows the Do Not Disturb sheet the first time there is noise, and only then.
 *
 * Four conditions, and all four matter: there has to be sound (this is what the
 * silence is for), the feature has to be on, the sheet must never have been shown,
 * and the access must still be missing — someone who granted it from Settings first
 * gets no sheet at all.
 */
@Composable
private fun DoNotDisturbPrompt(
    playing: Boolean,
    preferences: PlaybackPreferences?,
    onAsked: () -> Unit
) {
    val context = LocalContext.current
    val accessGranted = rememberDoNotDisturbAccess()
    // Null means DataStore has not answered yet. Asking now would be guessing.
    val stored = preferences ?: return
    val pending = playing &&
        stored.doNotDisturbWhilePlaying &&
        !stored.doNotDisturbAsked &&
        !accessGranted
    if (!pending) return

    DoNotDisturbSheet(
        onGrant = {
            onAsked()
            openDoNotDisturbAccessSettings(context)
        },
        onDismiss = onAsked
    )
}

@Composable
internal fun PlayerContent(
    state: PlaybackState,
    onOpenSettings: () -> Unit,
    onTogglePlay: () -> Unit,
    onSelectNoise: (NoiseType) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onTimerChange: (Int) -> Unit
) {
    var showTimerSheet by rememberSaveable { mutableStateOf(false) }
    // The sound the info sheet highlights, or null while the sheet is closed.
    var soundInfo by rememberSaveable { mutableStateOf<NoiseType?>(null) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SleepNoiseColors.OnBackgroundMuted,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onOpenSettings) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings),
                    contentDescription = stringResource(R.string.a11y_open_settings),
                    tint = SleepNoiseColors.OnBackgroundVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Weighted so the text below is measured first: on a short screen it is the
            // ring that shrinks, not the name of the sound that disappears.
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                val diameter = maxHeight.coerceIn(MinRingDiameter, VolumeRingDiameter)
                BreathingHalo(playing = state.isPlaying) {
                    VolumeRing(
                        volume = state.volume,
                        onVolumeChange = onVolumeChange,
                        accessibilityLabel = stringResource(R.string.a11y_volume_ring),
                        diameter = diameter
                    ) {
                        PlayButton(isPlaying = state.isPlaying, onClick = onTogglePlay)
                    }
                }
            }

            Spacer(Modifier.height(30.dp))
            Text(
                text = stringResource(state.noise.nameRes()),
                style = MaterialTheme.typography.displaySmall,
                color = SleepNoiseColors.OnBackground,
                textAlign = TextAlign.Center,
                // "Ruido enmascarador" does not fit at full size in 360 dp, and a
                // second line would be taken from the ring.
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 20.sp,
                    maxFontSize = MaterialTheme.typography.displaySmall.fontSize
                )
            )
            SoundTagline(noise = state.noise, onClick = { soundInfo = state.noise })
            Text(
                text = stringResource(R.string.player_volume_label, state.volume).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = SleepNoiseColors.OnBackgroundMuted
            )
        }

        // The plain slider: the ring above is the shortcut, this is the path that
        // does not need discovering. ADR 002.
        Slider(
            value = state.volume.toFloat(),
            onValueChange = { onVolumeChange(it.toInt()) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = SleepNoiseColors.Accent,
                activeTrackColor = SleepNoiseColors.Accent,
                inactiveTrackColor = SleepNoiseColors.Outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        )

        // Three by two, with the icon above the name rather than beside it: a third
        // of the width has room for one or the other. Two rows and not three because
        // the third would be taken from the ring, which is the screen (ADR 009).
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NoiseType.entries.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { type ->
                        NoisePill(
                            type = type,
                            selected = state.noise == type,
                            onClick = { onSelectNoise(type) },
                            onLongClick = { soundInfo = type },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = SleepNoiseColors.Outline)
        TimerRow(
            state = state,
            onClick = { showTimerSheet = true }
        )
    }

    if (showTimerSheet) {
        TimerSheet(
            selectedMinutes = state.timerMinutes,
            onSelect = {
                onTimerChange(it)
                showTimerSheet = false
            },
            onDismiss = { showTimerSheet = false }
        )
    }

    soundInfo?.let { highlighted ->
        SoundInfoSheet(highlighted = highlighted, onDismiss = { soundInfo = null })
    }
}

/**
 * What the current sound is for, always in view, and the way into the sheet that
 * compares them all (RF-23).
 *
 * Holding a pill opens the same sheet, but nothing on screen says so: that is the
 * shortcut, and this line is the path that does not need discovering. Same rule as
 * the ring and the slider, ADR 002.
 */
@Composable
private fun SoundTagline(noise: NoiseType, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                onClickLabel = stringResource(R.string.a11y_sound_info),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(noise.taglineRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = SleepNoiseColors.OnBackgroundVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f, fill = false)
        )
        Icon(
            painter = painterResource(R.drawable.ic_info),
            contentDescription = null,
            tint = SleepNoiseColors.OnBackgroundVariant,
            modifier = Modifier
                .padding(start = 8.dp)
                .size(16.dp)
        )
    }
}

/**
 * Asks for the notification permission, once, when the player first appears.
 *
 * Asked here and not at some earlier splash because this is the moment it means
 * something: from now on there is sound, and the notification is the only way to
 * pause it without opening the app. Denying it does not break anything — the noise
 * plays either way — so there is no second ask and no nagging.
 */
@Composable
private fun NotificationPermissionRequest() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val granted = ContextCompat.checkSelfPermission(
        context, Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(granted, asked) {
        if (!granted && !asked) {
            asked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/**
 * The halo breathes on a nine-second cycle — the pace the app is asking the user to
 * slow down to. It stops when nothing is playing, and it stops when the system has
 * animations turned off, which is an accessibility setting and not a preference.
 */
@Composable
private fun BreathingHalo(playing: Boolean, content: @Composable () -> Unit) {
    val animate = playing && animationsEnabled()
    val scale = if (!animate) 1f else {
        val transition = rememberInfiniteTransition(label = "halo")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4_500),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo-scale"
        ).value
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.graphicsLayer { }) {
        Box(modifier = Modifier.scale(scale)) { content() }
    }
}

@Composable
private fun PlayButton(isPlaying: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(100.dp)
            .background(SleepNoiseColors.SurfaceRaised, CircleShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            painter = painterResource(
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            ),
            contentDescription = stringResource(
                if (isPlaying) R.string.a11y_pause else R.string.a11y_play
            ),
            tint = SleepNoiseColors.Accent,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun NoisePill(
    type: NoiseType,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = if (selected) SleepNoiseColors.SurfaceSelected else SleepNoiseColors.Surface
    val border = if (selected) SleepNoiseColors.Accent else SleepNoiseColors.Outline
    val ink = if (selected) SleepNoiseColors.OnBackground else SleepNoiseColors.OnBackgroundMuted
    Column(
        modifier = modifier
            .heightIn(min = 58.dp)
            .background(background, MaterialTheme.shapes.medium)
            .border(1.dp, border, MaterialTheme.shapes.medium)
            .combinedClickable(
                onLongClickLabel = stringResource(R.string.a11y_sound_info),
                onLongClick = onLongClick,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(type.iconRes()),
            contentDescription = null,
            tint = ink,
            modifier = Modifier
                .padding(bottom = 3.dp)
                .size(17.dp)
        )
        Text(
            text = stringResource(type.shortNameRes()),
            style = MaterialTheme.typography.bodyLarge,
            color = ink,
            maxLines = 1,
            // With the largest system font "Marrón" is wider than a third of a small
            // phone. Slightly smaller beats cut in half.
            autoSize = TextAutoSize.StepBased(
                minFontSize = 10.sp,
                maxFontSize = MaterialTheme.typography.bodyLarge.fontSize
            )
        )
    }
}

@Composable
private fun TimerRow(state: PlaybackState, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_timer),
                contentDescription = null,
                tint = SleepNoiseColors.OnBackgroundVariant,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = stringResource(R.string.timer_title),
                style = MaterialTheme.typography.bodyLarge,
                color = SleepNoiseColors.OnBackgroundVariant,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (state.hasTimer) {
                    formatRemaining(state.timerRemainingMillis)
                } else {
                    stringResource(R.string.timer_none)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = if (state.hasTimer) SleepNoiseColors.Accent
                else SleepNoiseColors.OnBackgroundMuted
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = SleepNoiseColors.OnBackgroundMuted,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(16.dp)
            )
        }
    }
}

@Preview
@Composable
private fun PlayerPreview() {
    SleepNoiseTheme {
        PlayerContent(
            state = PlaybackState(connected = true, isPlaying = true, volume = 50),
            onOpenSettings = {}, onTogglePlay = {}, onSelectNoise = {},
            onVolumeChange = {}, onTimerChange = {}
        )
    }
}
