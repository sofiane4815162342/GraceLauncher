package com.galaxyrio.gracelauncher

import android.content.ComponentName
import android.graphics.Bitmap
import android.os.Build
import android.os.Process
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.galaxyrio.gracelauncher.data.AppRepository
import com.galaxyrio.gracelauncher.data.IconDisplaySettings
import com.galaxyrio.gracelauncher.data.IconDisplayStyle
import com.galaxyrio.gracelauncher.data.LauncherApp
import com.galaxyrio.gracelauncher.ui.components.AppIcon
import com.galaxyrio.gracelauncher.ui.components.LauncherAppRow
import com.galaxyrio.gracelauncher.ui.components.SuspendedIconAlpha
import com.galaxyrio.gracelauncher.ui.theme.GraceLauncherTheme
import com.galaxyrio.gracelauncher.ui.theme.LauncherAppearance
import com.galaxyrio.gracelauncher.ui.theme.LocalLauncherAppearance
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.FileInputStream
import kotlin.math.abs

/** Apps the system keeps suspended (Hail, paused apps) stay listed, with a greyed-out icon. */
@RunWith(AndroidJUnit4::class)
class SuspendedAppsTest {
    @get:Rule val compose = createComposeRule()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val target get() = instrumentation.targetContext

    private fun icon(color: Int) = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        .apply { eraseColor(color) }.asImageBitmap()
    private fun app(id: String, suspended: Boolean = false, themed: Boolean = false) = LauncherApp(
        ComponentName("test.$id", "Main"), id, icon(android.graphics.Color.RED),
        monochromeIcon = if (themed) icon(android.graphics.Color.WHITE) else null,
        originalIconColor = android.graphics.Color.RED, isSuspended = suspended)

    @Test fun repositoryFollowsSystemSuspension() = runBlocking {
        // Suspending a real package is only acceptable on a throwaway emulator image.
        assumeTrue("emulator only", Build.HARDWARE in setOf("ranchu", "goldfish") ||
            Build.FINGERPRINT.contains("generic") || Build.PRODUCT.contains("sdk_gphone"))
        val repository = AppRepository(target)
        val critical = listOf("settings", "systemui", "phone", "dialer", "launcher", "inputmethod", "permission", "providers")
        val packages = repository.loadApps().map { it.packageName }.distinct()
            .filter { it != target.packageName && critical.none { part -> it.contains(part) } }.sorted()
        val pkg = packages.firstOrNull { setSuspended(it, true) } ?: run {
            assumeTrue("No installed app can be suspended here", false)
            return@runBlocking
        }
        try {
            suspend fun isSuspended(): Boolean {
                // The invalidation LauncherApps.onPackagesSuspended triggers in the running launcher.
                repository.invalidateApps(Process.myUserHandle(), listOf(pkg))
                return repository.loadApps().last { it.packageName == pkg }.isSuspended
            }
            assertTrue(isSuspended())
            setSuspended(pkg, false)
            assertFalse(isSuspended())
        } finally { runCatching { setSuspended(pkg, false) } }
    }

    /** The public SDK hides PackageManager#setPackagesSuspended, so this goes through the shell, like `adb shell pm suspend`. */
    private fun setSuspended(pkg: String, suspended: Boolean): Boolean {
        instrumentation.uiAutomation.executeShellCommand("pm ${if (suspended) "suspend" else "unsuspend"} $pkg").use { descriptor ->
            FileInputStream(descriptor.fileDescriptor).use { it.readBytes() }
        }
        return target.packageManager.isPackageSuspended(pkg) == suspended
    }

    private fun iconSlot(app: LauncherApp) = "app:${app.key}:icon"

    /** Everything is composited over black, so a dimmed colour is the running one times its alpha. */
    private fun centre(tag: String): Color = compose.onNodeWithTag(tag, useUnmergedTree = true).captureToImage()
        .toPixelMap().let { pixels -> pixels[pixels.width / 2, pixels.height / 2] }

    private fun assertNear(expected: Float, actual: Float, tolerance: Float = 0.03f) =
        assertTrue("expected $expected, got $actual", abs(expected - actual) < tolerance)

    private fun show(appearance: LauncherAppearance = LauncherAppearance(), content: @Composable () -> Unit) {
        compose.setContent {
            GraceLauncherTheme(darkTheme = false, dynamicColor = false) {
                CompositionLocalProvider(LocalLauncherAppearance provides appearance) {
                    Box(Modifier.fillMaxSize().background(Color.Black).padding(12.dp)) { content() }
                }
            }
        }
    }

    @Test fun runningAppKeepsItsColouredIcon() {
        val app = app("running")
        show { LauncherAppRow(app, onClick = {}, onLongClick = {}) }
        val pixel = centre(iconSlot(app))
        assertNear(1f, pixel.red); assertNear(0f, pixel.green); assertNear(0f, pixel.blue)
    }

    @Test fun suspendedIconLosesItsColourAndIsDimmed() {
        val app = app("suspended", suspended = true)
        show { LauncherAppRow(app, onClick = {}, onLongClick = {}) }
        val pixel = centre(iconSlot(app))
        // Pure red desaturated is a 0.21 grey; the layer then dims it.
        assertNear(0.213f * SuspendedIconAlpha, pixel.red)
        assertNear(pixel.red, pixel.green, 0.01f); assertNear(pixel.red, pixel.blue, 0.01f)
    }

    @Test fun suspendedThemedIconIsDimmed() {
        var current by mutableStateOf(app("running", themed = true))
        show(LauncherAppearance(themedIcons = true)) { LauncherAppRow(current, onClick = {}, onLongClick = {}) }
        val running = centre(iconSlot(current))
        // A themed icon is a single tint already; only the dimming can show the suspension.
        current = app("suspended", suspended = true, themed = true)
        val suspended = centre(iconSlot(current))
        assertNear(running.red * SuspendedIconAlpha, suspended.red, 0.02f)
        assertNear(running.blue * SuspendedIconAlpha, suspended.blue, 0.02f)
    }

    @Test fun suspendedDotIsDimmed() {
        var current by mutableStateOf(app("running"))
        val dot = IconDisplaySettings(style = IconDisplayStyle.Dot, dotSize = 16)
        show(LauncherAppearance(iconDisplay = dot)) { LauncherAppRow(current, onClick = {}, onLongClick = {}) }
        val running = centre(iconSlot(current))
        current = app("suspended", suspended = true)
        assertNear(running.red * SuspendedIconAlpha, centre(iconSlot(current)).red, 0.02f)
    }

    @Test fun editorShowsTheSuspendedArtworkUndimmed() {
        val app = app("suspended", suspended = true)
        show { Box(Modifier.testTag("editor")) { AppIcon(app, showSuspended = false) } }
        val pixel = centre("editor")
        assertNear(1f, pixel.red); assertNear(0f, pixel.green)
    }
}
