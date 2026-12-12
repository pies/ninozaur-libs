package pl.ninozaur.libs.sound

/**
 * The levels [AudioEffects] knows for each option; 0 is off. The apps name them (and add skip
 * silence, which is the player's own switch, not an effect).
 */
object SoundLevels {
  /** Clear speech: gentle, medium, strong. */
  const val SPEECH_MAX = 3
  /** Louder: +3, +6, +9, +12 dB. */
  const val LOUDER_MAX = 4
  /** Even volume: light, medium, strong. */
  const val EVEN_MAX = 3
}
