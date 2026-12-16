package com.kyryloandroid.moneyanalyzer.data.local.helpfun

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeDbCallTest {

    @Test
    fun `safeDbCall returns Success when block completes normally`() = runTest {
        val result = safeDbCall { 123L }

        assertEquals(AppResult.Success(123L), result)
    }

    @Test(expected = CancellationException::class)
    fun `safeDbCall rethrows CancellationException`() = runTest {
        safeDbCall<Unit> {
            throw CancellationException("cancelled")
        }
    }

    @Test
    fun `safeDbCall returns ConstraintViolation on SQLiteConstraintException`() = runTest {
        val exception = mockk<SQLiteConstraintException>(relaxed = true)

        val result = safeDbCall<Long> {
            throw exception
        }

        assertEquals(AppResult.Error(AppError.Database.ConstraintViolation), result)
    }

    @Test
    fun `safeDbCall returns WriteFailed on SQLiteException`() = runTest {
        val exception = mockk<SQLiteException>(relaxed = true)

        val result = safeDbCall<Long> {
            throw exception
        }

        assertEquals(AppResult.Error(AppError.Database.WriteFailed), result)
    }

    @Test
    fun `safeDbCall returns Unexpected on generic Exception`() = runTest {
        val cause = IllegalStateException("Unexpected failure")

        val result = safeDbCall<Long> {
            throw cause
        }

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.Unexpected)
        assertSame(cause, (error as AppError.Unexpected).cause)
    }
}
