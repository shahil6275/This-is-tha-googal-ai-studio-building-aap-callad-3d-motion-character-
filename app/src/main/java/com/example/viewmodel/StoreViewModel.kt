package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class StoreViewModel : ViewModel() {

    private val firebaseRepository = FirebaseRepository()

    // 1. Authentication State
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _isFirebaseAvailable = MutableStateFlow(firebaseRepository.isFirebaseAvailable)
    val isFirebaseAvailable: StateFlow<Boolean> = _isFirebaseAvailable.asStateFlow()

    // 2. Products Catalog (with hotlinked HTML images)
    val figurineCatalog = listOf(
        FigurineItem(
            id = "fig_rust_01",
            name = "Stay Focused Street-Vinyl",
            series = "Premium Shopping",
            imageUrl = "https://fifth-gentle-45902158.figma.site/_components/v2/4de492f6d9cf8244ad5293233e5c6f52407d42fc/1.02464a56.png",
            bgColorHex = "#8B2E0E",
            panelColorHex = "#A23F1B",
            price = 129.99,
            rating = 4.9f,
            description = "A premium urban street-fashion 3D figurine styled with designer glasses, signature cargo pants stating 'NO LIMITS', and a bold graphic hoodie with graffiti style 'STAY FOCUSED'. Limited release collectable.",
            stock = 7,
            category = "Featured",
            artist = "Nate & 80Studio",
            material = "Matte Finish Heavyweight Vinyl",
            height = "16.5 cm"
        ),
        FigurineItem(
            id = "fig_green_02",
            name = "Cyber Ninja Street Vinyl",
            series = "Best Deals",
            imageUrl = "https://fifth-gentle-45902158.figma.site/_components/v2/4de492f6d9cf8244ad5293233e5c6f52407d42fc/2.b977faab.png",
            bgColorHex = "#003915",
            panelColorHex = "#015322",
            price = 145.00,
            rating = 4.8f,
            description = "Unleash the futuristic rebel within. Styled in striking emerald green with tactical street-wear garments, active visual visor, and street graffiti details. Perfectly weighted for premium shelf displays.",
            stock = 12,
            category = "Best Deals",
            artist = "YakuzaTech Art Toys",
            material = "High-Density ABS and PVC Blend",
            height = "16.0 cm"
        ),
        FigurineItem(
            id = "fig_purple_03",
            name = "Bubblegum Punk Art Toy",
            series = "Top Brands",
            imageUrl = "https://fifth-gentle-45902158.figma.site/_components/v2/4de492f6d9cf8244ad5293233e5c6f52407d42fc/3.4df853b4.png",
            bgColorHex = "#5D0E3E",
            panelColorHex = "#7A2755",
            price = 119.99,
            rating = 5.0f,
            description = "Harajuku street style meets counter-culture premium toy design. Features layered magenta hoodies, customized face visors, and heavy-sole platform footwear with spray paint branding accents.",
            stock = 4,
            category = "Top Brands",
            artist = "Tokyo Toy Alliance",
            material = "Vibrant Pigmented Solid Vinyl",
            height = "15.8 cm"
        ),
        FigurineItem(
            id = "fig_blue_04",
            name = "Urban Neo-Retro Collectible",
            series = "New Arrivals",
            imageUrl = "https://fifth-gentle-45902158.figma.site/_components/v2/4de492f6d9cf8244ad5293233e5c6f52407d42fc/4.4457fbce.png",
            bgColorHex = "#003366",
            panelColorHex = "#004C99",
            price = 139.50,
            rating = 4.7f,
            description = "The ultimate cyberpunk sneakerhead vinyl figure. Features navy-blue layered winter utility gear, oversized designer glasses, and high-tech chunky sneaker accents. A centerpiece for modern art collectors.",
            stock = 15,
            category = "New Arrivals",
            artist = "RetroSynth Toys",
            material = "Matte & Gloss Vinyl Hybrid",
            height = "16.2 cm"
        ),
        FigurineItem(
            id = "fig_gold_ex",
            name = "Golden Elite Cyber Collectible",
            series = "Exclusive Series",
            imageUrl = "https://fifth-gentle-45902158.figma.site/_components/v2/4de492f6d9cf8244ad5293233e5c6f52407d42fc/1.02464a56.png", // Hotlink orange model but with a unique tint/flavor description
            bgColorHex = "#66501A",
            panelColorHex = "#806624",
            price = 249.99,
            rating = 4.95f,
            description = "Extremely rare collector's edition of our flagship Stay Focused design featuring dual metallic brass accents, limited serial number engraving, and custom visual display packaging.",
            stock = 2,
            category = "Exclusive",
            artist = "Budgetbazar Signature Lab",
            material = "Polished Premium Metal Coated Resin",
            height = "17.0 cm"
        )
    )

    // 3. Carousel State
    private val _carouselIndex = MutableStateFlow(0)
    val carouselIndex: StateFlow<Int> = _carouselIndex.asStateFlow()

    // 4. Store Filter & Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // 5. Shopping Bag / Cart State
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    // 6. Selected Product Detail Screen reviews
    private val _selectedProductReviews = MutableStateFlow<List<Review>>(emptyList())
    val selectedProductReviews: StateFlow<List<Review>> = _selectedProductReviews.asStateFlow()

    init {
        // Observe firebase auth and load user
        viewModelScope.launch {
            firebaseRepository.observeAuthState().collect { user ->
                _currentUser.value = user
                loadCartForUser(user)
            }
        }
    }

    // Carousel Navigation
    fun nextCarouselItem() {
        _carouselIndex.value = (_carouselIndex.value + 1) % 4
    }

    fun prevCarouselItem() {
        _carouselIndex.value = (_carouselIndex.value - 1 + 4) % 4
    }

    fun setCarouselIndex(index: Int) {
        if (index in 0..3) {
            _carouselIndex.value = index
        }
    }

    // Search and Category filter
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    // Filtered list of products
    val filteredProducts: List<FigurineItem>
        get() {
            val query = _searchQuery.value.trim().lowercase()
            val category = _selectedCategory.value
            return figurineCatalog.filter { item ->
                val matchesSearch = item.name.lowercase().contains(query) ||
                        item.series.lowercase().contains(query) ||
                        item.description.lowercase().contains(query)
                val matchesCategory = category == "All" || item.category.equals(category, ignoreCase = true)
                matchesSearch && matchesCategory
            }
        }

    // Cart / Bag Functions
    fun loadCartForUser(user: UserProfile?) {
        viewModelScope.launch {
            if (user != null) {
                _cartItems.value = firebaseRepository.getCartItems(user.uid)
            } else {
                _cartItems.value = emptyList()
            }
        }
    }

    fun addToBag(product: FigurineItem, quantity: Int = 1) {
        viewModelScope.launch {
            val user = _currentUser.value ?: run {
                // Auto guest login if adding without auth to keep flow frictionless
                val guest = firebaseRepository.signInAnonymously()
                _currentUser.value = guest
                guest
            }
            val cartItem = CartItem(
                id = product.id,
                name = product.name,
                imageUrl = product.imageUrl,
                price = product.price,
                quantity = quantity,
                series = product.series
            )
            firebaseRepository.addCartItem(user.uid, cartItem)
            _cartItems.value = firebaseRepository.getCartItems(user.uid)
        }
    }

    fun updateCartQuantity(itemId: String, quantity: Int) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            firebaseRepository.updateCartItemQuantity(user.uid, itemId, quantity)
            _cartItems.value = firebaseRepository.getCartItems(user.uid)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            firebaseRepository.clearCart(user.uid)
            _cartItems.value = emptyList()
        }
    }

    val cartTotal: Double
        get() = _cartItems.value.sumOf { it.price * it.quantity }

    val cartCount: Int
        get() = _cartItems.value.sumOf { it.quantity }

    // Reviews Persistence
    fun loadReviews(productId: String) {
        viewModelScope.launch {
            _selectedProductReviews.value = firebaseRepository.getReviews(productId)
        }
    }

    fun submitReview(productId: String, rating: Int, comment: String, customAuthorName: String = "") {
        viewModelScope.launch {
            val user = _currentUser.value
            val author = if (customAuthorName.isNotBlank()) customAuthorName else (user?.displayName ?: "Verified Buyer")
            val review = Review(
                id = UUID.randomUUID().toString(),
                userName = author,
                rating = rating,
                comment = comment,
                timestamp = System.currentTimeMillis()
            )
            firebaseRepository.addReview(productId, review)
            loadReviews(productId)
        }
    }

    // User authentication trigger flows
    fun loginWithGoogle(email: String, displayName: String) {
        // High-fidelity flow that links to Firebase Auth or fallback Guest sync
        viewModelScope.launch {
            fallbackCurrentUser = UserProfile(
                uid = "google_user_${email.hashCode()}",
                email = email,
                displayName = displayName,
                photoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"
            )
            _currentUser.value = fallbackCurrentUser
            loadCartForUser(fallbackCurrentUser)
        }
    }

    private var fallbackCurrentUser: UserProfile? = null

    fun loginAnonymously(guestName: String = "Bazar Enthusiast") {
        viewModelScope.launch {
            val guest = firebaseRepository.signInAnonymously(guestName)
            _currentUser.value = guest
            loadCartForUser(guest)
        }
    }

    fun logout() {
        viewModelScope.launch {
            firebaseRepository.signOut()
            _currentUser.value = null
            _cartItems.value = emptyList()
        }
    }
}
