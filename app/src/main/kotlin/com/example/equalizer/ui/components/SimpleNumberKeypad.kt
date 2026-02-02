package com.example.equalizer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SimpleNumberKeypad(
    onNumber: (String) -> Unit,
    onBackspace: () -> Unit,
    onOk: () -> Unit,
    selectedBonus: Int? = null,
    onBonusSelected: (Int?) -> Unit = {},
    isOkEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Left column: Bonus buttons
        Column(
            modifier = Modifier.width(60.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val bonusValues = listOf(50, 100, 150, 200)
            bonusValues.forEach { bonus ->
                BonusButton(
                    value = bonus,
                    isSelected = selectedBonus == bonus,
                    onClick = {
                        // Toggle: if already selected, unselect it; otherwise select it
                        onBonusSelected(if (selectedBonus == bonus) null else bonus)
                    }
                )
            }
        }
        
        // Right side: Original numeric keypad
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Rows 1-3: Numbers 1-9
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { num ->
                        KeypadButton(
                            text = num,
                            onClick = { onNumber(num) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Row 4: Backspace, 0, OK
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Backspace
                KeypadButton(
                    icon = Icons.AutoMirrored.Filled.Backspace,
                    onClick = onBackspace,
                    modifier = Modifier.weight(1f)
                )

                // 0
                KeypadButton(
                    text = "0",
                    onClick = { onNumber("0") },
                    modifier = Modifier.weight(1f)
                )

                // OK
                KeypadButton(
                    icon = Icons.Default.Check,
                    onClick = onOk,
                    enabled = isOkEnabled,
                    color = if (isOkEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isOkEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BonusButton(
    value: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) androidx.compose.ui.graphics.Color(0xFF8B4513) // Saddle Brown
                else androidx.compose.ui.graphics.Color(0xFFD2B48C) // Tan (lighter brown for contrast)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value.toString(),
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) androidx.compose.ui.graphics.Color.White
                   else androidx.compose.ui.graphics.Color(0xFF3E2723) // Dark brown text
        )
    }
}

@Composable
private fun KeypadButton(
    text: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSecondaryContainer,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp) // Reduced from 56.dp for better landscape fit
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (text != null) {
            Text(
                text = text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor
            )
        }
    }
}
