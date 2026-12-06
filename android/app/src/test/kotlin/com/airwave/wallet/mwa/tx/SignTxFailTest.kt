package com.airwave.wallet.mwa.tx

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SignTxFailTest {
    @Test
    fun shortReasonUsesLastErrorLineAndTruncates() {
        val long = "Error: " + "x".repeat(130)
        assertEquals("Error: first", SignTxFail.shortReason(listOf("noise", "Program log: Error: first"), null))
        assertEquals("Error: " + "x".repeat(110) + "…", SignTxFail.shortReason(listOf(long), null))
    }

    @Test
    fun shortReasonFallsBackToCompactErr() {
        val huge = "\"" + "y".repeat(90) + "\""
        assertEquals("{\"InstructionError\":1}", SignTxFail.shortReason(emptyList(), "{\"InstructionError\":1}"))
        assertEquals(huge.take(77) + "…", SignTxFail.shortReason(emptyList(), huge))
        assertNull(SignTxFail.shortReason(emptyList(), "{}"))
        assertNull(SignTxFail.shortReason(emptyList(), null))
    }

    @Test
    fun quoteAndPrettyStayStrings() {
        assertEquals("\"BlockhashNotFound\"", SignTxFail.pretty("BlockhashNotFound"))
        assertEquals("\"a\\\"b\"", SignTxFail.compact("a\"b"))
    }

    @Test
    fun snapshotJoinsPrettyErrAndTail() {
        val logs = (1..25).map { "line $it" }
        assertEquals(20, SignTxFail.tail(logs).size)
        val text = SignTxFail.snapshot("\"BlockhashNotFound\"", logs)
        assertEquals("\"BlockhashNotFound\"\n\n" + (6..25).joinToString("\n") { "line $it" }, text)
        assertEquals("only logs", SignTxFail.snapshot("", listOf("only logs")))
    }

    @Test
    fun openSheetKeepsSnapshotWhenCardReasonChanges() {
        val opened = SignTxFail.snapshot(SignTxFail.pretty("Old"), listOf("Error: old"))
        val laterCard = SignTxFail.shortReason(listOf("Error: new"), SignTxFail.compact("New"))
        assertEquals("\"Old\"\n\nError: old", opened)
        assertEquals("Error: new", laterCard)
    }
}
