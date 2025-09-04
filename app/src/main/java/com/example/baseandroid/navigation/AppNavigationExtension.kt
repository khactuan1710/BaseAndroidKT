package com.example.baseandroid.navigation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.text.TextUtils
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import com.example.baseandroid.activity.BaseActivity
import com.example.baseandroid.activity.login.LoginActivity
import com.example.baseandroid.activity.main.MainActivity
import com.example.baseandroid.activity.splash.SplashActivity
import com.example.baseandroid.extensions.launchActivity
import com.example.baseandroid.viewmodel.GlobalValue

fun isSignedIn(
    onSuccess: () -> Unit = {},
    onFail: () -> Unit = {},
) {
    if (GlobalValue.userData.accessTokenMySign.isNotEmpty()) onSuccess.invoke()
    else onFail.invoke()
}

/**
 * Open screen splash
 *
 * @param keyAction: key from deeplink/notification
 * @param isCleanTop: clear all screen current
 * */
fun BaseActivity<*, *>.openSplashScreen(
    isCleanTop: Boolean = false,
    keyAction: String? = null,
    openScreenName: String = "",
) {
    SplashActivity.start(this, isCleanTop, keyAction, openScreenName)
}


/**
 * Open screen login
 *
 * @param isCleanTop: clear all screen current
 * */
fun BaseActivity<*, *>.openLoginScreen(
    isCleanTop: Boolean = false,
    data: Uri? = null,
    openNextScreenName: String = "",
) {
    LoginActivity.start(this, isCleanTop, data, openNextScreenName)
}


/**
 * Open screen forgot password
 * */
fun BaseActivity<*, *>.openForgotPasswordScreen() {
//    launchActivity<ForgotPasswordActivity> { }
}

/**
 * Open screen home
 * */
fun BaseActivity<*, *>.openMainScreen() {
    MainActivity.start(this, intent?.data)
}
fun BaseActivity<*, *>.openMainScreenFromData(uri: Uri) {
    MainActivity.start(this, uri)
}


fun BaseActivity<*, *>.openScreenOrLogout(userName: String, openScreen: () -> Unit = {}) {
    isSignedIn(
        onSuccess = {
            if (globalViewModel.userInformation.value?.userId == userName) {
                openScreen.invoke()
            } else {
                GlobalValue.userData.accessTokenMySign = ""
                openLoginScreen(true)
            }
        },
        onFail = {
            openLoginScreen(true)
        }
    )
}

fun BaseActivity<*, *>.openScreenWithLogin( data: Uri? = null, openScreen: () -> Unit = {}) {
    isSignedIn(
        onSuccess = {
            openScreen.invoke()
        },
        onFail = {
            openLoginScreen(true, data =  data)
        }
    )
}