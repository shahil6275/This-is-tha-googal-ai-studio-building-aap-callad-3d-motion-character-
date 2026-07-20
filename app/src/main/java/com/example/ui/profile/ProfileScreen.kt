package com.example.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: StoreViewModel,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isFirebaseAvailable by viewModel.isFirebaseAvailable.collectAsState()

    val email = currentUser?.email ?: "guest@budgetbazar.com"
    val displayName = currentUser?.displayName ?: "Bazar Guest"
    val photoUrl = currentUser?.photoUrl?.ifBlank { null }
        ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "COLLECTOR ACCOUNT",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1C1B1F))
            )
        },
        containerColor = Color(0xFF1C1B1F),
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 600.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Profile Photo with Gold / Green border ring
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(Color(0xFF2E3033), CircleShape)
                    .border(
                        BorderStroke(
                            2.dp,
                            if (currentUser?.uid == "local_guest_user") Color(0xFFBBC3FF) else Color(0xFFD0BCFF)
                        ),
                        CircleShape
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Profile Photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display Name
            Text(
                text = displayName.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                ),
                color = Color.White
            )

            // Email Address
            Text(
                text = email,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Premium Provider Badge
            Surface(
                color = if (currentUser?.uid == "local_guest_user") Color(0xFFBBC3FF).copy(alpha = 0.15f) else Color(0xFFD0BCFF).copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (currentUser?.uid == "local_guest_user") Color(0xFFBBC3FF).copy(alpha = 0.4f) else Color(0xFFD0BCFF).copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = if (currentUser?.uid == "local_guest_user") "BOUTIQUE GUEST ACCESS" else "SECURED GOOGLE SIGN-IN",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = if (currentUser?.uid == "local_guest_user") Color(0xFFBBC3FF) else Color(0xFFD0BCFF),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Connection Status & Info Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3033)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF49454F)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "CLOUD SECURITY STATE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    StatusItem(
                        icon = Icons.Default.CloudQueue,
                        label = "Firestore database",
                        status = if (isFirebaseAvailable) "Configured & Active" else "Sandbox Emulation",
                        statusColor = if (isFirebaseAvailable) Color(0xFFBBC3FF) else Color(0xFFD0BCFF)
                    )

                    StatusItem(
                        icon = Icons.Default.VerifiedUser,
                        label = "Firebase Authentication",
                        status = if (isFirebaseAvailable) "Ready for Credentials" else "Guest Authorization",
                        statusColor = if (isFirebaseAvailable) Color(0xFFBBC3FF) else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Simulated Historic Order Records
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "MY COLLECTIBLE ARCHIVES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )

                if (currentUser?.uid == "local_guest_user") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3033)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(20.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Guest users have no historic purchase archives. Sign in to track deliveries.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    OrderRecordRow(
                        orderId = "BB-843105",
                        date = "Jul 18, 2026",
                        items = "1x Stay Focused Street-Vinyl",
                        total = "$144.99",
                        status = "Preparing Shipment"
                    )
                    OrderRecordRow(
                        orderId = "BB-290481",
                        date = "Jun 24, 2026",
                        items = "1x Cyber Ninja Street Vinyl",
                        total = "$160.00",
                        status = "Delivered"
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Logout CTA Button
            Button(
                onClick = {
                    viewModel.logout()
                    onSignOut()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF8B2E0E),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_sign_out_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = "Sign Out")
                    Text(
                        text = "DISCONNECT SESSION",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
            }
        }
    }
}

@Composable
fun StatusItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    status: String,
    statusColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
        }
        Text(text = status, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = statusColor)
    }
}

@Composable
fun OrderRecordRow(
    orderId: String,
    date: String,
    items: String,
    total: String,
    status: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3033)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF49454F).copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = orderId, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFFD0BCFF))
                Text(text = date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = items, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Total Paid: $total", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
                Surface(
                    color = if (status == "Delivered") Color(0xFFBBC3FF).copy(alpha = 0.15f) else Color(0xFFD0BCFF).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = status.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (status == "Delivered") Color(0xFFBBC3FF) else Color(0xFFD0BCFF),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
