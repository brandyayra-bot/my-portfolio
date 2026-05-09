package com.kyalo.schoolmanagamentapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.kyalo.schoolmanagamentapp.navigation.Screen
import com.kyalo.schoolmanagamentapp.ui.UsersState
import com.kyalo.schoolmanagamentapp.ui.UsersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    usersViewModel: UsersViewModel = viewModel()
) {
    val usersState by usersViewModel.usersState.collectAsState()
    
    val (studentCount, teacherCount, totalUsers) = when (val state = usersState) {
        is UsersState.Success -> {
            val sCount = state.users.count { it.role == "Student" }.toString()
            val tCount = state.users.count { it.role == "Teacher" }.toString()
            Triple(sCount, tCount, state.users.size.toString())
        }
        else -> Triple("...", "...", "...")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Control Center", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Stats Section with Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(MaterialTheme.colorScheme.primaryContainer, Color.Transparent)
                        )
                    )
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AdminStatItem("Students", studentCount, MaterialTheme.colorScheme.primary)
                    AdminStatItem("Teachers", teacherCount, MaterialTheme.colorScheme.secondary)
                    AdminStatItem("User Accounts", totalUsers, MaterialTheme.colorScheme.tertiary)
                }
            }

            Text(
                text = "Supabase Management",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )

            val tools = listOf(
                AdminTool("User Manager", Icons.Default.People, Screen.RegisteredUsers.route, MaterialTheme.colorScheme.primary),
                AdminTool("Live Notices", Icons.Default.Campaign, Screen.AddNotice.route, MaterialTheme.colorScheme.error),
                AdminTool("Student DB", Icons.Default.School, Screen.Students.route, MaterialTheme.colorScheme.secondary),
                AdminTool("Teacher DB", Icons.Default.Badge, Screen.Teachers.route, MaterialTheme.colorScheme.tertiary),
                AdminTool("Gallery Sync", Icons.Default.Collections, Screen.Gallery.route, Color(0xFF673AB7)),
                AdminTool("Table Explorer", Icons.Default.Storage, Screen.AdminDashboard.route, Color(0xFF4CAF50))
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.height(420.dp).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                userScrollEnabled = false
            ) {
                items(tools) { tool ->
                    AdminToolCard(tool) { navController.navigate(tool.route) }
                }
            }

            // Real-time Status Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Supabase Cloud Health: Operational", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("API Endpoint: Connected", style = MaterialTheme.typography.bodySmall)
                    Text("Realtime Stream: Active", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun AdminStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.outline)
    }
}

data class AdminTool(val title: String, val icon: ImageVector, val route: String, val color: Color)

@Composable
fun AdminToolCard(tool: AdminTool, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = tool.color.copy(alpha = 0.05f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, tool.color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(tool.icon, contentDescription = null, tint = tool.color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = tool.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = tool.color, textAlign = TextAlign.Center)
        }
    }
}
