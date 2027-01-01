package hmju.widget.compose

import androidx.compose.runtime.Immutable

/**
 * Description : 생년월일. 존재하지 않는 날짜는 생성할 수 없다.
 *
 * Created by juhongmin on 2027. 1. 1.
 */
@Immutable
data class BirthDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    init {
        require(year in YEAR_RANGE) { "year 는 $YEAR_RANGE 범위여야 합니다: $year" }
        require(month in MONTH_RANGE) { "month 는 $MONTH_RANGE 범위여야 합니다: $month" }
        require(day in 1..daysInMonth(year, month)) { "존재하지 않는 날짜입니다: $year-$month-$day" }
    }

    /** 년도를 바꾼다. 해당 월에 없는 일자는 말일로 맞춘다. */
    fun withYear(year: Int): BirthDate = coerceDay(year, month, day)

    /** 월을 바꾼다. 해당 월에 없는 일자는 말일로 맞춘다. */
    fun withMonth(month: Int): BirthDate = coerceDay(year, month, day)

    companion object {
        val YEAR_RANGE = 1900..2100
        val MONTH_RANGE = 1..12

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            2 -> if (isLeapYear(year)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }

        private fun isLeapYear(year: Int): Boolean =
            year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

        private fun coerceDay(year: Int, month: Int, day: Int): BirthDate =
            BirthDate(year, month, day.coerceAtMost(daysInMonth(year, month)))
    }
}
