package com.example.texting.repository

import com.example.texting.model.Message
import com.example.texting.utils.getChatId
import com.google.firebase.firestore.FirebaseFirestore

class ChatRepository {

    private val db = FirebaseFirestore.getInstance()

    fun sendMessage(message: Message) {
        val chatId = getChatId(message.senderId, message.receiverId)

        val docRef = db.collection("chats")
            .document(chatId)
            .collection("messages")
            .document()

        val messageWithId = message.copy(
            id = docRef.id,
            timestamp = System.currentTimeMillis()
        )

        docRef.set(messageWithId)
    }

    fun listenMessages(chatId: String, onUpdate: (List<Message>) -> Unit) {
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->

                if (error != null) return@addSnapshotListener

                val messages = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Message::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                onUpdate(messages)
            }
    }

    fun deleteMessageForEveryone(chatId: String, messageId: String) {
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .document(messageId)
            .delete()
    }

    fun saveUserToken(userId: String, token: String) {
        db.collection("users")
            .document(userId)
            .set(
                mapOf("fcmToken" to token),
                com.google.firebase.firestore.SetOptions.merge()
            )
    }
}

