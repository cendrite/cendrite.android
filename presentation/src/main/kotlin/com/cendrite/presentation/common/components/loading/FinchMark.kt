package com.cendrite.presentation.common.components.loading

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.cendrite.presentation.common.theme.CendriteTheme

private const val WIDTH = 512f
private const val HEIGHT = 406.97f

private val folds = listOf(
    FinchFold(listOf(183.79f to 328.21f, 150.97f to 367.59f, 0.00f to 406.97f), Color(0xFF0E1215), Color(0xFFBCC5C1)),
    FinchFold(listOf(288.82f to 170.67f, 183.79f to 328.21f, 0.00f to 406.97f), Color(0xFF20282E), Color(0xFFD9DFDC)),
    FinchFold(listOf(288.82f to 170.67f, 361.03f to 256.00f, 183.79f to 328.21f), Color(0xFF46525A), Color(0xFFFFFFFF)),
    FinchFold(listOf(380.72f to 144.41f, 361.03f to 256.00f, 288.82f to 170.67f), Color(0xFF323C43), Color(0xFFEEF1F0)),
    FinchFold(listOf(380.72f to 144.41f, 420.10f to 170.67f, 361.03f to 256.00f), Color(0xFF20282E), Color(0xFFD9DFDC)),
    FinchFold(listOf(433.23f to 85.33f, 512.00f to 144.41f, 420.10f to 170.67f), Color(0xFF46525A), Color(0xFFFFFFFF)),
    FinchFold(listOf(433.23f to 85.33f, 420.10f to 170.67f, 380.72f to 144.41f), Color(0xFF323C43), Color(0xFFEEF1F0)),
    FinchFold(listOf(105.03f to 0.00f, 288.82f to 170.67f, 252.72f to 224.82f), Color(0xFF46525A), Color(0xFFFFFFFF)),
    FinchFold(listOf(105.03f to 0.00f, 252.72f to 224.82f, 216.62f to 278.97f), Color(0xFF20282E), Color(0xFFD9DFDC)),
)

@Composable
fun FinchMark(modifier: Modifier = Modifier) {
    val isDark = CendriteTheme.colors.isDark

    Canvas(modifier.aspectRatio(WIDTH / HEIGHT)) {
        val scale = size.width / WIDTH

        folds.forEach { fold ->
            val path = Path()
            fold.points.forEachIndexed { index, (x, y) ->
                if (index == 0) path.moveTo(x * scale, y * scale) else path.lineTo(x * scale, y * scale)
            }
            path.close()
            drawPath(path, if (isDark) fold.white else fold.ink)
        }
    }
}
