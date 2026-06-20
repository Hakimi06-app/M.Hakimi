package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val name: String,
    val password: String,
    val avatarId: Int, // Index of avatar style
    val defaultRole: String // "BUYER" or "SELLER"
)

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Canned Food, Instant Noodles, Snacks, Beverages, Bakery, Others
    val expiryDate: Long, // Epoch timestamp in MS
    val description: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val stock: Int,
    val location: String, // Room, college block, e.g. Kolej Baiduri B302
    val sellerEmail: String,
    val sellerName: String,
    val sellerAvatarId: Int,
    val photoUri: String = "", // custom selected Uri
    val presetPhotoIndex: Int = 0, // Preset index (0 to 7) for package food default images
    val status: String = "AVAILABLE" // "AVAILABLE", "SOLD"
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String, // "email1_email2" sorted to be deterministic
    val senderEmail: String,
    val senderName: String,
    val senderAvatarId: Int,
    val receiverEmail: String,
    val content: String,
    val imageUri: String = "", // chat attachment picture
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "purchase_orders")
data class PurchaseOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val title: String,
    val discountedPrice: Double,
    val photoUri: String = "",
    val presetPhotoIndex: Int = 0,
    val buyerEmail: String,
    val sellerEmail: String,
    val purchaseDate: Long = System.currentTimeMillis(),
    val status: String = "PENDING_PICKUP" // "PENDING_PICKUP", "PICKED_UP"
)
