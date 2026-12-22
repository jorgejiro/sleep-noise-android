package com.jjrapps.sleepnoise.ui.player

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.jjrapps.sleepnoise.R
import com.jjrapps.sleepnoise.domain.model.NoiseType
import com.jjrapps.sleepnoise.playback.PlaybackState
import com.jjrapps.sleepnoise.ui.common.descriptionRes
import com.jjrapps.sleepnoise.ui.common.nameRes
import com.jjrapps.sleepnoise.ui.common.shortNameRes
import com.jjrapps.sleepnoise.ui.common.taglineRes
import com.jjrapps.sleepnoise.ui.theme.SleepNoiseTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** RF-23: what each sound is for can be read inside the app. */
@RunWith(AndroidJUnit4::class)
class SoundInfoTest {

    @get:Rule
    val compose = createComposeRule()

    private val selections = mutableListOf<NoiseType>()

    private fun text(@StringRes id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun showPlayer(
        noise: NoiseType,
        size: DpSize = DpSize(400.dp, 860.dp)
    ) = compose.setContent {
        SleepNoiseTheme {
            Box(Modifier.requiredSize(size)) {
                PlayerContent(
                    state = PlaybackState(connected = true, noise = noise, volume = 50),
                    onOpenSettings = {}, onTogglePlay = {}, onSelectNoise = { selections += it },
                    onVolumeChange = {}, onTimerChange = {}
                )
            }
        }
    }

    @Test
    fun theTaglineOpensTheFourDescriptionsWithTheCurrentSoundHighlighted() {
        showPlayer(NoiseType.Masking)

        compose.onNodeWithText(text(NoiseType.Masking.taglineRes())).performClick()

        NoiseType.entries.forEach {
            compose.onNodeWithText(text(it.descriptionRes())).assertExists()
        }
        compose.onNodeWithText(text(NoiseType.Masking.descriptionRes())).assertIsSelected()
        compose.onNodeWithText(text(NoiseType.Brown.descriptionRes())).assertIsNotSelected()
    }

    @Test
    fun holdingAPillHighlightsThatSoundWithoutChangingTheOnePlaying() {
        showPlayer(NoiseType.Masking)

        compose.onNodeWithText(text(NoiseType.Brown.shortNameRes()))
            .performTouchInput { longClick() }

        compose.onNodeWithText(text(R.string.sound_info_title)).assertIsDisplayed()
        compose.onNodeWithText(text(NoiseType.Brown.descriptionRes())).assertIsSelected()
        assertEquals(emptyList<NoiseType>(), selections)
    }

    @Test
    fun tappingAPillStillChangesTheSoundAndOpensNothing() {
        showPlayer(NoiseType.Masking)

        compose.onNodeWithText(text(NoiseType.Brown.shortNameRes())).performClick()

        assertEquals(listOf(NoiseType.Brown), selections)
        compose.onNodeWithText(text(R.string.sound_info_title)).assertDoesNotExist()
    }

    @Test
    fun onAShortScreenTheRingGivesWayToTheText() {
        showPlayer(NoiseType.Masking, DpSize(360.dp, 640.dp))

        compose.onNodeWithText(text(NoiseType.Masking.nameRes())).assertIsDisplayed()
        compose.onNodeWithText(text(NoiseType.Masking.taglineRes()))
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
    }

    /** Narrow enough for the name to wrap at full size, as "Ruido enmascarador" does at 360 dp. */
    @Test
    fun aLongNameDoesNotSquashTheRing() {
        showPlayer(NoiseType.Masking, DpSize(270.dp, 640.dp))

        compose.onNodeWithContentDescription(text(R.string.a11y_volume_ring))
            .assertHeightIsAtLeast(120.dp)
        compose.onNodeWithText(text(NoiseType.Masking.taglineRes())).assertIsDisplayed()
    }
}
