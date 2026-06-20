package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Send
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.ui.components.AvatarPhoto
import com.example.ui.components.FoodPhoto
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val chatPartnerEmail by viewModel.selectedChatPartnerEmail.collectAsState()
    val threadItems by viewModel.userChatsList.collectAsState()
    val chatMessages by viewModel.activeChatMessages.collectAsState()

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (chatPartnerEmail == null) {
            // Conversational list
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "My Conversations",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Coordinate transactions with other students of UiTM Pasir Gudang.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (threadItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ChatBubble,
                                contentDescription = null,
                                modifier = Modifier.size(54.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No chats yet.",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                            Text(
                                "Go to the Browse tab and Click 'Chat Seller' on any item!",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("conversations_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(threadItems, key = { it.id }) { msg ->
                            val isUserSender = msg.senderEmail == currentUser?.email
                            val partnerEmail = if (isUserSender) msg.receiverEmail else msg.senderEmail
                            val partnerName = if (isUserSender) "UiTM Student Peer" else msg.senderName
                            val partnerAvatar = if (isUserSender) 1 else msg.senderAvatarId

                            ConversationThreadRow(
                                latestMessage = msg,
                                partnerName = partnerName,
                                partnerAvatarId = partnerAvatar,
                                onClick = {
                                    viewModel.startChat(
                                        partnerEmail = partnerEmail,
                                        partnerName = partnerName,
                                        partnerAvatarId = partnerAvatar,
                                        itemId = null
                                    )
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Detailed Chat with current partner
            val partnerEmail = chatPartnerEmail!!
            val partnerName = chatMessages.firstOrNull { it.senderEmail == partnerEmail }?.senderName
                ?: chatMessages.firstOrNull { it.receiverEmail == partnerEmail }?.senderName
                ?: "UiTM PG Student"
            val partnerAvatar = chatMessages.firstOrNull { it.senderEmail == partnerEmail }?.senderAvatarId
                ?: 1

            // Chat View Model header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.exitChat() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.width(4.dp))

                AvatarPhoto(avatarId = partnerAvatar, modifier = Modifier.size(38.dp))

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = partnerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "● Online (Active Studio Sync)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Divider()

            val listState = rememberLazyListState()

            // Message Bubble list scrollable area
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("chat_messages_list")
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatMessages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        isMe = (msg.senderEmail == currentUser?.email),
                        partnerAvatarId = partnerAvatar
                    )
                }
            }

            // Chat Input & Simulated upload picture line
            ChatInputBar(
                onSendMessage = { txt, img ->
                    viewModel.sendChatMessage(txt, img)
                    scope.launch {
                        // Scroll to bottom
                        if (chatMessages.isNotEmpty()) {
                            listState.animateScrollToItem(chatMessages.size - 1)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ConversationThreadRow(
    latestMessage: ChatMessage,
    partnerName: String,
    partnerAvatarId: Int,
    onClick: () -> Unit
) {
    val dateStr = getExpiryFormattedDate(latestMessage.timestamp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("convo_row_${latestMessage.conversationId}"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarPhoto(avatarId = partnerAvatarId, modifier = Modifier.size(42.dp))

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = partnerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = dateStr,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (latestMessage.senderEmail == "system@reuseu.edu.my") latestMessage.content
                           else if (latestMessage.imageUri.isNotEmpty()) "📷 [Attached Image] ${latestMessage.content}"
                           else latestMessage.content,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    isMe: Boolean,
    partnerAvatarId: Int
) {
    val bubbleColor = if (isMe) MaterialTheme.colorScheme.primaryContainer 
                       else if (message.senderEmail == "system@reuseu.edu.my") MaterialTheme.colorScheme.surfaceVariant
                       else MaterialTheme.colorScheme.surface

    val alignment = if (isMe) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Show avatar icon beside left messages
            if (!isMe && message.senderEmail != "system@reuseu.edu.my") {
                AvatarPhoto(avatarId = partnerAvatarId, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMe) 16.dp else 2.dp,
                    bottomEnd = if (isMe) 2.dp else 16.dp
                ),
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .testTag("chat_bubble_${message.id}")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Sender badge if system
                    if (message.senderEmail == "system@reuseu.edu.my") {
                        Text(
                            text = "ReuseU Announcement",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    // Render simulated image in-bubble!
                    if (message.imageUri.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.background)
                        ) {
                            if (message.imageUri == "preset_photo_attach" || message.imageUri == "custom_camera_uri_123") {
                                // Render a realistic pack food photo drawing
                                FoodPhoto(presetIndex = 1, modifier = Modifier.fillMaxSize())
                            } else {
                                // Draw simulation image icon
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                    Text("Simulated Attached Photo", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Text Content
                    Text(
                        text = message.content,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun ChatInputBar(
    onSendMessage: (String, String) -> Unit
) {
    var textMessage by remember { mutableStateOf("") }
    var attachedImageUri by remember { mutableStateOf("") }

    // Toggle popover options for selecting simulated attachment photo
    var showAttachmentChoices by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(8.dp)
    ) {
        // Thumbnail of attached photo if exists
        if (attachedImageUri.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("📷 Simulated Package Food Attached", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = { attachedImageUri = "" }) {
                    Text("Remove", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Choice bar listing package attachment choices
        if (showAttachmentChoices) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Simulate Attaching Picture:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Options: Maggi packet, Milo can, generic food
                        Button(
                            onClick = {
                                attachedImageUri = "preset_photo_attach"
                                showAttachmentChoices = false
                            },
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Attach Food Photo", fontSize = 10.sp)
                        }
                        Button(
                            onClick = {
                                attachedImageUri = "custom_camera_uri_123"
                                showAttachmentChoices = false
                            },
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Attach Item Photo 2", fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Attach Picture Button
            IconButton(
                onClick = { showAttachmentChoices = !showAttachmentChoices },
                modifier = Modifier.testTag("attach_picture_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = "Attach picture",
                    tint = if (attachedImageUri.isNotEmpty()) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            // Input field
            OutlinedTextField(
                value = textMessage,
                onValueChange = { textMessage = it },
                placeholder = { Text("Write message here...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text")
                    .padding(horizontal = 4.dp),
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            // Send icon button
            IconButton(
                onClick = {
                    if (textMessage.trim().isNotEmpty() || attachedImageUri.isNotEmpty()) {
                        onSendMessage(textMessage.trim(), attachedImageUri)
                        textMessage = ""
                        attachedImageUri = ""
                    }
                },
                modifier = Modifier.testTag("send_message_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
