package com.kyryloandroid.moneyanalyzer.data.local.helpfun

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import kotlinx.coroutines.CancellationException

suspend inline fun <T> safeDbCall(block: () -> T): AppResult<T, AppError> {
    return try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: SQLiteConstraintException) {
        AppResult.Error(AppError.Database.ConstraintViolation)
    } catch (e: SQLiteException) {
        AppResult.Error(AppError.Database.WriteFailed)
    } catch (e: Exception) {
        AppResult.Error(AppError.Unexpected(e))
    }
}