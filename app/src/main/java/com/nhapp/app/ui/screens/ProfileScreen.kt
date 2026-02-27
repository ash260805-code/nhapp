package com.nhapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nhapp.app.ui.viewmodel.ProfileViewModel
import org.koin.androidx.compose.koinViewModel

private val WA_TEAL = Color(0xFF008069)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: ProfileViewModel = koinViewModel()) {
    val user by viewModel.user.collectAsState()
    var name by remember { mutableStateOf("") }
    var showSaved by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        user?.let { name = it.name }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = Color.White, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WA_TEAL)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // Avatar
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(WA_TEAL),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (name.firstOrNull() ?: 'U').uppercase(),
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = user?.id ?: "Demo User",
                fontSize = 12.sp,
                color = Color(0xFF667781)
            )

            Spacer(Modifier.height(32.dp))

            // Name field
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; showSaved = false },
                label = { Text("Display Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                singleLine = true
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.updateProfile(name)
                    showSaved = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WA_TEAL),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Save Profile", fontWeight = FontWeight.SemiBold)
            }

            if (showSaved) {
                Spacer(Modifier.height(12.dp))
                Text("✅ Profile saved!", color = WA_TEAL, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.weight(1f))

            // App info
            Text("NHAPP v1.0", fontSize = 12.sp, color = Color(0xFF667781))
            Text("Built with ❤️ using Supabase", fontSize = 12.sp, color = Color(0xFF667781))
        }
    }
}
