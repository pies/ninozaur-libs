package pl.ninozaur.libs.sound

/** How far to step back when playback resumes after [pausedMs]: a little after a short pause, more after a long one. */
fun smartRewindMs(pausedMs: Long): Long = when {
  pausedMs < 30_000 -> 0
  pausedMs < 5 * 60_000 -> 3_000
  pausedMs < 60 * 60_000 -> 8_000
  pausedMs < 24 * 60 * 60_000L -> 15_000
  pausedMs < 7 * 24 * 60 * 60_000L -> 30_000
  else -> 60_000
}
