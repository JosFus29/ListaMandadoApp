package com.example.a436e15listadelmandado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.a436e15listadelmandado.ui.theme._436E15ListaDelMandadoTheme
import java.util.UUID

// Categorías solicitadas
enum class Category(val displayName: String) {
    TODOS("Todos"),
    FRUTAS_VERDURAS("Frutas y Verduras"),
    CARNES("Carnes"),
    LACTEOS("Lácteos"),
    LIMPIEZA("Limpieza"),
    HIGIENE("Higiene"),
    COCINA("Cocina")
}

data class GroceryItem(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val category: Category,
    val isChecked: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _436E15ListaDelMandadoTheme {
                GroceryApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryApp() {
    var items by remember { mutableStateOf(listOf<GroceryItem>()) }
    var itemName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(Category.FRUTAS_VERDURAS) }
    var filterCategory by remember { mutableStateOf(Category.TODOS) }
    var showPurchased by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista del Mandado", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = { showPurchased = !showPurchased }) {
                        Text(if (showPurchased) "Ver Pendientes" else "Ver Comprados")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Formulario para agregar productos
            if (!showPurchased) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Agregar Producto",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = itemName,
                            onValueChange = { itemName = it },
                            label = { Text("Nombre del producto") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(onClick = { expanded = true }) {
                                    Text(selectedCategory.displayName)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    Category.entries.filter { it != Category.TODOS }.forEach { category ->
                                        DropdownMenuItem(
                                            text = { Text(category.displayName) },
                                            onClick = {
                                                selectedCategory = category
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            Button(
                                onClick = {
                                    if (itemName.isNotBlank()) {
                                        items = items + GroceryItem(name = itemName, category = selectedCategory)
                                        itemName = ""
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Text("Añadir")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Filtro por categoría
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FilterList, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Filtrar por:")
                }
                
                var filterExpanded by remember { mutableStateOf(false) }
                Box {
                    TextButton(onClick = { filterExpanded = true }) {
                        Text(filterCategory.displayName)
                    }
                    DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                        Category.entries.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.displayName) },
                                onClick = {
                                    filterCategory = category
                                    filterExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Text(
                text = if (showPurchased) "Productos Comprados" else "Pendientes de Compra",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            HorizontalDivider()

            // Lista filtrada
            val filteredItems = items.filter { 
                val categoryMatch = if (filterCategory == Category.TODOS) true else it.category == filterCategory
                val statusMatch = it.isChecked == showPurchased
                categoryMatch && statusMatch
            }

            if (filteredItems.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (showPurchased) "No hay productos marcados como comprados" else "No hay pendientes en esta categoría",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filteredItems, key = { it.id }) { item ->
                        GroceryItemRow(
                            item = item,
                            onCheckedChange = { isChecked ->
                                items = items.map {
                                    if (it.id == item.id) it.copy(isChecked = isChecked) else it
                                }
                            },
                            onDelete = {
                                items = items.filter { it.id != item.id }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GroceryItemRow(
    item: GroceryItem, 
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = onCheckedChange
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (item.isChecked) Color.Gray else Color.Unspecified
                )
                Text(
                    text = item.category.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete, 
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                )
            }
        }
    }
}
