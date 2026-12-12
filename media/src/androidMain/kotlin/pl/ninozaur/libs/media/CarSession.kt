package pl.ninozaur.libs.media

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.os.Build
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

/**
 * Android Auto's own session, beside the phone's, on the same player: the car gets its own buttons.
 *
 * In the service: build a second MediaLibrarySession (`setId("car")`, its player wrapped in
 * [PauseOnStopPlayer]), create [standIn] for it, route callers with [wantsCarSession] in
 * `onGetSession`, and skip the car session in `onUpdateNotification` (one notification is enough).
 */
object CarSession {
  /** Android Auto on a phone, and Android Automotive's media app. */
  val PACKAGES = setOf("com.google.android.projection.gearhead", "com.google.android.apps.automotive.media")

  fun isCar(controller: MediaSession.ControllerInfo) = controller.packageName in PACKAGES

  /**
   * Whether [controller] gets the car's session: Android Auto, and anything else that browses the
   * older way (MediaBrowserCompat), which Media3 can't tell apart from it.
   */
  fun wantsCarSession(controller: MediaSession.ControllerInfo) =
    controller.controllerVersion == MediaSession.ControllerInfo.LEGACY_CONTROLLER_VERSION || isCar(controller)

  /**
   * A stand-in for the car session's notification. Media3 gives the system's side of a session
   * (what the car reads) the buttons and commands of the session's notification connection, and
   * without one only its defaults. It's recognised by the hint Media3's own notification connects
   * with. Release it with MediaController.releaseFuture when the service ends.
   */
  fun standIn(context: Context, carSession: SessionToken): ListenableFuture<MediaController> =
    MediaController.Builder(context, carSession)
      .setConnectionHints(Bundle().apply { putBoolean("androidx.media3.session.MediaNotificationManager", true) })
      .buildAsync()

  /**
   * Player commands for the notification, the lock screen and the car: no previous/next, so the
   * skip buttons ([CarButtons.skips]) take those places.
   */
  val WITHOUT_PREVIOUS_NEXT: Player.Commands = MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS.buildUpon().removeAll(
    Player.COMMAND_SEEK_TO_PREVIOUS, Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
    Player.COMMAND_SEEK_TO_NEXT, Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
  ).build()

  /**
   * Headset and steering-wheel next/previous (and fast forward/rewind) as skips, for
   * `onMediaButtonEvent`: true when the key was one of them (handled; [back]/[forward] run once per
   * press, with the key, for logging).
   */
  fun skipKeys(intent: Intent, back: (KeyEvent) -> Unit, forward: (KeyEvent) -> Unit): Boolean {
    val key = (if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
    else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)) ?: return false
    val skip = when (key.keyCode) {
      KeyEvent.KEYCODE_MEDIA_NEXT, KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> forward
      KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD, KeyEvent.KEYCODE_MEDIA_REWIND -> back
      else -> return false
    }
    if (key.action == KeyEvent.ACTION_DOWN && key.repeatCount == 0) skip(key)
    return true
  }
}

/** The car's view of the player: the car stopping (when it's turned off, say) is a pause, so there's something to go on with. */
open class PauseOnStopPlayer(player: Player) : ForwardingPlayer(player) {
  override fun stop() = pause()
}
