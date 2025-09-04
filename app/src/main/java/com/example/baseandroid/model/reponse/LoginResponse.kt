package com.example.baseandroid.model.reponse

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class LoginResponse(
    @SerializedName("authChanged")
    var authChanged: Int = 1,
    @SerializedName("accessToken")
    var accessToken: String? = null,
    @SerializedName("invitationCode")
    var invitationCode: String? = null,
    @SerializedName("failCount")
    var failCount: Int = 0,
    @SerializedName("failDuration")
    var failDuration: Int = 0,
    @SerializedName("lockedTime")
    var lockedTime: Int = 0,
    @SerializedName("loginFailCount")
    var loginFailCount: Int = 0,
    @SerializedName("lockedTimeEnd")
    var lockedTimeEnd: Long = 0L,
    @SerializedName("sessionSignDuration")
    var sessionSignDuration: Long = 0L,
    @SerializedName("sessionSignConfig")
    var sessionSignConfig: Float = 0f,
    @SerializedName("isUpdatedBussiness")
    var isUpdatedBussiness: Boolean = true,
    @SerializedName("isWarningChangePassword")
    var isWarningChangePassword: Boolean = false,
    @SerializedName("dayLastChangePassword")
    var dayLastChangePassword: String = "",
) : Serializable