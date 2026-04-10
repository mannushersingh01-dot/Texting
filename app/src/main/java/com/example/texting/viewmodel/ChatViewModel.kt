package com.example.texting.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.texting.model.Message
import com.example.texting.network.FcmRequest
import com.example.texting.network.FcmResponse
import com.example.texting.network.NotificationData
import com.example.texting.network.RetrofitInstance
import com.example.texting.repository.ChatRepository
import com.example.texting.utils.getChatId
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatViewModel : ViewModel() {

    private val repo = ChatRepository()

    var messages = mutableStateOf<List<Message>>(emptyList())
        private set

    fun startChat(user1: String, user2: String) {
        val chatId = getChatId(user1, user2)

        repo.listenMessages(chatId) {
            messages.value = it
        }
    }

    fun sendMessage(sender: String, receiver: String, text: String) {

        if (text.isBlank()) return  // ✅ FIXED ORDER

        val msg = Message(
            senderId = sender,
            receiverId = receiver,
            text = text
        )

        repo.sendMessage(msg)

        // ✅ Send notification AFTER saving message
        sendNotificationToUser(receiver, text)
    }

    fun sendNotificationToUser(receiverId: String, messageText: String) {

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(receiverId)
            .get()
            .addOnSuccessListener { doc ->

                val token = doc.getString("fcmToken") ?: return@addOnSuccessListener

                val request = FcmRequest(
                    to = token,
                    data = NotificationData(
                        title = "New Message",
                        body = messageText
                    )
                )

                RetrofitInstance.api.sendNotification(request)
                    .enqueue(object : Callback<FcmResponse> {

                        override fun onResponse(
                            call: Call<FcmResponse>,
                            response: Response<FcmResponse>
                        ) {
                           Log.d ("FCM_RESPONSE", response.toString())

                            Log.d("FCM", "Sent: ${response.body()}")
                        }

                        override fun onFailure(call: Call<FcmResponse>, t: Throwable) {
                            Log.d("FCM", "Error: ${t.message}")
                        }
                    })
            }
    }

    fun deleteForEveryone(message: Message, currentUser: String, otherUser: String) {
        val chatId = getChatId(currentUser, otherUser)
        repo.deleteMessageForEveryone(chatId, message.id)
    }

    fun getFCMToken(userId: String) {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            repo.saveUserToken(userId, token)
            Log.d("FCM", "Token: $token") // ✅ DEBUG
        }
    }
}