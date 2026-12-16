package com.kyryloandroid.moneyanalyzer.presentation.helpfun

import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class ToUiMessageTest {

    @Test
    fun `toUiMessage maps every AppError variant to expected user-facing text`() {
        assertEquals("Введіть назву категорії", AppError.Validation.EmptyCategoryName.toUiMessage())
        assertEquals("Така категорія вже існує", AppError.Validation.CategoryAlreadyExists.toUiMessage())
        assertEquals("Сума має бути більшою за 0", AppError.Validation.InvalidAmount.toUiMessage())
        assertEquals("Оберіть категорію", AppError.Validation.CategoryNotSelected.toUiMessage())
        assertEquals("Порушення обмежень бази даних", AppError.Database.ConstraintViolation.toUiMessage())
        assertEquals("Не вдалося прочитати дані з бази", AppError.Database.ReadFailed.toUiMessage())
        assertEquals("Не вдалося зберегти дані", AppError.Database.WriteFailed.toUiMessage())
        assertEquals("Сталася непередбачена помилка", AppError.Unexpected(RuntimeException("boom")).toUiMessage())
    }
}
