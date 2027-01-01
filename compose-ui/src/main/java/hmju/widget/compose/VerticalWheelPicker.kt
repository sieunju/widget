package hmju.widget.compose

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

private const val VISIBLE_ITEM_COUNT = 3
private const val UNSELECTED_ALPHA = 0.25f
private const val DISABLED_ARROW_ALPHA = 0.3f
private val DividerThickness = 2.dp
private val ArrowTouchHeight = 40.dp
private val ArrowWidth = 20.dp
private val ArrowHeight = 10.dp
private val ArrowColor = Color(0xFF999999)

/** [VerticalWheelPicker] 의 색상과 크기 기본값 */
object WheelPickerDefaults {
    val TextColor = Color.Black
    val DividerColor = Color(0xFF6EC1E4)
    val ItemHeight = 56.dp
}

/**
 * Description : 위아래로 돌려 값을 고르는 휠. 가운데 항목이 선택값이다.
 *
 * 선택값은 호출하는 쪽이 소유한다. 스크롤이 멈추면 [onSelectedIndexChange] 로 알려준다.
 * [showArrows] 가 false 면 위아래 화살표와 그 영역을 없애고 스크롤로만 고른다.
 * [hapticEnabled] 면 스크롤 중 가운데 항목이 바뀔 때마다 진동한다. 기기의 터치 진동 설정을 따른다.
 *
 * Created by juhongmin on 2027. 1. 1.
 */
@Composable
fun VerticalWheelPicker(
    itemCount: Int,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    label: (Int) -> String,
    modifier: Modifier = Modifier,
    itemHeight: Dp = WheelPickerDefaults.ItemHeight,
    textColor: Color = WheelPickerDefaults.TextColor,
    dividerColor: Color = WheelPickerDefaults.DividerColor,
    hapticEnabled: Boolean = true,
    showArrows: Boolean = true
) {
    require(selectedIndex in 0 until itemCount) {
        "selectedIndex($selectedIndex) 는 0 until $itemCount 범위여야 합니다"
    }
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val scope = rememberCoroutineScope()
    val itemHeightPx = with(LocalDensity.current) { itemHeight.roundToPx() }
    val centeredIndex by remember(state, itemHeightPx) {
        derivedStateOf {
            val next = if (state.firstVisibleItemScrollOffset > itemHeightPx / 2) 1 else 0
            state.firstVisibleItemIndex + next
        }
    }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelectedIndexChange by rememberUpdatedState(onSelectedIndexChange)
    val currentHapticEnabled by rememberUpdatedState(hapticEnabled)
    val view = LocalView.current

    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }
            // 최초 값은 사용자의 스크롤이 아니므로 알리지 않는다
            .drop(1)
            .filter { isScrolling -> !isScrolling }
            .collect {
                if (centeredIndex != currentSelectedIndex) {
                    currentOnSelectedIndexChange(centeredIndex)
                }
            }
    }
    LaunchedEffect(state, view) {
        snapshotFlow { centeredIndex }
            .drop(1)
            .collect {
                // 외부 값 변경으로 휠 위치를 맞출 때는 진동하지 않는다
                if (currentHapticEnabled && state.isScrollInProgress) {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                }
            }
    }
    // 외부에서 선택값이나 항목 수가 바뀌면 휠 위치를 맞춘다
    LaunchedEffect(selectedIndex, itemCount) {
        if (!state.isScrollInProgress && centeredIndex != selectedIndex) {
            state.scrollToItem(selectedIndex)
        }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (showArrows) {
            WheelArrow(
                pointsUp = true,
                enabled = centeredIndex > 0,
                contentDescription = stringResource(R.string.wheel_picker_previous),
                onClick = {
                    scope.launch { state.animateScrollToItem((centeredIndex - 1).coerceAtLeast(0)) }
                }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * VISIBLE_ITEM_COUNT)
        ) {
            LazyColumn(
                state = state,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = itemHeight),
                flingBehavior = rememberSnapFlingBehavior(lazyListState = state),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(itemCount) { index ->
                    val color = if (index == centeredIndex) {
                        textColor
                    } else {
                        textColor.copy(alpha = UNSELECTED_ALPHA)
                    }
                    Box(
                        modifier = Modifier.height(itemHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            text = label(index),
                            style = TextStyle(color = color, fontSize = 24.sp)
                        )
                    }
                }
            }
            WheelDivider(color = dividerColor, offsetY = itemHeight)
            WheelDivider(color = dividerColor, offsetY = itemHeight * 2)
        }
        if (showArrows) {
            WheelArrow(
                pointsUp = false,
                enabled = centeredIndex < itemCount - 1,
                contentDescription = stringResource(R.string.wheel_picker_next),
                onClick = {
                    scope.launch {
                        state.animateScrollToItem((centeredIndex + 1).coerceAtMost(itemCount - 1))
                    }
                }
            )
        }
    }
}

@Composable
private fun WheelDivider(color: Color, offsetY: Dp) {
    Box(
        modifier = Modifier
            .offset(y = offsetY - DividerThickness / 2)
            .fillMaxWidth()
            .height(DividerThickness)
            .background(color)
    )
}

@Composable
private fun WheelArrow(
    pointsUp: Boolean,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ArrowTouchHeight)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(width = ArrowWidth, height = ArrowHeight)
        ) {
            val tipY = if (pointsUp) 0f else size.height
            val baseY = size.height - tipY
            val path = Path().apply {
                moveTo(size.width / 2, tipY)
                lineTo(size.width, baseY)
                lineTo(0f, baseY)
                close()
            }
            drawPath(path, ArrowColor, alpha = if (enabled) 1f else DISABLED_ARROW_ALPHA)
        }
    }
}
