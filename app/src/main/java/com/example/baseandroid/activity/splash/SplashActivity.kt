package com.example.baseandroid.activity.splash

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.baseandroid.activity.BaseActivity
import com.example.baseandroid.config.Constants
import com.example.baseandroid.config.Constants.Preferences.CALL_DEEPLINK_DEVICE_ID
import com.example.baseandroid.config.Constants.ScreenName.SCREEN_REGISTER_ACCOUNT
import com.example.baseandroid.databinding.CaActivitySplashBinding
import com.example.baseandroid.extensions.base64ToString
import com.example.baseandroid.extensions.fadeOut
import com.example.baseandroid.extensions.setStatusBarHomeTransparentHideNavi
import com.example.baseandroid.model.dto.ExtendCtsDto
import com.example.baseandroid.navigation.openLoginScreen
import com.example.baseandroid.navigation.openMainScreen
import com.example.baseandroid.navigation.openMainScreenFromData
import com.example.baseandroid.navigation.openScreenOrLogout
import com.example.baseandroid.navigation.openScreenWithLogin
import com.example.baseandroid.utils.APPLINK_VNEID_AGENCY
import com.example.baseandroid.utils.APPLINK_VNEID_IDNO
import com.example.baseandroid.utils.APPLINK_VNEID_MAIN_CODE
import com.example.baseandroid.utils.APPLINK_VNEID_PATH
import com.example.baseandroid.utils.APPLINK_VNEID_VAS_CODE
import com.example.baseandroid.utils.COMPLETE_ORDER_REGISTER_NEW
import com.example.baseandroid.utils.HOST_APPLINK
import com.example.baseandroid.utils.NAME
import com.example.baseandroid.utils.OPEN_SCREEN
import com.example.baseandroid.utils.PARAM
import com.example.baseandroid.utils.PreferencesUtils
import com.example.baseandroid.utils.REQUEST_SIGN
import com.example.baseandroid.utils.SECRET_KEY
import com.example.baseandroid.utils.VIE_EXTEND
import com.example.baseandroid.viewmodel.GlobalValue
import com.example.baseandroid.viewmodel.LoginViewModel
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException


class SplashActivity : BaseActivity<CaActivitySplashBinding, LoginViewModel>() {

    companion object {
        const val DATA_KEY_ACTION = "data key action"
        const val OPEN_SCREEN_NAME = "OPEN_SCREEN_NAME"
        const val CHOOSE_MAIN_PRODUCT = "CHOOSE_MAIN_PRODUCT"
        const val CHOOSE_VAS = "CHOOSE_VAS"
        const val EKYC = "EKYC"
        const val KEY_TRANSACTION_ID_APPLINK_VNEID = "/VT"

        fun start(
            context: Context,
            isCleanTop: Boolean = false,
            keyAction: String? = null,
            openScreenName: String = "",
        ) {
            val intent = Intent(context, SplashActivity::class.java)
            if (isCleanTop) {
                intent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_NEW_TASK
            }
            keyAction?.let {
                intent.putExtra(DATA_KEY_ACTION, keyAction)
            }
            intent.putExtra(OPEN_SCREEN_NAME, openScreenName)
            context.startActivity(intent)
        }
    }

    private var openScreenName: String = ""
    private var secretKey: String = ""
    private var deepLinkScreenName: String = ""


    override fun initView() {
        if (GlobalValue.userData.hasValidateCloudCA) {
            cleanDataLogin()
        }
        setStatusBarHomeTransparentHideNavi()
        loadBgSplash()
    }

    private fun simulateDeepLink(deepLink: String) {
        val uri = Uri.parse(deepLink) // Parse chuỗi link thành Uri
        val path = uri.path // Lấy phần path của link

        deepLinkScreenName = when (path) {
            OPEN_SCREEN -> uri.getQueryParameter(NAME) ?: "" // Lấy giá trị "name" từ query
            else -> ""
        }

        secretKey = when (path) {
            COMPLETE_ORDER_REGISTER_NEW -> uri.getQueryParameter(SECRET_KEY)
                ?: "" // Lấy giá trị "secretKey"
            else -> ""
        }

        if (secretKey.isNotEmpty()) {
//            openSelectRegisterVas(secretKey = secretKey)
            this.finish()
        }

        when (deepLinkScreenName) {
            VIE_EXTEND -> {
                val param = uri?.getQueryParameter(PARAM) ?: ""
                runCatching {
                    val dto = Gson().fromJson(param.base64ToString(), ExtendCtsDto::class.java)
                    openScreenOrLogout(dto.username) {
                        openMainScreenFromData(uri)
                        finish()
                    }
                }.onFailure {
                    handlerIntentData(uri)
                }
            }

            REQUEST_SIGN -> {
                openScreenWithLogin(uri) {
                    openMainScreenFromData(uri)
                    finish()
                }
            }
        }

    }

    private fun extractAppDeeplink(html: String): String? {
        val keyword = "var appDeeplink = \""
        return if (html.contains(keyword)) {
            val startIndex = html.substringAfter(keyword)
            startIndex.substringBefore("\";")
        } else {
            null
        }
    }


    private fun fetchHtmlFromUrl(url: String, callback: (String?) -> Unit) {
        val client = OkHttpClient()

        // Dùng coroutine để xử lý trên background thread
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val htmlResponse = response.body?.string() // HTML response
                    withContext(Dispatchers.Main) {
                        callback(htmlResponse) // Trả về HTML trong main thread để xử lý UI
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        callback(null) // Xử lý lỗi
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    callback(null) // Xử lý lỗi
                }
            }
        }
    }


    private fun loadBgSplash() {
        val bgSplash = PreferencesUtils.getString(Constants.Preferences.BG_SPLASH)

        Glide.with(this)
            .load(bgSplash)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>?,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable?,
                    model: Any?,
                    target: Target<Drawable>?,
                    dataSource: DataSource?,
                    isFirstResource: Boolean
                ): Boolean {
                    binding.ivLogo.fadeOut()
                    return false
                }
            })
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(binding.bgSplash)
    }

    override fun initData() {
//        viewModel.getAllConfig {
//            viewModel.getDataOnBoarding {
//        handlerFlowApp()
//            }
//        }

        openMainScreen()
    }

    override fun initViewModel() {
        super.initViewModel()
        viewModel.checkDeepLink.observe(this) { value ->
            if (value.first && value.second != null) {
                globalViewModel.checkDeepLinkByDeviceId = value.second
                openLoginScreen(data = intent.data, openNextScreenName = SCREEN_REGISTER_ACCOUNT)
                finish()
            } else handlerIntentData()

        }
    }


    private fun handlerFlowApp() {
//        if (DeviceUtils.isDeviceRooted() || DeviceUtils.isAppRunningInEmulator()) {
//            showDialogNotify(
//                title = R.string.ca_notification,
//                message = getString(R.string.ca_app_not_support_device_root),
//                positiveText = R.string.ca_close,
//                dismissListener = {
//                    finishAffinity()
//                }
//            )
//            return
//        }
//        FirebaseMessaging.getInstance().token.addOnSuccessListener {
//            PreferencesUtils.putString(Constants.Preferences.FIREBASE_TOKEN, it)
//        }
        val host = intent.data?.host // "remotesigning.viettel.vn"
        val path = intent.data?.path // "/mysignws/vneid/regAgency"
        if (path == APPLINK_VNEID_PATH) {
            checkDeepLinkVneid()
        } else if (Intent.ACTION_VIEW == intent.action && host?.contains(HOST_APPLINK) == true) {
            checkOldAppLink()
        } else if (Intent.ACTION_VIEW == intent.action && host?.contains("mysignws") == true) {
            checkOldAppLink2()
        } else {
            checkOldAppLink2()
        }
    }

    private fun checkOldAppLink() {
        intent?.data?.let { uri ->
            val fullUrl = uri.toString() // Lấy nguyên vẹn link
            if (fullUrl.contains(HOST_APPLINK)) {
                fetchHtmlFromUrl(fullUrl) {
                    val appLink = extractAppDeeplink(it ?: "")
                    Log.d("DuongVV", "appLink $appLink")
                    if (appLink != null) {
                        simulateDeepLink(appLink)
                    }
                }
            }
        }
    }

    private fun checkOldAppLink2() {
        intent?.let {
            openScreenName = it.getStringExtra(OPEN_SCREEN_NAME) ?: ""

            val path = it.data?.path
            if (path != null) {
                secretKey = when (path) {
                    COMPLETE_ORDER_REGISTER_NEW -> it.data?.getQueryParameter(SECRET_KEY) ?: ""
                    else -> ""
                }

                deepLinkScreenName = when (path) {
                    OPEN_SCREEN -> it.data?.getQueryParameter(NAME) ?: ""
                    else -> ""
                }
            }
            handlerIntentData()
        }
    }

    private fun checkDeepLinkVneid() {
        val data: Uri? = intent.data
        Log.d("DuongVV", "checkDeepLinkVneid data $data")
        data?.let {
            // Lấy thông tin từ URL
            val agency = it.getQueryParameter(APPLINK_VNEID_AGENCY) // "MS_YENBAIS"
            val idNo = it.getQueryParameter(APPLINK_VNEID_IDNO) // "CCCD"
            val mainCode = it.getQueryParameter(APPLINK_VNEID_MAIN_CODE) // "MS_CN_APP"
            val listVasCode = it.getQueryParameters(APPLINK_VNEID_VAS_CODE) // "CN_VAS_HCC_12M"
            val listVasCodeNew = mutableListOf<String>()
            var transactionId = "111"
            listVasCode.forEach { vasCodeItem ->
                if (vasCodeItem.contains(KEY_TRANSACTION_ID_APPLINK_VNEID)) {
                    val extractedValue = vasCodeItem.substringAfterLast("/")
                    if (extractedValue.isNotEmpty()) {
                        transactionId = extractedValue
                    }
                    listVasCodeNew.add(
                        vasCodeItem.substringBefore(
                            KEY_TRANSACTION_ID_APPLINK_VNEID
                        )
                    )
                } else {
                    listVasCodeNew.add(vasCodeItem)
                }
            }
        }
    }

    private fun handlerIntentData(uri: Uri? = null) {
        if (TextUtils.isEmpty(GlobalValue.userData.accessTokenMySign)) {
            val data = uri ?: intent.data
            openLoginScreen(data = data, openNextScreenName = openScreenName)
        } else {
            openMainScreen()
        }
        finish()
    }

    override fun initListener() {
        /** initListener */
    }

    override fun getViewBinding(): CaActivitySplashBinding {
        return CaActivitySplashBinding.inflate(LayoutInflater.from(this))
    }

    override fun getViewModelClass(): Class<LoginViewModel> {
        return LoginViewModel::class.java
    }


}