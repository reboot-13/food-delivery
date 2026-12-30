package com.example.fooddeliveryandroid.presentation.product

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fooddeliveryandroid.R
import com.example.fooddeliveryandroid.domain.model.CatalogProduct
import com.example.fooddeliveryandroid.domain.model.Product
import com.example.fooddeliveryandroid.presentation.AppSnackBar
import kotlinx.coroutines.flow.SharedFlow
import java.math.BigDecimal

@Composable
fun ProductScreen(
    productId: Long,
    viewModel: ProductViewModel = hiltViewModel(),
    onNavigateToAuthScreen: () -> Unit,
    onSelectAddress: () -> Unit
) {

    LaunchedEffect(productId)  {
        viewModel.loadProduct(productId)
    }
    val product by viewModel.product.collectAsStateWithLifecycle()

    val snackBarHostState = remember {
        SnackbarHostState()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                modifier = Modifier.padding(bottom = 100.dp),
                hostState = snackBarHostState,
                snackbar = { snackBarData ->
                    AppSnackBar(
                        snackBarData = snackBarData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        product?.let {
            ProductContent(
                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
                catalogProduct = it,
                viewModel = viewModel,
                snackBarHostState = snackBarHostState,
                onNavigateToAuthScreen = onNavigateToAuthScreen,
                onSelectAddress = onSelectAddress
            )
        }
    }

}

@Composable
fun ProductContent(
    modifier: Modifier = Modifier,
    viewModel: ProductViewModel,
    catalogProduct: CatalogProduct,
    snackBarHostState: SnackbarHostState,
    onNavigateToAuthScreen: () -> Unit,
    onSelectAddress: () -> Unit) {

    val events = viewModel.events

    ProductSnackBars(
        snackBarHostState = snackBarHostState,
        events = events,
        onNavigateToAuthScreen = onNavigateToAuthScreen,
        onSelectAddress = onSelectAddress
    )


    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        ProductDetailsImage(
            imageUrl = catalogProduct.product.imageUrl,
            imageDescription = catalogProduct.product.name
        )
        Spacer(Modifier.height(16.dp))
        ProductDetails(
            catalogProduct.product,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        )

        BottomBar(
            catalogProduct = catalogProduct,
            onAddToCart = {
                viewModel.addProductToCart(productId = catalogProduct.product.id)
            },
            onUpdateQuantity = {
                viewModel.updateQuantity(
                    productId = catalogProduct.product.id,
                    quantity = it
                )
            },
            canIncrease = catalogProduct.product.available
        )
    }
}

@Composable
fun ProductDetailsImage(imageUrl: String?, imageDescription: String) {

    ProductImage(
        imageUrl,
        imageDescription,
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
    )
}

@Composable
fun ProductDetails (product: Product, modifier: Modifier) {
    Column(
        modifier = modifier
            .padding(horizontal = 12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = product.name,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp)
            Text(
                text = "${product.weight} г",
                color = Color.Gray,
                fontSize = 18.sp
            )
        }
        if (!product.description.isNullOrEmpty()) {
            Text(
                text = product.description,
                fontWeight = FontWeight.Light,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun BottomBar (
    catalogProduct: CatalogProduct,
    onAddToCart: () -> Unit,
    onUpdateQuantity: (Int) -> Unit,
    canIncrease: Boolean){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${catalogProduct.product.price.stripTrailingZeros()} ₽" ,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
        )

        QuantitySelector(
            product = catalogProduct.product,
            quantity = catalogProduct.quantity,
            onUpdateQuantity = onUpdateQuantity,
            onAddToCart = onAddToCart,
            canIncrease = canIncrease,
            height = 48.dp
        )


    }
}


@Composable
fun QuantitySelector(
    product: Product,
    quantity: Int,
    onAddToCart: () -> Unit,
    onUpdateQuantity: (Int) -> Unit,
    modifier: Modifier = Modifier,

    // Размеры
    buttonWidth: Dp = 132.dp,
    selectorWidth: Dp = 164.dp,
    height: Dp = 40.dp,

    // Оформление
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    shape: Shape = RoundedCornerShape(50),

    enabled: Boolean = true,
    canIncrease: Boolean = true,

    isIconButton: Boolean = false
) {
    val quantity = quantity
    val stocks = product.stockQuantity

    val isInCart = quantity > 0

    val animatedWidth by animateDpAsState(
        targetValue = if (isInCart) selectorWidth else buttonWidth,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ),
        label = "quantitySelectorWidth"
    )

    Box(
        modifier = modifier
            .width(animatedWidth)
            .height(height)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isInCart,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                (
                        fadeIn(tween(180)) +
                                scaleIn(initialScale = 0.9f)
                        ) togetherWith (
                        fadeOut(tween(120)) +
                                scaleOut(targetScale = 0.9f)
                        )
            },
            contentAlignment = Alignment.Center,
            label = "quantitySelectorContent"
        ) { expanded ->

            if (expanded) {

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantityControlButton(
                        icon = R.drawable.outline_remove_24,
                        description = "Уменьшить количество",
                        size = 32.dp,
                        enabled = enabled
                    ) {
                        onUpdateQuantity(quantity - 1)
                    }

                    Text(
                        text = quantity.toString(),
                        textAlign = TextAlign.Center,
                        color = contentColor,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )

                    QuantityControlButton(
                        icon = R.drawable.outline_add_24,
                        description = "Увеличить количество",
                        size = 32.dp,
                        enabled = enabled && canIncrease && ((stocks ?: 0) > quantity)
                    ) {
                        onUpdateQuantity(quantity + 1)
                    }
                }

            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            enabled = enabled && stocks != 0,
                            role = Role.Button,
                            onClick = onAddToCart
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isIconButton) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Добавить в корзину",
                            tint = contentColor
                        )
                    } else {
                        Text(
                            text = "В корзину",
                            color = contentColor,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                }
            }
        }
    }
}

@Composable
private fun QuantityControlButton(
    icon: Int,
    description: String,
    size: Dp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(icon),
            contentDescription = description,
            modifier = Modifier.size(18.dp),
            tint = LocalContentColor.current.copy(
                alpha = if (enabled) 1f else 0.4f
            )
        )
    }
}



@Composable
private fun ProductSnackBars(
    snackBarHostState: SnackbarHostState,
    events: SharedFlow<ProductEvent>,
    onNavigateToAuthScreen: () -> Unit,
    onSelectAddress: () -> Unit
) {
    LaunchedEffect(Unit) {
        events.collect { event ->
            when (event) {
                is ProductEvent.ShowAuthSnackBar -> {
                    val result = snackBarHostState.showSnackbar(
                        message = "Чтобы добавить товар в корзину, необходимо авторизоваться",
                        actionLabel = "Войти",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        onNavigateToAuthScreen()
                    }
                }
                is ProductEvent.ShowChooseAddressSnackBar -> {
                    val result = snackBarHostState.showSnackbar(
                        message = "Сначала нужно выбрать адрес доставки",
                        actionLabel = "Выбрать",
                        withDismissAction = false,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        onSelectAddress()
                    }
                }
            }
        }
    }
}