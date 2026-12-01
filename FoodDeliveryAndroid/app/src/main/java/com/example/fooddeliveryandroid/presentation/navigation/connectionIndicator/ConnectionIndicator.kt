package com.example.fooddeliveryandroid.presentation.navigation.connectionIndicator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fooddeliveryandroid.domain.connectionManager.ConnectionStatus

@Composable
fun ConnectionIndicator(
    isConnected: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isConnected != ConnectionStatus.CONNECTED,
        enter = slideInVertically (
            initialOffsetY = {-it}
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = {-it}
        ) + fadeOut(),
        modifier = modifier
    ) {
        Surface (
            shape = RoundedCornerShape(32.dp),
            color = Color.Black.copy(alpha = 0.6f),
            contentColor = Color.White,
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Подключение",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 18.sp
                )
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            }
        }
    }
}