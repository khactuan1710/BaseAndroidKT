package com.example.baseandroid.activity.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.TextUtils
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.example.baseandroid.BuildConfig
import com.example.baseandroid.R
import com.example.baseandroid.activity.BaseActivity
import com.example.baseandroid.config.Constants
import com.example.baseandroid.databinding.CaLayoutCustomNavBinding
import com.example.baseandroid.dialog.requestLogout
import com.example.baseandroid.extensions.loadImage
import com.example.baseandroid.extensions.safeParseInt
import com.example.baseandroid.extensions.setSafeOnClickListener
import com.example.baseandroid.model.reponse.UserResponse
import com.example.baseandroid.navigation.openScreenByName
import com.example.baseandroid.viewmodel.GlobalValue
import com.example.baseandroid.viewmodel.MainViewModel

class LayoutNavigationView(context: Context, attrs: AttributeSet) :
    ConstraintLayout(context, attrs), View.OnClickListener {

    private lateinit var binding: CaLayoutCustomNavBinding
    var closeDrawerListener: ((Long) -> Unit)? = null
    private val baseActivity: BaseActivity<*, *>
        private get() = context as BaseActivity<*, *>

    private val viewModel: MainViewModel by lazy {
        ViewModelProvider(context as ViewModelStoreOwner)[MainViewModel::class.java]
    }

    init {
        initView()
        intListener()
    }

    private fun initView() {
        binding = CaLayoutCustomNavBinding.inflate(LayoutInflater.from(context), this, true)
        binding.tvVersion.text =
            context.getString(R.string.ca_version_app, BuildConfig.VERSION_NAME)
        viewModel.getUserProfile {
            baseActivity.globalViewModel.userInformation.postValue(it)
        }
        if (GlobalValue.appConfigData?.onOffHubWebView?.onOff?.safeParseInt(1) == 1) {
            binding.customQuestion.visibility = View.VISIBLE
            binding.customGuide.visibility = View.VISIBLE
        } else {
            binding.customQuestion.visibility = View.GONE
            binding.customGuide.visibility = View.GONE
        }
    }

    private fun setUserData(userData: UserResponse) {
        if (!TextUtils.isEmpty(userData.phone)) {
            binding.tvEmail.text = userData.phone
        }
        if (!TextUtils.isEmpty(userData.name)) {
            binding.tvName.text = userData.name
        }
        binding.ivAvatar.loadImage(
            url = "${BuildConfig.BASE_SERVER_URL}${userData.avatar}",
            errorHolder = R.drawable.ca_ic_menu,
            placeholder = R.drawable.ca_ic_menu
        )
    }

    private fun intListener() {
        baseActivity.globalViewModel.userInformation.observe(baseActivity) {
            it?.let {
                setUserData(it)
            }
        }
        binding.customUserProfile.setSafeOnClickListener(this::onClick)
        binding.customSetting.setSafeOnClickListener(this::onClick)
        binding.customLogout.setSafeOnClickListener(this::onClick)
        binding.customReferral.setSafeOnClickListener(this::onClick)
        binding.customContactSupport.setSafeOnClickListener(this::onClick)
        binding.customSearchOrder.setSafeOnClickListener(this::onClick)
        binding.customSystemLockup.setSafeOnClickListener(this::onClick)
        binding.customInviteFriends.setSafeOnClickListener(this::onClick)
        binding.customReport.setSafeOnClickListener(this::onClick)
        binding.customQuestion.setSafeOnClickListener(this::onClick)
        binding.customGuide.setSafeOnClickListener(this::onClick)
    }

    override fun onClick(v: View?) {
        closeDrawerListener?.invoke(300)
        when (v?.id) {
            R.id.custom_report -> {
                baseActivity.openScreenByName(Constants.ScreenName.REPORT)
            }

            R.id.custom_search_order -> {
                baseActivity.openScreenByName(Constants.ScreenName.SEARCH_ORDER)
            }

            R.id.custom_contact_support -> {
                val phoneIntent = Intent(
                    Intent.ACTION_DIAL, Uri.fromParts(
                        "tel", "18008000", null
                    )
                )
                context.startActivity(phoneIntent)
            }

            R.id.custom_setting -> {
                baseActivity.openScreenByName(Constants.ScreenName.SETTING)
            }

            R.id.custom_user_profile -> {
                baseActivity.openScreenByName(Constants.ScreenName.ACCOUNT_INFO)
            }

            R.id.custom_logout -> {
                baseActivity.requestLogout()
            }

            R.id.custom_referral -> {
//                if (TextUtils.isEmpty(GlobalValue.userData.invitationCode)) {
//                    viewModel.searchInvitation {
//                        handlerReferralCode(it.invitationCode)
//                    }
//                } else {
//                    handlerReferralCode(GlobalValue.userData.invitationCode)
//                }
            }

            R.id.custom_system_lockup -> {
                baseActivity.openScreenByName(Constants.ScreenName.SYSTEM_LOCKUP)
            }

            R.id.custom_invite_friends -> {
                baseActivity.openScreenByName(Constants.ScreenName.INVITE_FRIEND)
            }

            R.id.custom_question -> {
//                viewModel.getLinkHubWebView {
//                    baseActivity.openWebView(
//                        title = baseActivity.getString(R.string.ca_question),
//                        urlWeb = it.hubFAQ ?: ""
//                    )
//                }
            }

            R.id.custom_guide -> {
//                viewModel.getLinkHubWebView {
//                    baseActivity.openWebView(
//                        title = baseActivity.getString(R.string.ca_guide),
//                        urlWeb = it.hubHowToUse ?: ""
//                    )
//                }
            }
        }
    }


    fun updatePhoneNumber(phone: String?) {
        binding.tvEmail.text = phone
    }
}