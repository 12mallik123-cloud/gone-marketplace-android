package com.gone.marketplace

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Canvas = Color(0xFFFAF9F5)
private val Ink = Color(0xFF281B2D)
private val Muted = Color(0xFF847C87)
private val Lime = Color(0xFFE3F63C)
private val Plum = Color(0xFF401A40)
private val Line = Color(0xFFEAE7E3)

private val GoneColors = lightColorScheme(
    primary = Plum,
    onPrimary = Color.White,
    secondary = Lime,
    onSecondary = Ink,
    background = Canvas,
    surface = Color.White,
    onSurface = Ink,
    onBackground = Ink
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = GoneColors) { GoneApp() } }
    }
}

private data class Product(
    val id: Int,
    val name: String,
    val price: String,
    val condition: String,
    val city: String,
    val category: String,
    val art: String,
    val artBackground: Color,
    val seller: String = "Gone community"
)

private val starterProducts = listOf(
    Product(1, "Lip Balm", "$1", "New", "Hargeisa", "Beauty", "💄", Color(0xFFF4E3D8), "LuxeCare"),
    Product(2, "Gold Watch", "$12", "Like new", "Burco", "Fashion", "⌚", Color(0xFFE7E1D7), "Ahmed"),
    Product(3, "Lavender Shirt", "$5", "New", "Hargeisa", "Fashion", "👔", Color(0xFFE8E0F2), "Sahra Store"),
    Product(4, "Wireless Headphones", "$8", "Good", "Berbera", "Electronics", "🎧", Color(0xFFE1E8F1), "Abdi"),
    Product(5, "Soft Sofa", "$45", "Good", "Hargeisa", "Home", "🛋️", Color(0xFFE8E6DD), "Home Corner"),
    Product(6, "Running Sneakers", "$18", "Like new", "Burco", "Fashion", "👟", Color(0xFFE3E8D9), "Yusuf")
)

private data class Category(val label: String, val emoji: String)
private val categories = listOf(
    Category("All", "🛍️"), Category("Fashion", "👗"), Category("Electronics", "🎧"),
    Category("Home", "🛋️"), Category("Beauty", "💄"), Category("Sports", "⚽")
)

private enum class AppTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Outlined.Home),
    Saved("Saved", Icons.Outlined.FavoriteBorder),
    Sell("Sell", Icons.Outlined.Add),
    Orders("Orders", Icons.Outlined.ShoppingBag),
    Account("Account", Icons.Outlined.PersonOutline)
}

@Composable
private fun GoneApp() {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Home.name) }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var selectedCity by rememberSaveable { mutableStateOf("All cities") }
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    var query by rememberSaveable { mutableStateOf("") }
    var products by remember { mutableStateOf(starterProducts) }
    var savedIds by remember { mutableStateOf(setOf<Int>()) }
    var openedProduct by remember { mutableStateOf<Product?>(null) }
    val tab = AppTab.valueOf(selectedTab)

    Surface(Modifier.fillMaxSize(), color = Canvas) {
        Column(Modifier.fillMaxSize()) {
            if (openedProduct != null) {
                val product = openedProduct!!
                ProductDetails(
                    product = product,
                    isSaved = savedIds.contains(product.id),
                    onBack = { openedProduct = null },
                    onSave = { savedIds = if (savedIds.contains(product.id)) savedIds - product.id else savedIds + product.id },
                    onMessage = { Toast.makeText(context, "Messaging will be connected in the backend phase.", Toast.LENGTH_SHORT).show() }
                )
            } else {
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        AppTab.Home -> HomeScreen(
                            products, savedIds, selectedCategory, selectedCity, newestFirst, query,
                            onCategory = { selectedCategory = it },
                            onCity = { selectedCity = if (selectedCity == "All cities") "Hargeisa" else "All cities" },
                            onSort = { newestFirst = !newestFirst },
                            onQuery = { query = it },
                            onSave = { id -> savedIds = if (savedIds.contains(id)) savedIds - id else savedIds + id },
                            onOpen = { openedProduct = it }
                        )
                        AppTab.Saved -> SavedScreen(products.filter { savedIds.contains(it.id) }, { openedProduct = it }, { selectedTab = AppTab.Home.name })
                        AppTab.Sell -> SellScreen { name, price, category ->
                            val nextId = (products.maxOfOrNull { it.id } ?: 0) + 1
                            val item = Product(nextId, name, "\$$price", "New", "Hargeisa", category, categoryEmoji(category), Color(0xFFE8E7D9), "You")
                            products = listOf(item) + products
                            selectedTab = AppTab.Home.name
                            selectedCategory = "All"
                            Toast.makeText(context, "Listing added on this device.", Toast.LENGTH_SHORT).show()
                        }
                        AppTab.Orders -> OrdersScreen()
                        AppTab.Account -> AccountScreen()
                    }
                }
                BottomNavigation(tab) { selectedTab = it.name; openedProduct = null }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    products: List<Product>,
    savedIds: Set<Int>,
    category: String,
    city: String,
    newestFirst: Boolean,
    query: String,
    onCategory: (String) -> Unit,
    onCity: () -> Unit,
    onSort: () -> Unit,
    onQuery: (String) -> Unit,
    onSave: (Int) -> Unit,
    onOpen: (Product) -> Unit
) {
    val filtered = products
        .filter { category == "All" || it.category == category }
        .filter { city == "All cities" || it.city == city }
        .filter { it.name.contains(query, ignoreCase = true) }
        .let { if (newestFirst) it else it.reversed() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Gone.", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink, letterSpacing = (-1).sp)
                Text("A good find is just around the corner.", fontSize = 11.sp, color = Muted)
            }
            Surface(shape = CircleShape, color = Color.White, border = BorderStroke(1.dp, Line)) {
                IconButton(onClick = {}) { Icon(Icons.Outlined.NotificationsNone, "Notifications", tint = Ink) }
            }
        }
        OutlinedTextField(
            value = query, onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            placeholder = { Text("Search anything...", color = Muted) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Muted) },
            shape = RoundedCornerShape(18.dp), singleLine = true
        )
        Spacer(Modifier.height(14.dp))
        PromoBanner()
        Spacer(Modifier.height(15.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(categories) { item -> CategoryItem(item, category == item.label) { onCategory(item.label) } }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterButton(city, Icons.Outlined.LocationOn, Modifier.weight(1f), onCity)
            FilterButton(if (newestFirst) "Newest first" else "Oldest first", Icons.Outlined.Tune, Modifier.weight(1f), onSort)
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Fresh finds", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("${filtered.size} items", fontSize = 12.sp, color = Muted)
        }
        if (filtered.isEmpty()) {
            EmptyState("No listings found", "Try another category or search term.", "Clear filters") { onCategory("All"); onQuery("") }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filtered, key = { it.id }) { product ->
                    ProductCard(product, savedIds.contains(product.id), { onSave(product.id) }, { onOpen(product) })
                }
            }
        }
    }
}

@Composable
private fun PromoBanner() {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Plum, Color(0xFF57244E))))
            .padding(horizontal = 20.dp, vertical = 17.dp)
    ) {
        Column(Modifier.fillMaxWidth(0.78f)) {
            Text("Good things.", color = Lime, fontWeight = FontWeight.Bold, fontSize = 25.sp)
            Spacer(Modifier.height(4.dp))
            Text("Buy from people, or list your own in a minute.", color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
        }
        Text("✦", Modifier.align(Alignment.CenterEnd), color = Color(0xFFFFE6A6), fontSize = 42.sp)
    }
}

@Composable
private fun CategoryItem(category: Category, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.width(82.dp).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = if (selected) Lime else Color.White,
            border = if (selected) null else BorderStroke(1.dp, Color(0xFFF2F0EC)),
            modifier = Modifier.size(70.dp)
        ) { Box(contentAlignment = Alignment.Center) { Text(category.emoji, fontSize = 30.sp) } }
        Spacer(Modifier.height(7.dp))
        Text(category.label, fontSize = 12.sp, color = if (selected) Color(0xFFB94824) else Ink, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun FilterButton(text: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, Line),
        contentPadding = PaddingValues(horizontal = 10.dp)
    ) {
        Icon(icon, null, tint = Muted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(7.dp))
        Text(text, color = Ink, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Outlined.ArrowDropDown, null, tint = Muted)
    }
}

@Composable
private fun ProductCard(product: Product, saved: Boolean, onSave: () -> Unit, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.9f).clip(RoundedCornerShape(20.dp))
                .background(product.artBackground).clickable(onClick = onClick)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(product.art, fontSize = 62.sp) }
            Surface(Modifier.align(Alignment.TopEnd).padding(9.dp).size(34.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.96f)) {
                IconButton(onClick = onSave, modifier = Modifier.size(34.dp)) {
                    Icon(if (saved) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, if (saved) "Remove saved item" else "Save item", tint = if (saved) Color(0xFFE34D3D) else Color(0xFFB94824), modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(product.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Surface(shape = RoundedCornerShape(9.dp), color = Lime) {
            Text(product.price, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Spacer(Modifier.height(5.dp))
        Text("${product.condition} · ${product.city}", fontSize = 11.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun BottomNavigation(selected: AppTab, onSelect: (AppTab) -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.navigationBarsPadding().fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val active = tab == selected
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(if (active) Lime else Color.Transparent)
                        .clickable { onSelect(tab) }.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(tab.icon, tab.label, tint = if (active) Ink else Muted, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(3.dp))
                    Text(tab.label, fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) Ink else Muted)
                }
            }
        }
    }
}

@Composable
private fun ProductDetails(product: Product, isSaved: Boolean, onBack: () -> Unit, onSave: () -> Unit, onMessage: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = Ink) }
            Text("Item details", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
            IconButton(onClick = onSave) { Icon(if (isSaved) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, "Save", tint = if (isSaved) Color.Red else Ink) }
        }
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(270.dp).clip(RoundedCornerShape(24.dp)).background(product.artBackground),
            contentAlignment = Alignment.Center
        ) { Text(product.art, fontSize = 108.sp) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(product.name, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                Text(product.price, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Plum)
            }
            Spacer(Modifier.height(10.dp))
            Text("${product.condition} · ${product.category}", fontSize = 13.sp, color = Muted)
            Spacer(Modifier.height(18.dp)); Divider(color = Line); Spacer(Modifier.height(18.dp))
            Text("Seller", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text(product.seller, fontSize = 14.sp, color = Muted)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, null, tint = Muted, modifier = Modifier.size(17.dp))
                Text(product.city, color = Muted, fontSize = 13.sp)
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = onMessage, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Plum)) {
                Text("Message seller", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text("Demo listing. Confirm details with the seller before arranging a purchase.", fontSize = 11.sp, color = Muted)
        }
    }
}

@Composable
private fun SavedScreen(products: List<Product>, onOpen: (Product) -> Unit, onExplore: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 24.dp)) {
        Text("Saved items", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.padding(horizontal = 20.dp))
        if (products.isEmpty()) {
            EmptyState("Nothing saved yet", "Tap the heart on a listing to keep it here.", "Explore listings", onExplore)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) { items(products, key = { it.id }) { ProductCard(it, true, {}, { onOpen(it) }) } }
        }
    }
}

@Composable
private fun SellScreen(onPublish: (String, String, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Fashion") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp)) {
        Text("Sell an item", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Give something good a new home.", fontSize = 13.sp, color = Muted, modifier = Modifier.padding(top = 4.dp, bottom = 22.dp))
        Surface(color = Color(0xFFF0EDE5), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().height(138.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Outlined.Add, null, tint = Plum, modifier = Modifier.size(32.dp))
                Text("Add product photos", fontWeight = FontWeight.SemiBold, color = Ink)
                Text("Photo upload will be connected with storage", color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(name, { name = it }, label = { Text("Item name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), singleLine = true)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(price, { price = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Price in USD") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), singleLine = true)
        Spacer(Modifier.height(16.dp))
        Text("Category", fontWeight = FontWeight.Bold, color = Ink, fontSize = 14.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Fashion", "Electronics", "Home", "Beauty", "Sports").forEach { option ->
                Surface(
                    color = if (category == option) Lime else Color.White, shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Line), modifier = Modifier.clickable { category = option }
                ) { Text(option, Modifier.padding(horizontal = 13.dp, vertical = 10.dp), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
            }
        }
        Spacer(Modifier.height(25.dp))
        Button(
            onClick = { if (name.isNotBlank() && price.isNotBlank()) onPublish(name.trim(), price, category) },
            enabled = name.isNotBlank() && price.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Plum)
        ) { Text("Publish listing", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(10.dp))
        Text("Listings are currently stored in this app session only.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun OrdersScreen() {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("Your orders", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("Keep track of the things you're buying and selling.", fontSize = 13.sp, color = Muted)
        EmptyState("No orders yet", "Order activity will appear here after checkout is connected.", null) {}
    }
}

@Composable
private fun AccountScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
        Text("Your account", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Lime, modifier = Modifier.size(62.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 27.sp, color = Ink) }
            }
            Column(Modifier.padding(start = 14.dp)) {
                Text("Welcome to Gone", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                Text("Sign-in will be enabled with Firebase", color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
        listOf("Personal information", "My listings", "Delivery addresses", "Help & support", "Privacy & safety").forEachIndexed { index, label ->
            Row(Modifier.fillMaxWidth().clickable { }.padding(vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f), fontSize = 14.sp, color = Ink)
                Text("›", color = Muted, fontSize = 22.sp)
            }
            if (index != 4) Divider(color = Line)
        }
        Spacer(Modifier.height(18.dp))
        Text("Gone. · Version 1.0.0", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String, button: String?, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = CircleShape, color = Color(0xFFF0EDE5), modifier = Modifier.size(76.dp)) {
            Box(contentAlignment = Alignment.Center) { Text("✦", color = Plum, fontSize = 34.sp) }
        }
        Spacer(Modifier.height(15.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, fontSize = 12.sp, lineHeight = 18.sp, color = Muted)
        if (button != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onClick, shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.buttonColors(containerColor = Plum)) { Text(button) }
        }
    }
}

private fun categoryEmoji(category: String): String = when (category) {
    "Fashion" -> "👗"
    "Electronics" -> "🎧"
    "Home" -> "🛋️"
    "Beauty" -> "💄"
    "Sports" -> "⚽"
    else -> "🛍️"
}
