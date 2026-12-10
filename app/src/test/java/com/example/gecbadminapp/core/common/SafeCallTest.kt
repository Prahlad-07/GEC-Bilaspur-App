/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-03
 */
package com.example.gecbadminapp.core.common

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SafeCallTest {

    @Test
    fun successfulBlockReturnsItsValue() = runTest {
        val result = safeCall { 42 }

        assertEquals(42, result.getOrNull())
    }

    @Test
    fun thrownExceptionBecomesAFailure() = runTest {
        val failure = IllegalArgumentException("bad input")

        val result = safeCall<Int> { throw failure }

        assertTrue(result.isFailure)
        assertSame(failure, result.exceptionOrNull())
    }

    @Test
    fun cancellationIsNeverSwallowed() = runTest {
        try {
            safeCall<Int> { throw CancellationException("cancelled") }
            fail("Cancellation must be rethrown")
        } catch (expected: CancellationException) {
            assertEquals("cancelled", expected.message)
        }
    }
}
