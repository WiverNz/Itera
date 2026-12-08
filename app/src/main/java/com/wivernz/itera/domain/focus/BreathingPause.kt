package com.wivernz.itera.domain.focus

enum class BreathingMode { GENTLE, BOX }
enum class BreathingPhase { INHALE, HOLD_IN, EXHALE, HOLD_OUT }

/** Foreground-only pacing. Callers supply monotonic elapsed time. */
data class BreathingPause(
    val durationSeconds: Int = 60,
    val startedAt: Long? = null,
    val mode: BreathingMode = BreathingMode.GENTLE
) {
    fun start(now: Long) = copy(startedAt = now)
    fun stop() = copy(startedAt = null)
    fun elapsed(now: Long): Long = startedAt?.let { (now - it).coerceAtLeast(0) } ?: 0
    fun ended(now: Long) = startedAt != null && elapsed(now) >= durationSeconds * 1000L
    fun phase(now: Long): BreathingPhase {
        val step = elapsed(now) / 4000L
        return if (mode == BreathingMode.BOX) {
            BreathingPhase.entries[(step % 4).toInt()]
        } else if (step % 2 == 0L) {
            BreathingPhase.INHALE
        } else {
            BreathingPhase.EXHALE
        }
    }
    fun inhaling(now: Long) = phase(now) == BreathingPhase.INHALE
    fun expansion(now: Long): Float {
        val fraction = (elapsed(now) % 4000L) / 4000f
        return when (phase(now)) {
            BreathingPhase.INHALE -> fraction
            BreathingPhase.HOLD_IN -> 1f
            BreathingPhase.EXHALE -> 1f - fraction
            BreathingPhase.HOLD_OUT -> 0f
        }
    }
}
