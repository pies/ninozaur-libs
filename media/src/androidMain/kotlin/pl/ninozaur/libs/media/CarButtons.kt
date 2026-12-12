package pl.ninozaur.libs.media

import android.os.Bundle
import androidx.media3.common.Player
import androidx.media3.session.CommandButton
import androidx.media3.session.SessionCommand
import kotlin.math.abs

/**
 * Buttons for the system's media controls and Android Auto. Car buttons are icons only, so each
 * state of a sound option has its own icon. The apps give the names (spoken, and shown on long press).
 */
object CarButtons {
  /** The speeds [speed] has a numbered icon for (other speeds get a dial). */
  val SPEEDS = listOf(0.9f, 1f, 1.1f, 1.2f, 1.3f, 1.5f, 1.75f, 2f)

  /** Back and forward by the skip lengths, where previous and next would be. */
  fun skips(backMs: Long, forwardMs: Long, backName: String, forwardName: String): List<CommandButton> = listOf(
    CommandButton.Builder(skipIcon(backMs, back = true)).setPlayerCommand(Player.COMMAND_SEEK_BACK)
      .setDisplayName(backName).setSlots(CommandButton.SLOT_BACK).build(),
    CommandButton.Builder(skipIcon(forwardMs, back = false)).setPlayerCommand(Player.COMMAND_SEEK_FORWARD)
      .setDisplayName(forwardName).setSlots(CommandButton.SLOT_FORWARD).build(),
  )

  /** Clear speech: off (all three bars dim), then one to three solid bars. */
  fun speech(level: Int, name: String, command: String) = custom(SPEECH[level.coerceIn(0, SPEECH.lastIndex)], name, command)

  /** Louder: off to +12 dB, none to four solid steps. */
  fun louder(level: Int, name: String, command: String) = custom(LOUDER[level.coerceIn(0, LOUDER.lastIndex)], name, command)

  /** The speed as a number (for [SPEEDS]; others a dial). */
  fun speed(speed: Float, name: String, command: String) =
    custom(SPEED.entries.firstOrNull { abs(it.key - speed) < 0.01f }?.value ?: R.drawable.ic_car_speed_dial, name, command)

  /** The next speed of [SPEEDS] after [now], round to the first. */
  fun nextSpeed(now: Float) = SPEEDS.firstOrNull { it > now + 0.01f } ?: SPEEDS.first()

  /** A button with an icon of the app's (or this library's) for a custom session command. */
  fun custom(icon: Int, name: String, command: String): CommandButton = CommandButton.Builder(CommandButton.ICON_UNDEFINED)
    .setCustomIconResId(icon).setDisplayName(name).setSessionCommand(SessionCommand(command, Bundle.EMPTY)).build()

  /** A button with one of Media3's icons, under "more" (not beside play, which previous/next icons would claim). */
  fun overflow(icon: Int, name: String, command: String): CommandButton = CommandButton.Builder(icon).setSlots(CommandButton.SLOT_OVERFLOW)
    .setDisplayName(name).setSessionCommand(SessionCommand(command, Bundle.EMPTY)).build()

  private val SPEECH = listOf(R.drawable.ic_car_speech_0, R.drawable.ic_car_speech_1, R.drawable.ic_car_speech_2, R.drawable.ic_car_speech_3)
  private val LOUDER = listOf(R.drawable.ic_car_louder_0, R.drawable.ic_car_louder_1, R.drawable.ic_car_louder_2, R.drawable.ic_car_louder_3, R.drawable.ic_car_louder_4)
  private val SPEED = mapOf(
    0.9f to R.drawable.ic_car_speed_0_9, 1f to R.drawable.ic_car_speed_1_0, 1.1f to R.drawable.ic_car_speed_1_1, 1.2f to R.drawable.ic_car_speed_1_2,
    1.3f to R.drawable.ic_car_speed_1_3, 1.5f to R.drawable.ic_car_speed_1_5, 1.75f to R.drawable.ic_car_speed_1_75, 2f to R.drawable.ic_car_speed_2_0,
  )

  private fun skipIcon(ms: Long, back: Boolean) = when (ms) {
    5_000L -> if (back) CommandButton.ICON_SKIP_BACK_5 else CommandButton.ICON_SKIP_FORWARD_5
    10_000L -> if (back) CommandButton.ICON_SKIP_BACK_10 else CommandButton.ICON_SKIP_FORWARD_10
    15_000L -> if (back) CommandButton.ICON_SKIP_BACK_15 else CommandButton.ICON_SKIP_FORWARD_15
    30_000L -> if (back) CommandButton.ICON_SKIP_BACK_30 else CommandButton.ICON_SKIP_FORWARD_30
    else -> if (back) CommandButton.ICON_SKIP_BACK else CommandButton.ICON_SKIP_FORWARD
  }
}
