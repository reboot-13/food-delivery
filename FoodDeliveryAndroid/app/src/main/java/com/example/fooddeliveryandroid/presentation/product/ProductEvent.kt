package com.example.fooddeliveryandroid.presentation.product

sealed class ProductEvent {
    data object ShowChooseAddressSnackBar: ProductEvent()
    data object ShowAuthSnackBar: ProductEvent()
}