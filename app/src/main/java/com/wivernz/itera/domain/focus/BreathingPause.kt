package com.wivernz.itera.domain.focus

/** Foreground-only, no-hold pacing. Callers supply monotonic elapsed time, never wall-clock time. */
data class BreathingPause(val durationSeconds: Int = 60, val startedAt: Long? = null) {
    fun start(now: Long) = copy(startedAt = now)
    fun stop() = copy(startedAt = null)
    fun elapsed(now: Long): Long = startedAt?.let { (now - it).coerceAtLeast(0) } ?: 0
    fun ended(now: Long) = startedAt != null && elapsed(now) >= durationSeconds * 1000L
    fun inhaling(now: Long) = (elapsed(now) / 4000L) % 2 == 0L
    fun expansion(now: Long): Float {
        val phase = (elapsed(now) % 4000L) / 4000f
        return if (inhaling(now)) phase else 1f - phase
    }
}
