package com.example.fooddeliveryandroid.presentation.order.orderDetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fooddeliveryandroid.domain.model.Order
import com.example.fooddeliveryandroid.domain.model.OrderItem
import com.example.fooddeliveryandroid.domain.model.enums.OrderStatus
import com.example.fooddeliveryandroid.domain.model.enums.OrderType
import com.example.fooddeliveryandroid.domain.useCase.formatPrice
import com.example.fooddeliveryandroid.presentation.order.CancelOrderState
import com.example.fooddeliveryandroid.presentation.order.OrderStatusBar
import com.example.fooddeliveryandroid.presentation.product.ProductImage
import com.example.fooddeliveryandroid.presentation.product.ProductModalBottomSheet
import java.math.BigDecimal

@Composable
fun OrderDetailsContent(
    onCancelOrder: () -> Unit,
    order: Order,
    cancelState: CancelOrderState? = null,
) {
    var selectedProductId by rememberSaveable() {
        mutableStateOf<Long?>(null)
    }

    ProductModalBottomSheet(
        selectedProductId = selectedProductId,
        onDismissRequest = {
            selectedProductId = null
        }
    )


    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)){
        item {
            OrderStatusBlock(
                activeStatus = order.status
            )
        }

        items(items = order.items, key = {it.id}) { orderItem ->
            OrderItemCard(
                orderItem = orderItem,
                onShowProduct = { productId ->
                    selectedProductId = productId
                })
        }

        item {
            Spacer(Modifier.height(8.dp))
            OrderDestinationBlock(order)
        }

        item {
            Spacer(Modifier.height(8.dp))
            TotalPriceBlock(
                totalPrice = order.totalPrice
            )
        }

        if (order.status == OrderStatus.CREATED) {
            item {
                Spacer(Modifier.height(30.dp))
                CancelOrder(
                    state = cancelState,
                    onCancelOrder = onCancelOrder
                )
            }
        }
    }
}

@Composable
private fun TotalPriceBlock(totalPrice: BigDecimal) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(32.dp))) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = "Итого",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontSize = 12.sp)
            Text(
                text = totalPrice.formatPrice(),
                style = MaterialTheme.typography.labelLarge,
                fontSize = 20.sp
            )
            Button(
                onClick = {},
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(0.5f)
            ) {
                Text("Чек заказа")
            }
        }
    }
}

@Composable
private fun CancelOrder(
    state: CancelOrderState?,
    onCancelOrder: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state is CancelOrderState.Failed) {
            Text(
                text = state.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        if (state == CancelOrderState.InProgress) {
            Box(Modifier.height(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp).semantics {
                        contentDescription = "Отменяем заказ"
                    },
                    strokeWidth = 2.dp
                )
            }
            return@Column
        }
        OutlinedButton(
            onClick = onCancelOrder,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text(
                text = "Отменить заказ",
                Modifier.padding(vertical = 6.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun OrderStatusBlock(
    activeStatus: OrderStatus) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (activeStatus != OrderStatus.CANCELLED) {
            OrderStatusBar(activeStatus)
        } else {
            OrderStatusBlockCancelled()
        }
    }
}

@Composable
fun OrderItemCard(
    orderItem: OrderItem,
    onShowProduct: (Long) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp)),
        onClick = {
            onShowProduct(orderItem.productId)
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp)
                .height(80.dp)
        ) {
            Text(
                text = orderItem.productName,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${orderItem.priceAtPurchase.formatPrice()} x ${orderItem.quantity}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(end = 12.dp)
            )
            ProductImage(
                orderItem.productImageUrl,
                imageDescription = orderItem.productName,
                modifier = Modifier.size(60.dp)
            )
        }
    }
}

@Composable
fun OrderStatusBlockCancelled() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Заказ отменён",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Red)
                .padding(8.dp)

        )
        Text(
            text = "Заказ отменён",
            style = MaterialTheme.typography.labelLarge,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OrderDestinationBlock(
    order: Order
) {
    val isDelivery = order.orderType == OrderType.DELIVERY

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 14.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDelivery) {
                            Icons.Outlined.LocationOn
                        } else {
                            Icons.Outlined.ShoppingBag
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (isDelivery) {
                        "Адрес доставки"
                    } else {
                        "Пункт самовывоза"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (isDelivery) {
                    Text(
                        text = order.deliveryAddress
                            ?: "Адрес не указан",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Text(
                        text = order.pickupPointTitle
                            ?: "Пункт не указан",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )

                    order.pickupPointAddress?.let { address ->
                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = address,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
