package com.example.equalizer.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LabelledContainer(
    label: String,
    modifier: Modifier = Modifier,
    labelBackgroundColor: Color = MaterialTheme.colorScheme.background,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        // 1. The Border Box (Background/Styles)
        // Uses matchParentSize() to fill the Root Box (which is sized by the Content Box + Modifiers)
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .matchParentSize()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(4.dp)
                )
        )

        // 2. The Content Box
        // This calculates the natural size of the container based on its content.
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .padding(vertical = 12.dp, horizontal = 12.dp)
                .align(Alignment.Center)
        ) {
            content()
        }

        // 3. The Label
        Surface(
            color = labelBackgroundColor,
            modifier = Modifier
                .padding(start = 12.dp)
                .align(Alignment.TopStart)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
