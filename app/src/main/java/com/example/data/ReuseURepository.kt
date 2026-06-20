package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar

class ReuseURepository(private val db: AppDatabase) {

    val userDao = db.userDao()
    val foodItemDao = db.foodItemDao()
    val chatMessageDao = db.chatMessageDao()
    val purchaseOrderDao = db.purchaseOrderDao()

    // Users
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    suspend fun insertUser(user: User) = userDao.insertUser(user)

    // Food Items (Listings)
    val availableItems: Flow<List<FoodItem>> = foodItemDao.getAllAvailableItems()
    
    fun getItemsBySeller(sellerEmail: String): Flow<List<FoodItem>> = foodItemDao.getItemsBySeller(sellerEmail)
    
    suspend fun getItemById(id: Long): FoodItem? = foodItemDao.getItemById(id)
    
    suspend fun insertFoodItem(item: FoodItem): Long {
        return foodItemDao.insertItem(item)
    }
    
    suspend fun updateFoodItem(item: FoodItem) {
        foodItemDao.updateItem(item)
    }

    suspend fun deleteFoodItem(item: FoodItem) = foodItemDao.deleteItem(item)

    // Chats
    fun getMessagesForConversation(conversationId: String): Flow<List<ChatMessage>> =
        chatMessageDao.getMessagesByConversation(conversationId)

    fun getAllMessagesForUser(userEmail: String): Flow<List<ChatMessage>> =
        chatMessageDao.getAllMessagesForUser(userEmail)

    suspend fun insertMessage(message: ChatMessage) {
        chatMessageDao.insertMessage(message)
    }

    // Purchase Orders
    fun getOrdersForBuyer(buyerEmail: String): Flow<List<PurchaseOrder>> =
        purchaseOrderDao.getOrdersForBuyer(buyerEmail)

    fun getOrdersForSeller(sellerEmail: String): Flow<List<PurchaseOrder>> =
        purchaseOrderDao.getOrdersForSeller(sellerEmail)

    suspend fun insertOrder(order: PurchaseOrder) = purchaseOrderDao.insertOrder(order)
    
    suspend fun updateOrder(order: PurchaseOrder) = purchaseOrderDao.updateOrder(order)

    // Prepopulate database with realistic UiTM Pasir Gudang data if empty
    suspend fun prepopulateIfEmpty() {
        val testUser = userDao.getUserByEmail("aiman@student.uitm.edu.my")
        if (testUser == null) {
            // Seed a few students
            val students = listOf(
                User("aiman@student.uitm.edu.my", "Aiman Syarif (UiTM)", "password123", 0, "SELLER"),
                User("siti@student.uitm.edu.my", "Siti Aminah (UiTM)", "password123", 1, "SELLER"),
                User("chong@student.uitm.edu.my", "Chong Wei (UiTM)", "password123", 2, "SELLER"),
                User("farah@student.uitm.edu.my", "Farah Hanim (UiTM)", "password123", 3, "BUYER"),
                User("danial@student.uitm.edu.my", "Danial Hakim (UiTM)", "password123", 4, "BUYER")
            )
            for (u in students) {
                userDao.insertUser(u)
            }

            // Seed active listings of almost-expired food
            val now = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L

            val listings = listOf(
                FoodItem(
                    title = "Maggi Kari Pack (5x79g)",
                    category = "Instant Noodles",
                    expiryDate = now + (3 * dayMs), // Expires in 3 days
                    description = "Sealed pack of 5 packets. Expiry date is getting close but still completely good. Perfect for late night study sessions!",
                    originalPrice = 5.50,
                    discountedPrice = 2.00,
                    stock = 2,
                    location = "Kolej Baiduri Block B Room 311",
                    sellerEmail = "aiman@student.uitm.edu.my",
                    sellerName = "Aiman Syarif (UiTM)",
                    sellerAvatarId = 0,
                    presetPhotoIndex = 1, // Maggi
                    status = "AVAILABLE"
                ),
                FoodItem(
                    title = "Ayam Brand Sardines in Tomato Sauce 155g",
                    category = "Canned Food",
                    expiryDate = now + (2 * dayMs), // Expires in 2 days
                    description = "Unopened small tin can. Ready to eat. Good source of protein for dinner.",
                    originalPrice = 4.80,
                    discountedPrice = 1.80,
                    stock = 1,
                    location = "Kolej Baiduri Block A Level 2 Foyer",
                    sellerEmail = "siti@student.uitm.edu.my",
                    sellerName = "Siti Aminah (UiTM)",
                    sellerAvatarId = 1,
                    presetPhotoIndex = 0, // Sardines
                    status = "AVAILABLE"
                ),
                FoodItem(
                    title = "Hup Seng Cream Crackers (Suku Tin)",
                    category = "Snacks",
                    expiryDate = now + (5 * dayMs),
                    description = "Still crispy! Clean canister, just trying to clear my room storage before exams.",
                    originalPrice = 6.00,
                    discountedPrice = 2.50,
                    stock = 1,
                    location = "Kolej Sakuran Block D Level 1",
                    sellerEmail = "chong@student.uitm.edu.my",
                    sellerName = "Chong Wei (UiTM)",
                    sellerAvatarId = 2,
                    presetPhotoIndex = 2, // Crackers
                    status = "AVAILABLE"
                ),
                FoodItem(
                    title = "Milo Activ-Go UHT Packs (4 x 200ml)",
                    category = "Beverages",
                    expiryDate = now + (6 * dayMs),
                    description = "4 chocolate malt milk brick packs left. Chilled. Great for morning breakfast or quick energy boost.",
                    originalPrice = 7.20,
                    discountedPrice = 3.50,
                    stock = 4,
                    location = "Kolej Baiduri Block B Room 204",
                    sellerEmail = "aiman@student.uitm.edu.my",
                    sellerName = "Aiman Syarif (UiTM)",
                    sellerAvatarId = 0,
                    presetPhotoIndex = 3, // Milo
                    status = "AVAILABLE"
                ),
                FoodItem(
                    title = "Adabi Chicken Soup Canned 400g",
                    category = "Canned Food",
                    expiryDate = now + (4 * dayMs),
                    description = "Large can, chicken curry soup/gravy. Needs standard warming. Expiry date is next week.",
                    originalPrice = 6.80,
                    discountedPrice = 3.00,
                    stock = 1,
                    location = "Kolej Sakuran Block C Room 102",
                    sellerEmail = "siti@student.uitm.edu.my",
                    sellerName = "Siti Aminah (UiTM)",
                    sellerAvatarId = 1,
                    presetPhotoIndex = 4, // Adabi Can
                    status = "AVAILABLE"
                ),
                FoodItem(
                    title = "Gardenia White Bread Regular 400g",
                    category = "Bakery",
                    expiryDate = now + (1 * dayMs), // Expires tomorrow
                    description = "Opened yesterday, 6 slices left. Expiry date is tomorrow. Still soft, no mold at all! Pick up tonight free if buy any other can food.",
                    originalPrice = 3.00,
                    discountedPrice = 0.50,
                    stock = 1,
                    location = "Kolej Baiduri Block A Level 2 Foyer",
                    sellerEmail = "siti@student.uitm.edu.my",
                    sellerName = "Siti Aminah (UiTM)",
                    sellerAvatarId = 1,
                    presetPhotoIndex = 5, // Bread
                    status = "AVAILABLE"
                )
            )

            for (item in listings) {
                foodItemDao.insertItem(item)
            }

            // Seed initial greeting chats
            val convoId = "aiman_student_uitm_edu_my_farah_student_uitm_edu_my"
            val chatGreet = ChatMessage(
                conversationId = convoId,
                senderEmail = "aiman@student.uitm.edu.my",
                senderName = "Aiman Syarif (UiTM)",
                senderAvatarId = 0,
                receiverEmail = "farah@student.uitm.edu.my",
                content = "Hi! Welcome to ReuseU. Let me know if you are interested in the Milo cartons! I can pass them to you in the study room.",
                timestamp = now - (60 * 60 * 1000)
            )
            chatMessageDao.insertMessage(chatGreet)
        }
    }
}
