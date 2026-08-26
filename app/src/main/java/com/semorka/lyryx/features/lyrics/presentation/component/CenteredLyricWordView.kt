package com.semorka.lyryx.features.lyrics.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import com.semorka.lyryx.core.theme.helveticaFontFamily

@Composable
fun CenteredLyricWordView(
    segment: LyricSegment,
    currentTime: Long,
    modifier: Modifier = Modifier
) {
    val contentLayer = rememberGraphicsLayer()
    var capturedBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(segment, currentTime) {
        runCatching {
            capturedBitmap = contentLayer.toImageBitmap()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .drawWithCache {
                val cols = 20
                val rows = 20
                val w = size.width
                val h = size.height

                val vertCount = (cols + 1) * (rows + 1)
                val verts = FloatArray(vertCount * 2)

                var index = 0
                for (i in 0..rows) {
                    for (j in 0..cols) {
                        val normX = (j.toFloat() / cols) - 0.5f
                        val normY = (i.toFloat() / rows) - 0.5f
                        val r2 = normX * normX + normY * normY
                        val distortion = 1.0f + r2 * 0.42f

                        verts[index * 2] = w * 0.5f + normX * w * distortion
                        verts[index * 2 + 1] = h * 0.5f + normY * h * distortion
                        index++
                    }
                }

                onDrawWithContent {
                    contentLayer.record {
                        this@onDrawWithContent.drawContent()
                    }

                    val bmp = capturedBitmap
                    if (bmp != null && bmp.width > 0 && bmp.height > 0) {
                        runCatching {
                            drawIntoCanvas { canvas ->
                                canvas.nativeCanvas.drawBitmapMesh(
                                    bmp.asAndroidBitmap(),
                                    cols,
                                    rows,
                                    verts,
                                    0,
                                    null,
                                    0,
                                    null
                                )
                            }
                        }.getOrElse {
                            drawLayer(contentLayer)
                        }
                    } else {
                        drawLayer(contentLayer)
                    }
                }
            }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val baseFontSize = 30.sp

        WrappingWordsLayout(
            modifier = Modifier.fillMaxWidth(),
            lineSpacing = 0.dp,
            wordSpacing = 8.dp
        ) {
            segment.words.forEach { wordSegment ->
                val isVisible = currentTime >= wordSegment.timeMillis

                val scale by animateFloatAsState(
                    targetValue = if (isVisible) 1f else 1.3f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "scale_animation"
                )

                GlitchWord(
                    word = wordSegment.word,
                    isVisible = isVisible,
                    scale = scale,
                    fontSize = baseFontSize,
                    textColor = if (isVisible) Color.Black else Color.Transparent,
                    shadowColor = if (isVisible) Color.Black.copy(alpha = 0.2f) else Color.Transparent
                )
            }
        }
    }
}
@Composable
private fun GlitchWord(
    word: String,
    isVisible: Boolean,
    scale: Float,
    fontSize: TextUnit,
    textColor: Color,
    shadowColor: Color
) {
    val glitch = remember { Animatable(0f) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            glitch.snapTo(1f)
            glitch.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
        }
    }

    val offsetPx = glitch.value * 6f
    val fringeAlpha = glitch.value * 0.7f

    Box(
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        if (fringeAlpha > 0f) {
            Text(
                text = word,
                modifier = Modifier.graphicsLayer { translationX = -offsetPx },
                style = TextStyle(
                    fontFamily = helveticaFontFamily,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Medium,
                    color = Color.Red.copy(alpha = fringeAlpha)
                )
            )
            Text(
                text = word,
                modifier = Modifier.graphicsLayer { translationX = offsetPx },
                style = TextStyle(
                    fontFamily = helveticaFontFamily,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Medium,
                    color = Color.Cyan.copy(alpha = fringeAlpha)
                )
            )
        }

        Text(
            text = word,
            style = TextStyle(
                fontFamily = helveticaFontFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Medium,
                color = textColor,
                shadow = Shadow(
                    color = shadowColor,
                    offset = Offset.Zero,
                    blurRadius = 4f
                )
            )
        )
    }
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