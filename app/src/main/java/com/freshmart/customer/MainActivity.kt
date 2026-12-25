package com.freshmart.customer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF16834A)
private val Pale = Color(0xFFEAF7EF)
private data class Product(val name: String, val unit: String, val price: Int, val emoji: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FreshMartApp() }
    }
}

@Composable
fun FreshMartApp() {
    val products = listOf(
        Product("Fresh Tomatoes", "1 kg", 60, "🍅"),
        Product("Potatoes", "1 kg", 35, "🥔"),
        Product("Bananas", "1 dozen", 80, "🍌"),
        Product("Fresh Milk", "1 litre", 90, "🥛"),
        Product("Red Apples", "1 kg", 220, "🍎"),
        Product("Carrots", "1 kg", 70, "🥕")
    )
    val cart = remember { mutableStateMapOf<String, Int>() }
    var page by remember { mutableStateOf("Home") }
    val count = cart.values.sum()
    MaterialTheme(colorScheme = lightColorScheme(primary = Green, secondary = Color(0xFFFFB74D))) {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Home", "Products", "Cart", "Profile").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = { Text(when(item) { "Home" -> "⌂"; "Products" -> "▦"; "Cart" -> "🛒"; else -> "☺" }, fontSize = 19.sp) },
                            label = { Text(if (item == "Cart" && count > 0) "Cart ($count)" else item) }
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                "Home" -> HomeScreen(products, padding, onShop = { page = "Products" }, onAdd = { p -> cart[p.name] = (cart[p.name] ?: 0) + 1 })
                "Products" -> ProductsScreen(products, padding, onAdd = { p -> cart[p.name] = (cart[p.name] ?: 0) + 1 })
                "Cart" -> CartScreen(products.filter { cart.containsKey(it.name) }, cart, padding, onChange = { name, qty -> if (qty <= 0) cart.remove(name) else cart[name] = qty }, onCheckout = { page = "Checkout" })
                "Checkout" -> CheckoutScreen(padding, onDone = { cart.clear(); page = "Home" })
                else -> ProfileScreen(padding)
            }
        }
    }
}

@Composable
fun HomeScreen(products: List<Product>, padding: PaddingValues, onShop: () -> Unit, onAdd: (Product) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8FAF8)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("FreshMart", color = Green, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Delivering fresh groceries to your door", color = Color.DarkGray)
            Spacer(Modifier.height(12.dp))
            Text("📍 Delivery to", fontWeight = FontWeight.SemiBold)
            Text("Mirpur, Dhaka  •  Change address", color = Green)
        }
        item {
            Surface(color = Pale, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable { onShop() }) {
                Column(Modifier.padding(20.dp)) {
                    Text("Fresh deals, every day!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Green)
                    Text("Save more on your daily essentials")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onShop) { Text("Shop now") }
                }
            }
        }
        item { Text("Shop by category", fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("🥬\nVegetables", "🍎\nFruits", "🥛\nDairy", "🍞\nBakery").forEach {
                    Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                        Text(it, Modifier.padding(12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
        item { Text("Popular products", fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        items(products.take(4)) { p -> ProductRow(p, onAdd) }
    }
}

@Composable
fun ProductsScreen(products: List<Product>, padding: PaddingValues, onAdd: (Product) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8FAF8)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("All Products", fontSize = 24.sp, fontWeight = FontWeight.Bold); Text("Fresh groceries at fair prices") }
        items(products) { p -> ProductRow(p, onAdd) }
    }
}

@Composable
fun ProductRow(p: Product, onAdd: (Product) -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(p.emoji, fontSize = 34.sp, modifier = Modifier.width(58.dp))
            Column(Modifier.weight(1f)) {
                Text(p.name, fontWeight = FontWeight.SemiBold)
                Text(p.unit, color = Color.Gray, fontSize = 13.sp)
                Text("৳${p.price}", color = Green, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { onAdd(p) }) { Text("Add +") }
        }
    }
}

@Composable
fun CartScreen(products: List<Product>, cart: Map<String, Int>, padding: PaddingValues, onChange: (String, Int) -> Unit, onCheckout: () -> Unit) {
    val total = products.sumOf { it.price * (cart[it.name] ?: 0) }
    Column(Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8FAF8)).padding(16.dp)) {
        Text("My Cart", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        if (products.isEmpty()) {
            Text("Your cart is empty. Add some fresh groceries!")
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(products) { p ->
                    Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(p.emoji, fontSize = 28.sp)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(p.name, fontWeight = FontWeight.SemiBold)
                                Text("৳${p.price} × ${cart[p.name] ?: 0}")
                            }
                            Text("−", Modifier.clickable { onChange(p.name, (cart[p.name] ?: 0) - 1) }.padding(8.dp), fontSize = 22.sp)
                            Text("${cart[p.name] ?: 0}")
                            Text("+", Modifier.clickable { onChange(p.name, (cart[p.name] ?: 0) + 1) }.padding(8.dp), fontSize = 22.sp)
                        }
                    }
                }
            }
            Divider()
            Text("Subtotal: ৳$total", Modifier.padding(vertical = 8.dp), fontWeight = FontWeight.Bold)
            Text("Delivery fee: ৳40")
            Text("Total: ৳${total + 40}", fontSize = 20.sp, color = Green, fontWeight = FontWeight.Bold)
            Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("Proceed to checkout") }
        }
    }
}

@Composable
fun CheckoutScreen(padding: PaddingValues, onDone: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Checkout", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Delivery address", fontWeight = FontWeight.Bold)
        Text("Home • Mirpur, Dhaka")
        Text("Payment method", fontWeight = FontWeight.Bold)
        var method by remember { mutableStateOf("Cash on Delivery") }
        listOf("Cash on Delivery", "bKash", "Nagad").forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = method == option, onClick = { method = option })
                Text(option)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Place demo order") }
        Text("Demo only: no real payment or order is sent.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun ProfileScreen(padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("My Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("👤  Customer")
        listOf("My Orders", "Saved Addresses", "Wishlist", "Payment Methods", "Help & Support", "Settings").forEach {
            Surface(color = Color(0xFFF5F7F5), shape = RoundedCornerShape(12.dp)) { Text(it, Modifier.fillMaxWidth().padding(16.dp)) }
        }
    }
}
