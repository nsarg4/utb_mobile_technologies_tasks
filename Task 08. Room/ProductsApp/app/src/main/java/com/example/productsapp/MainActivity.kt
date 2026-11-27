package com.example.productsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.productsapp.data.ProductDatabase
import com.example.productsapp.repositories.ProductRepository
import com.example.productsapp.ui.theme.ProductsAppTheme
import com.example.productsapp.viewmodels.ProductViewModel
import com.example.productsapp.viewmodels.ProductViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProductsAppTheme {
                ProductApp()
            }
        }
    }
}

@Composable
fun ProductApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val database = remember(context) {
        ProductDatabase.getInstance(context.applicationContext)
    }
    val repository = remember(database) {
        ProductRepository(database.productDao())
    }

    NavHost(
        navController = navController,
        startDestination = "product_list"
    ) {
        composable("product_list") {
            val viewModel: ProductViewModel = viewModel(
                factory = ProductViewModelFactory(repository)
            )
            ProductListScreen(navController, viewModel)
        }

        composable(
            route = "product_detail/{productId}",
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: -1L
            val viewModel: ProductViewModel = viewModel(
                factory = ProductViewModelFactory(repository)
            )

            ProductDetailScreen(
                navController = navController,
                viewModel = viewModel,
                productId = productId
            )
        }
    }
}

@Composable
fun ProductListScreen(
    navController: NavController,
    viewModel: ProductViewModel
) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { newText ->
                searchText = newText
                viewModel.onSearchChanged(newText)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search by name") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                navController.navigate("product_detail/-1")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add new product")
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = products,
                key = { product -> product.id }
            ) { product ->
                ProductItem(
                    product = product,
                    onClick = {
                        navController.navigate("product_detail/${product.id}")
                    }
                )
            }
        }
    }
}

@Composable
fun ProductItem(
    product: Product,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(product.name)
            Text("$${product.price}")
        }
    }
}

@Composable
fun ProductDetailScreen(
    navController: NavController,
    viewModel: ProductViewModel,
    productId: Long
) {
    val isNewProduct = productId == -1L

    val selectedProduct by viewModel.selectetProduct.collectAsState()

    LaunchedEffect(key1 = productId) {
        if (!isNewProduct)
            viewModel.loadProducts(productId)
    }

    val products by viewModel.products.collectAsStateWithLifecycle()
    val existingProduct = remember(products, productId) {
        if (!isNewProduct) products.find { it.id == productId } else null
    }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("0.0") }
    var description by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("0") }
    var category by remember { mutableStateOf("") }

    LaunchedEffect(key1 = selectedProduct) {
        if(selectedProduct!=null){
            name=selectedProduct!!.name
            price=selectedProduct!!.price.toString()
            description=selectedProduct!!.description.toString()
            stock=selectedProduct!!.stock.toString()
            category=selectedProduct!!.category.toString()
        }

    }

    LaunchedEffect(existingProduct, isNewProduct) {
        if (!isNewProduct && existingProduct != null) {
            name = existingProduct.name
            price = existingProduct.price.toString()
            description = existingProduct.description
            stock = existingProduct.stock.toString()
            category = existingProduct.category
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isNewProduct) "New Product" else "Product Details",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Name") }
        )

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Price") }
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description") }
        )

        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Stock") }
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Category") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isNewProduct) {
            Button(
                onClick = {
                    val updatedProduct = Product(
                        id = 0,
                        name = name,
                        price = price.toDoubleOrNull() ?: 0.0,
                        description = description,
                        stock = stock.toIntOrNull() ?: 0,
                        category = category
                    )
                    coroutineScope.launch {
                        viewModel.addProduct(updatedProduct)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val updatedProduct = Product(
                            id = productId,
                            name = name,
                            price = price.toDoubleOrNull() ?: 0.0,
                            description = description,
                            stock = stock.toIntOrNull() ?: 0,
                            category = category
                        )
                        coroutineScope.launch {
                            viewModel.editProduct(updatedProduct)
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit")
                }

                Button(
                    onClick = {
                        val productToDelete = existingProduct ?: Product(
                            id = productId,
                            name = name,
                            price = price.toDoubleOrNull() ?: 0.0,
                            description = description,
                            stock = stock.toIntOrNull() ?: 0,
                            category = category
                        )
                        coroutineScope.launch {
                            viewModel.deleteProduct(productToDelete)
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            }
        }
    }
}