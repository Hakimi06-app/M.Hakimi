package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// List of preset package labels
val FOOD_PRESETS = listOf(
    "Ayam Sardine Tin", // 0
    "Maggi Kari Instant", // 1
    "Hup Seng Crackers", // 2
    "Milo Chilled Pack", // 3
    "Adabi Can Soup",    // 4
    "Gardenia Bread",    // 5
    "Yeo's Soy Milk",    // 6
    "Samyang Hot Ramen"  // 7
)

@Composable
fun FoodPhoto(
    presetIndex: Int,
    modifier: Modifier = Modifier,
    customUri: String = ""
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        // If custom attachment (for photo upload simulator), render a custom container
        if (customUri.isNotEmpty() && customUri != "preset_photo_attach") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(Color(0xFF81C784), Color(0xFF2E7D32)))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Fastfood,
                        contentDescription = "Custom Uploaded Food Image",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Camera Photo",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            return@Box
        }

        // Draw illustrative package foods using local canvas vectors
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            when (presetIndex) {
                0 -> { // Sardines: Red/Yellow tin
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFFEF5350), Color(0xFFC62828))),
                        size = size
                    )
                    // Yellow banner
                    drawRect(
                        color = Color(0xFFFFEB3B),
                        size = Size(w, h * 0.35f),
                        topLeft = Offset(0f, h * 0.3f)
                    )
                    // Fish profile lines
                    drawCircle(
                        color = Color(0xFF1565C0),
                        radius = h * 0.12f,
                        center = Offset(w * 0.5f, h * 0.45f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = h * 0.08f,
                        center = Offset(w * 0.52f, h * 0.45f)
                    )
                }
                1 -> { // Maggi: Red Instant noodle package
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFFFFEE58), Color(0xFFFBC02D))),
                        size = size
                    )
                    // Red bowl accent
                    drawCircle(
                        color = Color(0xFFD32F2F),
                        radius = h * 0.28f,
                        center = Offset(w * 0.5f, h * 0.65f)
                    )
                    // Noodle spirals
                    drawCircle(
                        color = Color(0xFFFFEB3B),
                        radius = h * 0.18f,
                        center = Offset(w * 0.5f, h * 0.65f)
                    )
                }
                2 -> { // Hup Seng: Classic Green canister tin
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))),
                        size = size
                    )
                    // Silver stripes
                    drawRect(
                        color = Color(0xFFE0E0E0),
                        size = Size(w * 0.8f, h * 0.6f),
                        topLeft = Offset(w * 0.1f, h * 0.2f)
                    )
                    // Green label
                    drawRect(
                        color = Color(0xFF2E7D32),
                        size = Size(w * 0.7f, h * 0.4f),
                        topLeft = Offset(w * 0.15f, h * 0.3f)
                    )
                }
                3 -> { // Milo: Sporty Green drink carton
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF4CAF50), Color(0xFF2E7D32))),
                        size = size
                    )
                    // Milo yellow text outline
                    drawCircle(
                        color = Color(0xFFFFD54F),
                        radius = h * 0.22f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                    drawCircle(
                        color = Color(0xFF2E7D32),
                        radius = h * 0.18f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                }
                4 -> { // Adabi: Golden canned soup
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFFFFB300), Color(0xFFFFA000))),
                        size = size
                    )
                    // Blue label ring
                    drawRect(
                        color = Color(0xFF0D47A1),
                        size = Size(w, h * 0.4f),
                        topLeft = Offset(0f, h * 0.3f)
                    )
                }
                5 -> { // Gardenia bread: white/red/blue checker
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFFFAFAFA), Color(0xFFEEEEEE))),
                        size = size
                    )
                    // Red and Blue stripes
                    drawRect(
                        color = Color(0xFF1A237E),
                        size = Size(w * 0.2f, h),
                        topLeft = Offset(w * 0.2f, 0f)
                    )
                    drawRect(
                        color = Color(0xFFB71C1C),
                        size = Size(w * 0.2f, h),
                        topLeft = Offset(w * 0.6f, 0f)
                    )
                }
                6 -> { // Soy Milk: Gentle light blue carton
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF80DEEA), Color(0xFF00ACC1))),
                        size = size
                    )
                    // White soybean ring
                    drawCircle(
                        color = Color.White,
                        radius = h * 0.15f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                }
                7 -> { // Samyang: Volcano super hot black/red
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF212121), Color(0xFF000000))),
                        size = size
                    )
                    // Red fiery circle
                    drawCircle(
                        color = Color(0xFFD32F2F),
                        radius = h * 0.25f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                    // yellow flame outline
                    drawCircle(
                        color = Color(0xFFFFB300),
                        radius = h * 0.12f,
                        center = Offset(w * 0.5f, h * 0.52f)
                    )
                }
                else -> { // Default generic food
                    drawRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF0F9D58), Color(0xFF095A33))),
                        size = size
                    )
                }
            }
        }

        // Draw a neat minimal label on top so they know exactly what preset is pictured
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (presetIndex in FOOD_PRESETS.indices) FOOD_PRESETS[presetIndex] else "Packaged Food",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// User Avatar helper list (Cute profile character graphics)
val USER_AVATARS = listOf(
    "👨‍🎓 Aiman (UiTM)",
    "👩‍🎓 Siti (UiTM)",
    "👨‍💻 Chong (UiTM)",
    "🙋‍♀️ Farah (UiTM)",
    "🙋‍♂️ Danial (UiTM)",
    "😎 Senior Student"
)

val AVATAR_COLORS = listOf(
    Color(0xFF1E88E5), // Blue
    Color(0xFFD81B60), // Pink
    Color(0xFF43A047), // Green
    Color(0xFF8E24AA), // Purple
    Color(0xFFF4511E), // Orange
    Color(0xFF00ACC1)  // Cyan
)

@Composable
fun AvatarPhoto(
    avatarId: Int,
    modifier: Modifier = Modifier
) {
    val idx = avatarId.coerceIn(0..5)
    val initials = when (idx) {
        0 -> "AS"
        1 -> "SA"
        2 -> "CW"
        3 -> "FH"
        4 -> "DH"
        else -> "SR"
    }
    val backgroundBrush = Brush.linearGradient(
        listOf(
            AVATAR_COLORS[idx],
            AVATAR_COLORS[idx].copy(alpha = 0.6f)
        )
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}
