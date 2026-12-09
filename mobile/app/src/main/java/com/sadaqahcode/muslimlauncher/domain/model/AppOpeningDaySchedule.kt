package com.sadaqahcode.muslimlauncher.domain.model

import java.time.LocalTime

enum class AppOpeningDayPart { EarlyHours, Morning, Midday, LateAfternoon, Night }

@ConsistentCopyVisibility
data class AppOpeningDaySchedule private constructor(private val starts: List<Int>) {
    fun start(part: AppOpeningDayPart): LocalTime = timeAt(starts[part.ordinal])

    fun end(part: AppOpeningDayPart): LocalTime =
        timeAt(starts[(part.ordinal + 1) % starts.size])

    fun partAt(time: LocalTime): AppOpeningDayPart {
        val minute = time.hour * 60 + time.minute
        return AppOpeningDayPart.entries.minBy { Math.floorMod(minute - starts[it.ordinal], MINUTES_PER_DAY) }
    }

    fun withStart(part: AppOpeningDayPart, time: LocalTime): AppOpeningDaySchedule? {
        val updated = starts.toMutableList()
        updated[part.ordinal] = time.hour * 60 + time.minute
        return fromStarts(updated)
    }

    internal fun encode(): String = starts.joinToString(",")

    companion object {
        private const val MINUTES_PER_DAY = 24 * 60

        // CLDR v48 boundaries adapted to the five app-opening phrases.
        fun defaultFor(language: AppLanguage): AppOpeningDaySchedule {
            val hours = when (language) {
                AppLanguage.Indonesian -> listOf(0, 3, 10, 15, 18)
                AppLanguage.English -> listOf(0, 5, 12, 18, 21)
                AppLanguage.Malay -> listOf(0, 1, 12, 14, 19)
                AppLanguage.Arabic -> listOf(3, 6, 12, 13, 18)
                AppLanguage.Hindi -> listOf(0, 4, 12, 16, 20)
                AppLanguage.Urdu -> listOf(0, 4, 12, 16, 20)
            }
            return AppOpeningDaySchedule(hours.map { it * 60 })
        }

        internal fun decode(value: String): AppOpeningDaySchedule? {
            val starts = value.split(',').map { it.toIntOrNull() ?: return null }
            return fromStarts(starts)
        }

        private fun fromStarts(starts: List<Int>): AppOpeningDaySchedule? {
            if (starts.size != AppOpeningDayPart.entries.size ||
                starts.any { it !in 0 until MINUTES_PER_DAY } ||
                starts.distinct().size != starts.size
            ) return null

            val wraps = starts.indices.count { starts[it] > starts[(it + 1) % starts.size] }
            return starts.takeIf { wraps == 1 }?.let(::AppOpeningDaySchedule)
        }

        private fun timeAt(minutes: Int): LocalTime = LocalTime.of(minutes / 60, minutes % 60)
    }
}
