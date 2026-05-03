package com.portosdev.pruebaredeban.presentation.components


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portosdev.pruebaredeban.presentation.ui.theme.ErrorRedBg
import com.portosdev.pruebaredeban.presentation.ui.theme.ErrorRedText
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray100
import com.portosdev.pruebaredeban.presentation.ui.theme.Gray900

@Composable
fun NumPad (
    modifier: Modifier = Modifier,
    onNumberClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    onDeleteClick: () -> Unit
){
    val keys = listOf(
        "1", "2", "3",
        "4", "5", "6",
        "7", "8", "9",
        "C", "0", "DEL"
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        items(keys) { key ->
            when (key) {
                "C" -> {
                    NumpadButton(
                        text = "C",
                        backgroundColor = ErrorRedBg,
                        textColor = ErrorRedText,
                        onClick = onClearClick
                    )
                }
                "DEL" -> {
                    NumpadDeleteButton(
                        backgroundColor = Gray100,
                        iconColor = Gray900,
                        onClick = onDeleteClick
                    )
                }
                else -> {
                    NumpadButton(
                        text = key,
                        backgroundColor = Gray100,
                        textColor = Gray900,
                        onClick = { onNumberClick(key.toInt()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NumpadButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .height(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

@Composable
private fun NumpadDeleteButton(
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .height(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Borrar último dígito",
                tint = iconColor,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}