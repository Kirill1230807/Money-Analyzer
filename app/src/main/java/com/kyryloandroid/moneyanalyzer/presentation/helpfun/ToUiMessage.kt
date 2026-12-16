package com.kyryloandroid.moneyanalyzer.presentation.helpfun

import com.kyryloandroid.moneyanalyzer.domain.error.AppError

fun AppError.toUiMessage(): String = when (this) {
    AppError.Validation.EmptyCategoryName -> "Введіть назву категорії"
    AppError.Validation.CategoryAlreadyExists -> "Така категорія вже існує"
    AppError.Validation.InvalidAmount -> "Сума має бути більшою за 0"
    AppError.Validation.CategoryNotSelected -> "Оберіть категорію"
    AppError.Database.ConstraintViolation -> "Порушення обмежень бази даних"
    AppError.Database.ReadFailed -> "Не вдалося прочитати дані з бази"
    AppError.Database.WriteFailed -> "Не вдалося зберегти дані"
    is AppError.Unexpected -> "Сталася непередбачена помилка"
}