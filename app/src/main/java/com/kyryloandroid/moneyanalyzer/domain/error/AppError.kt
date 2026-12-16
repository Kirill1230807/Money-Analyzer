package com.kyryloandroid.moneyanalyzer.domain.error

sealed interface AppError {
    sealed interface Validation: AppError {
        data object EmptyCategoryName: Validation
        data object CategoryAlreadyExists: Validation
        data object InvalidAmount: Validation
        data object CategoryNotSelected: Validation
    }

    sealed interface Database: AppError {
        data object ReadFailed : Database
        data object WriteFailed : Database
        data object ConstraintViolation : Database
    }

    data class Unexpected(val cause: Throwable) : AppError
}

sealed interface AppResult<out D, out E : AppError> {
    data class Success<out D>(val data: D) : AppResult<D, Nothing>
    data class Error<out E: AppError>(val error: E) : AppResult<Nothing, E>
}