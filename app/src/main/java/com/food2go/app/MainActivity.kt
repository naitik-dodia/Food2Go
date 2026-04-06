package com.food2go.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val PrimaryRed = Color(0xFFEB1700)
val BackgroundGray = Color(0xFFF7F7F7)

enum class Screen { BROWSE, MENU, CART, TRACK, FEEDBACK, ACCOUNT }

data class MenuItem(val name: String, val price: Double)
data class Restaurant(val name: String, val rating: String, val tags: String, val drawableId: Int, val menu: List<MenuItem>)

data class UserAccount(var address: String = "123 Main St, Appt 4B", var payment: String = "Visa ending in 1234")
data class Order(val id: Int, val restaurantName: String, val items: List<MenuItem>)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = PrimaryRed,
                    background = BackgroundGray
                )
            ) {
                Food2GoEntryPoint()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Food2GoEntryPoint() {
    var currentScreen by remember { mutableStateOf(Screen.BROWSE) }
    var selectedRestaurant by remember { mutableStateOf<Restaurant?>(null) }
    val cart = remember { mutableStateListOf<MenuItem>() }

    var userAccount by remember { mutableStateOf(UserAccount()) }
    val orderHistory = remember { mutableStateListOf<Order>() }
    var orderCounter by remember { mutableIntStateOf(1001) }

    val restaurants = listOf(
        Restaurant(
            "Burger Joint", "4.5", "American • Burgers", R.drawable.burger_joint,
            listOf(MenuItem("Cheeseburger", 12.0), MenuItem("Double Bacon Burger", 16.0), MenuItem("Fries", 5.0))
        ),
        Restaurant(
            "Sushi World", "4.8", "Japanese • Sushi", R.drawable.sushi_world,
            listOf(MenuItem("Spicy Tuna Roll", 15.0), MenuItem("Dragon Roll", 18.0), MenuItem("Edamame", 5.0))
        ),
        Restaurant(
            "Vegan Delights", "4.2", "Healthy • Salads", R.drawable.vegan_delights,
            listOf(MenuItem("Quinoa Bowl", 10.0), MenuItem("Avocado Toast", 8.0), MenuItem("Green Smoothie", 7.0))
        )
    )

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Browse") },
                    label = { Text("Browse") },
                    selected = currentScreen == Screen.BROWSE || currentScreen == Screen.MENU,
                    onClick = { currentScreen = Screen.BROWSE; selectedRestaurant = null },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryRed, selectedTextColor = PrimaryRed)
                )
                NavigationBarItem(
                    icon = { 
                        BadgedBox(badge = { if (cart.size > 0) Badge { Text("${cart.size}") } }) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart") 
                        }
                    },
                    label = { Text("Cart") },
                    selected = currentScreen == Screen.CART,
                    onClick = { currentScreen = Screen.CART },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryRed, selectedTextColor = PrimaryRed)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.LocationOn, contentDescription = "Track") },
                    label = { Text("Track") },
                    selected = currentScreen == Screen.TRACK,
                    onClick = { currentScreen = Screen.TRACK },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryRed, selectedTextColor = PrimaryRed)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Star, contentDescription = "Feedback") },
                    label = { Text("Feedback") },
                    selected = currentScreen == Screen.FEEDBACK,
                    onClick = { currentScreen = Screen.FEEDBACK },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryRed, selectedTextColor = PrimaryRed)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Account") },
                    label = { Text("Account") },
                    selected = currentScreen == Screen.ACCOUNT,
                    onClick = { currentScreen = Screen.ACCOUNT },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryRed, selectedTextColor = PrimaryRed)
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (currentScreen) {
                Screen.BROWSE -> BrowseScreen(restaurants) { rest ->
                    selectedRestaurant = rest
                    currentScreen = Screen.MENU
                }
                Screen.MENU -> selectedRestaurant?.let { rest ->
                    MenuScreen(
                        restaurant = rest, 
                        cart = cart,
                        onBack = { currentScreen = Screen.BROWSE }, 
                        onAddToCart = { item -> cart.add(item) },
                        onRemoveFromCart = { item -> cart.remove(item) }
                    )
                }
                Screen.CART -> CartScreen(
                    cart = cart, 
                    userAccount = userAccount,
                    onRemove = { item -> cart.remove(item) },
                    onCheckoutConfirm = { 
                        if (cart.isNotEmpty()) {
                            val rName = selectedRestaurant?.name ?: "Mixed Order"
                            orderHistory.add(Order(orderCounter++, rName, cart.toList()))
                            cart.clear()
                        }
                        currentScreen = Screen.TRACK 
                    }
                )
                Screen.TRACK -> TrackScreen()
                Screen.FEEDBACK -> FeedbackScreen(orderHistory)
                Screen.ACCOUNT -> AccountScreen(userAccount) { updatedAccount ->
                    userAccount = updatedAccount
                }
            }
        }
    }
}

@Composable
fun BrowseScreen(restaurants: List<Restaurant>, onRestaurantSelect: (Restaurant) -> Unit) {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text("Discover", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        }
        items(restaurants) { restaurant ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onRestaurantSelect(restaurant) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = restaurant.drawableId),
                        contentDescription = restaurant.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(160.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(restaurant.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = "Rating", tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                            Text(" ${restaurant.rating} • ${restaurant.tags}", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuScreen(
    restaurant: Restaurant, 
    cart: List<MenuItem>, 
    onBack: () -> Unit, 
    onAddToCart: (MenuItem) -> Unit, 
    onRemoveFromCart: (MenuItem) -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        Box {
            Image(
                painter = painterResource(id = restaurant.drawableId),
                contentDescription = restaurant.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
            IconButton(onClick = onBack, modifier = Modifier.padding(8.dp).background(Color.White.copy(alpha=0.7f), RoundedCornerShape(50))) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
        }
        LazyColumn(modifier = Modifier.padding(16.dp)) {
            item {
                Text(restaurant.name, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("${restaurant.tags} • ⭐ ${restaurant.rating}", color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))
                HorizontalDivider()
            }
            items(restaurant.menu) { item ->
                val count = cart.count { it == item }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("$${"%.2f".format(item.price)}", color = Color.Gray, fontSize = 14.sp)
                    }
                    if (count > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onRemoveFromCart(item) }, modifier = Modifier.background(BackgroundGray, RoundedCornerShape(20.dp)).size(36.dp)) { Text("-", fontWeight = FontWeight.Bold) }
                            Text("$count", modifier = Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Bold)
                            IconButton(onClick = { 
                                onAddToCart(item)
                                Toast.makeText(context, "${item.name} added!", Toast.LENGTH_SHORT).show()
                            }, modifier = Modifier.background(PrimaryRed, RoundedCornerShape(20.dp)).size(36.dp)) { Text("+", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    } else {
                        Button(
                            onClick = { 
                                onAddToCart(item)
                                Toast.makeText(context, "${item.name} added!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Add")
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFFEEEEEE))
            }
        }
    }
}

@Composable
fun CartScreen(cart: List<MenuItem>, userAccount: UserAccount, onRemove: (MenuItem) -> Unit, onCheckoutConfirm: () -> Unit) {
    val total = cart.sumOf { it.price }
    val grouped = cart.groupBy { it }.map { it.key to it.value.size }
    
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Your Cart", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        if (grouped.isEmpty()) {
            Text("Your cart is empty.", color = Color.Gray, modifier = Modifier.padding(top = 20.dp))
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(grouped) { (item, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), 
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${count}x ", fontWeight = FontWeight.Bold, color = PrimaryRed)
                            Text(item.name, fontSize = 16.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("$${"%.2f".format(item.price * count)}", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(end = 8.dp))
                            IconButton(onClick = { onRemove(item) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("$${"%.2f".format(total)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Checkout", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirm Checkout") },
            text = { 
                Column {
                    Text("Total Amount: $${"%.2f".format(total)}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Text("Delivery Address:", fontWeight = FontWeight.SemiBold)
                    Text(userAccount.address.ifEmpty { "None - Please update in Account" })
                    Spacer(Modifier.height(8.dp))
                    Text("Payment Method:", fontWeight = FontWeight.SemiBold)
                    Text(userAccount.payment.ifEmpty { "None - Please update in Account" })
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDialog = false; onCheckoutConfirm() }, 
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                ) {
                    Text("Confirm Order")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel", color = Color.Gray) }
            }
        )
    }
}

@Composable
fun TrackScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "TrackingAnimation")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 6000, easing = LinearEasing)),
        label = "DriverProgress"
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Track Order", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        Box(modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE5E3DF))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                
                for (i in 1..4) drawLine(Color.White, Offset(0f, h/4 * i), Offset(w, h/4 * i), 20f)
                for (i in 1..4) drawLine(Color.White, Offset(w/4 * i, 0f), Offset(w/4 * i, h), 20f)
                
                val p1 = Offset(w * 0.25f, h * 0.25f)
                val p2 = Offset(w * 0.75f, h * 0.25f)
                val p3 = Offset(w * 0.75f, h * 0.75f)
                
                drawLine(PrimaryRed.copy(alpha=0.4f), p1, p2, 12f)
                drawLine(PrimaryRed.copy(alpha=0.4f), p2, p3, 12f)
                
                drawCircle(PrimaryRed, 18f, p1)
                drawCircle(Color(0xFF4CAF50), 18f, p3)
                
                val currentPos = if (progress < 0.5f) {
                    val p = progress * 2
                    Offset(p1.x + (p2.x - p1.x) * p, p1.y + (p2.y - p1.y) * p)
                } else {
                    val p = (progress - 0.5f) * 2
                    Offset(p2.x + (p3.x - p2.x) * p, p2.y + (p3.y - p2.y) * p)
                }
                
                drawCircle(Color.DarkGray, 22f, currentPos)
                drawCircle(Color.White, 10f, currentPos)
            }
            Text("🗺️ Live GPS", fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp).background(Color.White.copy(0.9f), RoundedCornerShape(8.dp)).padding(8.dp))
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Status: En Route", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryRed)
                Spacer(modifier = Modifier.height(8.dp))
                Text("ETA: 15 mins", fontSize = 16.sp)
                Text("Driver: Jane Doe (⭐ 4.9)", fontSize = 16.sp, color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(orderHistory: List<Order>) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var selectedOrder by remember { mutableStateOf<Order?>(null) }
    var expanded by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Feedback", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        if (orderHistory.isEmpty()) {
            Text("No recent orders to review.", color = Color.Gray, modifier = Modifier.padding(top = 16.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Try checking out some items first!", color = Color.Gray)
        } else {
            Text("Which order would you like to rate?", fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = selectedOrder?.let { "Order #${it.id} - ${it.restaurantName}" } ?: "Select an Order",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    orderHistory.forEach { order ->
                        DropdownMenuItem(
                            text = { Text("Order #${order.id} - ${order.restaurantName}") },
                            onClick = { 
                                selectedOrder = order
                                expanded = false 
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                repeat(5) {
                    Icon(Icons.Filled.Star, contentDescription = "Star", tint = Color(0xFFFFC107), modifier = Modifier.size(48.dp).clickable { /* Mock star tap */ })
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                placeholder = { Text("Leave a review...") }
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { 
                    if (selectedOrder != null) {
                        Toast.makeText(context, "Feedback Submitted for #${selectedOrder!!.id}!", Toast.LENGTH_SHORT).show()
                        text = ""
                        selectedOrder = null
                    } else {
                        Toast.makeText(context, "Please select an order first.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Submit Feedback", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AccountScreen(userAccount: UserAccount, onUpdate: (UserAccount) -> Unit) {
    var address by remember { mutableStateOf(userAccount.address) }
    var payment by remember { mutableStateOf(userAccount.payment) }
    val context = LocalContext.current
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Delivery Address") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = payment,
            onValueChange = { payment = it },
            label = { Text("Payment Information") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { 
                onUpdate(UserAccount(address, payment)) 
                Toast.makeText(context, "Account Details Saved!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Save Details", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
