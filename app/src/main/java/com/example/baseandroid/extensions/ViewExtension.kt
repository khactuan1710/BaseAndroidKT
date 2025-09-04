package com.example.baseandroid.extensions

import android.animation.Animator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.SystemClock
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.TranslateAnimation
import android.widget.*
import androidx.core.view.marginBottom
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import androidx.core.view.marginTop
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.example.baseandroid.R
import com.example.baseandroid.viewmodel.GlobalValue
import com.example.baseandroid.widget.tooltip.Tooltip
import com.example.baseandroid.widget.tooltip.TooltipAnimation
import kotlin.math.max

@SuppressLint("ClickableViewAccessibility")
fun View.autoHideKeyboard(activity: Activity, viewException: MutableList<View>) {
    if (this !is EditText) {
        this.setOnTouchListener { _: View?, _: MotionEvent? ->
            activity.hideSoftKeyboard()
            false
        }
    }
    if (this is ViewGroup) {
        for (i in 0 until this.childCount) {
            val innerView = this.getChildAt(i)
            for (aViewException in viewException) {
                if (aViewException.id != innerView.id) {
                    innerView.autoHideKeyboard(activity)
                }
            }
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
fun View.autoHideKeyboard(activity: Activity) {
    //Set up touch listener for non-text box views to hide keyboard.
    if (this !is EditText) {
        this.setOnTouchListener { _: View?, _: MotionEvent? ->
            activity.hideSoftKeyboard()
            false
        }
    }

    //If a layout container, iterate over children and seed recursion.
    if (this is ViewGroup) {
        for (i in 0 until this.childCount) {
            val innerView = this.getChildAt(i)
            innerView.autoHideKeyboard(activity)
        }
    }
}

class SafeClickListener(
    private var defaultInterval: Long = 500L,
    private val onSafeCLick: (View) -> Unit
) : View.OnClickListener {
    private var lastTimeClicked: Long = 0
    override fun onClick(v: View) {
        if (SystemClock.elapsedRealtime() - lastTimeClicked < defaultInterval) {
            return
        }
        lastTimeClicked = SystemClock.elapsedRealtime()
        onSafeCLick(v)
    }
}

fun View.setSafeOnClickListener(onSafeClick: (View) -> Unit) {
    val safeClickListener = SafeClickListener {
        onSafeClick(it)
    }
    setOnClickListener(safeClickListener)
}

fun View.setMargins(
    left: Int = this.marginLeft,
    top: Int = this.marginTop,
    right: Int = this.marginRight,
    bottom: Int = this.marginBottom
) {
    if (layoutParams is MarginLayoutParams) {
        val p = layoutParams as MarginLayoutParams
        p.setMargins(left, top, right, bottom)
        requestLayout()
    }
}

fun View.asRectF() = RectF(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
fun View.asRect() = Rect(left, top, right, bottom)

fun Spinner.setupAdapterSelect(
    lstData: MutableList<String>,
    dataDefault: String = "",
    itemClick: (Int) -> Unit
) {
    val adapter: ArrayAdapter<String> = ArrayAdapter(
        this.context,
        android.R.layout.simple_spinner_item,
        lstData
    )
    adapter.setDropDownViewResource(android.R.layout.simple_list_item_1)
    this.adapter = adapter
    onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(
            parent: AdapterView<*>?,
            view: View?,
            position: Int,
            id: Long
        ) {
            itemClick(position)
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {
            // onNothingSelected
        }
    }

    val indexFirst = lstData.indexOfFirst { it == dataDefault }
    this.setSelection(max(indexFirst, 0))
}

fun View.showPopupMenu(
    lstData: MutableList<String>,
    itemClick: (Int) -> Unit
) {
    val popupMenu = PopupMenu(this.context, this)
    lstData.forEach {
        popupMenu.menu.add(it)
    }
    popupMenu.setOnMenuItemClickListener { item ->
        val index = lstData.indexOf(item.title)
        itemClick(index)
        true
    }

    try {
        val popupWindowField = PopupMenu::class.java.getDeclaredField("mPopup")
        popupWindowField.isAccessible = true
        val popupWindow = popupWindowField.get(popupMenu) as PopupWindow
        popupWindow.width = this.width
    } catch (ex: Exception) {
        ex.printStackTrace()
    }
    popupMenu.show()
}

fun View.showPopupWindow(
    lstData: MutableList<String>,
    activity: Activity,
    itemClick: (Int) -> Unit
) {
    val popupWindow = PopupWindow(context)
    val listView = ListView(context)
    val adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, lstData)
    listView.adapter = adapter

    listView.setOnItemClickListener { parent, view, position, id ->
        val index = position
        itemClick(index)
        popupWindow.dismiss()
    }

    val displayMetrics = DisplayMetrics()
    (activity.windowManager.defaultDisplay).getMetrics(displayMetrics)
    popupWindow.width = displayMetrics.widthPixels / 2
    if (lstData.size > 8) {
        popupWindow.height =
            displayMetrics.heightPixels / 2
    }


    try {
        val whiteBackgroundWithShadow = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = 8f
        }
        popupWindow.elevation = 18f
        popupWindow.setBackgroundDrawable(whiteBackgroundWithShadow)
    } catch (ex: Exception) {
        ex.printStackTrace()
    }

    popupWindow.isOutsideTouchable = true
    popupWindow.isFocusable = true
    popupWindow.contentView = listView
    popupWindow.showAsDropDown(this)
}

fun View.loadBitmapFromView(): Bitmap? {
    try {
        this.buildDrawingCache()
        val b1 = this.drawingCache
        b1?.let {
            val b = b1.copy(Bitmap.Config.ARGB_8888, false)
            this.destroyDrawingCache()
            return b
        }
    } catch (ex: Exception) {
        ex.printStackTrace()
    }
    return null
}

fun View.getBitmap(): Bitmap? {
    kotlin.runCatching {
        val bitmap = Bitmap.createBitmap(
            this.width, this.height, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        this.draw(canvas)
        return bitmap
    }.onFailure {
        it.printStackTrace()
    }
    return null
}

fun View.showView(isTopView: Boolean, duration: Long = 300) {
    if (!this.isShown) {
        this.visibility = View.VISIBLE
        YoYo.with(if (isTopView) Techniques.SlideInDown else Techniques.SlideInUp)
            .duration(duration)
            .playOn(this)
    }
}

fun View.hideView(isTopView: Boolean, duration: Long = 300) {
    if (this.isShown) {
        YoYo.with(if (isTopView) Techniques.SlideOutUp else Techniques.SlideOutDown)
            .duration(duration)
            .onEnd { animator: Animator? -> this.visibility = View.GONE }
            .playOn(this)
    }
}

fun View.fadeOut(duration: Long = 300) {
    if (this.isShown) {
        YoYo.with(Techniques.FadeOut)
            .duration(duration)
            .onEnd { animator: Animator? -> this.visibility = View.GONE }
            .playOn(this)
    }
}

fun View.setEnableView(isEnable: Boolean) {
    this.isEnabled = isEnable
    this.alpha = if (isEnable) {
        1.0f
    } else {
        0.3f
    }
}

@SuppressLint("ClickableViewAccessibility")
fun View.showToastWindow(message: String) {
    val duration = GlobalValue.appConfigData?.timeAutoCloseToast?.seconds.safeParseInt(
        3
    ) * 1000
    val inflater = LayoutInflater.from(context)
    val contentLayout = inflater.inflate(
        R.layout.ca_custom_toast,
        null
    ) as RelativeLayout
    val popupWindow = PopupWindow(context)
    val textViewMessage =
        contentLayout.findViewById<TextView>(R.id.textViewMessage)
    textViewMessage.text = message

    popupWindow.isOutsideTouchable = true
    popupWindow.isFocusable = true
    popupWindow.contentView = contentLayout


    popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

    val handler = Handler()

    val dismissPopup = Runnable {
        popupWindow.dismiss()
    }

    kotlin.runCatching {
        popupWindow.showAtLocation(this, Gravity.TOP or Gravity.FILL_HORIZONTAL, 0, 200)
    }.onFailure {
        it.printStackTrace()
        return
    }

    handler.postDelayed(dismissPopup, duration.toLong()) // 5000 milliseconds = 5 seconds


    // Bắt sự kiện gạt sang trái hoặc phải để tắt popup window
    contentLayout.setOnTouchListener { _, event ->
        when (event.action) {
            MotionEvent.ACTION_DOWN -> true
            MotionEvent.ACTION_MOVE -> {
                val x = event.rawX
                val y = event.rawY
                val threshold =
                    resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._16sdp)

                val popupLocation = IntArray(2)
                contentLayout.getLocationOnScreen(popupLocation)
                val popupLeft = popupLocation[0]
                val popupTop = popupLocation[1]
                val popupRight = popupLeft + contentLayout.width
                val popupBottom = popupTop + contentLayout.height

                if (x > popupLeft + threshold && x < popupRight - threshold &&
                    y > popupTop + threshold && y < popupBottom - threshold
                ) {
                    val translationX = x - contentLayout.width / 2
                    contentLayout.translationX = translationX
                }
                true
            }

            MotionEvent.ACTION_UP -> {
                val x = event.rawX
                val width = contentLayout.width
                val threshold = width / 3 // Số lượng pixel cần di chuyển để tắt popup window

                if (x < threshold || x > width - threshold) {
                    val translateAnimation = TranslateAnimation(
                        0f, if (x < threshold) -width.toFloat() else width.toFloat(),
                        0f, 0f
                    )
                    translateAnimation.duration = 300

                    val animationSet = AnimationSet(true)
                    animationSet.addAnimation(translateAnimation)
                    animationSet.setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {}

                        override fun onAnimationEnd(animation: Animation?) {
                            popupWindow.dismiss()
                        }

                        override fun onAnimationRepeat(animation: Animation?) {}
                    })

                    contentLayout.startAnimation(animationSet)
                } else {
                    val initialX = 0 // Vị trí ban đầu của popupWindow theo trục X
                    val initialY = 200 // Vị trí ban đầu của popupWindow theo trục Y

                    popupWindow.update(initialX, initialY, popupWindow.width, popupWindow.height)
                    contentLayout.translationX = 0f
                }
                true
            }

            else -> false
        }
    }
}


fun View.beGone() {
    this.visibility = View.GONE
}

fun View.beInvisible() {
    this.visibility = View.INVISIBLE
}

fun View.beVisible() {
    this.visibility = View.VISIBLE
}

fun View.beGoneOrVisible(isGone: Boolean) {
    this.visibility = if (isGone) {
        View.GONE
    } else {
        View.VISIBLE
    }
}

fun View.beInvisibleOrVisible(isGone: Boolean) {
    this.visibility = if (isGone) {
        View.INVISIBLE
    } else {
        View.VISIBLE
    }
}
