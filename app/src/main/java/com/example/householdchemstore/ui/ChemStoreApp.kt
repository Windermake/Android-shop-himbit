package com.example.householdchemstore.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.householdchemstore.data.CartItem
import com.example.householdchemstore.data.DeliveryType
import com.example.householdchemstore.data.Product

private const val HOME = "home"
private const val CATALOG = "catalog"
private const val DETAILS = "details"
private const val CART = "cart"
private const val CHECKOUT = "checkout"
private const val ABOUT = "about"

@Composable
fun ChemStoreApp(viewModel: ChemStoreViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val state = viewModel.state

    LaunchedEffect(state.orderConfirmed) {
        if (state.orderConfirmed) snackbarHostState.showSnackbar("Заказ успешно оформлен")
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { BottomNavigationBar(navController, state.cartCount) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(HOME) {
                HomeScreen(
                    categories = viewModel.categories.filterNot { it == "Все" },
                    onCatalogClick = { navController.navigate(CATALOG) }
                )
            }
            composable(CATALOG) {
                CatalogScreen(
                    state = state,
                    categories = viewModel.categories,
                    onSearchChange = viewModel::onSearchQueryChange,
                    onCategorySelected = viewModel::onCategorySelected,
                    onProductClick = {
                        viewModel.selectProduct(it)
                        navController.navigate(DETAILS)
                    },
                    onAddToCart = viewModel::addToCart
                )
            }
            composable(DETAILS) {
                state.selectedProduct?.let { product ->
                    ProductDetailsScreen(product = product) {
                        viewModel.addToCart(product)
                        navController.navigate(CART)
                    }
                }
            }
            composable(CART) {
                CartScreen(
                    items = state.cartItems,
                    total = state.cartTotal,
                    onIncrease = viewModel::increaseQuantity,
                    onDecrease = viewModel::decreaseQuantity,
                    onRemove = viewModel::removeFromCart,
                    onCheckout = { navController.navigate(CHECKOUT) }
                )
            }
            composable(CHECKOUT) {
                CheckoutScreen(
                    state = state,
                    onNameChange = viewModel::updateOrderName,
                    onPhoneChange = viewModel::updateOrderPhone,
                    onAddressChange = viewModel::updateOrderAddress,
                    onDeliveryTypeChange = viewModel::updateDeliveryType,
                    onSubmit = viewModel::submitOrder
                )
            }
            composable(ABOUT) { AboutScreen() }
        }
    }
}

@Composable
private fun BottomNavigationBar(navController: NavHostController, cartCount: Int) {
    val items = listOf(
        NavItem(HOME, "Главная", Icons.Default.Home),
        NavItem(CATALOG, "Каталог", Icons.Outlined.Search),
        NavItem(CART, "Корзина", Icons.Default.ShoppingCart),
        NavItem(ABOUT, "О магазине", Icons.Default.Info)
    )
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    if (item.route == CART && cartCount > 0) {
                        Box {
                            Icon(item.icon, contentDescription = item.label)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(cartCount.toString(), style = MaterialTheme.typography.labelSmall, color = Color.Black)
                            }
                        }
                    } else {
                        Icon(item.icon, contentDescription = item.label)
                    }
                },
                label = { Text(item.label) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeScreen(categories: List<String>, onCatalogClick: () -> Unit) {
    ScreenBackground {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        Color(0xFF2E8B7C),
                                        MaterialTheme.colorScheme.tertiary
                                    )
                                )
                            )
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Магазин бытовой химии", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text("Учебное Android-приложение с каталогом, Room-корзиной и оформлением заказа.", color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = {}, label = { Text("Compose") })
                            AssistChip(onClick = {}, label = { Text("Room") })
                            AssistChip(onClick = {}, label = { Text("MVVM") })
                        }
                        Button(onClick = onCatalogClick) { Text("Открыть каталог") }
                    }
                }
            }
            item {
                SectionTitle("Популярные категории", "Быстрый переход в разделы магазина")
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category ->
                        AssistChip(onClick = onCatalogClick, label = { Text(category) })
                    }
                }
            }
            item {
                InfoCard("Что уже есть", "Каталог, карточка товара, корзина, оформление заказа и сохранение данных между запусками.")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatalogScreen(
    state: AppState,
    categories: List<String>,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    ScreenBackground {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionTitle("Каталог товаров", "Фильтрация по категориям и поиск по названию")
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Поиск товара") },
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { onCategorySelected(category) },
                            label = { Text(category) }
                        )
                    }
                }
            }
            items(state.filteredProducts, key = { it.id }) { product ->
                ProductCard(product, { onProductClick(product) }, { onAddToCart(product) })
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, onOpen: () -> Unit, onAddToCart: () -> Unit) {
    Card(shape = RoundedCornerShape(28.dp)) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(product.imageEmoji, style = MaterialTheme.typography.headlineSmall)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(product.category, color = MaterialTheme.colorScheme.primary)
                    Text(product.volume, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${product.price.toInt()} ₽", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(if (product.inStock) "В наличии" else "Нет в наличии", color = MaterialTheme.colorScheme.tertiary)
            Spacer(Modifier.height(8.dp))
            Text(product.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpen, shape = RoundedCornerShape(16.dp)) { Text("Подробнее") }
                Button(onClick = onAddToCart, enabled = product.inStock, shape = RoundedCornerShape(16.dp)) {
                    Text(if (product.inStock) "В корзину" else "Нет в наличии")
                }
            }
        }
    }
}

@Composable
private fun ProductDetailsScreen(product: Product, onAddToCart: () -> Unit) {
    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(product.imageEmoji, style = MaterialTheme.typography.headlineLarge)
            }
            Text(product.name, style = MaterialTheme.typography.headlineSmall)
            Text(product.category, color = MaterialTheme.colorScheme.primary)
            Text("${product.price.toInt()} ₽", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            InfoCard("Характеристики", "Объем: ${product.volume}\nНаличие: ${if (product.inStock) "В наличии" else "Нет в наличии"}")
            InfoCard("Описание", product.description)
            Button(onClick = onAddToCart, enabled = product.inStock, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Text("Добавить в корзину")
            }
        }
    }
}

@Composable
private fun CartScreen(
    items: List<CartItem>,
    total: Double,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onCheckout: () -> Unit
) {
    ScreenBackground {
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                InfoCard("Корзина пока пуста", "Добавьте товары из каталога. Корзина теперь сохраняется локально через Room.")
            }
            return@ScreenBackground
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SectionTitle("Корзина", "Содержимое сохранится после перезапуска приложения") }
            items(items, key = { it.product.id }) { item ->
                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.product.name, fontWeight = FontWeight.Bold)
                                Text("${item.product.price.toInt()} ₽ за шт.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${(item.product.price * item.quantity).toInt()} ₽", fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { onDecrease(item.product.id) }) { Text("-") }
                                Text(item.quantity.toString(), style = MaterialTheme.typography.titleMedium)
                                OutlinedButton(onClick = { onIncrease(item.product.id) }) { Text("+") }
                            }
                            Text("Удалить", color = MaterialTheme.colorScheme.error, modifier = Modifier.clickable { onRemove(item.product.id) })
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Итого: ${total.toInt()} ₽", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Text("Перейти к оформлению")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CheckoutScreen(
    state: AppState,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onDeliveryTypeChange: (DeliveryType) -> Unit,
    onSubmit: () -> Unit
) {
    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionTitle("Оформление заказа", "Простая форма для демонстрационной покупки")
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Text("Сумма заказа: ${state.cartTotal.toInt()} ₽", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(value = state.orderForm.customerName, onValueChange = onNameChange, label = { Text("Имя") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true)
            OutlinedTextField(value = state.orderForm.phone, onValueChange = onPhoneChange, label = { Text("Телефон") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            OutlinedTextField(value = state.orderForm.address, onValueChange = onAddressChange, label = { Text("Адрес или комментарий") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp))
            Text("Способ получения", fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DeliveryType.entries.forEach { type ->
                    FilterChip(selected = state.orderForm.deliveryType == type, onClick = { onDeliveryTypeChange(type) }, label = { Text(type.title) })
                }
            }
            Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth(), enabled = state.cartItems.isNotEmpty(), shape = RoundedCornerShape(18.dp)) {
                Text("Подтвердить заказ")
            }
            if (state.orderConfirmed) {
                InfoCard("Заказ принят", "Корзина очищена, а сохранение данных продолжит работать и после следующего запуска.")
            }
        }
    }
}

@Composable
private fun AboutScreen() {
    ScreenBackground {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SectionTitle("О магазине", "Информация для учебной демонстрации") }
            item { InfoCard("Описание", "Household Chem Store это учебный пример мобильного магазина бытовой химии.") }
            item { InfoCard("Доставка", "В приложении доступны доставка и самовывоз без реальной онлайн-оплаты.") }
            item { InfoCard("Контакты", "Телефон: +7 (900) 123-45-67\nEmail: info@chemstore-demo.ru\nРежим работы: 09:00-20:00") }
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InfoCard(title: String, text: String) {
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ScreenBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        content()
    }
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)
