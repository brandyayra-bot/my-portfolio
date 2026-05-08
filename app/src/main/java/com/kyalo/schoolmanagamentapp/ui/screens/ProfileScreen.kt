package com.kyalo.schoolmanagamentapp.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.kyalo.schoolmanagamentapp.navigation.Screen
import com.kyalo.schoolmanagamentapp.ui.AuthState
import com.kyalo.schoolmanagamentapp.ui.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    val profile by authViewModel.currentUserProfile.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val context = LocalContext.current
    
    var showEditDialog by remember { mutableStateOf(false) }
    var showIdCard by remember { mutableStateOf(false) }
    var editValue by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { authViewModel.uploadAvatar(context, it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        authViewModel.signOut()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Profile Image
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clickable { imagePicker.launch("image/*") },
                contentAlignment = Alignment.BottomEnd
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    if (profile?.avatarUrl != null) {
                        AsyncImage(
                            model = profile?.avatarUrl,
                            contentDescription = "Profile Picture",
                            modifier = Modifier.clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = profile?.fullName?.firstOrNull()?.toString()?.uppercase() ?: "?",
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Surface(modifier = Modifier.size(32.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.padding(6.dp), tint = Color.White)
                }
            }

            if (authState is AuthState.Loading) {
                LinearProgressIndicator(modifier = Modifier.width(120.dp).padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = profile?.fullName ?: "Loading...", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = profile?.role ?: "Student",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Info Cards
            ProfileInfoCard(
                icon = if (profile?.role == "Teacher") Icons.Default.MenuBook else Icons.Default.Grade,
                label = if (profile?.role == "Teacher") "Subject Specialization" else "Current Grade",
                value = if (profile?.role == "Teacher") profile?.subject ?: "Not set" else profile?.grade ?: "Not set",
                onClick = { 
                    editValue = if (profile?.role == "Teacher") profile?.subject ?: "" else profile?.grade ?: ""
                    showEditDialog = true 
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProfileInfoCard(icon = Icons.Default.Email, label = "Email Address", value = profile?.email ?: "N/A")
            
            Spacer(modifier = Modifier.height(32.dp))

            // Digital ID Button
            Button(
                onClick = { showIdCard = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Icon(Icons.Default.Badge, contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text("View Digital ID Card", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = { /* Edit general info */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Edit Profile Information")
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showIdCard) {
        DigitalIdDialog(profile) { showIdCard = false }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Details") },
            text = {
                OutlinedTextField(value = editValue, onValueChange = { editValue = it }, label = { Text("Value") }, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = {
                    if (profile?.role == "Teacher") authViewModel.updateProfileDetails(null, editValue)
                    else authViewModel.updateProfileDetails(editValue, null)
                    showEditDialog = false
                }) { Text("Save") }
            }
        )
    }
}

@Composable
fun DigitalIdDialog(profile: com.kyalo.schoolmanagamentapp.model.UserProfile?, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)).clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.width(320.dp).height(500.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // ID Header
                    Box(
                        modifier = Modifier.fillMaxWidth().height(100.dp).background(
                            Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))
                        ).padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("ACADEMIA", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                Text("Official Identification", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // User Image
                        Surface(modifier = Modifier.size(140.dp), shape = CircleShape, border = BoxDefaults.idBorder(), color = Color.LightGray) {
                            AsyncImage(
                                model = profile?.avatarUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = profile?.fullName ?: "N/A", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(text = profile?.role?.uppercase() ?: "STUDENT", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            IdInfoField("ID NO", profile?.id?.take(8)?.uppercase() ?: "AC-001")
                            IdInfoField("EXPIRES", "12/2025")
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // QR Code Placeholder
                        Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color.DarkGray)
                        Text("VERIFIED MEMBER", fontSize = 10.sp, fontWeight = FontWeight.Light, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun IdInfoField(label: String, value: String) {
    Column {
        Text(label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

object BoxDefaults {
    @Composable
    fun idBorder() = androidx.compose.foundation.BorderStroke(4.dp, MaterialTheme.colorScheme.surface)
}

@Composable
fun ProfileInfoCard(icon: ImageVector, label: String, value: String, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
            if (onClick != null) Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}
