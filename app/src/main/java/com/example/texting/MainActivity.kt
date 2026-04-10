package com.example.texting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.texting.ui.theme.TextingTheme
import com.example.texting.uistr.ChatScreen
import com.example.texting.viewmodel.ChatViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)


            FirebaseMessaging.getInstance().token
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        println("FCM FAILED")
                        return@addOnCompleteListener
                    }

                    val token = task.result
                    println("FCM TOKEN: $token")
                }


        setContent {
            TextingTheme {

            var currentUser by remember { mutableStateOf("") }
            var otherUser by remember { mutableStateOf("") }
            var startChat by remember { mutableStateOf(false) } // ✅ NEW

            if (!startChat) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF075E54), Color(0xFF128C7E))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Text(
                            text = "Start Chat",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )

                        TextField(
                            value = currentUser,
                            onValueChange = { currentUser = it },
                            placeholder = { Text("Your ID (user1)") },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = otherUser,
                            onValueChange = { otherUser = it },
                            placeholder = { Text("Friend ID (user2)") },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (currentUser.isNotEmpty() && otherUser.isNotEmpty()) {
                                    startChat = true // ✅ START CHAT
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Start Chat")
                        }
                    }
                }

            } else {

                val vm: ChatViewModel = viewModel()

                ChatScreen(
                    viewModel = vm,
                    currentUser = currentUser,
                    otherUser = otherUser
                )
            }
        }
    }
}}

