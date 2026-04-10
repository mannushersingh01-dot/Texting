package com.example.texting.network


data class FcmRequest(
    val to: String,
    val data: NotificationData
)

data class NotificationData(
    val title: String,
    val body: String
)