package com.kyalo.schoolmanagamentapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.kyalo.schoolmanagamentapp.ui.NoticeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoticeScreen(navController: NavController, viewModel: NoticeViewModel = viewModel()) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post New Announcement") },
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
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error)
            
            Text("Broadcast to School", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("This will appear instantly on all user dashboards", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Notice Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Announcement Details") },
                modifier = Modifier.fillMaxWidth().height(150.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Category:", modifier = Modifier.align(Alignment.Start), style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = category == "General",
                    onClick = { category = "General" },
                    label = { Text("General") },
                    modifier = Modifier.padding(end = 8.dp)
                )
                FilterChip(
                    selected = category == "Urgent",
                    onClick = { category = "Urgent" },
                    label = { Text("Urgent") },
                    modifier = Modifier.padding(end = 8.dp)
                )
                FilterChip(
                    selected = category == "Event",
                    onClick = { category = "Event" },
                    label = { Text("Event") }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        viewModel.postNotice(title, content, category)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = title.isNotBlank() && content.isNotBlank()
            ) {
                Text("Send Announcement")
            }
        }
    }
}
