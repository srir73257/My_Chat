package com.example.OrangeChat.ui.home

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.OrangeChat.ui.theme.AuthViewModel
import com.example.OrangeChat.ui.theme.ChatEntity
import com.example.OrangeChat.ui.theme.Routes
import com.example.OrangeChat.ui.theme.myorangeprimary
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    nav: NavController,
    vm: AuthViewModel,
    chats: List<ChatEntity>,
    onOpenChat: (ChatEntity) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val db = FirebaseFirestore.getInstance()
    val myUid = vm.currentUid ?: FirebaseAuth.getInstance().uid

    var username by remember { mutableStateOf("Loading...") }
    var phone by remember { mutableStateOf("No phone") }

    LaunchedEffect(myUid) {
        if (myUid == null) return@LaunchedEffect
        db.collection("users").document(myUid)
            .addSnapshotListener { snap, _ ->
                if (snap != null && snap.exists()) {
                    // Matches your screenshot keys exactly
                    username = snap.getString("username") ?: "Unknown User"

                    // Matches the field you are about to add
                    val dbPhone = snap.getString("phone")
                        ?: snap.getString("phoneNumber")
                        ?: snap.getString("mobile")

                    phone = dbPhone ?: "No phone"

                    val isOnline = snap.getBoolean("online") ?: false
                }
            }
    }

    fun openSelfChat() {
        val uid = myUid ?: return
        val chatId = "${uid}_${uid}"
        val encodedTitle = Uri.encode("Saved Messages")
        nav.navigate("chat/$chatId/$uid/$encodedTitle")
    }

    ModalNavigationDrawer(

        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.75f),
                drawerContainerColor = Color(0xFFFCF0F0)
            ) {
                Column() {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.3f)
                            .background(Color(0xFFFCF0F0)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        HorizontalDivider(color = Color(0xFFFCF0F0), thickness = 3.dp)
                        Spacer(Modifier.height(35.dp))
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(myorangeprimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                null,
                                modifier = Modifier.size(40.dp),
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            username,
                            color = myorangeprimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            phone,
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 16.sp,
                        )
                        Spacer(Modifier.height(40.dp))
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(

                                        Color(0xFFFCF0F0),
                                        Color.White
                                    )
                                )
                            )
                            .fillMaxWidth()
                            .fillMaxHeight(0.1f)
                    )
                }
                Column(modifier = Modifier.background(Color.White).weight(1f)) {
                    DrawerItem("🔑 Change Password") {
                        scope.launch { drawerState.close() }
                        nav.navigate("change_password")
                    }
                    DrawerItem("🚪 Logout") {
                        FirebaseAuth.getInstance().signOut()
                        vm.clearSession()
                        nav.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

            }


        }

    ) {
        Scaffold(

            topBar = {
                TopAppBar(
                    title = {

                        Text(
                            "  ORANGE CHAT",
                            color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 23.sp
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = myorangeprimary),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                Icons.Default.Menu,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { nav.navigate("search") }) {
                            Icon(Icons.Default.Search, null, tint = Color.White,
                                modifier = Modifier.size(24.dp))
                        }
                    }
                )
            },   containerColor =Color(0xFFFFF9F9),
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openSelfChat() }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(myorangeprimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                "Saved Messages",
                                color = myorangeprimary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                "Messages sent to yourself",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    HorizontalDivider(color = Color(0xFFD76144))
                }

                items(chats) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(chat) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile Avatar
                        Box(
                            modifier = Modifier
                                .size(55.dp)
                                .clip(CircleShape)
                                .background(myorangeprimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.otherUsername.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Spacer(Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {

                            Text(
                                text = chat.otherUsername,
                                color = myorangeprimary,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1
                            )

                            Spacer(Modifier.height(1.dp))


                            val isLastMessageMine = chat.lastMessageSenderId == myUid

                            if (isLastMessageMine) {

                                val statusLabel = when (chat.lastMessageStatus) {
                                    "SEEN" -> "Seen: ${formatRelativeTime(chat.lastMessageSeenTime)}"
                                    else -> "Sent: ${formatRelativeTime(chat.lastMessageTime)}"
                                }

                                Text(
                                    text = statusLabel,
                                    color = if (chat.lastMessageStatus == "SEEN") Color.Gray else myorangeprimary,
                                    style = MaterialTheme.typography.bodyMedium, // Slightly larger for readability
                                    fontWeight = FontWeight.Normal
                                )
                            } else {
                                Text(
                                    text = chat.lastMessage,
                                    color = if (chat.unreadCount > 0) Color.Gray else Color.Gray,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }


                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatRelativeTime(chat.lastMessageTime),
                                color = if (chat.unreadCount > 0) myorangeprimary else Color.Gray,
                                fontSize = 11.sp
                            )

                            Spacer(Modifier.height(6.dp))


                            if (chat.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(myorangeprimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chat.unreadCount.toString(),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 3.dp, horizontal = 0.dp ),
                        color = Color(0xFFD76144)
                    )
                }
            }
        }
    }
}

fun formatRelativeTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        else -> android.text.format.DateFormat.format("MMM d", timestamp).toString()
    }
}

@Composable
private fun DrawerItem(title: String, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center) {
        Text(
            text = " $title",
            color = Color.DarkGray, fontSize = 18.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(14.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = Color(0xFFFCDDDD), thickness = 2.dp)


    }


}
