package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = ReuseURepository(db)

    // Theme Config (Toggled by user in profile settings)
    private val _isDarkMode = MutableStateFlow(true) // Default to modern sleek dark mode
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Authentication States
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _currentRole = MutableStateFlow("BUYER") // "BUYER" or "SELLER"
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    // Navigation Tab
    private val _currentTab = MutableStateFlow("browse") // browse, sell, my items, messages, profile
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Selected Detail & Conversation States
    private val _selectedViewingItem = MutableStateFlow<FoodItem?>(null)
    val selectedViewingItem: StateFlow<FoodItem?> = _selectedViewingItem.asStateFlow()

    private val _selectedChatPartnerEmail = MutableStateFlow<String?>(null)
    val selectedChatPartnerEmail: StateFlow<String?> = _selectedChatPartnerEmail.asStateFlow()

    private val _selectedChatItemId = MutableStateFlow<Long?>(null) // context of chat item
    val selectedChatItemId: StateFlow<Long?> = _selectedChatItemId.asStateFlow()

    // Reactive database views
    val availableFoodItems: StateFlow<List<FoodItem>> = repository.availableItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered listings for seller
    val sellerItems: StateFlow<List<FoodItem>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.getItemsBySeller(user.email)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Purchase orders monitoring
    val purchaseOrders: StateFlow<List<PurchaseOrder>> = _currentUser.combine(_currentRole) { user, role ->
        user to role
    }.flatMapLatest { (user, role) ->
        if (user == null) flowOf(emptyList())
        else if (role == "BUYER") {
            repository.getOrdersForBuyer(user.email)
        } else {
            repository.getOrdersForSeller(user.email)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All message threads for user (representing active interactions)
    val userChatsList: StateFlow<List<ChatMessage>> = _currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList())
        else {
            repository.getAllMessagesForUser(user.email).map { allMsgs ->
                // Group by conversation ID to get the latest message of each conversation
                allMsgs.groupBy { it.conversationId }
                    .map { (_, msgs) -> msgs.maxByOrNull { it.timestamp }!! }
                    .sortedByDescending { it.timestamp }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active conversation detail list
    val activeChatMessages: StateFlow<List<ChatMessage>> = _currentUser.combine(_selectedChatPartnerEmail) { user, partner ->
        user to partner
    }.flatMapLatest { (user, partner) ->
        if (user == null || partner == null) flowOf(emptyList())
        else {
            val convoId = getConvoId(user.email, partner)
            repository.getMessagesForConversation(convoId)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Seed sample UitM campus database if empty
            repository.prepopulateIfEmpty()
        }
    }

    // Toggle Theme Style
    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    // Auth actions
    fun login(email: String, name: String, defaultRole: String) {
        viewModelScope.launch {
            var existingUser = repository.getUserByEmail(email)
            if (existingUser == null) {
                // Register if not exist
                val avatarId = (0..5).random()
                existingUser = User(email, name.ifEmpty { email.substringBefore("@") }, "password123", avatarId, defaultRole)
                repository.insertUser(existingUser)
            }
            _currentUser.value = existingUser
            _currentRole.value = defaultRole
            _currentTab.value = "browse"
        }
    }

    fun logout() {
        _currentUser.value = null
        _selectedViewingItem.value = null
        _selectedChatPartnerEmail.value = null
        _currentTab.value = "browse"
    }

    fun updateProfile(newName: String, selectedAvatarId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(name = newName, avatarId = selectedAvatarId)
            repository.insertUser(updated)
            _currentUser.value = updated
        }
    }

    fun switchRole(role: String) {
        _currentRole.value = role
    }

    fun setTab(tab: String) {
        _currentTab.value = tab
        // Clear viewing sub-states on tab change to reset stack
        _selectedViewingItem.value = null
        _selectedChatPartnerEmail.value = null
    }

    fun viewItemDetails(item: FoodItem) {
        _selectedViewingItem.value = item
    }

    fun clearItemDetails() {
        _selectedViewingItem.value = null
    }

    fun startChat(partnerEmail: String, partnerName: String, partnerAvatarId: Int, itemId: Long?) {
        _selectedChatPartnerEmail.value = partnerEmail
        _selectedChatItemId.value = itemId
        _currentTab.value = "messages"
    }

    fun exitChat() {
        _selectedChatPartnerEmail.value = null
        _selectedChatItemId.value = null
    }

    // Publish listing
    fun publishListing(
        title: String,
        category: String,
        daysToExpiry: Int,
        description: String,
        originalPrice: Double,
        discountedPrice: Double,
        stock: Int,
        location: String,
        presetPhotoIndex: Int,
        customUri: String = ""
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val expiryTimeMs = System.currentTimeMillis() + (daysToExpiry * 24 * 60 * 60 * 1000L)
            val newItem = FoodItem(
                title = title,
                category = category,
                expiryDate = expiryTimeMs,
                description = description,
                originalPrice = originalPrice,
                discountedPrice = discountedPrice,
                stock = stock,
                location = location,
                sellerEmail = user.email,
                sellerName = user.name,
                sellerAvatarId = user.avatarId,
                photoUri = customUri,
                presetPhotoIndex = presetPhotoIndex,
                status = "AVAILABLE"
            )
            val itemId = repository.insertFoodItem(newItem)

            // Auto refresh: reset browse and select tab to browse
            _currentTab.value = "browse"

            // SIMULATOR SERVER ENGINE:
            // Since User requested: "Cloud simulation, make the server, make the app online."
            // If the seller posts an item, let's trigger a simulated Buyer after 15 seconds!
            launchBuyerSimulation(itemId, newItem)
        }
    }

    // Buyer makes a purchase
    fun buyItem(item: FoodItem) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            // Update listing in DB to SOLD
            val updated = item.copy(status = "SOLD")
            repository.updateFoodItem(updated)

            // Create PurchaseOrder record
            val order = PurchaseOrder(
                itemId = item.id,
                title = item.title,
                discountedPrice = item.discountedPrice,
                photoUri = item.photoUri,
                presetPhotoIndex = item.presetPhotoIndex,
                buyerEmail = user.email,
                sellerEmail = item.sellerEmail,
                status = "PENDING_PICKUP"
            )
            repository.insertOrder(order)

            // Initialize chat conversation automatically
            val convoId = getConvoId(user.email, item.sellerEmail)
            
            // Insert system notification message
            val systemMsg = ChatMessage(
                conversationId = convoId,
                senderEmail = "system@reuseu.edu.my",
                senderName = "System Bot",
                senderAvatarId = 99,
                receiverEmail = item.sellerEmail,
                content = "📢 ALERT: [${user.name}] has purchased your food listing [${item.title}]! Coordinate college pickup below.",
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(systemMsg)

            // Switch UI immediately to 'My Items' so they see order in tracking
            _selectedViewingItem.value = null
            _currentTab.value = "my items"

            // SIMULATOR SERVER ENGINE:
            // Launch automatic seller reply after 1.5 seconds to arrange pickup!
            launchSellerResponseSimulation(item, user)
        }
    }

    // Update Pickup order state (Sellers can mark as complete, Buyers can see status)
    fun updateOrderStatus(order: PurchaseOrder, newStatus: String) {
        viewModelScope.launch {
            val updated = order.copy(status = newStatus)
            repository.updateOrder(updated)
        }
    }

    // Delete listing (for seller if they want to cancel)
    fun deleteListing(item: FoodItem) {
        viewModelScope.launch {
            repository.deleteFoodItem(item)
            _selectedViewingItem.value = null
            _currentTab.value = "my items"
        }
    }

    // Chat Message Posting
    fun sendChatMessage(content: String, attachedUri: String = "") {
        val user = _currentUser.value ?: return
        val partnerEmail = _selectedChatPartnerEmail.value ?: return
        viewModelScope.launch {
            val convoId = getConvoId(user.email, partnerEmail)
            
            // Determine partner name/avatar for the mock
            val partnerUser = repository.getUserByEmail(partnerEmail)
            val partnerName = partnerUser?.name ?: "Student Peer"
            val partnerAvatar = partnerUser?.avatarId ?: 0

            val msg = ChatMessage(
                conversationId = convoId,
                senderEmail = user.email,
                senderName = user.name,
                senderAvatarId = user.avatarId,
                receiverEmail = partnerEmail,
                content = content,
                imageUri = attachedUri,
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(msg)

            // Launch delayed responder simulation so student peer texts back!
            launchChatResponseSimulation(partnerEmail, partnerName, partnerAvatar, content)
        }
    }

    // Helper: Build deterministic unique convo ID list key
    fun getConvoId(email1: String, email2: String): String {
        return if (email1 < email2) "${email1}_${email2}" else "${email2}_${email1}"
    }

    // --- MOCK SIMULATED SERVER CHANNELS ---

    private fun launchBuyerSimulation(itemId: Long, item: FoodItem) {
        viewModelScope.launch {
            delay(12000) // Wait 12 seconds for someone online to see it!
            
            // Re-verify item is still available
            val currentItem = repository.getItemById(itemId)
            if (currentItem != null && currentItem.status == "AVAILABLE") {
                // Select a random mock buyer
                val buyers = listOf(
                    Triple("farah@student.uitm.edu.my", "Farah Hanim (UiTM)", 3),
                    Triple("danial@student.uitm.edu.my", "Danial Hakim (UiTM)", 4)
                )
                val (buyerEmail, buyerName, buyerAvatar) = buyers.random()

                // Purchase!
                val updated = currentItem.copy(status = "SOLD")
                repository.updateFoodItem(updated)

                val order = PurchaseOrder(
                    itemId = itemId,
                    title = currentItem.title,
                    discountedPrice = currentItem.discountedPrice,
                    photoUri = currentItem.photoUri,
                    presetPhotoIndex = currentItem.presetPhotoIndex,
                    buyerEmail = buyerEmail,
                    sellerEmail = currentItem.sellerEmail,
                    status = "PENDING_PICKUP"
                )
                repository.insertOrder(order)

                // Open conversation with chat message
                val convoId = getConvoId(buyerEmail, currentItem.sellerEmail)
                
                val sysMsg = ChatMessage(
                    conversationId = convoId,
                    senderEmail = "system@reuseu.edu.my",
                    senderName = "System Bot",
                    senderAvatarId = 99,
                    receiverEmail = currentItem.sellerEmail,
                    content = "📢 ALERT: [$buyerName] has bought your [${currentItem.title}]! Coordinate meeting location below.",
                    timestamp = System.currentTimeMillis()
                )
                repository.insertMessage(sysMsg)

                delay(1500) // buyer texts right after
                val buyerMsg = ChatMessage(
                    conversationId = convoId,
                    senderEmail = buyerEmail,
                    senderName = buyerName,
                    senderAvatarId = buyerAvatar,
                    receiverEmail = currentItem.sellerEmail,
                    content = "Hi! Just bought your [${currentItem.title}]. Can I pick it up at ${currentItem.location} or somewhere nearby tonight? Thanks!",
                    timestamp = System.currentTimeMillis()
                )
                repository.insertMessage(buyerMsg)
            }
        }
    }

    private fun launchSellerResponseSimulation(item: FoodItem, buyer: User) {
        viewModelScope.launch {
            delay(1800) // 1.8 second delay
            
            val convoId = getConvoId(buyer.email, item.sellerEmail)
            val responseText = "Hey! Thanks a lot for buying my [${item.title}]. It is still fully sealed. I am currently in ${item.location}. Let me know when you're free to pick it up!"

            val sellerMsg = ChatMessage(
                conversationId = convoId,
                senderEmail = item.sellerEmail,
                senderName = item.sellerName,
                senderAvatarId = item.sellerAvatarId,
                receiverEmail = buyer.email,
                content = responseText,
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(sellerMsg)
        }
    }

    private fun launchChatResponseSimulation(
        partnerEmail: String,
        partnerName: String,
        partnerAvatar: Int,
        userMessage: String
    ) {
        viewModelScope.launch {
            if (partnerEmail.endsWith("@reuseu.edu.my") || partnerEmail == "system@reuseu.edu.my") return@launch

            delay(2000) // wait 2 seconds for reply typing simulation

            val user = _currentUser.value ?: return@launch
            val convoId = getConvoId(user.email, partnerEmail)

            // Determine customized smart organic conversation replies based on keywords!
            val trimmed = userMessage.lowercase()
            val replyText = when {
                trimmed.contains("hello") || trimmed.contains("hi") -> "Hello! Yes, is there anything I can help you with? We can meet up around the UiTM student foyer."
                trimmed.contains("milo") -> "Milo carton is kept dry in my closet. Completely fresh! Still in original shrink-wrap pack."
                trimmed.contains("maggi") -> "Maggi is kari flavor. 5 packs inside. I got it for this semester but moving back to campus dorms so clearing."
                trimmed.contains("meet") || trimmed.contains("where") || trimmed.contains("location") -> "Sure, I can meet you at the ground floor foyer of Kolej Baiduri or at the cafeteria. Where are you now?"
                trimmed.contains("pay") || trimmed.contains("cash") || trimmed.contains("qr") || trimmed.contains("price") -> "QR DuitNow transfer or cash are both good with me! Whichever is easiest."
                trimmed.contains("sardine") -> "Ayam Brand sardines are 100% fine. Great with some bread for supper!"
                trimmed.contains("expiry") || trimmed.contains("expired") -> "Yes, it expires in a few days but still tasting totally perfect since it is sealed tin/canned!"
                trimmed.contains("picture") || trimmed.contains("photo") || trimmed.contains("see") -> "Here is the packaged photo. It matches my listing perfectly."
                else -> "Got it! Thanks for keeping foods from being wasted at UiTM PG. Let's arrange pickup time, does later this evening work?"
            }

            // If user asked about "picture" or "photo", we can include an image attachment in the bot response!
            val mockImage = if (trimmed.contains("picture") || trimmed.contains("photo")) {
                "preset_photo_attach"
            } else ""

            val mockReply = ChatMessage(
                conversationId = convoId,
                senderEmail = partnerEmail,
                senderName = partnerName,
                senderAvatarId = partnerAvatar,
                receiverEmail = user.email,
                content = replyText,
                imageUri = mockImage,
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(mockReply)
        }
    }
}
