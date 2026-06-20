package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReuseUApp(
    viewModel: MainViewModel = viewModel()
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val chatPartnerEmail by viewModel.selectedChatPartnerEmail.collectAsState()

    // Wrap with custom theme state
    MyApplicationTheme(darkTheme = isDarkMode) {
        if (currentUser == null) {
            // Unauthenticated Flow
            LoginScreen(viewModel = viewModel)
        } else {
            // Authenticated Flow (5 main sections)
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("app_main_scaffold"),
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ReuseU",
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                // Server Status Indicator
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(
                                                    color = Color(0xFF0F9D58),
                                                    shape = RoundedCornerShape(100)
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "ONLINE CLOUD SYNC",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        actions = {
                            IconButton(
                                onClick = { viewModel.setDarkMode(!isDarkMode) },
                                modifier = Modifier.testTag("top_theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.CloudQueue else Icons.Default.CloudQueue,
                                    contentDescription = "Cloud Status",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    // M3 standard bottom navigation bar supporting gesture insets
                    NavigationBar(
                        modifier = Modifier
                            .testTag("bottom_nav_bar")
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        // 1. Browse Tab
                        NavigationBarItem(
                            selected = currentTab == "browse",
                            onClick = { viewModel.setTab("browse") },
                            modifier = Modifier.testTag("nav_btn_browse"),
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "browse") Icons.Filled.Storefront else Icons.Outlined.Storefront,
                                    contentDescription = "Browse"
                                )
                            },
                            label = { Text("Browse", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )

                        // 2. Sell Tab
                        NavigationBarItem(
                            selected = currentTab == "sell",
                            onClick = { viewModel.setTab("sell") },
                            modifier = Modifier.testTag("nav_btn_sell"),
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "sell") Icons.Filled.AddCircle else Icons.Outlined.AddCircle,
                                    contentDescription = "Sell"
                                )
                            },
                            label = { Text("Sell", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )

                        // 3. My Items Tab
                        NavigationBarItem(
                            selected = currentTab == "my items",
                            onClick = { viewModel.setTab("my items") },
                            modifier = Modifier.testTag("nav_btn_myitems"),
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "my items") Icons.Filled.ListAlt else Icons.Outlined.ListAlt,
                                    contentDescription = "My Items"
                                )
                            },
                            label = { Text("My Items", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )

                        // 4. Messages Tab
                        NavigationBarItem(
                            selected = currentTab == "messages",
                            onClick = { viewModel.setTab("messages") },
                            modifier = Modifier.testTag("nav_btn_messages"),
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "messages") Icons.Filled.Chat else Icons.Outlined.Chat,
                                    contentDescription = "Messages"
                                )
                            },
                            label = { Text("Messages", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )

                        // 5. Profile Tab
                        NavigationBarItem(
                            selected = currentTab == "profile",
                            onClick = { viewModel.setTab("profile") },
                            modifier = Modifier.testTag("nav_btn_profile"),
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "profile") Icons.Filled.Person else Icons.Outlined.Person,
                                    contentDescription = "Profile"
                                )
                            },
                            label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            ) { innerPadding ->
                // Render corresponding tab body
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        "browse" -> BrowseScreen(viewModel = viewModel)
                        "sell" -> SellScreen(viewModel = viewModel)
                        "my items" -> MyItemsScreen(viewModel = viewModel)
                        "messages" -> MessagesScreen(viewModel = viewModel)
                        "profile" -> ProfileScreen(viewModel = viewModel)
                        else -> BrowseScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
