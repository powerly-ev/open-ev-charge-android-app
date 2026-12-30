package com.powerly.core.domain.model.powerly

import com.powerly.core.domain.util.toIsoDate


data class Review(
    val id: Int,
    val user: Reviewer,
    val orderId: Int,
    val content: String?,
    val rating: Double,
    val createdAt: String,
    val updatedAt: String = ""
) {
    fun createdAt(): String = createdAt.toIsoDate()
}

data class Reviewer(
    val id: Int,
    val firstName: String,
    val lastName: String
) {
    val userName: String get() = "$firstName $lastName"
    val photoAlt: String
        get() = if (userName.isNotBlank()) userName[0].uppercase()
        else "P"
}
