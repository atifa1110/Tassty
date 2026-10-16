package com.example.core.domain.model


data class OrderCalculate(
    val subtotal : Int = 0,
    val deliveryFee : Int = 0,
    val discount : Int = 0,
    val finalAmount : Int = 0
)
