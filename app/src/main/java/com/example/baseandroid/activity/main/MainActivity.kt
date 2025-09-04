package com.example.baseandroid.activity.main

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.lifecycleScope
import com.example.baseandroid.R
import com.example.baseandroid.activity.BaseActivity
import com.example.baseandroid.databinding.CaActivityMainBinding
import com.example.baseandroid.dialog.base.BaseDialog
import com.example.baseandroid.extensions.setSafeOnClickListener
import com.example.baseandroid.extensions.setStatusBarHomeTransparent
import com.example.baseandroid.navigation.openScreenByName
import com.example.baseandroid.viewmodel.MainViewModel
import java.util.Timer

class MainActivity : BaseActivity<CaActivityMainBinding, MainViewModel>(), View.OnClickListener {

    companion object {
        const val MAIN_OPEN_SINGLE_SCREEN = "MAIN_OPEN_SINGLE_SCREEN"
        fun start(context: Context, data: Uri?) {
            val intent = Intent(context, MainActivity::class.java)
            intent.data = data
            context.startActivity(intent)
        }
    }

    private var isCheckVersionAppPassed = false

    private lateinit var timerStartAngleChange: Timer

    private var dialog: BaseDialog<*, *>? = null
    private var pathFileShare: String? = null

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handlerIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun initView() {
        setStatusBarHomeTransparent()
//        binding.mainLayout.rcvFunction.adapter = homeAdapter
    }

    override fun initData() {

    }


    private fun handlerIntent(intent: Intent?): Boolean {
        intent?.data?.getQueryParameter("name")?.let {
            return openScreenByName(it, data = intent.data)
        }
        if (!pathFileShare.isNullOrEmpty()) return true
        return false
    }

    override fun onResume() {
        super.onResume()
    }
    override fun onPause() {
        super.onPause()
        isCheckVersionAppPassed = false
    }

    override fun initViewModel() {
        super.initViewModel()
        globalViewModel.userInformation.observe(this) {
            binding.customNavigationView.updatePhoneNumber(it.phone)
//            binding.mainLayout.ivAvatar.visibility = View.VISIBLE
//            binding.mainLayout.tvUserName.text = it.name ?: ""
//            binding.mainLayout.tvPhone.text = it.phone
//            binding.mainLayout.ivAvatar.loadImage(
//                url = "${BuildConfig.BASE_SERVER_URL}${it.avatar}",
//                errorHolder = R.drawable.ca_ic_user_default,
//                placeholder = R.drawable.ca_ic_user_default
//            )
        }
//        globalViewModel.userRegisterLiveData.observe(this) { isRegister ->
//        }

        lifecycleScope.launchWhenStarted {
            viewModel.streamedText.collect { chunk ->
//                val textView = AppCompatTextView(baseContext).apply {
//                    text = chunk
//                    setTextColor(Color.BLACK) // hoặc tùy chỉnh
//                    textSize = 16f
//                    setPadding(8, 8, 8, 8)
//                }
//
//                // Thêm vào LinearLayout
//                binding.mainLayout.linearLayout.addView(textView)

                binding.mainLayout.tvView.append(chunk + "\n")

                binding.mainLayout.nestedScrollView.post {
                    binding.mainLayout.nestedScrollView.fullScroll(View.FOCUS_DOWN)
                }
            }
        }
    }

    override fun initListener() {
        binding.mainLayout.ivMenu.setSafeOnClickListener(this::onClick)
        binding.customNavigationView.closeDrawerListener = { timeDelay ->
            Handler(Looper.getMainLooper()).postDelayed({
                binding.drawerLayout.closeDrawer(Gravity.LEFT)
            }, timeDelay)
        }

//        binding.mainLayout.tvRecharge.setSafeOnClickListener {
//            binding.mainLayout.layoutBalance.openRechargeScreen()
//        }
//
//        binding.mainLayout.ivNotification.setSafeOnClickListener {
//            openScreenByName(Constants.ScreenName.NOTIFICATION)
//        }

        binding.mainLayout.btnLogin.setSafeOnClickListener {
            viewModel.sendChatMessage("tôi muốn tìm việc làm tester tại Hà Nội")
        }
    }



    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.iv_menu -> {
                binding.drawerLayout.openDrawer(Gravity.LEFT)
            }
        }
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(Gravity.LEFT)) {
            binding.drawerLayout.closeDrawer(Gravity.LEFT)
        } else {
            super.onBackPressed()
        }
    }

    override fun getViewBinding(): CaActivityMainBinding {
        return CaActivityMainBinding.inflate(LayoutInflater.from(this))
    }

    override fun getViewModelClass(): Class<MainViewModel> {
        return MainViewModel::class.java
    }

}