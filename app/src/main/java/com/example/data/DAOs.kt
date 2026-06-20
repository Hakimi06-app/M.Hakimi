package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
}

@Dao
interface FoodItemDao {
    @Query("SELECT * FROM food_items WHERE status = 'AVAILABLE' ORDER BY expiryDate ASC")
    fun getAllAvailableItems(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE sellerEmail = :sellerEmail ORDER BY id DESC")
    fun getItemsBySeller(sellerEmail: String): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): FoodItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: FoodItem): Long

    @Delete
    suspend fun deleteItem(item: FoodItem)

    @Update
    suspend fun updateItem(item: FoodItem)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesByConversation(conversationId: String): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE senderEmail = :userEmail OR receiverEmail = :userEmail ORDER BY timestamp DESC")
    fun getAllMessagesForUser(userEmail: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)
}

@Dao
interface PurchaseOrderDao {
    @Query("SELECT * FROM purchase_orders WHERE buyerEmail = :buyerEmail ORDER BY purchaseDate DESC")
    fun getOrdersForBuyer(buyerEmail: String): Flow<List<PurchaseOrder>>

    @Query("SELECT * FROM purchase_orders WHERE sellerEmail = :sellerEmail ORDER BY purchaseDate DESC")
    fun getOrdersForSeller(sellerEmail: String): Flow<List<PurchaseOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: PurchaseOrder)

    @Update
    suspend fun updateOrder(order: PurchaseOrder)
}
