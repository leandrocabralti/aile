package com.aile.domain.common

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AppResultTest {

    @Test
    fun map_transformsSuccessValue() {
        val result: AppResult<Int> = AppResult.Success(2)

        val mapped = result.map { it * 10 }

        assertEquals(AppResult.Success(20), mapped)
    }

    @Test
    fun map_preservesErrorWithoutCallingTransform() {
        val failure = IllegalStateException("boom")
        val result: AppResult<Int> = AppResult.Error(failure)
        var transformCalled = false

        val mapped = result.map {
            transformCalled = true
            it * 10
        }

        assertEquals(AppResult.Error(failure), mapped)
        assertTrue(!transformCalled)
    }

    @Test
    fun fold_executesMatchingBranch() {
        val successText = AppResult.Success("ok").fold(
            onSuccess = { "value:$it" },
            onError = { "error:${it.message}" }
        )
        val errorText = AppResult.Error(IllegalArgumentException("bad")).fold(
            onSuccess = { "value:$it" },
            onError = { "error:${it.message}" }
        )

        assertEquals("value:ok", successText)
        assertEquals("error:bad", errorText)
    }

    @Test
    fun runResultCatching_wrapsSuccessAndExceptions() {
        val success = runResultCatching { "hello" }
        val failure = IllegalStateException("failed")
        val error = runResultCatching<String> { throw failure }

        assertEquals(AppResult.Success("hello"), success)
        assertTrue(error is AppResult.Error)
        assertSame(failure, (error as AppResult.Error).exception)
    }

    @Test(expected = CancellationException::class)
    fun runResultCatching_rethrowsCancellationException() {
        runResultCatching {
            throw CancellationException("cancelled")
        }
    }
}
