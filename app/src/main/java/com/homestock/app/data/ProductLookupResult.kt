package com.homestock.app.data

data class ProductLookupResult(
    val barcode: String,
    val name: String = "",
    val productQuantity: String = "",
    val found: Boolean = false,
    val loading: Boolean = false,
    val message: String? = null
)
