package com.example.myapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TileView(value: Int, modifier: Modifier = Modifier) {
    val backgroundColor = when (value) {
        2 -> Color(0xFFEEE4DA)
        3 -> Color(0xFFF2B179) // Color for 3
        4 -> Color(0xFFEDE0C8)
        6 -> Color(0xFFF59563) // Color for 6 (3*2)
        8 -> Color(0xFFF2B179)
        12 -> Color(0xFFF67C5F) // Color for 12 (3*4)
        16 -> Color(0xFFF59563)
        24 -> Color(0xFFF65E3B) // Color for 24 (3*8)
        32 -> Color(0xFFF67C5F)
        48 -> Color(0xFFEDCF72) // Color for 48 (3*16)
        64 -> Color(0xFFF65E3B)
        128 -> Color(0xFFEDCF72)
        256 -> Color(0xFFEDCC61)
        512 -> Color(0xFFEDC850)
        1024 -> Color(0xFFEDC53F)
        2048 -> Color(0xFFEDC22E)
        else -> Color(0xFFCDC1B4) // Empty tile
    }
    val textColor = if (value <= 4) Color(0xFF776E65) else Color.White

    Box(
        modifier = modifier
            .size(80.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        if (value > 0) {
            Text(
                text = "$value",
                fontSize = 24.sp,
                color = textColor
            )
        }
    }
}
