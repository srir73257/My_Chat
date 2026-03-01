package com.example.OrangeChat.ui.theme

import PhoneScreen
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.OrangeChat.ui.chat.ChatScreen
import com.example.OrangeChat.ui.chat.ChatViewModel
import com.example.OrangeChat.ui.home.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

@Composable
fun AppNav(vm: AuthViewModel) {
    val myUid = vm.currentUid ?: ""
    val startDestination = when {
        vm.currentUid == null -> Routes.SPLASH
        !vm.profileChecked -> Routes.SPLASH
        vm.needsProfile -> Routes.CREATE
        else -> Routes.HOME
    }
    val nav = rememberNavController()
    LaunchedEffect(myUid) {
        if (myUid.isNotEmpty()) {
            PresenceManager.updateStatus(myUid, true)
            delay(20_000)
        }
    }
    LaunchedEffect(myUid) {
        if (myUid.isNotEmpty()) {
            vm.checkUserStatus(myUid)
        }
    }


    NavHost(
        navController = nav,
        startDestination = startDestination
    ) {
        composable(Routes.SPLASH) { SplashScreen(nav) }
        composable(Routes.LOGIN) { LoginScreen(nav, vm) }
        composable(Routes.PHONE) { PhoneScreen(nav, vm) }
        composable(Routes.CREATE) { CreateAccountScreen(nav, vm) }

        // ================= HOME =================
        composable(Routes.HOME) {
            val listVm: ChatListViewModel = viewModel()

            // ✅ SYNC FIX: Ensure the Home Screen fetches chats for the correct manual UID
            LaunchedEffect(myUid) {
                if (myUid.isNotEmpty()) {
                    listVm.listenForChats(myUid)
                }
            }

            val chats by listVm.chats.collectAsState()

            HomeScreen(
                nav = nav,
                chats = chats,
                vm = vm,
                onOpenChat = { chat ->
                    val encodedName = Uri.encode(chat.otherUsername)
                    nav.navigate("chat/${chat.chatId}/${chat.otherUserId}/$encodedName")
                }
            )
        }

        // ================= CHAT SCREEN =================
        composable(
            route = "chat/{chatId}/{otherUid}/{title}",
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("otherUid") { type = NavType.StringType },
                navArgument("title") { type = NavType.StringType }
            )
        ) { backStack ->

            val chatId = backStack.arguments?.getString("chatId") ?: ""
            val otherUid = backStack.arguments?.getString("otherUid") ?: ""
            val encodedTitle = backStack.arguments?.getString("title") ?: "User"
            val title = Uri.decode(encodedTitle)

            val chatVm: ChatViewModel = viewModel()

            // ✅ Real-time States
            val messages by chatVm.messages.collectAsState()
            val typing by chatVm.typing.collectAsState()
            val isOnline by chatVm.isOnline.collectAsState()
            val lastSeen by chatVm.lastSeen.collectAsState()

            // ✅ Fetch YOUR username for the "Deleted by..." attribution
            var myUsername by remember { mutableStateOf("User") }

            LaunchedEffect(myUid) {
                if (myUid.isNotEmpty()) {
                    FirebaseFirestore.getInstance()
                        .collection("users").document(myUid)
                        .get().addOnSuccessListener { snap ->
                            myUsername = snap.getString("username") ?: "User"
                        }
                }
            }

            LaunchedEffect(myUid, chatId) {
                if (myUid.isNotEmpty()) {
                    chatVm.listenMessages(chatId, myUid) // Pass myUid here
                    chatVm.listenTyping(chatId, otherUid)
                    chatVm.listenToPresence(otherUid)
                    chatVm.markAllSeen(chatId, myUid)     // Pass myUid here
                }
            }
            ChatScreen(
                nav = nav,
                chatId = chatId,
                chatTitle = title,
                otherUid = otherUid,
                messages = messages,
                isTyping = typing,
                myUid = myUid,
                myUsername = myUsername,
                isOnline = isOnline,
                lastSeen = lastSeen,
                onSend = { text, _ ->
                    // ✅ FIXED: Passing 4 parameters to sendMessage
                    chatVm.sendMessage(chatId, text, otherUid, myUid)
                },
                onTyping = { isTypingNow ->
                    // ✅ FIXED: Passing myUid so the other user sees you typing
                    chatVm.setTyping(chatId, isTypingNow, myUid)
                },
                onOpened = {
                    // ✅ FIXED: Passing myUid to mark messages as seen
                    chatVm.markAllSeen(chatId, myUid)
                },
                onDelete = { messageId, name ->
                    chatVm.deleteMessage(chatId, messageId, name)
                },
                onReact = { messageId, emoji ->
                    chatVm.reactToMessage(chatId, messageId, emoji, myUid)
                }
            )
        }

        composable("search") { SearchScreen(nav,vm) }
        composable("profile") { ProfileScreen(nav) }
        composable("change_password") { ChangePasswordScreen(nav,vm) }
    }
}