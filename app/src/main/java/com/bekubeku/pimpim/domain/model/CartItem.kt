package com.bekubeku.pimpim.domain.model

data class CartItem(
    val productId: Int,
    val productName: String,
    val price: Double,
    var quantity: Int,
    val maxStock: Int
) {
    val subtotal: Double get() = price * quantity
}