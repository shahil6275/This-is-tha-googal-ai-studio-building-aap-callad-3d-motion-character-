package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val TAG = "FirebaseRepository"

    // Gracefully handle missing Firebase initialization
    val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "Firebase Auth is not initialized (google-services.json is missing). Using offline local sandbox.")
            null
        }
    }

    val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "Firebase Firestore is not initialized (google-services.json is missing). Using offline local sandbox.")
            null
        }
    }

    // Checking if Firebase is fully operational on this build
    val isFirebaseAvailable: Boolean
        get() = auth != null && firestore != null

    // Fallback in-memory/pref cache for cart and reviews when Firebase isn't configured
    private var fallbackCart = mutableListOf<CartItem>()
    private var fallbackReviews = mutableMapOf<String, MutableList<Review>>()
    private var fallbackCurrentUser: UserProfile? = null

    // Auth flows
    fun getCurrentUser(): UserProfile? {
        val firebaseUser = auth?.currentUser
        if (firebaseUser != null) {
            return UserProfile(
                uid = firebaseUser.uid,
                email = firebaseUser.email ?: "",
                displayName = firebaseUser.displayName ?: "Bazar Shopper",
                photoUrl = firebaseUser.photoUrl?.toString() ?: ""
            )
        }
        return fallbackCurrentUser
    }

    fun observeAuthState(): Flow<UserProfile?> = callbackFlow {
        if (auth == null) {
            trySend(fallbackCurrentUser)
            awaitClose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                val user = firebaseAuth.currentUser
                if (user != null) {
                    trySend(
                        UserProfile(
                            uid = user.uid,
                            email = user.email ?: "",
                            displayName = user.displayName ?: "Bazar Shopper",
                            photoUrl = user.photoUrl?.toString() ?: ""
                        )
                    )
                } else {
                    trySend(fallbackCurrentUser)
                }
            }
            auth?.addAuthStateListener(listener)
            awaitClose { auth?.removeAuthStateListener(listener) }
        }
    }

    // Simulated login for easy verification or if Firebase is missing
    fun signInAnonymously(displayName: String = "Bazar Enthusiast"): UserProfile {
        fallbackCurrentUser = UserProfile(
            uid = "local_guest_user",
            email = "guest@budgetbazar.com",
            displayName = displayName,
            photoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"
        )
        return fallbackCurrentUser!!
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sign out from Firebase Auth", e)
        }
        fallbackCurrentUser = null
    }

    // Firestore Products & Reviews persistence
    suspend fun getReviews(productId: String): List<Review> {
        if (firestore != null) {
            try {
                val snapshot = firestore!!.collection("products")
                    .document(productId)
                    .collection("reviews")
                    .orderBy("timestamp")
                    .get()
                    .await()
                return snapshot.toObjects(Review::class.java)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching reviews from Firestore, using local fallback", e)
            }
        }
        return fallbackReviews[productId] ?: emptyList()
    }

    suspend fun addReview(productId: String, review: Review): Boolean {
        if (firestore != null) {
            try {
                firestore!!.collection("products")
                    .document(productId)
                    .collection("reviews")
                    .document(review.id)
                    .set(review)
                    .await()
                return true
            } catch (e: Exception) {
                Log.e(TAG, "Error adding review to Firestore, saving locally", e)
            }
        }
        // Fallback
        val list = fallbackReviews.getOrPut(productId) { mutableListOf() }
        list.add(review)
        return true
    }

    // Firestore Cart sync
    suspend fun getCartItems(uid: String): List<CartItem> {
        if (firestore != null && uid != "local_guest_user") {
            try {
                val snapshot = firestore!!.collection("users")
                    .document(uid)
                    .collection("cart")
                    .get()
                    .await()
                return snapshot.toObjects(CartItem::class.java)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching cart from Firestore", e)
            }
        }
        return fallbackCart
    }

    suspend fun addCartItem(uid: String, item: CartItem): Boolean {
        if (firestore != null && uid != "local_guest_user") {
            try {
                firestore!!.collection("users")
                    .document(uid)
                    .collection("cart")
                    .document(item.id)
                    .set(item)
                    .await()
                return true
            } catch (e: Exception) {
                Log.e(TAG, "Error writing cart item to Firestore", e)
            }
        }
        // Fallback
        val existingIndex = fallbackCart.indexOfFirst { it.id == item.id }
        if (existingIndex >= 0) {
            val existingItem = fallbackCart[existingIndex]
            fallbackCart[existingIndex] = existingItem.copy(quantity = existingItem.quantity + item.quantity)
        } else {
            fallbackCart.add(item)
        }
        return true
    }

    suspend fun updateCartItemQuantity(uid: String, itemId: String, quantity: Int): Boolean {
        if (firestore != null && uid != "local_guest_user") {
            try {
                if (quantity <= 0) {
                    firestore!!.collection("users")
                        .document(uid)
                        .collection("cart")
                        .document(itemId)
                        .delete()
                        .await()
                } else {
                    firestore!!.collection("users")
                        .document(uid)
                        .collection("cart")
                        .document(itemId)
                        .update("quantity", quantity)
                        .await()
                }
                return true
            } catch (e: Exception) {
                Log.e(TAG, "Error updating cart item in Firestore", e)
            }
        }
        // Fallback
        val index = fallbackCart.indexOfFirst { it.id == itemId }
        if (index >= 0) {
            if (quantity <= 0) {
                fallbackCart.removeAt(index)
            } else {
                fallbackCart[index] = fallbackCart[index].copy(quantity = quantity)
            }
        }
        return true
    }

    suspend fun clearCart(uid: String) {
        if (firestore != null && uid != "local_guest_user") {
            try {
                val colRef = firestore!!.collection("users").document(uid).collection("cart")
                val snapshot = colRef.get().await()
                for (doc in snapshot.documents) {
                    doc.reference.delete().await()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error clearing cart in Firestore", e)
            }
        }
        fallbackCart.clear()
    }
}
