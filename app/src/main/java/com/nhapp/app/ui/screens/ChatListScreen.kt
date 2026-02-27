package com.nhapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nhapp.app.ui.theme.LocalThemeState
import com.nhapp.app.ui.viewmodel.ChatListViewModel
import org.koin.androidx.compose.koinViewModel

private const val DEMO_CHAT_ID = "00000000-1111-2222-3333-444444444444"

data class DemoChat(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val initial: String,
    val color: Color,
    val unread: Int = 0
)

private val demoChats = listOf(
    DemoChat(DEMO_CHAT_ID, "NHAPP Support", "Tap to start chatting!", "now", "N", Color(0xFF008069), 1),
    DemoChat("demo-general", "General Chat", "Welcome to NHAPP \uD83C\uDF89", "today", "G", Color(0xFF6C63FF)),
    DemoChat("demo-team", "Team Updates", "Sprint review at 3 PM", "11:30", "T", Color(0xFFE91E63)),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(navController: NavController, viewModel: ChatListViewModel = koinViewModel()) {
    val themeState = LocalThemeState.current
    val isDark = themeState.isDarkMode

    val tealColor = Color(0xFF008069)
    val headerBg = if (isDark) Color(0xFF1F2C34) else tealColor
    val containerBg = if (isDark) Color(0xFF111B21) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF111B21)
    val textSecondary = if (isDark) Color(0xFF8696A0) else Color(0xFF667781)
    val dividerColor = if (isDark) Color(0xFF233138) else Color(0xFFE9EDEF)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("NHAPP", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = headerBg),
                actions = {
                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Search", tint = Color.White)
                    }
                    IconButton(onClick = { themeState.toggle() }) {
                        Text(
                            if (isDark) "☀" else "🌙",
                            fontSize = 18.sp
                        )
                    }
                    IconButton(onClick = { navController.navigate("profile") }) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.White)
                    }
                    IconButton(onClick = {
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        containerColor = containerBg
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(demoChats) { chat ->
                ChatListItem(chat, textPrimary, textSecondary) {
                    navController.navigate("chat/${chat.id}")
                }
                Divider(modifier = Modifier.padding(start = 76.dp), color = dividerColor, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
fun ChatListItem(chat: DemoChat, textPrimary: Color, textSecondary: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape).background(chat.color),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.initial, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(chat.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = textPrimary)
                Text(chat.time, fontSize = 12.sp, color = if (chat.unread > 0) Color(0xFF008069) else textSecondary)
            }
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(chat.lastMessage, fontSize = 14.sp, color = textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (chat.unread > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(Color(0xFF008069)), contentAlignment = Alignment.Center) {
                        Text("${chat.unread}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
