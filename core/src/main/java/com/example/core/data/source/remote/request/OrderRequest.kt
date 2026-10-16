package com.example.core.data.source.remote.request

import com.google.gson.annotations.SerializedName


// 1. Data class dasar untuk data yang SAMA PERSIS dipakai kedua endpoint
open class BaseOrderRequest(
    @SerializedName("restaurant_id")
    val restaurantId: String,
    @SerializedName("voucher_id")
    val voucherId: String?,
    @SerializedName("address_id")
    val addressId: String,
    @SerializedName("items")
    val items: List<OrderItemRequest>
)

// 2. Khusus buat hitung harga (Calculate) -> Tanpa total_order
class CalculateOrderRequest(
    restaurantId: String,
    voucherId: String?,
    addressId: String,
    items: List<OrderItemRequest>
) : BaseOrderRequest(restaurantId, voucherId, addressId, items)

// 3. Khusus buat buat pesanan (Create Order) -> Ada tambahan total_order
class CreateOrderRequest(
    restaurantId: String,
    voucherId: String?,
    addressId: String,
    items: List<OrderItemRequest>,
    @SerializedName("total_order")
    val totalOrder: Int
) : BaseOrderRequest(restaurantId, voucherId, addressId, items)

//data class OrderRequest(
//    @SerializedName("restaurant_id")
//    val restaurantId: String,
//
//    @SerializedName("voucher_id")
//    val voucherId: String,
//
//    @SerializedName("address_id")
//    val addressId: String,
//
//    @SerializedName("total_order")
//    val totalOrder: Int,
//
//    @SerializedName("items")
//    val items: List<OrderItemRequest>
//)

data class OrderItemRequest(
    @SerializedName("menu_id")
    val menuId: String,
    val quantity: Int,
    val price: Int,
    val notes: String,
    @SerializedName("option_ids")
    val optionIds: List<String>
)
