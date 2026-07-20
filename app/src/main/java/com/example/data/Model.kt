package com.example.data

data class FigurineItem(
    val id: String = "",
    val name: String = "",
    val series: String = "",
    val imageUrl: String = "",
    val bgColorHex: String = "",
    val panelColorHex: String = "",
    val price: Double = 0.0,
    val rating: Float = 5.0f,
    val description: String = "",
    val stock: Int = 10,
    val category: String = "Featured",
    val artist: String = "Designer Studio",
    val material: String = "High-Quality Vinyl & PVC",
    val height: String = "15cm"
)

data class Review(
    val id: String = "",
    val userName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class CartItem(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val price: Double = 0.0,
    val quantity: Int = 1,
    val series: String = ""
)

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val bagCount: Int = 0
)
