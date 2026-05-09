package com.kyalo.schoolmanagamentapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.kyalo.schoolmanagamentapp.model.Notice
import com.kyalo.schoolmanagamentapp.model.SchoolEvent
import com.kyalo.schoolmanagamentapp.navigation.Screen
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import com.kyalo.schoolmanagamentapp.ui.*
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.jsonPrimitive

data class DashboardItem(val title: String, val icon: ImageVector, val count: String, val route: String, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    usersViewModel: UsersViewModel = viewModel(),
    eventsViewModel: EventsViewModel = viewModel(),
    noticeViewModel: NoticeViewModel = viewModel()
) {
    val user = SupabaseClient.client.auth.currentUserOrNull()
    val userName = user?.userMetadata?.get("full_name")?.jsonPrimitive?.content ?: "User"
    val userRole = user?.userMetadata?.get("role")?.jsonPrimitive?.content ?: "Student"
    
    val usersState by usersViewModel.usersState.collectAsState()
    val eventsState by eventsViewModel.eventsState.collectAsState()
    val noticeState by noticeViewModel.noticeState.collectAsState()
    
    val (studentCount, teacherCount, totalRegistered) = when (val state = usersState) {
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
                title = { Text("Academia Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    if (userRole == "Admin") {
                        IconButton(onClick = { navController.navigate(Screen.AdminDashboard.route) }) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin")
                        }
                    }
                    IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                    IconButton(onClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
            ) {
                Column {
                    Text(text = "Hello,", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyLarge)
                    Text(text = userName, style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // --- UNIQUE FEATURE: LIVE NOTICE BOARD ---
            if (noticeState is NoticeState.Success && (noticeState as NoticeState.Success).notices.isNotEmpty()) {
                NoticeBoardSection((noticeState as NoticeState.Success).notices)
            }

            // Stats Grid
            Text(text = "School Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
            
            val statsItems = mutableListOf(
                DashboardItem("Students", Icons.Default.School, studentCount, Screen.Students.route, MaterialTheme.colorScheme.primary),
                DashboardItem("Teachers", Icons.Default.Person, teacherCount, Screen.Teachers.route, MaterialTheme.colorScheme.secondary),
                DashboardItem("Registered", Icons.Default.Group, totalRegistered, Screen.RegisteredUsers.route, MaterialTheme.colorScheme.tertiary),
                DashboardItem("Gallery", Icons.Default.Collections, "View", Screen.Gallery.route, MaterialTheme.colorScheme.error)
            )
            
            // Add Admin Card for Admin users
            if (userRole == "Admin") {
                statsItems.add(DashboardItem("Admin Control", Icons.Default.Security, "Manage", Screen.AdminDashboard.route, Color(0xFF673AB7)))
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.height(if (userRole == "Admin") 390.dp else 260.dp).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                userScrollEnabled = false
            ) {
                items(statsItems) { item ->
                    DashboardCard(item) { navController.navigate(item.route) }
                }
            }

            // Upcoming Events
            SectionHeader("Upcoming Events", onSeeAll = { navController.navigate(Screen.Gallery.route) })
            when (val state = eventsState) {
                is EventsState.Success -> {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.events) { event -> EventCard(event) }
                    }
                }
                else -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(16.dp))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RecentUserItem(user: com.kyalo.schoolmanagamentapp.model.UserProfile) {
    ListItem(
        headlineContent = { Text(user.fullName ?: "Unknown User", fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text("${user.role ?: "Student"} • ${user.email ?: ""}", style = MaterialTheme.typography.bodySmall) },
        leadingContent = {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = if (user.role == "Teacher") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
            ) {
                if (!user.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = user.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier.clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = user.fullName?.firstOrNull()?.toString()?.uppercase() ?: "?",
                            fontWeight = FontWeight.Bold,
                            color = if (user.role == "Teacher") MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        },
        trailingContent = {
            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.outline)
        }
    )
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
fun NoticeBoardSection(notices: List<Notice>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Live Announcements", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
        }
        
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val latestNotice = notices.first()
                Text(text = latestNotice.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                Text(text = latestNotice.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 24.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        TextButton(onClick = onSeeAll) { Text("See All") }
    }
}

@Composable
fun DashboardCard(item: DashboardItem, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = item.color.copy(alpha = 0.1f))) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = item.count, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = item.color)
            Text(text = item.title, style = MaterialTheme.typography.bodyMedium, color = item.color.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun EventCard(event: SchoolEvent) {
    Card(
        modifier = Modifier.width(220.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column {
            // Event Image
            if (event.imageUrl != null) {
                AsyncImage(
                    model = event.imageUrl,
                    contentDescription = event.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = event.date ?: "", 
                    style = MaterialTheme.typography.labelSmall, 
                    color = MaterialTheme.colorScheme.primary, 
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = event.title ?: "", 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Bold, 
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn, 
                        contentDescription = null, 
                        modifier = Modifier.size(14.dp), 
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = event.location ?: "", 
                        style = MaterialTheme.typography.bodySmall, 
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
