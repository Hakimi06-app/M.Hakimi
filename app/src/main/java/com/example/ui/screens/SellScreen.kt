package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ProductionQuantityLimits
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FOOD_PRESETS
import com.example.ui.components.FoodPhoto
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SellScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Canned Food") }
    var description by remember { mutableStateOf("") }
    var originalPriceStr by remember { mutableStateOf("") }
    var discountedPriceStr by remember { mutableStateOf("") }
    var stockStr by remember { mutableStateOf("1") }
    var location by remember { mutableStateOf("Kolej Baiduri") }
    var selectedPresetIndex by remember { mutableStateOf(0) }
    var daysToExpiry by remember { mutableStateOf(3f) } // Default 3 days left
    var customUri by remember { mutableStateOf("") } // Custom upload simulator
    var formError by remember { mutableStateOf("") }

    val categories = listOf("Canned Food", "Instant Noodles", "Snacks", "Beverages", "Bakery", "Others")
    val uitmLocations = listOf(
        "Kolej Baiduri Block A", "Kolej Baiduri Block B", "Kolej Sakuran",
        "Kolej Cemara", "Kolej Dahlia", "Student Cafeteria Foyer", "Academic Block Block B"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("sell_scroll_container")
    ) {
        Text(
            text = "Publish Food Listing",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Help reduce food waste on UiTM PG campus. Set discounts for almost-expired packaged items.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Card Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Item Name
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Product Name") },
                    placeholder = { Text("e.g. Maggi Curry 5-Pack") },
                    leadingIcon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sell_title_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                )

                // Category Dropdown simulated chips
                Column {
                    Text(
                        text = "Food Category",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.take(3).forEach { cat ->
                            CategoryChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.drop(3).forEach { cat ->
                            CategoryChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }

                // Days to Expiry Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Days Untill Expiry:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${daysToExpiry.toInt()} Days Left",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Slider(
                        value = daysToExpiry,
                        onValueChange = { daysToExpiry = it },
                        valueRange = 1f..30f,
                        steps = 29,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Condition / Expire notes") },
                    placeholder = { Text("e.g. Box is sealed, shelf-expired next week. Still crispy and good!") },
                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("sell_desc_input"),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                )

                // Prices & Stock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Original price
                    OutlinedTextField(
                        value = originalPriceStr,
                        onValueChange = { originalPriceStr = it },
                        label = { Text("Original RM") },
                        placeholder = { Text("5.50") },
                        leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sell_orig_price_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )

                    // Selling price
                    OutlinedTextField(
                        value = discountedPriceStr,
                        onValueChange = { discountedPriceStr = it },
                        label = { Text("Selling RM") },
                        placeholder = { Text("2.00") },
                        leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sell_disc_price_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )

                    // Stock
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it },
                        label = { Text("Stock") },
                        placeholder = { Text("1") },
                        leadingIcon = { Icon(Icons.Default.ProductionQuantityLimits, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.8f)
                            .testTag("sell_stock_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                    )
                }

                // Pick-up Residencia / dorm unit selection
                Column {
                    Text(
                        text = "UiTM PG Residence Pickup Location",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ScrollableTabRow(
                        selectedTabIndex = uitmLocations.indexOf(location).coerceAtLeast(0),
                        edgePadding = 0.dp,
                        divider = {},
                        indicator = {},
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        uitmLocations.forEach { loc ->
                            Tab(
                                selected = location == loc,
                                onClick = { location = loc },
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                text = {
                                    Text(
                                        loc,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (location == loc) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                    )
                                }
                            )
                        }
                    }
                }

                // Preset package style selector (important so photo displays instantly)
                Column {
                    Text(
                        text = "Select Package Photo Graphic Style",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Choose the graphic matches your packaged food type:",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        itemsIndexed(FOOD_PRESETS) { idx, label ->
                            val isSelected = selectedPresetIndex == idx && customUri.isEmpty()
                            Box(
                                modifier = Modifier
                                    .size(75.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        selectedPresetIndex = idx
                                        customUri = ""
                                    }
                            ) {
                                FoodPhoto(presetIndex = idx, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Simulated Camera selection button
                    Button(
                        onClick = {
                            customUri = "custom_camera_uri_123"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (customUri.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = if (customUri.isNotEmpty()) Color.White else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (customUri.isNotEmpty()) "✓ Photo Attached (Custom Camera)" else "Simulate Camera Photo Upload",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (customUri.isNotEmpty()) Color.White else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Error output
                if (formError.isNotEmpty()) {
                    Text(
                        text = formError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // PUBLISH button
                Button(
                    onClick = {
                        val originalPrice = originalPriceStr.toDoubleOrNull()
                        val discountedPrice = discountedPriceStr.toDoubleOrNull()
                        val stock = stockStr.toIntOrNull()

                        if (title.trim().isEmpty()) {
                            formError = "Please enter the product title."
                        } else if (originalPrice == null || originalPrice <= 0f) {
                            formError = "Please enter a valid original price."
                        } else if (discountedPrice == null || discountedPrice <= 0f) {
                            formError = "Please enter a valid selling price."
                        } else if (discountedPrice >= originalPrice) {
                            formError = "Selling price must be lower than original price (give students a discount!)."
                        } else if (stock == null || stock <= 0) {
                            formError = "Please enter a valid stock quantity."
                        } else {
                            formError = ""
                            // Add Listing
                            viewModel.publishListing(
                                title = title.trim(),
                                category = selectedCategory,
                                daysToExpiry = daysToExpiry.toInt(),
                                description = description.trim().ifEmpty { "Sealed unpackaged food, great for breakfast/lunch." },
                                originalPrice = originalPrice,
                                discountedPrice = discountedPrice,
                                stock = stock,
                                location = location,
                                presetPhotoIndex = selectedPresetIndex,
                                customUri = customUri
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("publish_listing_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Publish to Student Hub",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RowScope.CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}
