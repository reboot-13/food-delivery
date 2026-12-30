package com.example.fooddeliveryandroid.presentation.navigation.bottomBar

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
fun BottomBar(
    currentRoute: String?,
    onRouteChange: (String) -> Unit
) {
    val destinations = listOf(
        BottomDestination.Catalog,
        BottomDestination.Cart,
        BottomDestination.Profile
    )

    val selectedIndex = destinations.indexOfFirst { it.route == currentRoute }
    val indicatorPosition by animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0).toFloat(),
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "bottomBarIndicator"
    )
    val indicatorColor = Color(0xFFB4B5BB).copy(alpha = 0.30f)
    val shape = RoundedCornerShape(32.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 50.dp, start = 54.dp, end = 54.dp)
            .height(64.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.7f))
            .border(1.dp, Color.Gray.copy(alpha = 0.8f), shape)
            .selectableGroup()
            .drawBehind {
                if (selectedIndex < 0) return@drawBehind
                val itemWidth = size.width / destinations.size
                val inset = 3.dp.toPx()
                val width = (itemWidth - 2 * inset).coerceIn(0f, 100.dp.toPx())
                val height = (size.height - 2 * inset).coerceAtLeast(0f)
                val centerFromStart = (indicatorPosition + 0.5f) * itemWidth
                val centerX = when (layoutDirection) {
                    LayoutDirection.Ltr -> centerFromStart
                    LayoutDirection.Rtl -> size.width - centerFromStart
                }
                drawRoundRect(
                    color = indicatorColor,
                    topLeft = Offset(centerX - width / 2, inset),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(height / 2)
                )
            }
    ) {
        destinations.forEachIndexed { index, destination ->
            BottomBarItem(
                bottomDestination = destination,
                selected = index == selectedIndex,
                onClick = { onRouteChange(destination.route) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
