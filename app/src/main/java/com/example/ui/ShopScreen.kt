package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WooProduct
import com.example.ui.theme.*

/**
 * A dedicated, visually stunning, and highly functional Shop Page.
 * - Integrates with WooCommerce API client via StoreViewModel
 * - Displays all handwoven products/rugs in an artistic layout using ProductGrid
 * - Features categories, multi-criteria sorting (Price Low/High, Name, Default)
 * - Includes responsive search, dynamic count badge, and a premium "Artistic Flair" interface.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    viewModel: StoreViewModel,
    onProductClick: (WooProduct) -> Unit,
    onNavigateToSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products = viewModel.filteredProducts
    val categories = viewModel.categories.collectAsState().value
    val selectedCategory = viewModel.selectedCategory.collectAsState().value
    val searchQuery = viewModel.searchQuery.collectAsState().value
    val sortType = viewModel.sortType.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val syncConfig = viewModel.syncConfig.collectAsState().value

    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArtisticBackground)
    ) {
        // Shop Page Header Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "THE SHOWROOM",
                        fontSize = 11.sp,
                        color = ArtisticBronze,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Curated Gallery",
                        fontFamily = FontFamily.Serif,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArtisticCharcoal
                    )
                }

                // API Status Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (syncConfig.isConnected) ArtisticBronze.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.05f))
                        .border(
                            1.dp,
                            if (syncConfig.isConnected) ArtisticBronze.copy(alpha = 0.3f) else Color.Red.copy(alpha = 0.15f),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onNavigateToSync() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("shop_sync_badge"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    color = if (syncConfig.isConnected) ArtisticBronze else Color.Red,
                                    shape = RoundedCornerShape(3.dp)
                                )
                        )
                        Text(
                            text = if (syncConfig.isConnected) "indianartrugs.com" else "Demo Store",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (syncConfig.isConnected) ArtisticBronze else Color.Red.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            
            Text(
                text = "Premium hand-knotted, bespoke rugs representing legacy Indian craftsmanship.",
                fontSize = 12.sp,
                color = ArtisticGray,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
        }

        // Search & Filter & Sort Control Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search masterpieces, silk, patterns...", color = ArtisticGray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ArtisticBronze) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = ArtisticBronze)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp)
                    .testTag("shop_search_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArtisticBronze,
                    unfocusedBorderColor = ArtisticBorder,
                    focusedContainerColor = ArtisticSurface.copy(alpha = 0.4f),
                    unfocusedContainerColor = ArtisticSurface.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(26.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Sort & Info row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Number of results tag
                Text(
                    text = "${products.size} Masterpieces Available",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ArtisticCharcoal.copy(alpha = 0.7f)
                )

                // Elegant sorting selector trigger
                Box {
                    Surface(
                        onClick = { showSortMenu = true },
                        shape = RoundedCornerShape(12.dp),
                        color = ArtisticSurface,
                        modifier = Modifier.testTag("shop_sort_trigger")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sort,
                                contentDescription = "Sort Options",
                                tint = ArtisticBronze,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (sortType) {
                                    ProductSortType.DEFAULT -> "Featured"
                                    ProductSortType.PRICE_LOW_TO_HIGH -> "Price: Low to High"
                                    ProductSortType.PRICE_HIGH_TO_LOW -> "Price: High to Low"
                                    ProductSortType.NAME_A_TO_Z -> "Alphabetical: A-Z"
                                    ProductSortType.NAME_Z_TO_A -> "Alphabetical: Z-A"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArtisticCharcoal
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Open Sort Menu",
                                tint = ArtisticCharcoal,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Sort dropdown menu
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(ArtisticBackground)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Featured Collection", fontSize = 13.sp) },
                            onClick = {
                                viewModel.updateSortType(ProductSortType.DEFAULT)
                                showSortMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: Low to High", fontSize = 13.sp) },
                            onClick = {
                                viewModel.updateSortType(ProductSortType.PRICE_LOW_TO_HIGH)
                                showSortMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: High to Low", fontSize = 13.sp) },
                            onClick = {
                                viewModel.updateSortType(ProductSortType.PRICE_HIGH_TO_LOW)
                                showSortMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        DropdownMenuItem(
                            text = { Text("Alphabetical: A-Z", fontSize = 13.sp) },
                            onClick = {
                                viewModel.updateSortType(ProductSortType.NAME_A_TO_Z)
                                showSortMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.SortByAlpha, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        DropdownMenuItem(
                            text = { Text("Alphabetical: Z-A", fontSize = 13.sp) },
                            onClick = {
                                viewModel.updateSortType(ProductSortType.NAME_Z_TO_A)
                                showSortMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.SortByAlpha, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Categories horizontal slider section
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) },
                        label = { Text("All Masterpieces", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArtisticBronze,
                            selectedLabelColor = Color.White,
                            containerColor = ArtisticSurface,
                            labelColor = ArtisticCharcoal
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == null,
                            borderColor = ArtisticBorder,
                            selectedBorderColor = ArtisticBronze
                        )
                    )
                }
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category.id,
                        onClick = { viewModel.selectCategory(category.id) },
                        label = { Text(category.name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArtisticBronze,
                            selectedLabelColor = Color.White,
                            containerColor = ArtisticSurface,
                            labelColor = ArtisticCharcoal
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == category.id,
                            borderColor = ArtisticBorder,
                            selectedBorderColor = ArtisticBronze
                        )
                    )
                }
            }
        }

        // Product Catalog Section (Scrollable Grid)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = ArtisticBronze)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Loading finest rugs...",
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            color = ArtisticGray
                        )
                    }
                }
            } else {
                // Utilize vertical scroll so that lazy list of products performs smoothly and gracefully
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    ProductGrid(
                        products = products,
                        viewModel = viewModel,
                        onProductClick = onProductClick,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }
        }
    }
}
