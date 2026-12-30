package com.example.fooddeliveryandroid.presentation.orderTypeSelector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fooddeliveryandroid.domain.model.Address
import com.example.fooddeliveryandroid.domain.model.PickupPoint
import com.example.fooddeliveryandroid.domain.model.enums.OrderType
import com.example.fooddeliveryandroid.domain.useCase.buildAddressText

@Composable
internal fun OrderAddressField(
    orderType: OrderType?,
    address: Address?,
    pickupPoint: PickupPoint?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    withOrderTypeText: Boolean = true
) {
    val text = when (orderType) {
        OrderType.DELIVERY -> address?.let(::buildAddressText) ?: "Выберите адрес доставки"
        OrderType.PICKUP -> pickupPoint?.address ?: "Выберите адрес самовывоза"
        null -> "Выберите адрес"
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                if (withOrderTypeText) {
                    when(orderType) {
                        OrderType.DELIVERY ->
                            Text(
                                text = "Доставка",

                                )
                        OrderType.PICKUP ->
                            Text(
                                text = "Самововыз",
                                style = MaterialTheme.typography.labelLarge
                            )
                        else -> Unit
                    }
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = "Выбрать адрес",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
