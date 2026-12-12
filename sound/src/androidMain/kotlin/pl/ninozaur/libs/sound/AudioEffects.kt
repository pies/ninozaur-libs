package pl.ninozaur.libs.sound

import android.media.audiofx.DynamicsProcessing
import android.os.Build
import android.util.Log

/**
 * A player's sound on Android's DynamicsProcessing (Android 9+; earlier phones play unprocessed):
 * an equaliser for clear speech, input gain for loudness, a compressor for even volume, and a
 * limiter so none of it clips. Levels as in [SoundLevels]; 0 is off.
 *
 * [onError] gets what couldn't be applied (by default it's logged as a warning).
 */
class AudioEffects(private val onError: (message: String, error: Exception) -> Unit = { m, e -> Log.w("AudioEffects", m, e) }) {
  private var dp: DynamicsProcessing? = null
  private var session = 0

  /** Sets the effects on [audioSession] (the player's; when it changes, the old one's effects are released). */
  fun apply(audioSession: Int, speech: Int, louder: Int, even: Int) {
    if (Build.VERSION.SDK_INT < 28 || audioSession == 0) return
    try {
      if (session != audioSession) {
        release()
        session = audioSession
      }
      if (speech == 0 && louder == 0 && even == 0) {
        dp?.enabled = false
        return
      }
      val cfg = DynamicsProcessing.Config.Builder(
        DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION, 2,
        true, EDGES.size, true, 1, false, 0, true,
      ).build()
      val p = dp ?: DynamicsProcessing(0, audioSession, cfg).also { dp = it }
      // Clear speech: the curve at half, full or one and a half strength.
      val eq = DynamicsProcessing.Eq(true, true, EDGES.size)
      EDGES.forEachIndexed { i, edge -> eq.setBand(i, DynamicsProcessing.EqBand(true, edge, SPEECH_CURVE[i] * speech / 2f)) }
      p.setPreEqAllChannelsTo(eq)
      p.setInputGainAllChannelsTo(3f * louder)
      // Even volume: light 2:1, medium 3:1, strong 5:1, each made up so speech comes out about as loud.
      val (ratio, threshold, makeup) = when (even) {
        1 -> Triple(2f, -30f, 4f)
        2 -> Triple(3f, -28f, 6f)
        3 -> Triple(5f, -32f, 9f)
        else -> Triple(1f, 0f, 0f)
      }
      val band = DynamicsProcessing.MbcBand(even > 0, 20000f, 5f, 120f, ratio, threshold, 6f, -90f, 1f, 0f, makeup)
      p.setMbcAllChannelsTo(DynamicsProcessing.Mbc(true, true, 1).apply { setBand(0, band) })
      p.setLimiterAllChannelsTo(DynamicsProcessing.Limiter(true, true, 0, 1f, 60f, 10f, -2f, 0f))
      p.enabled = true
    } catch (e: Exception) {
      onError("Can't apply speech=$speech louder=$louder even=$even", e)
    }
  }

  fun release() {
    dp?.release()
    dp = null
    session = 0
  }

  companion object {
    /** Band upper edges (Hz) and the clear-speech curve (dB at medium): no rumble, more presence, softer sibilants. */
    private val EDGES = listOf(90f, 250f, 650f, 1600f, 3200f, 5200f, 8000f, 20000f)
    private val SPEECH_CURVE = listOf(-12f, -4f, -1f, 0f, 3f, 3.5f, 0f, -2f)
  }
}
