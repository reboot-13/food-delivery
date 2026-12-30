package com.example.fooddeliveryandroid.presentation.navigation.bottomBar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role

@Composable
fun BottomBarItem(
    bottomDestination: BottomDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val iconTint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.secondary else LocalContentColor.current,
        animationSpec = tween(durationMillis = 180),
        label = "bottomBarIconTint"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = bottomDestination.icon,
            tint = iconTint,
            contentDescription = null
        )
        Text(
            text = bottomDestination.title,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
