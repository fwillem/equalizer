package com.example.equalizer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.example.equalizer.ui.preview.EqualizerPreview
import com.example.equalizer.ui.theme.EqualizerColors
import com.example.equalizer.ui.theme.EqualizerTheme




@Composable
fun EqualizerScreenScaffold(
    modifier: Modifier = Modifier,
    outerBackground: Color = EqualizerColors.ScoreScreenBackground,
    outerPaddingHorizontal: Dp = 16.dp,
    outerPaddingVertical: Dp = 16.dp,
    cardBackground: Color = EqualizerColors.LandingMainBackground,
    cardBorderColor: Color = EqualizerColors.LandingMainStroke,
    cardCornerRadius: Dp = 32.dp,
    cardBorderWidth: Dp = 2.dp,
    cardShadow: Dp = 8.dp,
    cardInnerPaddingHorizontal: Dp = 32.dp,
    cardInnerPaddingVertical: Dp = 32.dp,
    maxContentWidth: Dp? = null,   // 👈 Pass null for "unconstrained"
    maxContentHeight: Dp? = null,  // 👈 Pass null for "unconstrained"
    showVersion: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(outerBackground)
            .padding(
                horizontal = outerPaddingHorizontal,
                vertical = outerPaddingVertical
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = cardBorderWidth,
                    color = cardBorderColor,
                    shape = RoundedCornerShape(cardCornerRadius)
                )
                .shadow(
                    elevation = cardShadow,
                    shape = RoundedCornerShape(cardCornerRadius)
                )
                .background(
                    color = cardBackground,
                    shape = RoundedCornerShape(cardCornerRadius)
                )
                .padding(
                    horizontal = cardInnerPaddingHorizontal,
                    vertical = cardInnerPaddingVertical
                )
        ) {
            // Centered content constraint box
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .then(
                        if (maxContentWidth != null || maxContentHeight != null) {
                            Modifier
                                .widthIn(max = maxContentWidth ?: Dp.Unspecified)
                                .heightIn(max = maxContentHeight ?: Dp.Unspecified)
                        } else {
                            Modifier // unconstrained
                        }
                    )
            ) {
                content()
            }

            // Version Label (optional)
            if (showVersion) {
                VersionLabel(
                    modifier = Modifier.align(Alignment.BottomEnd), // Already padded by cardInnerPadding
                    option = VersionOptions.TAG
                )
            }
        }
    }
}


@EqualizerPreview(name = "EqualizerScreenScaffold")
@Composable
fun EqualizerScreenScaffoldPreview() {
    EqualizerTheme {
        EqualizerScreenScaffold {
            // You are inside the BoxScope here!
            // Put sample content for your preview:
            Text(
                text = "Preview Title",
                modifier = Modifier.align(Alignment.TopCenter)
            )
            /*
            androidx.compose.material3.Button(
                onClick = {},
                modifier = Modifier
                    .align(Alignment.Center)
            ) {
                androidx.compose.material3.Text("Sample Button")
            }
            */

        }
    }
}