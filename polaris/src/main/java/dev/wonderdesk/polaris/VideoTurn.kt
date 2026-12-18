package dev.wonderdesk.polaris

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.wonderdesk.shared.Rotation
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.OrientationController

/**
 * Turns the screen to fit a full-screen video: a wide video plays sideways, a tall one upright, whichever way the phone's rotation
 * lock is set. The button on the video turns it by hand or lets it follow the phone. Leaving full screen puts the app back as it was.
 */
object VideoTurn {
    enum class Mode(val label: String) { MATCH("Matches the video"), WIDE("Sideways"), TALL("Upright"), PHONE("Turns with the phone") }

    /** The size of the video that is full screen, as the page's engine reports it; null until it is known. */
    var size by mutableStateOf<Pair<Long, Long>?>(null)
    /** What a page itself asked for with screen.orientation.lock(), if it did. */
    var asked by mutableStateOf<Int?>(null)
    /** Picked by hand for this video; null means the setting decides. */
    var picked by mutableStateOf<Mode?>(null)

    fun matching(c: Context) = Prefs.p(c).getBoolean("turnVideos", true)
    fun mode(c: Context): Mode = picked ?: if (matching(c)) Mode.MATCH else Mode.PHONE

    fun orientation(mode: Mode, size: Pair<Long, Long>?, asked: Int?): Int = when (mode) {
        Mode.WIDE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        Mode.TALL -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        Mode.PHONE -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        Mode.MATCH -> when {
            size != null && size.first > 0 && size.second > 0 -> if (size.first >= size.second) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            asked != null -> asked
            else -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        }
    }

    fun apply(a: Activity, fullscreen: Boolean) {
        if (fullscreen) a.requestedOrientation = orientation(mode(a), size, asked) else { picked = null; size = null; asked = null; Rotation.apply(a) }
    }

    /** Pages that lock the orientation themselves (many players do) are allowed to while they are full screen. */
    val delegate = object : OrientationController.OrientationDelegate {
        override fun onOrientationLock(o: Int): GeckoResult<AllowOrDeny> { asked = o; return GeckoResult.allow() }
        override fun onOrientationUnlock() { asked = null }
    }
}
