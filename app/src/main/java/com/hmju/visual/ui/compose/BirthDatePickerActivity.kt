package com.hmju.visual.ui.compose

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hmju.widget.compose.BirthDate
import hmju.widget.compose.BirthDatePicker

/**
 * Description : [BirthDatePicker] 동작 확인용 샘플 화면
 *
 * Created by juhongmin on 2027. 1. 1.
 */
internal class BirthDatePickerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BirthDateScreen() }
    }
}

private val BirthDateSaver = listSaver<BirthDate, Int>(
    save = { listOf(it.year, it.month, it.day) },
    restore = { BirthDate(it[0], it[1], it[2]) }
)

@Composable
private fun BirthDateScreen() {
    var date by rememberSaveable(stateSaver = BirthDateSaver) {
        mutableStateOf(BirthDate(2000, 1, 1))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicText(
            text = "${date.year}년 ${date.month}월 ${date.day}일",
            style = TextStyle(color = Color.Black, fontSize = 22.sp),
            modifier = Modifier.padding(bottom = 24.dp)
        )
        BirthDatePicker(date = date, onDateChange = { date = it })
    }
}
