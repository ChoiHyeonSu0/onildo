package com.likelion.onildo.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likelion.onildo.ui.theme.textBoldPurple

@Composable
fun TrueFalseButtonRow(
    trueText: String,
    trueOnClick: () -> Unit,
    falseText: String,
    falseOnClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {

        Button(
            onClick =  trueOnClick,
            modifier = Modifier.size(width = 120.dp, height = 60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = textBoldPurple),
            shape = RoundedCornerShape(30.dp)
        ) {
            Text(trueText, fontSize = 18.sp, color = Color.White)
        }


        Button(
            onClick = falseOnClick,
            modifier = Modifier.size(width = 120.dp, height = 60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E)),
            shape = RoundedCornerShape(30.dp)
        ) {
            Text(falseText, fontSize = 18.sp, color = Color.White)
        }
    }
}