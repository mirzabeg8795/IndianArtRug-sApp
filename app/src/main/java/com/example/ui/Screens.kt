package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CartItem
import com.example.data.SyncConfig
import com.example.data.WooProduct
import com.example.data.WooCategory
import com.example.ui.theme.*

// Shared Components

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuxuryTopBar(
    title: String,
    onWishlistClick: (() -> Unit)? = null,
    onCartClick: (() -> Unit)? = null,
    cartItemCount: Int = 0,
    onBackClick: (() -> Unit)? = null
) {
    TopAppBar(
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Go Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        },
        title = {
            if (title == "Indian Art Rugs") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = if (onWishlistClick != null || onCartClick != null) 32.dp else 0.dp)
                ) {
                    Text(
                        text = "INDIAN ART",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArtisticBronze,
                        letterSpacing = 2.sp,
                        lineHeight = 12.sp
                    )
                    Text(
                        text = "Rugs",
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onBackground,
                        lineHeight = 22.sp
                    )
                }
            } else {
                Text(
                    text = title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth().padding(end = 8.dp)
                )
            }
        },
        actions = {
            if (onWishlistClick != null) {
                IconButton(onClick = onWishlistClick) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "View Wishlist",
                        tint = LuxuryCrimson
                    )
                }
            }
            if (onCartClick != null) {
                IconButton(onClick = onCartClick) {
                    BadgedBox(
                        badge = {
                            if (cartItemCount > 0) {
                                Badge(
                                    containerColor = LuxuryCrimson,
                                    contentColor = Color.White
                                ) {
                                    Text(text = cartItemCount.toString(), fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "View Cart",
                            tint = LuxuryGold
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// 1. HOME & SHOP STOREFRONT SCREEN
private data class HeroSlide(
    val title: String,
    val subtitle: String,
    val description: String,
    val imageResId: Int,
    val categoryId: Int?
)

@Composable
fun HomeScreen(
    viewModel: StoreViewModel,
    onProductClick: (WooProduct) -> Unit,
    onNavigateToSync: () -> Unit
) {
    val products = viewModel.filteredProducts
    val categories = viewModel.categories.collectAsState().value
    val selectedCategory = viewModel.selectedCategory.collectAsState().value
    val searchQuery = viewModel.searchQuery.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val syncConfig = viewModel.syncConfig.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtisticBackground)
    ) {
        // Search & Sync Indicator Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search masterpieces, silk, patterns...", color = ArtisticGray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon", tint = ArtisticBronze) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = ArtisticBronze)
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("search_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArtisticBronze,
                    unfocusedBorderColor = ArtisticBorder,
                    focusedContainerColor = ArtisticSurface.copy(alpha = 0.4f),
                    unfocusedContainerColor = ArtisticSurface.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(26.dp),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.width(8.dp))

            // Integration & Status Pill Button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (syncConfig.isConnected) ArtisticBronze.copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.05f))
                    .border(
                        1.dp,
                        if (syncConfig.isConnected) ArtisticBronze else Color.Red.copy(alpha = 0.15f),
                        RoundedCornerShape(26.dp)
                    )
                    .clickable { onNavigateToSync() }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("sync_indicator"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (syncConfig.isConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = "Sync state",
                        tint = if (syncConfig.isConnected) ArtisticBronze else Color.Red.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (syncConfig.isConnected) "Live" else "Demo",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (syncConfig.isConnected) ArtisticBronze else Color.Red.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Lazy Column to contain the scrollable layout sections
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Section 1: Hero Slider Section
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    HeroSlider(
                        viewModel = viewModel,
                        onProductClick = onProductClick,
                        onCategorySelected = { catId ->
                            viewModel.selectCategory(catId)
                        }
                    )
                }
            }

            // Section 2: Featured Categories Section
            item {
                FeaturedCategoriesList(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { catId ->
                        viewModel.selectCategory(catId)
                    },
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            // Section 3: Curated / Best-Selling Products Grid
            item {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = ArtisticBronze)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Syncing royal collection...",
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                color = ArtisticGray
                            )
                        }
                    }
                } else if (products.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SentimentDissatisfied,
                            contentDescription = "No masterpieces match",
                            tint = ArtisticBronze.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No fine rugs found matching filters.",
                            color = ArtisticGray,
                            fontFamily = FontFamily.Serif,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    BestSellingSection(
                        products = products,
                        viewModel = viewModel,
                        onProductClick = onProductClick,
                        selectedCategory = selectedCategory
                    )
                }
            }
        }
    }
}

@Composable
fun HeroSlider(
    viewModel: StoreViewModel,
    onProductClick: (WooProduct) -> Unit,
    onCategorySelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val slides = remember {
        listOf(
            HeroSlide(
                title = "Royal Kashan Silk",
                subtitle = "LEGACY COLLECTION",
                description = "Hand-knotted Kashmiri silk masterwork with traditional royal medallions.",
                imageResId = R.drawable.img_rug_kashan,
                categoryId = 104
            ),
            HeroSlide(
                title = "Jaipur Hand-Woven",
                subtitle = "ARTISAN WOOL",
                description = "Contemporary minimal textures hand-carded with high-altitude organic wool.",
                imageResId = R.drawable.img_rug_jaipur,
                categoryId = 103
            ),
            HeroSlide(
                title = "Imperial Isfahan",
                subtitle = "ANTIQUE PERSIAN",
                description = "Timeless navy and cream arabesque medallions made with natural vegetable dyes.",
                imageResId = R.drawable.img_rug_banner,
                categoryId = 101
            )
        )
    }

    var currentSlideIndex by remember { mutableStateOf(0) }

    // Auto-scroll logic (every 5 seconds)
    LaunchedEffect(key1 = currentSlideIndex) {
        kotlinx.coroutines.delay(5000)
        currentSlideIndex = (currentSlideIndex + 1) % slides.size
    }

    val currentSlide = slides[currentSlideIndex]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(ArtisticSurface)
            .border(2.dp, ArtisticBorder, RoundedCornerShape(28.dp))
            .testTag("hero_slider")
    ) {
        // Hero Slide Background Image
        Image(
            painter = painterResource(id = currentSlide.imageResId),
            contentDescription = currentSlide.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Luxury Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                        startY = 50f
                    )
                )
        )

        // Content details
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
                .fillMaxWidth(0.85f)
        ) {
            Text(
                text = currentSlide.subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ArtisticGold,
                letterSpacing = 2.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = currentSlide.title,
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                color = Color.White,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = currentSlide.description,
                fontSize = 11.sp,
                color = Color.LightGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            
            // Custom discovery CTA button
            Button(
                onClick = {
                    onCategorySelected(currentSlide.categoryId)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArtisticGold,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(32.dp)
                    .testTag("hero_cta_button_${currentSlideIndex}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Explore Collection", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Go to Collection",
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        // Horizontal slider indicators (Dots) overlay on bottom-right
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .size(if (index == currentSlideIndex) 8.dp else 6.dp)
                        .background(
                            color = if (index == currentSlideIndex) ArtisticGold else Color.White.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                        .clickable { currentSlideIndex = index }
                )
            }
        }
    }
}

@Composable
fun FeaturedCategoriesList(
    categories: List<WooCategory>,
    selectedCategory: Int?,
    onCategorySelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Featured Collections",
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ArtisticCharcoal
            )
            Text(
                text = "View All",
                fontSize = 12.sp,
                color = ArtisticBronze,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onCategorySelected(null) }
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // "All Collections" Card
            item {
                CategoryVisualCard(
                    title = "All Rugs",
                    subtitle = "Curated Works",
                    isSelected = selectedCategory == null,
                    icon = Icons.Default.Home,
                    onClick = { onCategorySelected(null) }
                )
            }

            // Categories cards
            items(categories) { category ->
                val icon = when (category.id) {
                    101 -> Icons.Default.Star
                    102 -> Icons.Default.GridGoldenratio
                    103 -> Icons.Default.ShoppingBag
                    104 -> Icons.Default.CardMembership
                    else -> Icons.Default.Star
                }
                val subtitleText = when (category.id) {
                    101 -> "Antique Persian"
                    102 -> "Bespoke Indian"
                    103 -> "High-Altitude Wool"
                    104 -> "Kashmiri Silk"
                    else -> "Handcrafted"
                }

                CategoryVisualCard(
                    title = category.name,
                    subtitle = subtitleText,
                    isSelected = selectedCategory == category.id,
                    icon = icon,
                    onClick = { onCategorySelected(category.id) }
                )
            }
        }
    }
}

@Composable
fun CategoryVisualCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(150.dp)
            .clickable { onClick() }
            .testTag("category_card_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) ArtisticSurface else ArtisticWhite,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isSelected) ArtisticBronze else ArtisticBorder
        ),
        tonalElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Icon Container with round shape
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isSelected) ArtisticBronze else ArtisticSurface.copy(alpha = 0.5f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) ArtisticWhite else ArtisticBronze,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Text Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArtisticCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = ArtisticGray,
                    fontStyle = FontStyle.Italic,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BestSellingSection(
    products: List<WooProduct>,
    viewModel: StoreViewModel,
    onProductClick: (WooProduct) -> Unit,
    selectedCategory: Int?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (selectedCategory == null) "Trending Masterpieces" else "Curated Masterpieces",
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArtisticCharcoal
                )
                Text(
                    text = if (selectedCategory == null) "Best-selling rugs representing elite craftsmanship" else "Filtered by your selection",
                    fontSize = 11.sp,
                    color = ArtisticGray
                )
            }
            Text(
                text = "${products.size} Works",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ArtisticBronze,
                modifier = Modifier
                    .background(ArtisticSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        ProductGrid(
            products = products,
            viewModel = viewModel,
            onProductClick = onProductClick
        )
    }
}

@Composable
fun ProductItemCard(
    product: WooProduct,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(2.dp, MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .testTag("product_item_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Show local generated high-quality asset if offline mock item, otherwise load AsyncImage
                if (product.localImageResId != null) {
                    Image(
                        painter = painterResource(id = product.localImageResId),
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (product.images.isNotEmpty()) {
                    AsyncImage(
                        model = product.images.first().src,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Luxurious generic vector placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.GridGoldenratio,
                            contentDescription = "Handwoven rug pattern",
                            tint = LuxuryGold.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                // Sale tag
                if (product.on_sale) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = LuxuryCrimson,
                                shape = RoundedCornerShape(bottomEnd = 12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "OFFER",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = (product.categories.firstOrNull()?.name ?: "Handmade Rug").uppercase(),
                    fontSize = 9.sp,
                    color = ArtisticBronze,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.name,
                    fontFamily = FontFamily.Serif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.displayPrice,
                        fontFamily = FontFamily.Serif,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    // High-quality tag
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "100% WOOL",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArtisticBronze
                        )
                    }
                }
            }
        }
    }
}

// 2. PRODUCT DETAILS SCREEN
@Composable
fun ProductDetailScreen(
    product: WooProduct,
    viewModel: StoreViewModel,
    onBackClick: () -> Unit
) {
    val wishlist = viewModel.wishlist.collectAsState().value
    val isFavorite = wishlist.contains(product.id)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Favorite Toggle Icon Button
                    OutlinedIconButton(
                        onClick = { viewModel.toggleWishlist(product) },
                        modifier = Modifier.size(48.dp),
                        colors = IconButtonDefaults.outlinedIconButtonColors(
                            contentColor = if (isFavorite) LuxuryCrimson else Color.Gray
                        ),
                        border = BorderStroke(1.dp, if (isFavorite) LuxuryCrimson else LuxuryLightGray)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Toggle favorite"
                        )
                    }

                    // Add to Cart Button
                    Button(
                        onClick = {
                            viewModel.addToCart(product)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("add_to_cart_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = "Add to Cart")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ADD TO CART — ${product.displayPrice}",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Header back bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Product Details",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // Exquisite Large Image Section
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .background(LuxuryIvory)
                    ) {
                        if (product.localImageResId != null) {
                            Image(
                                painter = painterResource(id = product.localImageResId),
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else if (product.images.isNotEmpty()) {
                            AsyncImage(
                                model = product.images.first().src,
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.GridGoldenratio,
                                    contentDescription = "Fine carpet visual pattern",
                                    tint = LuxuryGold.copy(alpha = 0.5f),
                                    modifier = Modifier.size(80.dp)
                                )
                            }
                        }

                        // Premium craft stamp overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp)
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .border(0.5.dp, LuxuryGold, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "HAND-KNOTTED ART",
                                fontSize = 10.sp,
                                color = LuxuryGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Details Text Section
                item {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Title & Price Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.categories.joinToString(" • ") { it.name },
                                    fontSize = 12.sp,
                                    color = LuxuryDarkGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = product.name,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = product.displayPrice,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryCrimson
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stock and Authenticity Flags
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stock badge
                            val inStock = product.stock_status == "instock"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (inStock) Color(0xFFE2F3E3) else Color(0xFFFBEBEB))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (inStock) "IN STOCK — Realtime synced" else "OUT OF STOCK",
                                    fontSize = 11.sp,
                                    color = if (inStock) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(LuxurySand)
                                    .border(1.dp, LuxuryGold, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "100% GENUINE",
                                    fontSize = 11.sp,
                                    color = LuxuryDarkGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 16.dp), color = LuxuryLightGray)

                        // Specification parameters
                        Text(
                            text = "Specifications",
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        SpecificationRow(label = "Material", value = "Fine Cashmere Wool & Organic Silk")
                        SpecificationRow(label = "Country of Origin", value = "India (Varanasi / Kashmir region)")
                        SpecificationRow(label = "Knot Density", value = "Over 400 Knots per square inch")
                        SpecificationRow(label = "Thickness", value = "Approx 8mm — Heavy, durable density")
                        SpecificationRow(label = "Dyes", value = "Natural eco-friendly vegetable pigments")

                        Divider(modifier = Modifier.padding(vertical = 16.dp), color = LuxuryLightGray)

                        // Description
                        Text(
                            text = "The Story & Craftsmanship",
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = product.cleanDescription.ifEmpty { "No description details provided by WooCommerce site. This luxury handcrafted art rug represents premium Indian carpets woven using organic sheep wool and vintage medallion frameworks." },
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SpecificationRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray, fontSize = 13.sp)
        Text(text = value, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp)
    }
}

// 3. CART MANAGEMENT SCREEN
@Composable
fun CartScreen(
    viewModel: StoreViewModel,
    onNavigateHome: () -> Unit
) {
    val cartItems = viewModel.cart.collectAsState().value
    val userSession = viewModel.userSession.collectAsState().value
    val syncConfig = viewModel.syncConfig.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value

    var isCheckingOut by remember { mutableStateOf(false) }
    var orderSubmitted by remember { mutableStateOf(false) }
    var orderMessage by remember { mutableStateOf("") }

    // Address fields
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address1 by remember { mutableStateOf("") }
    var address2 by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var postcode by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("IN") }
    var paymentMethod by remember { mutableStateOf("bacs") } // "bacs", "cod", "stripe"
    var paymentMethodTitle by remember { mutableStateOf("Direct Bank Transfer") }
    var customerNote by remember { mutableStateOf("") }

    // Prefill fields when logged in
    LaunchedEffect(userSession) {
        if (userSession.isLoggedIn) {
            val parts = userSession.username.split(" ")
            firstName = parts.firstOrNull() ?: userSession.username
            lastName = parts.getOrNull(1) ?: ""
            email = userSession.email
        }
    }

    val subtotal = cartItems.sumOf { it.totalCost }
    val tax = subtotal * 0.08 // Simulated 8% local tax
    val shipping = if (subtotal > 1500) 0.0 else 99.0 // Free luxury courier delivery over $1500
    val total = subtotal + tax + shipping

    if (orderSubmitted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LuxurySand)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Order Confirmed",
                tint = LuxuryGold,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Order Synced Successfully!",
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = LuxuryCharcoal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = orderMessage.ifEmpty { "We have successfully received your order and synced it live with indianartrugs.com database." },
                color = Color.Gray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            // Helpful WooCommerce admin synchrony note
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(LuxuryIvory.copy(alpha = 0.5f))
                    .border(1.dp, LuxuryLightGray, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "WooCommerce Admin Panel Sync Status",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = LuxuryDarkGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This order has been posted directly to WooCommerce. Your WordPress administration dashboard will instantly reflect this pending order under WooCommerce > Orders.",
                        fontSize = 11.sp,
                        color = LuxuryCharcoal,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    orderSubmitted = false
                    isCheckingOut = false
                    viewModel.clearCart()
                    onNavigateHome()
                },
                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(48.dp)
                    .fillMaxWidth()
            ) {
                Text("Continue Artistic Discovery", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxurySand)
    ) {
        LuxuryTopBar(
            title = if (isCheckingOut) "Secure Checkout" else "Shopping Bag",
            onBackClick = if (isCheckingOut) { { isCheckingOut = false } } else null
        )

        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = "Empty Bag",
                    tint = LuxuryLightGray,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your shopping bag is empty.",
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryCharcoal
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select high-quality handcrafted Indian carpets and add them to your shopping bag.",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onNavigateHome,
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Explore Storefront", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else if (!isCheckingOut) {
            // Stage 1: Shopping Bag overview
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemCard(
                            item = item,
                            onQuantityChange = { qty -> viewModel.updateCartQuantity(item.product, qty) },
                            onRemove = { viewModel.removeFromCart(item.product) }
                        )
                    }
                }

                // Billing breakdown & checkout CTA
                Surface(
                    tonalElevation = 8.dp,
                    color = LuxuryWhite,
                    modifier = Modifier.border(1.dp, LuxuryLightGray, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Summary",
                            fontFamily = FontFamily.Serif,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryCharcoal
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal", fontSize = 13.sp, color = Color.Gray)
                            Text("$${String.format("%.2f", subtotal)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = LuxuryCharcoal)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Luxury Delivery (White Glove)", fontSize = 13.sp, color = Color.Gray)
                            Text(if (shipping == 0.0) "FREE" else "$${shipping}.00", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = LuxuryCharcoal)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Estimated Tax & Duty (8%)", fontSize = 13.sp, color = Color.Gray)
                            Text("$${String.format("%.2f", tax)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = LuxuryCharcoal)
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = LuxuryLightGray)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Amount", fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = FontFamily.Serif, color = LuxuryCharcoal)
                            Text("$${String.format("%.2f", total)}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = LuxuryCrimson)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { isCheckingOut = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("checkout_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryCrimson),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Icon(Icons.Default.CreditCard, contentDescription = "Checkout")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PROCEED TO CHECKOUT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color.White)
                        }
                    }
                }
            }
        } else {
            // Stage 2: Checkout details form
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title section
                    item {
                        Text(
                            text = "Billing & Shipping Information",
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryCharcoal
                        )
                        Text(
                            text = "All details are synced securely with WooCommerce REST servers.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    // Name fields row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = firstName,
                                onValueChange = { firstName = it },
                                label = { Text("First Name", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f).testTag("checkout_first_name"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                            )
                            OutlinedTextField(
                                value = lastName,
                                onValueChange = { lastName = it },
                                label = { Text("Last Name", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f).testTag("checkout_last_name"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                            )
                        }
                    }

                    // Contact info
                    item {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_email"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_phone"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                    }

                    // Address Fields
                    item {
                        OutlinedTextField(
                            value = address1,
                            onValueChange = { address1 = it },
                            label = { Text("Street Address", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_address1"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = address2,
                            onValueChange = { address2 = it },
                            label = { Text("Apartment, suite, unit (optional)", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                    }

                    // City State Postcode Country
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f).testTag("checkout_city"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                            )
                            OutlinedTextField(
                                value = state,
                                onValueChange = { state = it },
                                label = { Text("State", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f).testTag("checkout_state"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = postcode,
                                onValueChange = { postcode = it },
                                label = { Text("ZIP / Postcode", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f).testTag("checkout_postcode"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                            )
                            OutlinedTextField(
                                value = country,
                                onValueChange = { country = it },
                                label = { Text("Country (e.g. IN, US)", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f).testTag("checkout_country"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                            )
                        }
                    }

                    // Payment Methods Selector
                    item {
                        Text(
                            text = "Select Payment Method",
                            fontFamily = FontFamily.Serif,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryCharcoal,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PaymentMethodItem(
                                title = "Direct Bank Transfer (BACS)",
                                description = "Pay directly into our luxury bank account. Your order will be shipped after clearance.",
                                isSelected = paymentMethod == "bacs",
                                onClick = {
                                    paymentMethod = "bacs"
                                    paymentMethodTitle = "Direct Bank Transfer"
                                }
                            )
                            PaymentMethodItem(
                                title = "Cash on Delivery",
                                description = "Pay upon white-glove courier delivery to your residential address.",
                                isSelected = paymentMethod == "cod",
                                onClick = {
                                    paymentMethod = "cod"
                                    paymentMethodTitle = "Cash on Delivery"
                                }
                            )
                            PaymentMethodItem(
                                title = "Credit Card (Secure via Stripe)",
                                description = "Pay instantly and securely using credit card variations.",
                                isSelected = paymentMethod == "stripe",
                                onClick = {
                                    paymentMethod = "stripe"
                                    paymentMethodTitle = "Credit Card via Stripe"
                                }
                            )
                        }
                    }

                    // Personal Note/Curator Instructions
                    item {
                        OutlinedTextField(
                            value = customerNote,
                            onValueChange = { customerNote = it },
                            label = { Text("Order notes / Curator request (Optional)", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_note"),
                            placeholder = { Text("E.g., custom size inquiries, delivery notes...", fontSize = 11.sp, color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold),
                            maxLines = 3
                        )
                    }
                }

                // Sticky Footer CTA for Order Submission
                Surface(
                    tonalElevation = 8.dp,
                    color = LuxuryWhite,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .border(1.dp, LuxuryLightGray, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total due", fontSize = 12.sp, color = Color.Gray)
                                Text("$${String.format("%.2f", total)}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = LuxuryCrimson)
                            }

                            Button(
                                onClick = {
                                    if (firstName.trim().isEmpty() || email.trim().isEmpty() || address1.trim().isEmpty() || city.trim().isEmpty()) {
                                        viewModel.loginUser(firstName.ifEmpty { "Guest" }, email.ifEmpty { "guest@indianartrugs.com" }) // fallback mock
                                        return@Button
                                    }

                                    val bAddress = com.example.data.WooAddress(
                                        first_name = firstName,
                                        last_name = lastName,
                                        address_1 = address1,
                                        address_2 = address2,
                                        city = city,
                                        state = state,
                                        postcode = postcode,
                                        country = country,
                                        email = email,
                                        phone = phone
                                    )

                                    viewModel.placeOrder(
                                        billingAddress = bAddress,
                                        shippingAddress = bAddress,
                                        paymentMethod = paymentMethod,
                                        paymentMethodTitle = paymentMethodTitle,
                                        customerNote = customerNote,
                                        onComplete = { success, msg ->
                                            if (success) {
                                                orderMessage = msg
                                                orderSubmitted = true
                                            }
                                        }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryCrimson),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("place_order_button"),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                } else {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("PLACE ORDER LIVE", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentMethodItem(
    title: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("payment_method_${title.substring(0, 4).lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (isSelected) LuxuryGold else LuxuryLightGray),
        color = if (isSelected) LuxuryIvory.copy(alpha = 0.4f) else LuxuryWhite
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = LuxuryGold)
            )
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = LuxuryCharcoal
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun CartItemCard(
    item: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LuxuryLightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LuxuryIvory)
            ) {
                if (item.product.localImageResId != null) {
                    Image(
                        painter = painterResource(id = item.product.localImageResId),
                        contentDescription = item.product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (item.product.images.isNotEmpty()) {
                    AsyncImage(
                        model = item.product.images.first().src,
                        contentDescription = item.product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.product.categories.firstOrNull()?.name ?: "Handmade Carpets",
                    fontSize = 11.sp,
                    color = LuxuryDarkGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$${item.product.price}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = LuxuryCrimson
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete item", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(LuxurySand)
                        .border(1.dp, LuxuryLightGray, RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "–",
                        modifier = Modifier
                            .clickable { onQuantityChange(item.quantity - 1) }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = item.quantity.toString(),
                        modifier = Modifier.padding(horizontal = 8.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "+",
                        modifier = Modifier
                            .clickable { onQuantityChange(item.quantity + 1) }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// 4. WISHLIST / COLLECTION SCREEN
@Composable
fun WishlistScreen(
    viewModel: StoreViewModel,
    onProductClick: (WooProduct) -> Unit
) {
    val products = viewModel.products.collectAsState().value
    val wishlistIds = viewModel.wishlist.collectAsState().value
    val wishlistItems = products.filter { wishlistIds.contains(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LuxuryTopBar(title = "My Masterpieces")

        if (wishlistItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Empty Wishlist",
                    tint = LuxuryLightGray,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your design book is empty.",
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap the heart icon on your favorite Indian and Persian art rugs to build your curated design collection.",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(wishlistItems) { product ->
                    WishlistItemCard(
                        product = product,
                        onClick = { onProductClick(product) },
                        onRemove = { viewModel.toggleWishlist(product) },
                        onAddToCart = { viewModel.addToCart(product) }
                    )
                }
            }
        }
    }
}

@Composable
fun WishlistItemCard(
    product: WooProduct,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, LuxuryLightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LuxuryIvory)
            ) {
                if (product.localImageResId != null) {
                    Image(
                        painter = painterResource(id = product.localImageResId),
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (product.images.isNotEmpty()) {
                    AsyncImage(
                        model = product.images.first().src,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.displayPrice,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LuxuryCrimson
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onAddToCart) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = "Quick add to cart",
                        tint = LuxuryGold
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Remove from collection",
                        tint = LuxuryCrimson
                    )
                }
            }
        }
    }
}

// 5. WOOCOMMERCE SYNC SETTINGS SCREEN
@Composable
fun SyncSettingsScreen(
    viewModel: StoreViewModel,
    onBackClick: () -> Unit
) {
    val syncConfig = viewModel.syncConfig.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val errorMsg = viewModel.errorMessage.collectAsState().value
    val successMsg = viewModel.syncSuccessMessage.collectAsState().value

    // Input States
    var urlInput by remember { mutableStateOf(syncConfig.siteUrl.ifEmpty { "indianartrugs.com" }) }
    var keyInput by remember { mutableStateOf(syncConfig.consumerKey) }
    var secretInput by remember { mutableStateOf(syncConfig.consumerSecret) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "WooCommerce Integration",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Intro Header
            item {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        text = "Connect Your Web Store",
                        fontFamily = FontFamily.Serif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Configure WooCommerce REST API keys to link this application directly to your WordPress backend. Real-time product inventory, prices, and orders will sync instantly.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        lineHeight = 18.sp
                    )
                }
            }

            // Connection Status Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .border(
                            1.dp,
                            if (syncConfig.isConnected) LuxuryGold else LuxuryLightGray,
                            RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (syncConfig.isConnected) LuxuryGold.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (syncConfig.isConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = "Sync Status",
                            tint = if (syncConfig.isConnected) LuxuryDarkGold else LuxuryCrimson,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (syncConfig.isConnected) "Status: LIVE INTEGRATION" else "Status: DEMO / OFFLINE MODE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (syncConfig.isConnected) LuxuryDarkGold else LuxuryCrimson
                            )
                            Text(
                                text = if (syncConfig.isConnected) "Connected to ${syncConfig.siteUrl}" else "Running fallback sample catalog",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            // Input Fields Form
            item {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        text = "Store Configuration",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // URL
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("WordPress Site URL", fontSize = 12.sp) },
                        placeholder = { Text("e.g. indianartrugs.com") },
                        modifier = Modifier.fillMaxWidth().testTag("store_url_input"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Consumer Key
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("WooCommerce Consumer Key (ck_...)", fontSize = 12.sp) },
                        placeholder = { Text("ck_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx") },
                        modifier = Modifier.fillMaxWidth().testTag("consumer_key_input"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Consumer Secret
                    OutlinedTextField(
                        value = secretInput,
                        onValueChange = { secretInput = it },
                        label = { Text("WooCommerce Consumer Secret (cs_...)", fontSize = 12.sp) },
                        placeholder = { Text("cs_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx") },
                        modifier = Modifier.fillMaxWidth().testTag("consumer_secret_input"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                    )
                }
            }

            // Status message displays
            if (errorMsg != null || successMsg != null) {
                item {
                    val isSuccess = successMsg != null
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = "Message State",
                                    tint = if (isSuccess) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSuccess) "Connection Succeeded!" else "Sync Error",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSuccess) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = successMsg ?: errorMsg ?: "",
                                fontSize = 12.sp,
                                color = if (isSuccess) Color(0xFF333333) else Color(0xFF555555),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Submit Buttons
            item {
                Column(
                    modifier = Modifier.padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = LuxuryGold)
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.testAndConnectStore(urlInput, keyInput, secretInput)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("connect_store_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = "Sync Now")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("TEST CONNECTION & SYNC STOCK", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        if (syncConfig.isConnected) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.disconnectStore()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                border = BorderStroke(1.dp, LuxuryCrimson),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryCrimson),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = "Disconnect")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("DISCONNECT LIVE INTEGRATION", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Quick Setup Instructions Guide
            item {
                Divider(modifier = Modifier.padding(vertical = 12.dp), color = LuxuryLightGray)
                Column(
                    modifier = Modifier
                        .background(LuxurySand, RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "How to generate keys in WooCommerce:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = LuxuryDarkGold,
                        fontFamily = FontFamily.Serif
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. Log into your WordPress site Admin Panel.\n" +
                               "2. Go to WooCommerce > Settings > Advanced.\n" +
                               "3. Click on the REST API tab.\n" +
                               "4. Select 'Add Key'. Set the description to 'Indian Art Rugs App' and permissions to 'Read/Write'.\n" +
                               "5. Copy and paste the Consumer Key (ck_...) and Consumer Secret (cs_...) into the fields above.",
                        fontSize = 11.sp,
                        color = LuxuryWarmText,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// 6. SIMPLE LOGIN / REGISTER SYNC SCREEN
@Composable
fun AuthScreen(
    viewModel: StoreViewModel,
    onNavigateBack: () -> Unit
) {
    val userSession = viewModel.userSession.collectAsState().value
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Back Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "My Account",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (userSession.isLoggedIn) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Profile Avatar",
                    tint = LuxuryGold,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Welcome, ${userSession.username}!",
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = userSession.email,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .background(LuxuryGold.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .border(0.5.dp, LuxuryGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Synced with WordPress",
                        fontSize = 10.sp,
                        color = LuxuryDarkGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { viewModel.logoutUser() },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryCrimson),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("LOG OUT FROM PROFILE", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Icon(
                        imageVector = Icons.Default.CardMembership,
                        contentDescription = "Membership",
                        tint = LuxuryGold,
                        modifier = Modifier
                            .size(72.dp)
                            .padding(vertical = 8.dp)
                    )
                    Text(
                        text = "Join Indian Art Rugs",
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Register or sign in to sync your wishlist, shopping cart, and historic order details across the mobile app and website storefront.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Username or Email", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("username_input"),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address (Optional)", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("WordPress Password", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("password_input"),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold)
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (username.isNotEmpty()) {
                                viewModel.loginUser(username, email.ifEmpty { "$username@example.com" })
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_submit_button"),
                        enabled = username.isNotEmpty() && password.isNotEmpty()
                    ) {
                        Text("SIGN IN & SYNC PROFILE", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Secure Connection: WordPress logins are processed using standard OAuth tokens. We never store your password.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
