package com.example.baseandroid.activity.login

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.baseandroid.BuildConfig
import com.example.baseandroid.R
import com.example.baseandroid.activity.BaseActivity
import com.example.baseandroid.activity.main.MainActivity
import com.example.baseandroid.activity.splash.SplashActivity
import com.example.baseandroid.config.Constants
import com.example.baseandroid.config.LanguageSetting
import com.example.baseandroid.databinding.CaActivityLoginBinding
import com.example.baseandroid.dialog.showDialogNotify
import com.example.baseandroid.extensions.ifNotNullOrEmpty
import com.example.baseandroid.extensions.loadImage
import com.example.baseandroid.extensions.setSafeOnClickListener
import com.example.baseandroid.extensions.setStatusBarHomeTransparent
import com.example.baseandroid.model.reponse.BaseResponse
import com.example.baseandroid.model.reponse.LoginResponse
import com.example.baseandroid.navigation.openMainScreen
import com.example.baseandroid.navigation.openScreenByName
import com.example.baseandroid.navigation.openScreenNotLogin
import com.example.baseandroid.utils.NAME
import com.example.baseandroid.utils.PreferencesUtils
import com.example.baseandroid.utils.RESTORE_FAIL
import com.example.baseandroid.utils.RESTORE_USER_NOTFOUND
import com.example.baseandroid.viewmodel.GlobalValue
import com.example.baseandroid.viewmodel.LoginViewModel


class LoginActivity : BaseActivity<CaActivityLoginBinding, LoginViewModel>(), View.OnClickListener {

    companion object {
        const val OPEN_SCREEN_DEEPLINK = "OPEN_SCREEN_DEEPLINK"
        fun start(
            context: Context,
            isCleanTop: Boolean = false,
            data: Uri?,
            openScreenName: String = "",
        ) {
            val intent = Intent(context, LoginActivity::class.java)
            intent.data = data
            val screenName = intent.data?.getQueryParameter(NAME) ?: ""
            screenName.ifNotNullOrEmpty { intent.putExtra(OPEN_SCREEN_DEEPLINK, it) }
            if (isCleanTop) {
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            intent.putExtra(SplashActivity.OPEN_SCREEN_NAME, openScreenName)
            context.startActivity(intent)
        }
    }

    private var fingerKey: String = ""
    private var authChanged = 1
    private var isUpdatedBusiness = true
    private var pathFileShare: String? = null
    private val openScreenName by lazy {
        intent.getStringExtra(SplashActivity.OPEN_SCREEN_NAME) ?: ""
    }
    private val openScreenNameDeeplink by lazy { intent.getStringExtra(OPEN_SCREEN_DEEPLINK) ?: "" }
    private var popupSuggetsUsersLogged: PopupWindow? = null

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handlerIntentDeeplink(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun initView() {
        setStatusBarHomeTransparent()
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        fingerKey = PreferencesUtils.getString(Constants.Finger.FINGER_PRINT)
        cleanDataLogin()
        handlerIntentDeeplink(intent)
    }


    private fun handlerIntentDeeplink(intent: Intent?) {
        if (openScreenNotLogin(intent?.data)) {
            intent?.data = null
        }
    }

    override fun onResume() {
        super.onResume()
        binding.edtPassword.setText("")
        setupLanguageUi()
    }

    private fun setupLanguageUi() {
        val language: LanguageSetting = LanguageSetting.values().toMutableList().first {
            it.languageCode != GlobalValue.currentLanguage
        }
        binding.ivFlag.loadImage(resource = language.flag)
        binding.tvLanguageName.text = language.nameDisplay
        setupViewSaveAccount()
    }

    override fun initData() {
        globalViewModel.userLogin = null
        openScreenName.ifNotNullOrEmpty { openScreenByName(it) }
    }

    private fun setupViewSaveAccount() {
        binding.edtUsername.setHintForce(getString(R.string.ca_login_name))
        binding.edtPassword.setHintForce(getString(R.string.ca_password))
        if (!TextUtils.isEmpty(fingerKey)) {
            return
        }
        val accountSave = PreferencesUtils.getBoolean(Constants.Preferences.SHOW_SUGGEST_ACCOUNT)
        val accountLastLogin =
            PreferencesUtils.getString(Constants.Preferences.ACCOUNT_LAST_LOGIN)
        binding.cbSaveAccount.isChecked = accountSave
        if (accountSave && !TextUtils.isEmpty(accountLastLogin) && TextUtils.isEmpty(binding.edtUsername.getText())) {
            initViewUserLastLogin(accountLastLogin)
        }
        binding.edtUsername.clearFocus()
        binding.edtPassword.clearFocus()
    }


    private fun initViewUserLastLogin(userName: String?) {
        binding.ivLogo.visibility = View.GONE
        binding.lnSaveAccount.visibility = View.VISIBLE
        viewModel.getLastUserLogin {
            binding.edtUsername.setText(it?.userId ?: userName)
            binding.ivAvatar.loadImage(
                url = "${BuildConfig.BASE_SERVER_URL}${it?.avatar}",
                errorHolder = R.drawable.ca_ic_menu,
                placeholder = R.drawable.ca_ic_menu
            )
        }
    }

    override fun initListener() {
        binding.edtPassword.onActionDoneListener = {
            if (binding.btnLogin.isEnabled) {
                binding.btnLogin.callOnClick()
            }
        }
        binding.cbSaveAccount.setOnCheckedChangeListener { _, isChecked ->
            if (TextUtils.isEmpty(fingerKey)) {
                PreferencesUtils.putBoolean(
                    Constants.Preferences.SHOW_SUGGEST_ACCOUNT,
                    isChecked
                )
            }
        }
        binding.edtUsername.onTextChangeListener = {
            validateEnableBtnLogin()
        }
        binding.edtPassword.onTextChangeListener = {
            validateEnableBtnLogin()
        }
        binding.btnLogin.setSafeOnClickListener(this::onClick)
        binding.tvForgotPassword.setSafeOnClickListener(this::onClick)
        binding.ivFingerprint.setSafeOnClickListener(this::onClick)
        binding.tvChangeAccount.setSafeOnClickListener(this::onClick)
        binding.lnLanguage.setSafeOnClickListener(this::onClick)
    }

    override fun onClick(view: View?) {
        when (view?.id) {

            R.id.btn_login -> {
                viewModel.login(
                    binding.edtUsername.getText(),
                    binding.edtPassword.getText(),
                    showDialogResourceSuccess = {
                        showErrorLogin(data = it)
                    }
                ) { data ->
                    globalViewModel.userLogin = data.result
                    validateDataLogin(data)
                }
            }

            R.id.ln_language -> {
                changeLanguage()
            }
        }
    }

    private fun changeLanguage() {
        val language: LanguageSetting = LanguageSetting.values().toMutableList().first {
            it.languageCode != GlobalValue.currentLanguage
        }
        PreferencesUtils.putString(
            Constants.Preferences.KEY_LANGUAGE,
            language.languageCode
        )
        setLanguage(language.languageCode)
    }

    private fun validateDataLogin(data: BaseResponse<LoginResponse>) {
        if (data.success) {
            data.result?.let {
                authChanged = it.authChanged
                isUpdatedBusiness = it.isUpdatedBussiness
                GlobalValue.userData.apply {
                    userName = binding.edtUsername.getText()
                    invitationCode = it.invitationCode
                    accessTokenMySign = it.accessToken ?: ""
                    sessionSignDuration = it.sessionSignDuration
                    sessionSignConfig = it.sessionSignConfig
                }
                GlobalValue.showRecommendChangePw = it.isWarningChangePassword
            }
            PreferencesUtils.putString(
                Constants.Preferences.ACCOUNT_LAST_LOGIN,
                binding.edtUsername.getText()
            )
            handlerScreenOpen()
        }
    }

    private fun handlerMessageLoginError(loginResponse: LoginResponse): String? {
        if (loginResponse.lockedTimeEnd > 0) {
            val timeLock = if (loginResponse.lockedTimeEnd % 60 == 0L) {
                loginResponse.lockedTimeEnd / 60
            } else {
                loginResponse.lockedTimeEnd / 60 + 1
            }
            return getString(
                if (timeLock > 1) {
                    R.string.ca_message_login_blocks
                } else {
                    R.string.ca_message_login_block
                },
                timeLock
            )
        } else if (loginResponse.loginFailCount > 0) {
            return getString(
                if (loginResponse.loginFailCount > 1) {
                    R.string.ca_message_login_fails
                } else {
                    R.string.ca_message_login_fail
                },
                loginResponse.loginFailCount,
                loginResponse.failCount,
                loginResponse.lockedTime
            )
        }
        return null
    }


    private fun handlerScreenOpen() {
        GlobalValue.userData.hasValidateCloudCA = false
        openMainScreen()
        finish()
    }

    private fun validateEnableBtnLogin() {
        if (!TextUtils.isEmpty(binding.edtUsername.getText())
            && !TextUtils.isEmpty(binding.edtPassword.getText())
        ) {
            binding.btnLogin.stagePrimary()
        } else {
            binding.btnLogin.stageDisable()
        }
    }

    override fun getViewBinding(): CaActivityLoginBinding {
        return CaActivityLoginBinding.inflate(LayoutInflater.from(this))
    }

    override fun getViewModelClass(): Class<LoginViewModel> {
        return LoginViewModel::class.java
    }

    private fun showErrorLogin(data: BaseResponse<LoginResponse>): Boolean {
        if (data.success) return false
        val code = data.code
        return when (code) {
            RESTORE_USER_NOTFOUND -> {
                showDialogNotify(
                    icon = R.drawable.ca_ic_error,
                    message = getString(R.string.ca_account_does_not_exist_please_register),
                    positiveText = R.string.ca_register_now,
                    positiveListener = {
                        openScreenByName(Constants.ScreenName.SCREEN_REGISTER_ACCOUNT)
                    },
                )
                true
            }

            RESTORE_FAIL -> {
                showDialogNotify(
                    icon = R.drawable.ca_ic_error,
                    message = getString(R.string.ca_please_login_after_a_few_minutes),
                    positiveText = R.string.ca_close,
                    isVisibleIconClose = false
                )
                true
            }

            else -> {
                var message = data.message
                data.result?.let {
                    message = handlerMessageLoginError(it) ?: data.message
                }
                showDialogNotify(
                    title = R.string.ca_warring,
                    message = message,
                    positiveText = R.string.ca_close
                )
                true
            }
        }
    }

}