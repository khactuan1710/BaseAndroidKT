package com.example.baseandroid.model.request

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class LoginRequest(
    @SerializedName("userName")
    var userName: String? = null,
    @SerializedName("password")
    var password: String? = null,
    @SerializedName("deviceId")
    var deviceId: String? = null,
    @SerializedName("signedData")
    var signedData: String? = null,
    @SerializedName("platform")
    var platform: String? = "android",
    @SerializedName("deviceName")
    var deviceName: String = android.os.Build.MODEL,
    @SerializedName("tokenFcm")
    var tokenFcm: String? = null
)
