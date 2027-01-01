package hmju.widget.compose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BirthDateTest {

    @Test
    fun `윤년 규칙에 따라 2월 일수를 계산한다`() {
        assertEquals(29, BirthDate.daysInMonth(2024, 2))
        assertEquals(29, BirthDate.daysInMonth(2000, 2))
        assertEquals(28, BirthDate.daysInMonth(1900, 2))
        assertEquals(28, BirthDate.daysInMonth(2100, 2))
        assertEquals(28, BirthDate.daysInMonth(2023, 2))
    }

    @Test
    fun `월별 일수를 계산한다`() {
        val days = BirthDate.MONTH_RANGE.map { BirthDate.daysInMonth(2023, it) }

        assertEquals(listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31), days)
    }

    @Test
    fun `월을 바꾸면 없는 일자는 말일로 맞춘다`() {
        assertEquals(BirthDate(2023, 2, 28), BirthDate(2023, 1, 31).withMonth(2))
        assertEquals(BirthDate(2023, 4, 30), BirthDate(2023, 3, 31).withMonth(4))
    }

    @Test
    fun `윤일에서 평년으로 바꾸면 28일이 된다`() {
        assertEquals(BirthDate(2023, 2, 28), BirthDate(2024, 2, 29).withYear(2023))
    }

    @Test
    fun `유효한 일자는 유지한다`() {
        assertEquals(BirthDate(1990, 6, 15), BirthDate(1990, 5, 15).withMonth(6))
    }

    @Test
    fun `범위를 벗어나거나 없는 날짜는 생성할 수 없다`() {
        assertThrows(IllegalArgumentException::class.java) { BirthDate(1899, 12, 31) }
        assertThrows(IllegalArgumentException::class.java) { BirthDate(2101, 1, 1) }
        assertThrows(IllegalArgumentException::class.java) { BirthDate(2000, 13, 1) }
        assertThrows(IllegalArgumentException::class.java) { BirthDate(2023, 2, 29) }
    }
}
