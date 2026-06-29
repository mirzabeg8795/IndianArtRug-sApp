package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridGoldenratio
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.WooProduct
import com.example.ui.theme.ArtisticBackground
import com.example.ui.theme.ArtisticBronze
import com.example.ui.theme.ArtisticCharcoal
import com.example.ui.theme.ArtisticSurface
import com.example.ui.theme.ArtisticWhite
import com.example.ui.theme.LuxuryCrimson
import com.example.ui.theme.LuxuryGold
import kotlinx.coroutines.launch

/**
 * A highly styled, interactive product gallery component.
 * Adheres strictly to the 'Artistic Flair' layout and aesthetic principles:
 * - Rounded cards with white margins and subtle depth
 * - Sophisticated Serif and italicized typeface combinations
 * - Asymmetrical overlays such as floating circular favorite and cart buttons
 * - Direct WooCommerce REST API integration with fallback state awareness
 */
@Composable
fun ProductGrid(
    products: List<WooProduct>,
    viewModel: StoreViewModel,
    onProductClick: (WooProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    if (products.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingBag,
                contentDescription = "No products found",
                tint = ArtisticBronze.copy(alpha = 0.3f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No Rugs Available",
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ArtisticCharcoal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "We couldn't retrieve masterpieces from the store.",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    } else {
        // High quality 2-column grid layout with Material 3 spacing and density guidelines
        Column(modifier = modifier.fillMaxWidth()) {
            val chunked = products.chunked(2)
            chunked.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (product in rowItems) {
                        Box(modifier = Modifier.weight(1f)) {
                            ArtisticProductCard(
                                product = product,
                                viewModel = viewModel,
                                onClick = { onProductClick(product) }
                            )
                        }
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ArtisticProductCard(
    product: WooProduct,
    viewModel: StoreViewModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val wishlist = viewModel.wishlist.collectAsState().value
    val isFavorite = wishlist.contains(product.id)
    val snackbarHostState = remember { SnackbarHostState() }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(2.dp, ArtisticSurface, RoundedCornerShape(24.dp))
            .testTag("product_item_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = ArtisticBackground
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Overlapping container for image & floating favorite badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                // Main product picture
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
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ArtisticSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridGoldenratio,
                            contentDescription = "Handwoven design",
                            tint = ArtisticBronze.copy(alpha = 0.4f),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                // Asymmetric overlay: Sale / Offer Ribbon
                if (product.on_sale) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = ArtisticBronze,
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

                // Artistic Favorite Badge: Floating absolute position overlay button
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .shadow(4.dp, CircleShape)
                        .background(ArtisticWhite, CircleShape)
                        .clickable { viewModel.toggleWishlist(product) }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Add to Curated Book",
                        tint = if (isFavorite) ArtisticBronze else ArtisticCharcoal.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Product Information details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Elegant Bronze category tagline
                Text(
                    text = (product.categories.firstOrNull()?.name ?: "Handmade Rug").uppercase(),
                    fontSize = 9.sp,
                    color = ArtisticBronze,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Serif title
                Text(
                    text = product.name,
                    fontFamily = FontFamily.Serif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArtisticCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Pricing row + Quick-Add to bag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        if (product.on_sale && product.regular_price.isNotEmpty() && product.regular_price != product.price) {
                            Text(
                                text = "$${product.regular_price}",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                style = androidx.compose.ui.text.TextStyle(
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                )
                            )
                        }
                        Text(
                            text = product.displayPrice,
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArtisticCharcoal
                        )
                    }

                    // Dynamic "Bag" interactive quick purchase button
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(ArtisticSurface, RoundedCornerShape(10.dp))
                            .clickable {
                                viewModel.addToCart(product)
                            }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = "Add to Bag",
                            tint = ArtisticCharcoal,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
