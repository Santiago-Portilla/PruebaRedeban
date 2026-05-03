package com.portosdev.pruebaredeban.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portosdev.pruebaredeban.presentation.ui.theme.Blue300
import com.portosdev.pruebaredeban.presentation.ui.theme.BluePrimary

@Composable
fun AuthorizeButton(
    amount: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnabled = amount != "0" && amount.isNotEmpty()
    Button(
        onClick = onClick,
        enabled = isEnabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BluePrimary,
            contentColor = Color.White,
            disabledContainerColor = Blue300,
            disabledContentColor = Color.White.copy(alpha = 0.9f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 2.dp,
            disabledElevation = 0.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Text(
            text = "Autorizar Pago",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
