package com.nhapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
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
import com.nhapp.app.domain.model.Message
import com.nhapp.app.ui.theme.LocalThemeState
import com.nhapp.app.ui.viewmodel.ChatViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(navController: NavController, chatId: String, viewModel: ChatViewModel = koinViewModel()) {
    val themeState = LocalThemeState.current
    val isDark = themeState.isDarkMode

    var messageText by remember { mutableStateOf("") }
    val messages by viewModel.messages.collectAsState()
    val currentUserId = viewModel.getUserId()
    val listState = rememberLazyListState()

    val headerBg = if (isDark) Color(0xFF1F2C34) else Color(0xFF008069)
    val chatBg = if (isDark) Color(0xFF0B141A) else Color(0xFFE5DDD5)
    val bubbleMe = if (isDark) Color(0xFF005C4B) else Color(0xFFDCF8C6)
    val bubbleOther = if (isDark) Color(0xFF1F2C34) else Color.White
    val textColor = if (isDark) Color.White else Color(0xFF111B21)
    val inputBg = if (isDark) Color(0xFF1F2C34) else Color(0xFFF0F2F5)
    val inputFieldBg = if (isDark) Color(0xFF233138) else Color.White

    LaunchedEffect(chatId) { viewModel.setChatId(chatId) }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF008069)),
                            contentAlignment = Alignment.Center
                        ) { Text("N", color = Color.White, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("NHAPP Support", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text("online", color = Color(0xB3FFFFFF), fontSize = 12.sp)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = headerBg)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Messages area
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(chatBg)) {
                if (messages.isEmpty()) {
                    Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("\uD83D\uDCAC", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Say hello!", color = if (isDark) Color(0xFF8696A0) else Color(0xFF667781), fontSize = 16.sp)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(messages) { message ->
                            val isMe = message.sender_id == currentUserId
                            ChatBubble(message, isMe, bubbleMe, bubbleOther, textColor, isDark)
                        }
                    }
                }
            }

            // Input bar
            Surface(color = inputBg) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).fillMaxWidth().navigationBarsPadding().imePadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(24.dp)),
                        placeholder = { Text("Type a message") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = inputFieldBg,
                            unfocusedContainerColor = inputFieldBg,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (messageText.isNotBlank()) { viewModel.sendMessage(chatId, messageText); messageText = "" }
                        }),
                        maxLines = 4,
                        shape = RoundedCornerShape(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = { if (messageText.isNotBlank()) { viewModel.sendMessage(chatId, messageText); messageText = "" } },
                        containerColor = Color(0xFF008069),
                        contentColor = Color.White,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape
                    ) { Icon(Icons.Default.Send, contentDescription = "Send") }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: Message, isMe: Boolean, bubbleMe: Color, bubbleOther: Color, textColor: Color, isDark: Boolean) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(
                    topStart = 12.dp, topEnd = 12.dp,
                    bottomStart = if (isMe) 12.dp else 2.dp,
                    bottomEnd = if (isMe) 2.dp else 12.dp
                ))
                .background(if (isMe) bubbleMe else bubbleOther)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(min = 80.dp, max = 280.dp)
        ) {
            Text(message.content, fontSize = 15.sp, color = textColor)
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    message.created_at?.takeLast(5) ?: "",
                    fontSize = 11.sp,
                    color = if (isDark) Color(0xFF8696A0) else Color(0xFF667781)
                )
                // Read receipts
                if (isMe) {
                    Spacer(Modifier.width(4.dp))
                    val isRead = message.read_at != null
                    Text(
                        text = if (isRead) "✓✓" else "✓",
                        fontSize = 12.sp,
                        color = if (isRead) Color(0xFF53BDEB) else (if (isDark) Color(0xFF8696A0) else Color(0xFF667781))
                    )
                }
            }
        }
    }
}
