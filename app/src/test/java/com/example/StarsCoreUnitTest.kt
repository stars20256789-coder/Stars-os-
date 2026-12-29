package com.example

import com.example.data.ChargingTheme
import com.example.data.ClockStyle
import com.example.data.EdgePattern
import com.example.data.EdgeStyle
import com.example.data.GestureAction
import com.example.data.StarsSettings
import com.example.data.WallpaperMode
import com.example.engines.StarsSound
import com.example.ui.theme.StarsThemePresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM unit tests for STARS OS core configuration and theme logic.
 * Runs cleanly and instantaneously in CI without downloading Robolectric native runtimes.
 */
class StarsCoreUnitTest {

    @Test
    fun defaultSettings_areValidForRealmeC21() {
        val s = StarsSettings()
        assertEquals("futuristic_dark", s.themeId)
        assertTrue(s.gridColumns in 3..5)
        assertTrue(s.iconScale in 0.8f..1.3f)
        assertTrue(s.wallpaperBatteryAware)
        assertFalse(s.lowPowerMode)
        assertEquals(WallpaperMode.AURORA, s.wallpaperMode)
        assertEquals(ChargingTheme.PLASMA_RING, s.chargingTheme)
    }

    @Test
    fun themePresets_resolveAllPresetsAndOverrides() {
        assertEquals(7, StarsThemePresets.all.size)
        StarsThemePresets.all.forEach { preset ->
            val resolved = StarsThemePresets.resolve(
                themeId = preset.id,
                forceDarkMode = null,
                customPrimaryHex = 0xFF00E5FF,
                customSecondaryHex = 0xFF8B5CF6,
                customBgHex = 0xFF070A14
            )
            assertEquals(preset.id, resolved.id)
            assertEquals(preset.isDark, resolved.isDark)
        }

        val forcedLight = StarsThemePresets.resolve(
            themeId = "futuristic_dark",
            forceDarkMode = false,
            customPrimaryHex = 0xFF00E5FF,
            customSecondaryHex = 0xFF8B5CF6,
            customBgHex = 0xFF070A14
        )
        assertFalse(forcedLight.isDark)

        val custom = StarsThemePresets.resolve(
            themeId = "custom_rgb",
            forceDarkMode = true,
            customPrimaryHex = 0xFFFF5500,
            customSecondaryHex = 0xFF00FFAA,
            customBgHex = 0xFF090910
        )
        assertEquals("custom_rgb", custom.id)
        assertTrue(custom.isDark)
    }

    @Test
    fun featureEnums_haveExpectedCounts() {
        assertEquals(10, WallpaperMode.entries.size)
        assertEquals(5, EdgeStyle.entries.size)
        assertEquals(4, EdgePattern.entries.size)
        assertEquals(4, ChargingTheme.entries.size)
        assertEquals(4, ClockStyle.entries.size)
        assertEquals(7, StarsSound.entries.size)
        assertTrue(GestureAction.entries.size >= 6)
    }
}
