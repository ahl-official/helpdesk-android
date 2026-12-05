package com.example.voiceup.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.voiceup.ui.theme.Dimensions

@Composable
fun SkeletonBox(
    height: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Dimensions.InputRadius
) {
    val transition = rememberInfiniteTransition(label = "SkeletonTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SkeletonTranslate"
    )

    val baseColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f)
    val highlightColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.04f)

    val shimmerColors = listOf(
        baseColor,
        highlightColor,
        baseColor
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(x = translateAnim - 500f, y = translateAnim - 500f),
        end = Offset(x = translateAnim, y = translateAnim)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(brush = brush, shape = RoundedCornerShape(cornerRadius))
    )
}

@Composable
fun SkeletonCardList(
    modifier: Modifier = Modifier,
    count: Int = 3
) {
    Column(modifier = modifier.padding(Dimensions.ScreenMargin)) {
        repeat(count) {
            SkeletonBox(height = 120.dp, cornerRadius = Dimensions.CardRadius)
            Spacer(modifier = Modifier.height(Dimensions.SpaceMD))
        }
    }
}
