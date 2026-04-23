package com.expirebuddy.app.domain.model

data class Medicine(
    val id: Long = 0,
    val name: String,
    val brand: String = "",
    val batchNumber: String = "",
    val expiryDateMillis: Long,
    val quantity: Int = 1,
    val unit: String = "tablets",
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
