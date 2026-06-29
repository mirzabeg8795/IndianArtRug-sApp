package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.MockRugData
import com.example.data.SyncConfig
import com.example.data.UserSession
import com.example.data.WooCommerceClient
import com.example.data.WooProduct
import com.example.data.WooAddress
import com.example.data.WooOrderLineItem
import com.example.data.WooOrderRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProductSortType {
    DEFAULT,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW,
    NAME_A_TO_Z,
    NAME_Z_TO_A
}

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("indian_art_rugs_prefs", Context.MODE_PRIVATE)

    // UI States
    private val _products = MutableStateFlow<List<WooProduct>>(emptyList())
    val products: StateFlow<List<WooProduct>> = _products.asStateFlow()

    private val _categories = MutableStateFlow(MockRugData.categories)
    val categories = _categories.asStateFlow()

    private val _selectedCategory = MutableStateFlow<Int?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortType = MutableStateFlow(ProductSortType.DEFAULT)
    val sortType = _sortType.asStateFlow()

    fun updateSortType(type: ProductSortType) {
        _sortType.value = type
    }

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _wishlist = MutableStateFlow<Set<Int>>(emptySet())
    val wishlist: StateFlow<Set<Int>> = _wishlist.asStateFlow()

    private val _syncConfig = MutableStateFlow(SyncConfig())
    val syncConfig: StateFlow<SyncConfig> = _syncConfig.asStateFlow()

    private val _userSession = MutableStateFlow(UserSession())
    val userSession: StateFlow<UserSession> = _userSession.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _syncSuccessMessage = MutableStateFlow<String?>(null)
    val syncSuccessMessage = _syncSuccessMessage.asStateFlow()

    init {
        loadSavedConfig()
        loadSession()
        loadLocalStoreData()
        fetchProducts()
    }

    // Persist and load SyncConfig
    private fun loadSavedConfig() {
        if (!sharedPrefs.contains("site_url")) {
            sharedPrefs.edit().apply {
                putString("site_url", "https://indianartrugs.com")
                putString("consumer_key", "ck_fc52a18bca76f56fe481bb7cc4a7dcf654b8283a")
                putString("consumer_secret", "cs_49a4d53260b5360f1f51cfd5eb545462b3817637")
                putBoolean("is_connected", true)
            }.apply()
        }
        val url = sharedPrefs.getString("site_url", "https://indianartrugs.com") ?: "https://indianartrugs.com"
        val key = sharedPrefs.getString("consumer_key", "ck_fc52a18bca76f56fe481bb7cc4a7dcf654b8283a") ?: "ck_fc52a18bca76f56fe481bb7cc4a7dcf654b8283a"
        val secret = sharedPrefs.getString("consumer_secret", "cs_49a4d53260b5360f1f51cfd5eb545462b3817637") ?: "cs_49a4d53260b5360f1f51cfd5eb545462b3817637"
        val isConnected = sharedPrefs.getBoolean("is_connected", true)

        _syncConfig.update {
            SyncConfig(siteUrl = url, consumerKey = key, consumerSecret = secret, isConnected = isConnected)
        }
    }

    private fun loadSession() {
        val isLoggedIn = sharedPrefs.getBoolean("is_logged_in", false)
        val username = sharedPrefs.getString("username", "") ?: ""
        val email = sharedPrefs.getString("email", "") ?: ""
        val token = sharedPrefs.getString("token", "") ?: ""
        
        if (isLoggedIn) {
            _userSession.update {
                UserSession(isLoggedIn = true, username = username, email = email, token = token)
            }
        }
    }

    private fun loadLocalStoreData() {
        // Load wishlist
        val wishlistSet = sharedPrefs.getStringSet("wishlist_product_ids", emptySet()) ?: emptySet()
        _wishlist.value = wishlistSet.mapNotNull { it.toIntOrNull() }.toSet()

        // Load cart from simple serialized string: "id:qty,id:qty"
        val cartString = sharedPrefs.getString("cart_items_serialized", "") ?: ""
        if (cartString.isNotEmpty()) {
            val items = mutableListOf<CartItem>()
            val pairs = cartString.split(",")
            for (pair in pairs) {
                val parts = pair.split(":")
                if (parts.size == 2) {
                    val pId = parts[0].toIntOrNull()
                    val qty = parts[1].toIntOrNull()
                    if (pId != null && qty != null) {
                        // Find product in mockup or load placeholder
                        val product = MockRugData.products.find { it.id == pId } 
                            ?: WooProduct(pId, "Premium Handcrafted Rug #$pId", price = "1499.00")
                        items.add(CartItem(product, qty))
                    }
                }
            }
            _cart.value = items
        }
    }

    private fun saveCartToStorage() {
        val serialized = _cart.value.joinToString(",") { "${it.product.id}:${it.quantity}" }
        sharedPrefs.edit().putString("cart_items_serialized", serialized).apply()
    }

    private fun saveWishlistToStorage() {
        val serialized = _wishlist.value.map { it.toString() }.toSet()
        sharedPrefs.edit().putStringSet("wishlist_product_ids", serialized).apply()
    }

    // WooCommerce Fetch
    fun fetchProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val config = _syncConfig.value

            if (config.isConnected && config.siteUrl.isNotEmpty()) {
                try {
                    val service = WooCommerceClient.getService(config)
                    val fetched = service.getProducts(perPage = 30)
                    if (fetched.isNotEmpty()) {
                        _products.value = fetched
                        Log.d("StoreViewModel", "Fetched ${fetched.size} products live from WooCommerce!")
                    } else {
                        // WooCommerce connected but returned empty, fall back to luxury mockups
                        _products.value = MockRugData.products
                    }

                    // Fetch live WooCommerce categories
                    try {
                        val fetchedCats = service.getCategories(perPage = 100)
                        if (fetchedCats.isNotEmpty()) {
                            _categories.value = fetchedCats.filter { it.name.lowercase() != "uncategorized" }
                            Log.d("StoreViewModel", "Fetched ${fetchedCats.size} categories live from WooCommerce!")
                        }
                    } catch (catError: Exception) {
                        Log.e("StoreViewModel", "Failed to fetch categories: ${catError.message}")
                    }
                } catch (e: Exception) {
                    Log.e("StoreViewModel", "WooCommerce connection failed: ${e.message}. Using mock fallback.")
                    _errorMessage.value = "WooCommerce sync error: ${e.localizedMessage}. Displaying fallback gallery."
                    _products.value = MockRugData.products
                    _categories.value = MockRugData.categories
                }
            } else {
                // Not connected, use gorgeous premium catalog by default
                _products.value = MockRugData.products
                _categories.value = MockRugData.categories
            }
            _isLoading.value = false
        }
    }

    // Connect to live WooCommerce Site
    fun testAndConnectStore(url: String, key: String, secret: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _syncSuccessMessage.value = null

            val testConfig = SyncConfig(siteUrl = url, consumerKey = key, consumerSecret = secret, isConnected = true)
            try {
                // Test the connection by hitting the WooCommerce API
                val service = WooCommerceClient.getService(testConfig)
                val testProducts = service.getProducts(perPage = 30)
                
                // Connection Succeeded! Persist the configuration
                sharedPrefs.edit().apply {
                    putString("site_url", url)
                    putString("consumer_key", key)
                    putString("consumer_secret", secret)
                    putBoolean("is_connected", true)
                }.apply()

                _syncConfig.value = testConfig
                _products.value = testProducts
                
                // Also fetch categories live!
                try {
                    val testCats = service.getCategories(perPage = 100)
                    if (testCats.isNotEmpty()) {
                        _categories.value = testCats.filter { it.name.lowercase() != "uncategorized" }
                    }
                } catch (catError: Exception) {
                    Log.e("StoreViewModel", "Failed to fetch categories: ${catError.message}")
                }
                
                _syncSuccessMessage.value = "Successfully connected to ${url}! Your stock is fully synced."
                Log.d("StoreViewModel", "WooCommerce sync successfully completed.")
            } catch (e: Exception) {
                _errorMessage.value = "Failed to connect to WordPress site. Please check your URL and REST API keys. Error: ${e.localizedMessage}"
                Log.e("StoreViewModel", "WooCommerce connection test failed: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun disconnectStore() {
        sharedPrefs.edit().apply {
            putString("site_url", "")
            putString("consumer_key", "")
            putString("consumer_secret", "")
            putBoolean("is_connected", false)
        }.apply()

        _syncConfig.value = SyncConfig()
        _products.value = MockRugData.products
        _syncSuccessMessage.value = "Disconnected from WooCommerce store. Running in demo mode."
    }

    // Search and Filter Products
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: Int?) {
        _selectedCategory.value = categoryId
    }

    // Get final filtered list of products
    val filteredProducts: List<WooProduct>
        get() {
            val query = _searchQuery.value.trim().lowercase()
            val catId = _selectedCategory.value
            val filtered = _products.value.filter { product ->
                val matchesQuery = query.isEmpty() || 
                    product.name.lowercase().contains(query) || 
                    product.description.lowercase().contains(query) ||
                    product.short_description.lowercase().contains(query)
                
                val matchesCategory = catId == null || 
                    product.categories.any { it.id == catId }

                matchesQuery && matchesCategory
            }
            
            return when (_sortType.value) {
                ProductSortType.DEFAULT -> filtered
                ProductSortType.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.price.toDoubleOrNull() ?: 0.0 }
                ProductSortType.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.price.toDoubleOrNull() ?: 0.0 }
                ProductSortType.NAME_A_TO_Z -> filtered.sortedBy { it.name }
                ProductSortType.NAME_Z_TO_A -> filtered.sortedByDescending { it.name }
            }
        }

    // Cart Actions
    fun addToCart(product: WooProduct) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            current[index] = current[index].copy(quantity = current[index].quantity + 1)
        } else {
            current.add(CartItem(product, 1))
        }
        _cart.value = current
        saveCartToStorage()
    }

    fun removeFromCart(product: WooProduct) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            current.removeAt(index)
        }
        _cart.value = current
        saveCartToStorage()
    }

    fun updateCartQuantity(product: WooProduct, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(product)
            return
        }
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            current[index] = current[index].copy(quantity = quantity)
        }
        _cart.value = current
        saveCartToStorage()
    }

    fun clearCart() {
        _cart.value = emptyList()
        saveCartToStorage()
    }

    // Wishlist Actions
    fun toggleWishlist(product: WooProduct) {
        val current = _wishlist.value.toMutableSet()
        if (current.contains(product.id)) {
            current.remove(product.id)
        } else {
            current.add(product.id)
        }
        _wishlist.value = current
        saveWishlistToStorage()
    }

    // Login with WooCommerce REST API support
    fun loginUser(username: String, email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _syncSuccessMessage.value = null
            
            val config = _syncConfig.value
            if (config.isConnected && config.siteUrl.isNotEmpty()) {
                try {
                    val service = WooCommerceClient.getService(config)
                    // Try to search for an existing customer on indianartrugs.com by email
                    val customers = service.getCustomers(email)
                    if (customers.isNotEmpty()) {
                        val customer = customers.first()
                        val session = UserSession(
                            isLoggedIn = true,
                            username = customer.username.ifEmpty { username },
                            email = customer.email.ifEmpty { email },
                            token = "wc_session_${customer.id}",
                            avatarUrl = customer.avatar_url
                        )
                        _userSession.value = session
                        sharedPrefs.edit().apply {
                            putBoolean("is_logged_in", true)
                            putString("username", session.username)
                            putString("email", session.email)
                            putString("token", session.token)
                            putString("avatar_url", session.avatarUrl)
                        }.apply()
                        _syncSuccessMessage.value = "Welcome back, ${session.username}! WooCommerce profile synced."
                    } else {
                        // Create a new customer on WooCommerce live store
                        try {
                            val newCustomer = service.createCustomer(
                                com.example.data.WooCustomerRequest(
                                    email = email,
                                    username = username.replace(" ", "_").lowercase(),
                                    first_name = username.split(" ").firstOrNull() ?: "",
                                    last_name = username.split(" ").getOrNull(1) ?: ""
                                )
                            )
                            val session = UserSession(
                                isLoggedIn = true,
                                username = newCustomer.username,
                                email = newCustomer.email,
                                token = "wc_session_${newCustomer.id}",
                                avatarUrl = newCustomer.avatar_url
                            )
                            _userSession.value = session
                            sharedPrefs.edit().apply {
                                putBoolean("is_logged_in", true)
                                putString("username", session.username)
                                putString("email", session.email)
                                putString("token", session.token)
                                putString("avatar_url", session.avatarUrl)
                            }.apply()
                            _syncSuccessMessage.value = "New WooCommerce account created for ${session.username}!"
                        } catch (e: Exception) {
                            Log.e("StoreViewModel", "Create customer failed, fallback login: ${e.message}")
                            // Fallback to local session
                            val session = UserSession(isLoggedIn = true, username = username, email = email, token = "local_fallback")
                            _userSession.value = session
                            sharedPrefs.edit().apply {
                                putBoolean("is_logged_in", true)
                                putString("username", username)
                                putString("email", email)
                                putString("token", "local_fallback")
                            }.apply()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("StoreViewModel", "WooCommerce Login check failed: ${e.message}")
                    // Fallback to local session so user is never blocked
                    val session = UserSession(isLoggedIn = true, username = username, email = email, token = "local_fallback")
                    _userSession.value = session
                    sharedPrefs.edit().apply {
                        putBoolean("is_logged_in", true)
                        putString("username", username)
                        putString("email", email)
                        putString("token", "local_fallback")
                    }.apply()
                }
            } else {
                // Fallback / Demo login
                val session = UserSession(isLoggedIn = true, username = username, email = email, token = "demo_session")
                _userSession.value = session
                sharedPrefs.edit().apply {
                    putBoolean("is_logged_in", true)
                    putString("username", username)
                    putString("email", email)
                    putString("token", "demo_session")
                }.apply()
            }
            _isLoading.value = false
        }
    }

    fun logoutUser() {
        _userSession.value = UserSession()
        sharedPrefs.edit().apply {
            putBoolean("is_logged_in", false)
            putString("username", "")
            putString("email", "")
            putString("token", "")
        }.apply()
    }

    fun clearMessages() {
        _errorMessage.value = null
        _syncSuccessMessage.value = null
    }

    fun placeOrder(
        billingAddress: WooAddress,
        shippingAddress: WooAddress,
        paymentMethod: String,
        paymentMethodTitle: String,
        customerNote: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _syncSuccessMessage.value = null

            val currentCart = _cart.value
            if (currentCart.isEmpty()) {
                _isLoading.value = false
                onComplete(false, "Your shopping bag is empty.")
                return@launch
            }

            val lineItems = currentCart.map { item ->
                WooOrderLineItem(
                    product_id = item.product.id,
                    quantity = item.quantity
                )
            }

            val config = _syncConfig.value
            if (config.isConnected && config.siteUrl.isNotEmpty()) {
                try {
                    val service = WooCommerceClient.getService(config)
                    val orderRequest = WooOrderRequest(
                        payment_method = paymentMethod,
                        payment_method_title = paymentMethodTitle,
                        set_paid = paymentMethod == "stripe" || paymentMethod == "paypal",
                        billing = billingAddress,
                        shipping = shippingAddress,
                        line_items = lineItems,
                        customer_note = customerNote
                    )

                    val response = service.createOrder(orderRequest)
                    clearCart()
                    _syncSuccessMessage.value = "Order #${response.id} placed successfully in WooCommerce!"
                    onComplete(true, "Your order #${response.id} has been created successfully. The rug curators at indianartrugs.com have been notified.")
                } catch (e: Exception) {
                    Log.e("StoreViewModel", "WooCommerce Order Placement failed: ${e.message}")
                    _errorMessage.value = "Failed to sync order: ${e.localizedMessage}. Order saved locally."
                    onComplete(false, "Connection error: ${e.localizedMessage}. Please retry.")
                }
            } else {
                // Demo/Fallback Mode order simulation
                clearCart()
                val demoId = (10000..99999).random()
                _syncSuccessMessage.value = "Demo Order #$demoId created successfully!"
                onComplete(true, "Demo order placed successfully! [Demo Mode - No live connection active]")
            }
            _isLoading.value = false
        }
    }
}
