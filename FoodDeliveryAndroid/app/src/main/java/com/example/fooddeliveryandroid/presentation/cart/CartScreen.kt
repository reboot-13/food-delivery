package com.example.fooddeliveryandroid.presentation.cart

import android.R.attr.enabled
import android.annotation.SuppressLint
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fooddeliveryandroid.domain.model.Address
import com.example.fooddeliveryandroid.domain.model.CartItem
import com.example.fooddeliveryandroid.domain.model.CartItemAvailability
import com.example.fooddeliveryandroid.domain.model.Order
import com.example.fooddeliveryandroid.domain.model.OrderItem
import com.example.fooddeliveryandroid.domain.model.PickupPoint
import com.example.fooddeliveryandroid.domain.model.enums.OrderStatus
import com.example.fooddeliveryandroid.domain.model.enums.OrderType
import com.example.fooddeliveryandroid.domain.useCase.formatPrice
import com.example.fooddeliveryandroid.presentation.order.OrderStatusBar
import com.example.fooddeliveryandroid.presentation.orderTypeSelector.OrderAddressField
import com.example.fooddeliveryandroid.presentation.orderTypeSelector.OrderTypeSelectorScreen
import com.example.fooddeliveryandroid.presentation.product.ProductImage
import com.example.fooddeliveryandroid.presentation.product.ProductModalBottomSheet
import com.example.fooddeliveryandroid.presentation.product.QuantitySelector
import com.example.fooddeliveryandroid.presentation.splash.LoadingProcess
import java.math.BigDecimal

@Composable
fun CartScreen (
    viewModel: CartViewModel = hiltViewModel(),
    onGoToAuthScreen: () -> Unit,
    onGoToCatalog: () -> Unit,
    onShowOrder: (Long) -> Unit
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val createdOrderId by viewModel.createdOrderId.collectAsStateWithLifecycle()
    val currentOrder by viewModel.currentOrder.collectAsStateWithLifecycle()
    Scaffold() {innerPadding ->
        when (val result = uiState.value) {

            is CartUIState.Loading ->
                LoadingProcess()

            is CartUIState.Unauthorized ->  {
                Box(modifier = Modifier
                    .fillMaxSize(),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Войдите, чтобы сделать заказ")
                        Button(
                            onClick = onGoToAuthScreen,
                            modifier = Modifier.fillMaxWidth(0.4f)
                        ) {
                            Text("Войти")
                        }
                    }
                }
            }
            is CartUIState.Success -> {

                LaunchedEffect(result.cartItems.isNotEmpty()) {
                    if (result.cartItems.isNotEmpty() && createdOrderId != null) {
                        viewModel.clearCreatedOrder()
                    }
                }

                if (result.cartItems.isEmpty() && createdOrderId != null) {
                    OrderCreatedContent(
                        order = currentOrder,
                        onNavigateToCatalog = {
                            onGoToCatalog()
                        },
                        onShowOrder = {orderId ->
                            onShowOrder(orderId)
                        },
                        onRepeatOrder = { orderItems ->
                            TODO("Реализовать repeatOrder, скорее всего сделать UseCase - для Cart и OrderDetails VM")
                        }
                    )
                } else if (result.cartItems.isNotEmpty()) {
                    ShoppingCart(
                        viewModel = viewModel,
                        cartItems = result.cartItems,
                        modifier = Modifier
                            .padding(innerPadding)
                    )
                } else {
                    EmptyCartScreen(onGoToCatalog = onGoToCatalog)
                }
            }
        }
    }

}

@Composable
fun EmptyCartScreen(
    onGoToCatalog: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Корзина пуста :(",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Button(
                onClick = onGoToCatalog
            ) {
                Text("Перейти в каталог")
            }
        }
    }
}


@Composable
fun CreateOrderErrorBlock(
    modifier: Modifier = Modifier,
    errorText: String) {
    Surface(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                Modifier.padding(8.dp),
                tint = MaterialTheme.colorScheme.onSecondary
            )
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondary
            )
        }
    }
}

@Composable
fun ShoppingCart(
    modifier: Modifier = Modifier,
    viewModel: CartViewModel,
    cartItems: List<CartItem>
) {
    var selectedProductId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    ProductModalBottomSheet(
        selectedProductId = selectedProductId,
        onDismissRequest = {
            selectedProductId = null
        }
    )

    val haveInsufficientStock = cartItems.any {
        it.availability is CartItemAvailability.InsufficientStock
                || it.availability is CartItemAvailability.Unavailable
    }

    val totalPrice = cartItems.sumOf { it.totalPrice }

    val orderType by viewModel.orderType.collectAsStateWithLifecycle()
    val selectedAddress by viewModel.selectedAddress.collectAsStateWithLifecycle()
    val selectedPickupPoint by viewModel.selectedPickupPoint.collectAsStateWithLifecycle()
    val createOrderError by viewModel.createOrderError.collectAsStateWithLifecycle()

    val deliveryUnavailable = isDeliveryUnavailable(orderType, selectedAddress)
    val canCreateOrder = !deliveryUnavailable && cartItems.isNotEmpty() &&
            cartItems.all {
                it.availability is CartItemAvailability.Available
            }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {

        SelectAddressBlock(
            onSelectOrderType = {
                viewModel.setOrderType(it)
            },
            selectedOrderType = orderType,
            selectedAddress = selectedAddress,
            selectedPickupPoint = selectedPickupPoint
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(
                items = cartItems,
                key = {it.product.id}
            ) { cartItem ->
                SwipeToDeleteCartItem(
                    cartItem = cartItem,
                    onUpdateQuantity = { id, quantity ->
                        viewModel.updateCartItemQuantity(productId = id, quantity = quantity)
                    },
                    onShowProduct = {
                        selectedProductId = it
                    },
                    modifier = Modifier.animateItem(
                        placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        fadeInSpec = tween(150),
                        fadeOutSpec = tween (200)
                    )
                )
            }
            item (key = "unavailableWarning"){
                if (deliveryUnavailable) {
                    CreateOrderErrorBlock(
                        modifier = Modifier
                            .animateItem(
                                placementSpec = spring(
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                fadeInSpec = tween(200),
                                fadeOutSpec = tween(150)
                            ),
                        errorText = "По этому адресу сейчас не доставляем"
                    )
                }
                else if (cartItems.any { it.availability is CartItemAvailability.Unknown }) {
                    CreateOrderErrorBlock(
                        modifier = Modifier
                            .animateItem(
                                placementSpec = spring(
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                fadeInSpec = tween(200),
                                fadeOutSpec = tween(150)
                            ),
                        errorText = "Выберите адрес доставки или самовывоза"
                    )
                } else if (haveInsufficientStock ) {
                    CreateOrderErrorBlock(
                        modifier = Modifier
                            .animateItem(
                                placementSpec = spring(
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                fadeInSpec = tween(200),
                                fadeOutSpec = tween(150)
                            ),
                        errorText = "У нас кое-что закончилось :( \nУдалите недоступные товары из корзины, чтобы оформить заказ"
                    )
                }
            }

            createOrderError?.let { message ->
                item (key = "CreateOrderError") {
                    ErrorBlock(
                        error = message,
                        modifier = Modifier.animateItem(
                            placementSpec = spring(
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            fadeInSpec = tween(200),
                            fadeOutSpec = tween(150)
                        ))
                }
            }

            item (key = "totalPrice") {
                TotalPriceBlock(
                    canCreateOrder = canCreateOrder,
                    totalPrice = totalPrice,
                    onCreateOrder = {
                        viewModel.createOrder(cartItems = cartItems)
                    },
                    modifier = Modifier
                        .animateItem(
                            placementSpec = spring(
                            stiffness = Spring.StiffnessMediumLow
                        ),
                fadeInSpec = tween(200),
                fadeOutSpec = tween(150)
                )
                )
            }

            item {
                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

@Composable
fun TotalPriceBlock(
    modifier: Modifier = Modifier,
    totalPrice: BigDecimal,
    canCreateOrder: Boolean,
    onCreateOrder: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Text(
            text = "Итого",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Light,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = totalPrice.formatPrice(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onCreateOrder,
            enabled = canCreateOrder,
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text(
                text = "Оформить заказ",
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteCartItem(
    modifier: Modifier = Modifier,
    cartItem: CartItem,
    onUpdateQuantity: (Long, Int) -> Unit,
    onShowProduct: (Long) -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState ()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                onUpdateQuantity(cartItem.product.id, 0)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        modifier = modifier
            .fillMaxWidth(),
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = "Delete",
                    tint = Color.White,
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .size(30.dp)
                )
            }
        }
    ) {
        CartItemCard(
            cartItem = cartItem,
            onShowProduct = onShowProduct,
            onUpdateQuantity = onUpdateQuantity
        )
    }


}

private val unavailableProductFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0.2f) }
)

@Composable
fun CartItemCard(
    cartItem: CartItem,
    onUpdateQuantity: (Long, Int) -> Unit,
    onShowProduct: (Long) -> Unit
) {
    val availability = cartItem.availability
    val product = cartItem.product
    val isUnavailable = availability is CartItemAvailability.Unavailable
    val hasStockIssue = isUnavailable || availability is CartItemAvailability.InsufficientStock

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = null,
                    indication = null
                ) {
                    onShowProduct(product.id)
                }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                imageUrl = product.imageUrl,
                imageDescription = product.name,
                colorFilter = if (isUnavailable) unavailableProductFilter else null,
                modifier = Modifier
                    .size(if (hasStockIssue) 76.dp else 88.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .alpha(if (isUnavailable) 0.5f else 1f)
            )

            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (product.weight != null || hasStockIssue) {
                    val details = listOfNotNull(
                        product.weight?.let { "$it г" },
                        if (hasStockIssue) "${cartItem.quantity} шт." else null
                    )
                    Text(
                        text = details.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when (availability) {
                    CartItemAvailability.Unavailable -> {
                        Text(
                            text = "Нет в наличии",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    is CartItemAvailability.InsufficientStock -> {
                        Text(
                            text = "Осталось ${availability.availableStocks} шт.",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 13.sp,
                            color = Color(0xFF885009),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    CartItemAvailability.Available -> {
                        QuantitySelector(
                            product = product,
                            quantity = cartItem.quantity,
                            onUpdateQuantity = { quantity -> onUpdateQuantity(product.id, quantity) },
                            selectorWidth = 144.dp,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            onAddToCart = { onUpdateQuantity(product.id, 1) }
                        )
                    }
                    CartItemAvailability.Unknown -> Unit
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = cartItem.totalPrice.formatPrice(),
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal
                )
                when (availability) {
                    CartItemAvailability.Unavailable -> {
                        Surface(
                            onClick = { onUpdateQuantity(product.id, 0) },
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { role = Role.Button },
                            shape = CircleShape,
                            color = Color(0xFFF6EDEF),
                            contentColor = Color(0xFF824554)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Убрать ${product.name} из корзины",
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                    is CartItemAvailability.InsufficientStock -> {
                        val remaining = availability.availableStocks
                        Surface(
                            onClick = { onUpdateQuantity(product.id, remaining) },
                            modifier = Modifier.semantics { role = Role.Button },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = Color(0xFF60333A)
                        ) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 12.dp)
                                    .clearAndSetSemantics {
                                        contentDescription = "Оставить $remaining шт. товара ${product.name}"
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${cartItem.quantity} → $remaining",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    CartItemAvailability.Available, CartItemAvailability.Unknown -> Unit
                }
            }
        }
    }
}

@Composable
fun OrderCreatedContent(
    order: Order?,
    onNavigateToCatalog: () -> Unit,
    onShowOrder: (Long) -> Unit,
    onRepeatOrder: (List<OrderItem>) -> Unit){

    if (order != null) {
        val interactionSource = remember {
            MutableInteractionSource()
        }

        val isPressed by interactionSource.collectIsPressedAsState()

        val scale by animateFloatAsState(
            targetValue = if (isPressed) {
                0.97f
            } else {
                1f
            },
            animationSpec = tween(120),
            label = "status_block_scale"
        )

        val buttonText =
            if (order.status == OrderStatus.CANCELLED)
                "Повторить заказ"
            else
                "Заказать ещё"

        Box(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(horizontal = 16.dp)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = order.status.specification,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 24.sp
                )

                Button(
                    onClick = {
                            if (order.status == OrderStatus.CANCELLED)
                                onRepeatOrder(order.items)
                            else
                                onNavigateToCatalog()
                        },
                    modifier = Modifier.fillMaxWidth(0.5f).height(40.dp)
                ) {

                    Text(
                        text = buttonText,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Surface(
                onClick = {
                    onShowOrder(order.id)
                },
                interactionSource = interactionSource,
                shadowElevation = 1.dp,
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .padding(bottom = 12.dp)
            ) {
                OrderStatusBar(
                    activeStatus = order.status,
                    withRightArrow = true
                )
            }
        }
    }
}


@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun OrderTypeSelector(
    modifier: Modifier = Modifier,
    onSelectOrderType: (OrderType) -> Unit,
    selectedOrderType: OrderType
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val itemWidth = maxWidth / 2

        val pillOffSet by animateDpAsState(
            targetValue = if (selectedOrderType == OrderType.DELIVERY) 0.dp else itemWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "orderTypePill")

        Box(
            modifier = Modifier
                .offset(pillOffSet)
                .fillMaxHeight()
                .width(itemWidth)
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(50)
                )
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(50))
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrderType.entries.forEach { orderType ->
                val textColor = Color.Black
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable (
                            onClick = {
                                onSelectOrderType(orderType)
                            },
                            interactionSource = null,
                            indication = null
                          ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = orderType.desc,
                        color = textColor,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectAddressBlock(
    onSelectOrderType: (OrderType) -> Unit,
    selectedOrderType: OrderType,
    selectedAddress: Address?,
    selectedPickupPoint: PickupPoint?


){
    var isOrderTypeSelectorScreenVisible by rememberSaveable() {
        mutableStateOf(false)
    }
    val sheetState = rememberModalBottomSheetState (skipPartiallyExpanded = true)


    Text(
        text = "Способ получения:",
        style = MaterialTheme.typography.labelLarge,
        fontSize = 22.sp
    )

    OrderTypeSelector(
        onSelectOrderType = onSelectOrderType,
        selectedOrderType = selectedOrderType
    )


    if (isOrderTypeSelectorScreenVisible) {
        ModalBottomSheet(
            onDismissRequest = {
                isOrderTypeSelectorScreenVisible = false
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 80.dp),
            sheetState = sheetState
        ) {
            OrderTypeSelectorScreen()
        }
    }

    OrderAddressField(
        orderType = selectedOrderType,
        address = selectedAddress,
        pickupPoint = selectedPickupPoint,
        onClick = { isOrderTypeSelectorScreenVisible = true },
        withOrderTypeText = false
    )
}

@Composable
private fun ErrorBlock(
    modifier: Modifier = Modifier,
    error: String) {
    Surface(
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
        contentColor = MaterialTheme.colorScheme.error,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = error,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
            )
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}
