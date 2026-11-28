package com.semorka.lyryx.features.lyrics.presentation.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import com.semorka.lyryx.core.theme.helveticaFontFamily

private val LyricWordTextStyle = TextStyle(
    fontFamily = helveticaFontFamily,
    fontSize = 32.sp,
    fontWeight = FontWeight.Bold,
    color = Color.White
)

@Composable
fun CenteredLyricWordView(
    segment: LyricSegment,
    currentTimeProvider: () -> Long,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            WrappingWordsLayout(
                modifier = Modifier.fillMaxWidth(),
                lineSpacing = 8.dp,
                wordSpacing = 10.dp
            ) {
                segment.words.forEachIndexed { index, wordSegment ->
                    key(wordSegment.timeMillis, index) {
                        AnimatedWord(
                            word = wordSegment.word,
                            wordTimeMillis = wordSegment.timeMillis,
                            nextTimeMillis = segment.words.getOrNull(index + 1)?.timeMillis
                                ?: Long.MAX_VALUE,
                            currentTimeProvider = currentTimeProvider
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedWord(
    word: String,
    wordTimeMillis: Long,
    nextTimeMillis: Long,
    currentTimeProvider: () -> Long,
) {
    val isSpoken by remember(wordTimeMillis) {
        derivedStateOf { currentTimeProvider() >= wordTimeMillis }
    }
    val isActive by remember(wordTimeMillis, nextTimeMillis) {
        derivedStateOf {
            val t = currentTimeProvider()
            t >= wordTimeMillis && t < nextTimeMillis
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "scale_animation"
    )

    val alpha by animateFloatAsState(
        targetValue = when {
            isActive -> 1f
            isSpoken -> 0.92f
            else -> 0.34f
        },
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "alpha_animation"
    )

    Text(
        text = word,
        style = LyricWordTextStyle,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
        }
    )
}

@Composable
private fun WrappingWordsLayout(
    modifier: Modifier = Modifier,
    lineSpacing: Dp = 4.dp,
    wordSpacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val maxWidth = constraints.maxWidth
        val gapPx = wordSpacing.roundToPx()
        val lineSpacingPx = lineSpacing.roundToPx()

        val placeables = measurables.map { it.measure(Constraints(maxWidth = maxWidth)) }

        val count = placeables.size
        val xPositions = IntArray(count)
        val yPositions = IntArray(count)

        var totalHeight = 0
        var currentLineWidth = 0
        var currentLineHeight = 0
        var lineStartIndex = 0

        for (i in 0 until count) {
            val placeable = placeables[i]
            val extraGap = if (i == lineStartIndex) 0 else gapPx

            if (currentLineWidth + extraGap + placeable.width > maxWidth && i > lineStartIndex) {
                totalHeight += currentLineHeight + lineSpacingPx

                for (j in lineStartIndex until i) {
                    yPositions[j] = totalHeight - currentLineHeight - lineSpacingPx + (currentLineHeight - placeables[j].height) / 2
                }

                lineStartIndex = i
                currentLineWidth = placeable.width
                currentLineHeight = placeable.height
            } else {
                currentLineWidth += extraGap + placeable.width
                currentLineHeight = maxOf(currentLineHeight, placeable.height)
            }

            xPositions[i] = currentLineWidth - placeable.width
        }

        if (lineStartIndex < count) {
            totalHeight += currentLineHeight
            for (j in lineStartIndex until count) {
                yPositions[j] = totalHeight - currentLineHeight + (currentLineHeight - placeables[j].height) / 2
            }
        }

        layout(maxWidth, totalHeight) {
            for (i in 0 until count) {
                placeables[i].placeRelative(xPositions[i], yPositions[i])
            }
        }
    }
}
