package com.jjrapps.sleepnoise.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jjrapps.sleepnoise.R
import com.jjrapps.sleepnoise.domain.model.NoiseType
import com.jjrapps.sleepnoise.ui.common.descriptionRes
import com.jjrapps.sleepnoise.ui.common.iconRes
import com.jjrapps.sleepnoise.ui.common.nameRes
import com.jjrapps.sleepnoise.ui.theme.SleepNoiseColors
import com.jjrapps.sleepnoise.ui.theme.SleepNoiseTheme

/**
 * What each sound is for, the four of them together (RF-23).
 *
 * All four and not just the one asked about, because the question behind it is which
 * one to pick, and that is a comparison. [highlighted] marks the one that brought the
 * user here: the current sound, or the pill they held.
 *
 * It only informs. Nothing here changes the sound, so reading about brown noise with
 * another one playing never interrupts it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundInfoSheet(
    highlighted: NoiseType,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SleepNoiseColors.SurfaceRaised
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.sound_info_title),
                style = MaterialTheme.typography.titleLarge,
                color = SleepNoiseColors.OnBackground,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )
            NoiseType.entries.forEach { type ->
                SoundInfoRow(type = type, highlighted = type == highlighted)
            }
        }
    }
}

@Composable
private fun SoundInfoRow(type: NoiseType, highlighted: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // One stop per sound for TalkBack, and the highlight said, not only drawn.
            .semantics(mergeDescendants = true) { selected = highlighted }
            .background(
                if (highlighted) SleepNoiseColors.SurfaceSelected else SleepNoiseColors.SurfaceRaised,
                MaterialTheme.shapes.medium
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Icon(
            painter = painterResource(type.iconRes()),
            contentDescription = null,
            tint = if (highlighted) SleepNoiseColors.Accent else SleepNoiseColors.OnBackgroundVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(
                text = stringResource(type.nameRes()),
                style = MaterialTheme.typography.bodyLarge,
                color = SleepNoiseColors.OnBackground
            )
            Text(
                text = stringResource(type.descriptionRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = SleepNoiseColors.OnBackgroundVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview
@Composable
private fun SoundInfoSheetPreview() {
    SleepNoiseTheme { SoundInfoSheet(highlighted = NoiseType.Masking, onDismiss = {}) }
}
