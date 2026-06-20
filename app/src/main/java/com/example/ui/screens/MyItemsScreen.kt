package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodItem
import com.example.data.PurchaseOrder
import com.example.ui.components.FoodPhoto
import com.example.ui.viewmodel.MainViewModel

@Composable
fun MyItemsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val activeRole by viewModel.currentRole.collectAsState()
    val sellerListings by viewModel.sellerItems.collectAsState()
    val orders by viewModel.purchaseOrders.collectAsState()

    var sellerTab by remember { mutableStateOf("listings") } // "listings" or "sold"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Mode Header Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (activeRole == "BUYER") "My Purchased Items" else "Seller Hub",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Role: $activeRole",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            text = if (activeRole == "BUYER") "Track food claims and meet sellers on campus for pickup."
                   else "Manage your active listings and monitor student pickup claims.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (activeRole == "BUYER") {
            // BUYER CLAIMS VIEW
            if (orders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Icon(
                            Icons.Default.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "You haven't claimed any items yet.",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Browse the Student Student Hub to claim almost-expired packages at great discounts!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("buyer_orders_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(orders, key = { it.id }) { order ->
                        BuyerOrderCard(
                            order = order,
                            onChatSeller = {
                                viewModel.startChat(
                                    partnerEmail = order.sellerEmail,
                                    partnerName = "UiTM Seller Peer",
                                    partnerAvatarId = 0,
                                    itemId = order.itemId
                                )
                            }
                        )
                    }
                }
            }
        } else {
            // SELLER LIST AND MONITOR VIEW
            // Toggles between active listings and student sold orders
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                TabButton(
                    label = "Active Listings (${sellerListings.filter { it.status == "AVAILABLE" }.size})",
                    selected = sellerTab == "listings",
                    onClick = { sellerTab = "listings" },
                    modifier = Modifier.weight(1f).testTag("seller_listings_tab")
                )
                TabButton(
                    label = "Sold & Monitor (${orders.size})",
                    selected = sellerTab == "sold",
                    onClick = { sellerTab = "sold" },
                    modifier = Modifier.weight(1f).testTag("seller_sold_monitor_tab")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (sellerTab == "listings") {
                val activeItems = sellerListings.filter { it.status == "AVAILABLE" }
                if (activeItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "You have no active listings right now.",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("seller_listings_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(activeItems, key = { it.id }) { item ->
                            SellerListingCard(
                                item = item,
                                onDelete = { viewModel.deleteListing(item) }
                            )
                        }
                    }
                }
            } else {
                // Sold monitoring
                if (orders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No sold items to monitor yet.",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("seller_pickup_orders_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(orders, key = { it.id }) { order ->
                            SellerMonitorOrderCard(
                                order = order,
                                onUpdateStatus = { newStatus ->
                                    viewModel.updateOrderStatus(order, newStatus)
                                },
                                onChatBuyer = {
                                    viewModel.startChat(
                                        partnerEmail = order.buyerEmail,
                                        partnerName = "UiTM Student Buyer",
                                        partnerAvatarId = 3,
                                        itemId = order.itemId
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        ),
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BuyerOrderCard(
    order: PurchaseOrder,
    onChatSeller: () -> Unit
) {
    val dateStr = getExpiryFormattedDate(order.purchaseDate)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // PROMINENT PHOTO IN CLAIM CARD
            FoodPhoto(
                presetIndex = order.presetPhotoIndex,
                customUri = order.photoUri,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Bought on: $dateStr",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    text = "Price: RM ${String.format("%.2f", order.discountedPrice)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Pickup Status
                StatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onChatSeller,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Icon(
                    Icons.Default.Chat,
                    contentDescription = "Chat with Seller",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun SellerListingCard(
    item: FoodItem,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodPhoto(
                presetIndex = item.presetPhotoIndex,
                customUri = item.photoUri,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Discount Price: RM ${String.format("%.2f", item.discountedPrice)}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Expires in: ${getRemainingDays(item.expiryDate)} days",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove Item",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun SellerMonitorOrderCard(
    order: PurchaseOrder,
    onUpdateStatus: (String) -> Unit,
    onChatBuyer: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FoodPhoto(
                    presetIndex = order.presetPhotoIndex,
                    customUri = order.photoUri,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Buyer: ${order.buyerEmail.substringBefore("@")}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "RM ${String.format("%.2f", order.discountedPrice)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onChatBuyer,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Icon(
                        Icons.Default.Chat,
                        contentDescription = "Chat Buyer",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress tracking adjustments
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = order.status)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (order.status == "PENDING_PICKUP") {
                        Button(
                            onClick = { onUpdateStatus("PICKED_UP") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Complete Pickup", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { onUpdateStatus("PENDING_PICKUP") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.outline
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Reset Status", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (color, text, icon) = when (status) {
        "PENDING_PICKUP" -> Triple(Color(0xFFE6A23C).copy(alpha = 0.15f), "Pending Pickup", Icons.Default.PendingActions)
        "PICKED_UP" -> Triple(Color(0xFF67C23A).copy(alpha = 0.15f), "Picked Up / Completed", Icons.Default.CheckCircle)
        "COMPLETED" -> Triple(Color(0xFF67C23A).copy(alpha = 0.15f), "Completed", Icons.Default.CheckCircle)
        else -> Triple(Color.Gray.copy(alpha = 0.15f), "Claimed", Icons.Default.Info)
    }

    val tint = when (status) {
        "PENDING_PICKUP" -> Color(0xFFD08200)
        "PICKED_UP", "COMPLETED" -> Color(0xFF459424)
        else -> Color.Gray
    }

    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = tint
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 10.sp,
                color = tint,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
