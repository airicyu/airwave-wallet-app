package com.airwave.wallet.sns

import com.airwave.wallet.home.TokenSendRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Checks the name rule, the proxy body, the one-second gap, and confirm-time results.
 * These tests do not open a socket.
 */
class SnsResolveTest {
    private val key = "11111111111111111111111111111111"

    @Test
    fun finishedName() {
        assertEquals("alice.sns", SnsName.finished("  Alice.SNS "))
        assertNull(SnsName.finished("alice"))
        assertNull(SnsName.finished("alice.s"))
        assertNull(SnsName.finished("alice.sol"))
    }

    @Test
    fun proxyBody() {
        assertEquals(key, SnsProxy.parse("""{"s":"ok","result":"$key"}"""))
        assertNull(SnsProxy.parse("""{"s":"error","result":"missing"}"""))
        assertNull(SnsProxy.parse("""{"s":"ok","result":"nope"}"""))
        assertEquals("https://sdk-proxy-v2.sns.id/resolve/alice.sns", SnsProxy.url("alice.sns"))
    }

    @Test
    fun burstKeepsOneTimerAndTheGap() {
        val timer = SnsSchedule.Timer()
        repeat(1000) { timer.edit("n$it.sns") }
        assertEquals("n999.sns", timer.armed)
        assertTrue(timer.fire(1_000L, "n999.sns"))
        timer.edit("other.sns")
        assertEquals(1000L, timer.delayMs(1_000L))
        assertFalse(timer.fire(1_500L, "n999.sns"))
        assertEquals(500L, timer.delayMs(1_500L))
        assertTrue(timer.fire(2_000L, "other.sns"))
    }

    @Test
    fun confirmMismatch() {
        assertEquals(SnsSchedule.Confirm.Submit, SnsSchedule.confirm("a.sns", "a.sns", key, key))
        assertEquals(SnsSchedule.Confirm.UpdatePill, SnsSchedule.confirm("a.sns", "a.sns", key, "So11111111111111111111111111111111111111112"))
        assertEquals(SnsSchedule.Confirm.Drop, SnsSchedule.confirm("a.sns", "b.sns", key, key))
        assertEquals(SnsSchedule.Confirm.Fail, SnsSchedule.confirm("a.sns", "a.sns", key, null))
        assertFalse(TokenSendRules.confirmEnabled("1", "a.sns", 9, resolved = null))
        assertTrue(TokenSendRules.confirmEnabled("1", "a.sns", 9, resolved = key))
    }
}
