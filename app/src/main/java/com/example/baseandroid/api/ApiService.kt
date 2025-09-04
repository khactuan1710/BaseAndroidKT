package com.example.baseandroid.api

import com.example.baseandroid.model.reponse.BaseResponse
import com.example.baseandroid.model.reponse.CheckSignatureStatusResponse
import com.example.baseandroid.model.reponse.LoginResponse
import com.example.baseandroid.model.reponse.UserResponse
import com.example.baseandroid.model.request.ChatRequest
import com.example.baseandroid.model.request.CheckSignatureStatusRequest
import com.example.baseandroid.model.request.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("/api/agents/chat")
    suspend fun login(@Body loginRequest: LoginRequest): Response<BaseResponse<LoginResponse>>

    @POST("/api/agents/chat")
    suspend fun sendChatMessage(@Body chatRequest: ChatRequest): Response<BaseResponse<LoginResponse>>

    @POST("/api/agents/chat")
    suspend fun getSignatureStatus(@Body loginRequest: CheckSignatureStatusRequest): Response<BaseResponse<CheckSignatureStatusResponse>>

    @GET("/api/agents/chat")
    suspend fun userProfile(): Response<BaseResponse<UserResponse>>

}