package com.example.baseandroid.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.baseandroid.R
import com.example.baseandroid.databinding.CaLayoutCustomItemNavBinding
import com.example.baseandroid.extensions.toHtml

class CustomItemNav(context: Context, var attrs: AttributeSet) : ConstraintLayout(context, attrs) {

    private lateinit var binding: CaLayoutCustomItemNavBinding

    init {
        initView()
        intListener()
    }

    private fun initView() {
        binding = CaLayoutCustomItemNavBinding.inflate(LayoutInflater.from(context), this, true)
        val attrArr =
            context.theme.obtainStyledAttributes(attrs, R.styleable.CustomItemNavigation, 0, 0)

        attrArr.getString(R.styleable.CustomItemNavigation_navName)?.let {
            binding.tvTitle.text = it.toHtml()
        }
        attrArr.getDrawable(R.styleable.CustomItemNavigation_navIcon).let {
            binding.ivIcon.setImageDrawable(it)
        }

    }

    private fun intListener() {
        /** init listener*/
    }


}