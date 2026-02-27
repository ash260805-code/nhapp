package com.nhapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nhapp.app.ui.theme.LocalThemeState

data class SearchUser(
    val id: String,
    val name: String,
    val email: String,
    val initial: String,
    val color: Color
)

private val allUsers = listOf(
    SearchUser("u1", "Alice Johnson", "alice@example.com", "A", Color(0xFF6C63FF)),
    SearchUser("u2", "Bob Smith", "bob@example.com", "B", Color(0xFFE91E63)),
    SearchUser("u3", "Charlie Brown", "charlie@example.com", "C", Color(0xFFFF9800)),
    SearchUser("u4", "Diana Prince", "diana@example.com", "D", Color(0xFF4CAF50)),
    SearchUser("u5", "Eve Williams", "eve@example.com", "E", Color(0xFF9C27B0)),
    SearchUser("u6", "Frank Miller", "frank@example.com", "F", Color(0xFF00BCD4)),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {
    val themeState = LocalThemeState.current
    val isDark = themeState.isDarkMode
    var query by remember { mutableStateOf("") }

    val headerBg = if (isDark) Color(0xFF1F2C34) else Color(0xFF008069)
    val containerBg = if (isDark) Color(0xFF111B21) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF111B21)
    val textSecondary = if (isDark) Color(0xFF8696A0) else Color(0xFF667781)
    val searchBg = if (isDark) Color(0xFF233138) else Color(0xFFF0F2F5)

    val filtered = allUsers.filter {
        it.name.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Users", color = Color.White, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = headerBg)
            )
        },
        containerColor = containerBg
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Search bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search by name or email") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = textSecondary) },
                shape = MaterialTheme.shapes.large,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = searchBg,
                    unfocusedContainerColor = searchBg,
                    focusedBorderColor = Color(0xFF008069),
                    unfocusedBorderColor = Color.Transparent
                )
            )

            LazyColumn {
                items(filtered) { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // Start a new chat with this user
                                navController.navigate("chat/chat-${user.id}")
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(user.color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(user.initial, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(user.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = textPrimary)
                            Text(user.email, fontSize = 13.sp, color = textSecondary)
                        }
                    }
                    Divider(modifier = Modifier.padding(start = 76.dp), color = if (isDark) Color(0xFF233138) else Color(0xFFE9EDEF), thickness = 0.5.dp)
                }
            }
        }
    }
}
