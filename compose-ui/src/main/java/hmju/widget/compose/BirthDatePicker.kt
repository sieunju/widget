package hmju.widget.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WheelSpacing = 24.dp

/**
 * Description : 년 / 월 / 일 휠 세 개로 생년월일을 고른다.
 *
 * Created by juhongmin on 2027. 1. 1.
 */
@Composable
fun BirthDatePicker(
    date: BirthDate,
    onDateChange: (BirthDate) -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = WheelPickerDefaults.TextColor,
    dividerColor: Color = WheelPickerDefaults.DividerColor,
    hapticEnabled: Boolean = true,
    showArrows: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WheelSpacing)
    ) {
        val wheelModifier = Modifier.weight(1f)
        val firstYear = BirthDate.YEAR_RANGE.first
        val firstMonth = BirthDate.MONTH_RANGE.first

        VerticalWheelPicker(
            itemCount = BirthDate.YEAR_RANGE.count(),
            selectedIndex = date.year - firstYear,
            onSelectedIndexChange = { onDateChange(date.withYear(firstYear + it)) },
            label = { (firstYear + it).toString() },
            modifier = wheelModifier,
            textColor = textColor,
            dividerColor = dividerColor,
            hapticEnabled = hapticEnabled,
            showArrows = showArrows
        )
        VerticalWheelPicker(
            itemCount = BirthDate.MONTH_RANGE.count(),
            selectedIndex = date.month - firstMonth,
            onSelectedIndexChange = { onDateChange(date.withMonth(firstMonth + it)) },
            label = { twoDigits(firstMonth + it) },
            modifier = wheelModifier,
            textColor = textColor,
            dividerColor = dividerColor,
            hapticEnabled = hapticEnabled,
            showArrows = showArrows
        )
        VerticalWheelPicker(
            itemCount = BirthDate.daysInMonth(date.year, date.month),
            selectedIndex = date.day - 1,
            onSelectedIndexChange = { onDateChange(date.copy(day = it + 1)) },
            label = { twoDigits(it + 1) },
            modifier = wheelModifier,
            textColor = textColor,
            dividerColor = dividerColor,
            hapticEnabled = hapticEnabled,
            showArrows = showArrows
        )
    }
}

private fun twoDigits(value: Int): String = value.toString().padStart(2, '0')
