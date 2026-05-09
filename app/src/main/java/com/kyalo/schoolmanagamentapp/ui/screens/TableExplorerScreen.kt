package com.kyalo.schoolmanagamentapp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableExplorerScreen(navController: NavController) {
    val tables = listOf("profiles", "students", "teachers", "notices", "events")
    var selectedTable by remember { mutableStateOf(tables[0]) }
    var data by remember { mutableStateOf<List<JsonObject>>(listOf()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun fetchData() {
        scope.launch {
            isLoading = true
            error = null
            try {
                data = SupabaseClient.client.postgrest[selectedTable]
                    .select()
                    .decodeList<JsonObject>()
            } catch (e: Exception) {
                error = e.localizedMessage ?: "Failed to fetch data"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(selectedTable) {
        fetchData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Database Explorer") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { fetchData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Table Selector
            ScrollableTabRow(
                selectedTabIndex = tables.indexOf(selectedTable),
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tables.forEach { table ->
                    Tab(
                        selected = selectedTable == table,
                        onClick = { selectedTable = table },
                        text = { Text(table.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(text = error!!, color = MaterialTheme.colorScheme.error)
                }
            } else {
                if (data.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No records found in $selectedTable", color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    val columns = data[0].keys.toList()
                    
                    Box(modifier = Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            // Header Row
                            item {
                                Row(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
                                    columns.forEach { col ->
                                        TableCell(text = col, isHeader = true)
                                    }
                                }
                            }
                            // Data Rows
                            items(data) { row ->
                                Row {
                                    columns.forEach { col ->
                                        val value = row[col]?.jsonPrimitive?.content ?: "null"
                                        TableCell(text = value)
                                    }
                                }
                                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TableCell(text: String, isHeader: Boolean = false) {
    Box(
        modifier = Modifier
            .width(150.dp)
            .padding(12.dp)
    ) {
        Text(
            text = text,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (isHeader) 14.sp else 13.sp,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}
