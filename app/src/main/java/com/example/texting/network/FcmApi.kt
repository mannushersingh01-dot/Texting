package com.example.texting.network


import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface FcmApi {

    @Headers(
        "Authorization: key=245026669965",
        "Content-Type: application/json"
    )
    @POST("fcm/send")
    fun sendNotification(
        @Body request: FcmRequest
    ): Call<FcmResponse>
}