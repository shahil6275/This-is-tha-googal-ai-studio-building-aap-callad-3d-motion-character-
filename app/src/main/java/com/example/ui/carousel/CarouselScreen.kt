package com.example.ui.carousel

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.FigurineItem
import com.example.viewmodel.StoreViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun CarouselScreen(
    viewModel: StoreViewModel,
    onStartShopping: () -> Unit,
    onViewCart: () -> Unit,
    onViewProfile: () -> Unit,
    onViewProductDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeIndex by viewModel.carouselIndex.collectAsState()
    val cartCount by remember { derivedStateOf { viewModel.cartCount } }

    val featuredItems = viewModel.figurineCatalog.take(4)
    val currentItem = featuredItems[activeIndex]

    // Animated Backgrounds matching HTML colors
    val targetBgColor = Color(android.graphics.Color.parseColor(currentItem.bgColorHex))
    val targetPanelColor = Color(android.graphics.Color.parseColor(currentItem.panelColorHex))

    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "BgColor"
    )

    val animatedPanelColor by animateColorAsState(
        targetValue = targetPanelColor,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "PanelColor"
    )

    // Gesture swipe support
    var swipeOffset by remember { mutableStateOf(0f) }
    val configuration = LocalConfiguration.current
    val screenWidthPx = configuration.screenWidthDp * 2.5f

    // Auto-rotation timer
    var lastInteractionTime by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(activeIndex) {
        // Auto-scroll every 8 seconds if no interaction
        while (true) {
            delay(1000)
            if (System.currentTimeMillis() - lastInteractionTime > 8000) {
                viewModel.nextCarouselItem()
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(animatedBgColor)
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    swipeOffset += delta
                },
                onDragStopped = {
                    lastInteractionTime = System.currentTimeMillis()
                    if (swipeOffset > screenWidthPx * 0.15f) {
                        viewModel.prevCarouselItem()
                    } else if (swipeOffset < -screenWidthPx * 0.15f) {
                        viewModel.nextCarouselItem()
                    }
                    swipeOffset = 0f
                }
            )
    ) {
        val width = maxWidth
        val height = maxHeight

        // 1. Watermarked Giant Background text matching HTML
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = height * 0.15f),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = "BUDGETBAZAR",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = if (width < 600.dp) 64.sp else 120.sp,
                    letterSpacing = (-4).sp
                ),
                color = Color.White.copy(alpha = 0.20f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 2. Central Panel Backdrop (bottom overlay flat rectangular panel, height 60vh, width 80vw)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.80f)
                .fillMaxHeight(0.60f)
                .align(Alignment.BottomCenter)
                .background(animatedPanelColor)
        )

        // 3. Characters Placement / Display in 3D (All 4 figurines loaded in correct Z-order layer)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .align(Alignment.BottomCenter),
            contentAlignment = Alignment.BottomCenter
        ) {
            val prevIndex = (activeIndex - 1 + 4) % 4
            val nextIndex = (activeIndex + 1) % 4
            val backIndex = (activeIndex + 2) % 4

            // Layer 1: Back Figurine (Z-index 5, rendered first so it sits behind everything else)
            CharacterImageLayer(
                item = featuredItems[backIndex],
                role = ImageRole.Back,
                maxWidth = width,
                maxHeight = height,
                onClick = {}
            )

            // Layer 2: Left Figurine (Z-index 10)
            CharacterImageLayer(
                item = featuredItems[prevIndex],
                role = ImageRole.Left,
                maxWidth = width,
                maxHeight = height,
                onClick = {
                    lastInteractionTime = System.currentTimeMillis()
                    viewModel.prevCarouselItem()
                }
            )

            // Layer 3: Right Figurine (Z-index 10)
            CharacterImageLayer(
                item = featuredItems[nextIndex],
                role = ImageRole.Right,
                maxWidth = width,
                maxHeight = height,
                onClick = {
                    lastInteractionTime = System.currentTimeMillis()
                    viewModel.nextCarouselItem()
                }
            )

            // Layer 4: Center / Active Figurine (Z-index 20, rendered last so it sits on top)
            CharacterImageLayer(
                item = currentItem,
                role = ImageRole.Center,
                maxWidth = width,
                maxHeight = height,
                onClick = {
                    onViewProductDetail(currentItem.id)
                }
            )
        }

        // 4. Custom Top Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BUDGETBAZAR",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    letterSpacing = (-1).sp
                ),
                color = Color(0xFFFFB59D), // Primary Peach Accent
                modifier = Modifier.clickable { onStartShopping() }
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cart Icon with Badge count
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onViewCart() }
                        .testTag("carousel_cart_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = "Shopping Bag",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    if (cartCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-4).dp, y = 4.dp)
                                .background(Color(0xFF84D991), CircleShape) // Mint Green accent badge
                                .size(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cartCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = Color(0xFF002109)
                            )
                        }
                    }
                }

                // Profile Page Icon
                IconButton(
                    onClick = onViewProfile,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("carousel_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "User Account",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // 5. Dynamic Figurine & Series Title Info + Navigation Arrows matching HTML Bottom Layout
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp, start = 24.dp, end = 24.dp)
                .fillMaxWidth()
        ) {
            // Figurine Info text aligned
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                AnimatedContent(
                    targetState = currentItem,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300, delayMillis = 150)) togetherWith
                                fadeOut(animationSpec = tween(150))
                    },
                    label = "InfoAnim"
                ) { item ->
                    Column {
                        Text(
                            text = item.series.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                fontSize = 11.sp
                            ),
                            color = Color(0xFF84D991) // Secondary mint green accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.name.uppercase(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Black,
                                fontSize = if (width < 600.dp) 32.sp else 44.sp,
                                letterSpacing = (-1).sp,
                                lineHeight = if (width < 600.dp) 34.sp else 44.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            // Bottom Navigation Controllers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Next / Prev Round Buttons styled exactly like HTML .nav-btn
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                            .clip(CircleShape)
                            .clickable {
                                lastInteractionTime = System.currentTimeMillis()
                                viewModel.prevCarouselItem()
                            }
                            .testTag("carousel_prev_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Previous Figurine",
                            tint = Color(0xFFFFB59D), // Primary peach color arrows
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                            .clip(CircleShape)
                            .clickable {
                                lastInteractionTime = System.currentTimeMillis()
                                viewModel.nextCarouselItem()
                            }
                            .testTag("carousel_next_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Next Figurine",
                            tint = Color(0xFFFFB59D), // Primary peach color arrows
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // START SHOPPING Premium CTA Button styled exactly like HTML anchor
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onStartShopping() }
                        .padding(vertical = 8.dp)
                        .testTag("start_shopping_cta"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "START SHOPPING",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFFFFDBD0) // Soft Peach text
                    )

                    // Circle with north-east arrow
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .border(1.dp, Color.White, CircleShape)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        // We use ArrowForward rotated -45 degrees to point north-east
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Navigate to Store",
                            tint = Color.White,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(-45f)
                        )
                    }
                }
            }
        }
    }
}

enum class ImageRole {
    Center, Left, Right, Back
}

@Composable
fun CharacterImageLayer(
    item: FigurineItem,
    role: ImageRole,
    maxWidth: androidx.compose.ui.unit.Dp,
    maxHeight: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    // Exact visual sizing rules mapped to the HTML's 3D layers:
    // Center: visual height 77% (base 55% * scale 1.4)
    // Left/Right: visual height 24.75% (base 55% * scale 0.45)
    // Back: visual height 14.85% (base 55% * scale 0.27)
    val scale = when (role) {
        ImageRole.Center -> 1.4f
        ImageRole.Left, ImageRole.Right -> 0.45f
        ImageRole.Back -> 0.27f
    }

    val alpha = when (role) {
        ImageRole.Center -> 1.0f
        ImageRole.Left, ImageRole.Right -> 0.40f
        ImageRole.Back -> 0.20f
    }

    val blurRadius = when (role) {
        ImageRole.Center -> 0.dp
        ImageRole.Left, ImageRole.Right -> 2.dp
        ImageRole.Back -> 4.dp
    }

    // Centered horizontally, shifted left/right by a robust fraction of screen width
    val xOffset = when (role) {
        ImageRole.Center -> 0.dp
        ImageRole.Left -> -maxWidth * 0.38f
        ImageRole.Right -> maxWidth * 0.38f
        ImageRole.Back -> 0.dp
    }

    // Vertical offsets matching HTML positions (Center: bottom 5%, Left/Right/Back: bottom 15%)
    val yOffset = when (role) {
        ImageRole.Center -> -maxHeight * 0.05f
        ImageRole.Left, ImageRole.Right -> -maxHeight * 0.15f
        ImageRole.Back -> -maxHeight * 0.15f
    }

    // Smooth transition spec matching cubic-bezier(0.4, 0, 0.2, 1) and 650ms duration
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "Scale"
    )
    val animatedAlpha by animateFloatAsState(
        targetValue = alpha,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "Alpha"
    )
    val animatedXOffset by animateDpAsState(
        targetValue = xOffset,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "XOffset"
    )
    val animatedYOffset by animateDpAsState(
        targetValue = yOffset,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "YOffset"
    )

    Box(
        modifier = Modifier
            .offset(x = animatedXOffset, y = animatedYOffset)
            .scale(animatedScale)
            .alpha(animatedAlpha)
            .blur(blurRadius)
            .fillMaxHeight(0.55f)
            .fillMaxWidth(0.50f)
            .clickable(enabled = role != ImageRole.Center && role != ImageRole.Back) { onClick() }
            .testTag("figurine_${item.id}_layer"),
        contentAlignment = Alignment.BottomCenter
    ) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = item.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
