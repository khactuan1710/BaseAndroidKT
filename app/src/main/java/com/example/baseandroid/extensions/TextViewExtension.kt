package com.example.baseandroid.extensions

import android.graphics.Typeface
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.View
import android.widget.TextView

import androidx.core.view.isGone
import androidx.core.view.isVisible
import com.example.baseandroid.R


fun TextView.spanText(
    textContent: String,
    textHighLight: String = "",
    textBold: String = "",
    unLineText: Boolean = false,
    color: Int? = null,
    onClick: (() -> Unit)? = null
) {
    if (TextUtils.isEmpty(textContent))
        return
    val span =
        SpannableString(textContent)
    val startIndexHighLight = textContent.indexOf(textHighLight)
    if (startIndexHighLight != -1) {
        val clickableSpan: ClickableSpan = object : ClickableSpan() {

            override fun onClick(textView: View) {
                onClick?.invoke()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = unLineText
                color?.let {
                    ds.color = color
                } ?: run {
                    ds.color = resources.getColor(R.color.ca_color_primary)
                }
            }

        }
        span.setSpan(
            onClick?.let {
                clickableSpan
            } ?: run {
                ForegroundColorSpan(color ?: resources.getColor(R.color.ca_color_primary))
            },
            startIndexHighLight,
            startIndexHighLight + textHighLight.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    val startIndexBold = textContent.indexOf(textBold)
    if (startIndexBold != -1) {
        span.setSpan(
            StyleSpan(Typeface.BOLD),
            startIndexBold,
            startIndexBold + textBold.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.text = span
    this.highlightColor = context.resources.getColor(R.color.ca_color_primary_highlight)
    this.movementMethod = LinkMovementMethod.getInstance()
}

fun TextView.setTextOrGone(text: String?) {
    if (text.isNullOrEmpty()) {
        this.isGone = true
    } else {
        this.isVisible = true
        this.text = text
    }
}

fun TextView.setTextUnderLine(text: String) {
    val content = SpannableString(text)
    content.setSpan(UnderlineSpan(), 0, content.length, 0)
    setText(content)
}