package com.example.OrangeChat.ui.chat

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.OrangeChat.ui.theme.Message
import com.example.OrangeChat.ui.theme.MessageStatus
import com.example.OrangeChat.ui.theme.myorangeprimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    nav: NavController,
    chatId: String,
    chatTitle: String,
    otherUid: String,
    messages: List<Message>,
    isTyping: Boolean,
    myUid: String,
    myUsername: String,
    isOnline: Boolean,
    lastSeen: Long?,
    onSend: (String, String) -> Unit,
    onTyping: (Boolean) -> Unit,
    onOpened: () -> Unit,
    onDelete: (String, String) -> Unit,
    onReact: (String, String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    DisposableEffect(chatId) {
        com.example.OrangeChat.ui.theme.NotificationHelper.currentActiveChatId = chatId
        onDispose {
            com.example.OrangeChat.ui.theme.NotificationHelper.currentActiveChatId = null
        }
    }

    LaunchedEffect(Unit) { onOpened() }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) onOpened()
        listState.animateScrollToItem(0)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(myorangeprimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.White)
                        }
                        Spacer(Modifier.fillMaxWidth(0.05f))

                    Column {
                        Text(chatTitle, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                isTyping -> " typing..."
                                isOnline -> " Online"
                                lastSeen != null && lastSeen > 0L -> "Last seen ${
                                    getSeenAgo(
                                        lastSeen
                                    )
                                }"

                                else -> " Offline"
                            },
                            fontWeight = if (isOnline || isTyping) FontWeight.SemiBold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOnline || isTyping) myorangeprimary else Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }}, navigationIcon = {
                    IconButton(
                        onClick = {nav.popBackStack()}
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = myorangeprimary,
                            modifier = Modifier.size(34.dp).padding(horizontal = 1.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFF4F4),
                    titleContentColor = myorangeprimary
                )
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                reverseLayout = true
            ) {
                items(messages.asReversed()) { msg ->
                    ChatBubble(
                        msg = msg,
                        isMine = msg.senderId == myUid,
                        onDelete = { onDelete(msg.messageId, myUsername) },
                        onReact = { clickedEmoji ->
                            onReact(msg.messageId, clickedEmoji)
                        }
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFF4F4),
                tonalElevation = 14.dp
            ) {
                Row(
                    Modifier
                        .padding(12.dp)
                        .navigationBarsPadding()
                        .imePadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = text,
                        onValueChange = {
                            text = it
                            onTyping(it.isNotEmpty())
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp)),
                        placeholder = { Text("Message...", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            focusedLabelColor = myorangeprimary,
                            cursorColor = myorangeprimary,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            unfocusedLabelColor = myorangeprimary,
                            unfocusedBorderColor = Color.White

                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSend(text, otherUid)
                                text = ""
                                onTyping(false)
                            }
                        },
                        shape = CircleShape,
                        containerColor = myorangeprimary,
                        contentColor = Color.White,
                        modifier = Modifier.size(54.dp)
                    ) { Icon(Icons.Default.Send, contentDescription = "Send") }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(msg: Message, isMine: Boolean, onDelete: () -> Unit, onReact: (String) -> Unit) {
    var showMenu by remember { mutableStateOf(false) }

    val bubbleColor = when {
        msg.deletedBy != null -> Color(0xFFB7BBC0)
        isMine -> Color(0xFFFFF4F4)
        else ->myorangeprimary
    }
    val alignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    val shape = if (isMine) RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    else RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { if (msg.deletedBy == null) showMenu = true })
            },
        contentAlignment = alignment
    ) {
        Column(horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
            Surface(color = bubbleColor, shape = shape, modifier = Modifier.widthIn(max = 280.dp)) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (msg.deletedBy != null) {
                        Text(
                            text = "Message deleted by ${msg.deletedBy}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic
                        )
                    } else {
                        Text(text = msg.text, color = if (isMine) myorangeprimary else Color(0xFFFFF4F4), fontSize = 17.sp)
                    }

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = DateFormat.format("hh:mm a", msg.timestamp).toString(),
                            fontSize = 12.sp,
                            color = when {
                                msg.deletedBy != null -> Color.White
                                isMine -> myorangeprimary
                                else -> Color(0xFFFFF4F4)
                            }
                        )
                        Spacer(Modifier.height(2.dp))
                        if (isMine && msg.deletedBy == null) {
                            Spacer(Modifier.width(6.dp))
                            val isSeen = msg.status == MessageStatus.SEEN
                            val statusColor = if (isSeen) myorangeprimary else Color.Gray
                            Text(
                                text = if (msg.status != MessageStatus.SENT) "✓✓" else "✓",
                                fontSize = 12.sp,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (msg.reactions.isNotEmpty() && msg.deletedBy == null) {
                Row(
                    modifier = Modifier
                        .background(Color.White, shape = RoundedCornerShape(20))
                        .padding(top = 2.dp)

                ) {
                    msg.reactions.values.distinct().forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }
        }

        DropdownMenu(
            modifier = Modifier.background(Color.White),
            expanded = showMenu,
            onDismissRequest = { showMenu = false },

            ) {
            Row(
                Modifier
                    .padding(11.dp)
                    .background(Color.White, shape = RoundedCornerShape(20))
            ) {
                listOf(
                    " ❤️ ",
                    "😂 ",
                    "😮 ",
                    "😢 ",
                    "👍 ",
                    "🔥 ",
                    "🤔 ",
                    "🙏 ",
                    "😡 ",
                    "🎉 "
                ).forEach { emoji ->

                    Text(
                        text = emoji,
                        fontSize = 19.sp,
                        modifier = Modifier
                            .clickable {
                                onReact(emoji)
                                showMenu = false
                            }
                    )
                }
            }
            HorizontalDivider(color = myorangeprimary)
            DropdownMenuItem(
                text = {
                    Text(
                        "              Delete for everyone",
                        color = Color.Red,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                },
                onClick = { onDelete(); showMenu = false }
            )
        }
    }
}

fun getSeenAgo(seenTime: Long): String {
    if (seenTime <= 0L) return ""
    val diff = System.currentTimeMillis() - seenTime
    return when {
        diff < 60_000 -> "just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        else -> DateFormat.format("MMM d", seenTime).toString()
    }
}