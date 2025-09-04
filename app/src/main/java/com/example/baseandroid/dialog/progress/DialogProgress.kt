package com.example.baseandroid.dialog.progress

import android.content.Context
import android.view.LayoutInflater
import com.example.baseandroid.databinding.CaDialogProgressBinding
import com.example.baseandroid.dialog.base.BaseDialog
import com.example.baseandroid.dialog.base.BuilderDialog

class DialogProgress :
    BaseDialog<CaDialogProgressBinding, DialogProgress.ExtendBuilder>() {

    class ExtendBuilder(context: Context) : BuilderDialog(context) {
        override fun build(): BaseDialog<*, *> {
            return DialogProgress().apply {
                builder = this@ExtendBuilder
            }
        }

    }

    override fun initListener() {
        // initListener

    }

    override val viewBinding: CaDialogProgressBinding
        get() = CaDialogProgressBinding.inflate(LayoutInflater.from(context))

}