package com.barmajaa.munazzimmeemalef.presentation

import kotlinx.coroutines.CancellationException
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class CoroutineCancellationTest {
    @Test
    fun rethrowsCancellationException() {
        val cancellation = CancellationException("cancelled")

        assertSame(
            cancellation,
            assertFailsWith<CancellationException> { cancellation.rethrowIfCancellation() },
        )
    }

    @Test
    fun ignoresRegularExceptions() {
        IllegalStateException("failure").rethrowIfCancellation()
    }
}