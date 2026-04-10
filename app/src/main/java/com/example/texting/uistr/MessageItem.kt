package com.example.texting.uistr

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.texting.model.Message
import com.example.texting.utils.formatTime

@Composable
fun MessageItem(
    message: Message,
    currentUser: String,
    onDelete: (Message) -> Unit
) {
    val isMe = message.senderId == currentUser
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = { showDialog = true }
            )
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .background(
                        if (isMe) Color(0xFFDCF8C6) else Color(0xFFECECEC),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp)
            ) {

                Text(
                    text = message.text,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = formatTime(message.timestamp),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Delete Message") },
            text = { Text("Choose option") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(message)
                    showDialog = false
                }) {
                    Text("Delete for everyone")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}