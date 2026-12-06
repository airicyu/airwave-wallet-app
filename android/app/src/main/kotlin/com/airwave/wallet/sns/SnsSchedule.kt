package com.airwave.wallet.sns

/**
 * Decides the resolve gap and what a confirm-time result may do.
 * It does not sleep or open a connection.
 */
object SnsSchedule {
    const val GAP_MS = 1000L

    /** Milliseconds until the next resolve may start. */
    fun waitMs(now: Long, lastLookupAt: Long): Long = maxOf(0L, GAP_MS - (now - lastLookupAt))

    /**
     * One in-memory timer. Each edit replaces the armed name.
     * [fire] is true only when that name is still armed, and it stamps [lastLookupAt].
     */
    class Timer {
        var lastLookupAt: Long = 0L
            private set
        var armed: String? = null
            private set

        fun edit(name: String?) {
            armed = name
        }

        fun delayMs(now: Long): Long = waitMs(now, lastLookupAt)

        fun fire(now: Long, name: String): Boolean {
            if (armed != name) return false
            lastLookupAt = now
            return true
        }
    }

    /** What to do with a confirm-time body for the field text captured at the tap. */
    enum class Confirm {
        Submit,
        UpdatePill,
        Fail,
        Drop,
    }

    fun confirm(tap: String, current: String, pill: String?, parsed: String?): Confirm {
        if (tap != current) return Confirm.Drop
        if (parsed == null) return Confirm.Fail
        if (parsed != pill) return Confirm.UpdatePill
        return Confirm.Submit
    }
}
