package com.example.fooddeliveryandroid.presentation.order.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fooddeliveryandroid.domain.model.Order
import com.example.fooddeliveryandroid.domain.model.OrderItem
import com.example.fooddeliveryandroid.domain.model.enums.OrderStatus
import com.example.fooddeliveryandroid.domain.useCase.formatPrice
import com.example.fooddeliveryandroid.presentation.order.CancelOrderState
import com.example.fooddeliveryandroid.presentation.order.orderDetails.OrderDetailsContent
import com.example.fooddeliveryandroid.presentation.product.ProductImage
import com.example.fooddeliveryandroid.presentation.splash.LoadingProcess
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Composable
fun OrderScreen(
    viewModel: OrderViewModel = hiltViewModel(),
    onGoToCatalog: () -> Unit,
    onGoBack: () -> Unit
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val cancelStates by viewModel.cancelStates.collectAsStateWithLifecycle()

    when(val result = uiState.value) {
        is OrderUIState.Error -> {
            Column {
                OrdersHeader(onGoBack)
                Text(result.message, modifier = Modifier.padding(16.dp))
            }
        }
        is OrderUIState.Success -> {
            Scaffold() { innerPadding ->

                Column (
                    modifier = Modifier.padding(innerPadding)
                ){
                    OrdersHeader( onGoBack =  onGoBack )
                    if (result.orders.isEmpty()) {
                        EmptyOrdersScreen(onGoToCatalog = onGoToCatalog)
                    } else {
                        SuccessOrders(
                            orders = result.orders,
                            cancelStates = cancelStates,
                            onCancelOrder = viewModel::cancelOrder
                        )
                    }
                }
            }
        }
        is OrderUIState.Loading -> LoadingProcess()
    }

}

@Composable
private fun EmptyOrdersScreen(onGoToCatalog: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Заказов пока нет",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onGoToCatalog,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Сделать заказ")
            }
        }
    }
}

@Composable
private fun OrdersHeader(onGoBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(16.dp)
    ) {
        IconButton (
            onClick = onGoBack,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.CenterStart)

        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowBack,
                contentDescription = "Назад",

            )
        }

        Text(
            text = "Заказы",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 18.sp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuccessOrders(
    modifier: Modifier = Modifier,
    orders: List<Order>,
    cancelStates: Map<Long, CancelOrderState> = emptyMap(),
    onCancelOrder: (Order) -> Unit
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    var selectedOrderId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    orders.firstOrNull { it.id == selectedOrderId }?.let { selectedOrder ->
        ModalBottomSheet(
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 80.dp),
            onDismissRequest = { selectedOrderId = null },
            sheetState = sheetState
        ) {
            OrderDetailsContent(
                order = selectedOrder,
                cancelState = cancelStates[selectedOrder.id],
                onCancelOrder = { onCancelOrder(selectedOrder) }
            )
        }
    }


    LazyColumn (
        modifier = modifier
            .padding(horizontal = 12.dp)

    ){
        items(items = orders, key = {it.id}) { order ->
            OrderCard(
                order = order,
                timeFormatter = timeFormatter,
                dateFormatter = dateFormatter,
                onOrderClick = { selectedOrderId = it.id }
            )
        }
    }
}

@Composable
private fun OrderCard(
    order: Order,
    timeFormatter: DateTimeFormatter,
    dateFormatter: DateTimeFormatter,
    onOrderClick: (Order) -> Unit
) {
    Card(modifier = Modifier
        .padding(horizontal = 16.dp, vertical = 12.dp)
        .fillMaxWidth()
        .height(180.dp)
        .clip(RoundedCornerShape(32.dp)),
        onClick = {
            onOrderClick(order)
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(all = 8.dp)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Заказ #${order.id}",
                        style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = order.totalPrice.formatPrice(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = formatOrderDate(
                        date = order.createdAt,
                        timeFormatter = timeFormatter,
                        dateFormatter = dateFormatter),
                    style = MaterialTheme.typography.bodyMedium
                )
                OrderImageBlock(orderItems = order.items)
                OrderStatusBlock(
                    status = order.status,
                    modifier = Modifier.align(alignment = Alignment.End))
            }
        }
    }
}

@Composable
private fun OrderStatusBlock(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .height(36.dp)
            .fillMaxWidth(0.5f)
    ) {
        Text(
            text = status.description,
            modifier = Modifier.padding(
                vertical = 6.dp
            ),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun OrderImageBlock(orderItems: List<OrderItem>) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        orderItems
            .take(3)
            .forEach { orderItem ->
                ProductImage(
                    imageUrl = orderItem.productImageUrl,
                    imageDescription = orderItem.productName,
                    modifier = Modifier.size(40.dp)
            )
        }
        if (orderItems.size > 3) {
            Text(
                text = "+${orderItems.size - 3}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}



fun formatOrderDate(
    date: LocalDateTime,
    timeFormatter: DateTimeFormatter,
    dateFormatter: DateTimeFormatter): String {
    val now = LocalDateTime.now()
    val dateString = date.format(dateFormatter)
    val timeString = date.format(timeFormatter)
    return when {
        now.toLocalDate() == date.toLocalDate() -> {
            "Сегодня в $timeString"
        }
        now.toLocalDate() == date.toLocalDate().minusDays(1) -> {
            "Вчера в $timeString"
        }
        else -> {
            "$dateString в $timeString"
        }
    }
}
