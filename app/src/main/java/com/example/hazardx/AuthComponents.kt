package com.example.hazardx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.example.hazardx.ui.theme.DeepCharcoal
import com.example.hazardx.ui.theme.DeepNavy
import com.example.hazardx.ui.theme.DustyMauve
import com.example.hazardx.ui.theme.PowderBlue
import com.example.hazardx.ui.theme.SlateBlue
import com.example.hazardx.ui.theme.SoftPink

@Composable
fun AuthBackground(content: @Composable () -> Unit) {
    val gradient = Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to DeepNavy,
            0.20f to SlateBlue,
            0.40f to PowderBlue,
            0.58f to SoftPink,
            0.75f to DustyMauve,
            1.00f to DeepCharcoal
        )
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        content()
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    error: String? = null
) {
    var showPassword by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        isError = error != null,
        supportingText = { if (error != null) Text(error, fontSize = 11.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword && !showPassword)
            PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = {
            if (isPassword) {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(
                        if (showPassword) "Hide" else "Show",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = SoftPink,
            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
            focusedLabelColor = SoftPink,
            unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
            cursorColor = SoftPink,
            focusedContainerColor = DeepNavy.copy(alpha = 0.55f),
            unfocusedContainerColor = DeepNavy.copy(alpha = 0.45f),
            errorTextColor = Color.White,
            errorContainerColor = DeepNavy.copy(alpha = 0.55f)
        )
    )
}