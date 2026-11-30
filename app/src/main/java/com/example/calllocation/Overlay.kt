package com.example.calllocation

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

object Overlay {
    private val handler = Handler(Looper.getMainLooper())
    private var view: TextView? = null
    fun show(context: Context, text: String, seconds: Long = 20) {
        val app = context.applicationContext
        if (!Settings.canDrawOverlays(app)) return
        handler.post {
            hide(app)
            val d = app.resources.displayMetrics.density
            val tv = TextView(app).apply {
                this.text = text
                textSize = 20f
                setTextColor(Color.WHITE)
                setPadding((20 * d).toInt(), (10 * d).toInt(), (20 * d).toInt(), (10 * d).toInt())
                background = GradientDrawable().apply {
                    setColor(0xDD222222.toInt())
                    cornerRadius = 24 * d
                }
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = (120 * d).toInt()
            }
            (app.getSystemService(Context.WINDOW_SERVICE) as WindowManager).addView(tv, lp)
            view = tv
            handler.postDelayed({ hide(app) }, seconds * 1000)
        }
    }
    private fun hide(app: Context) {
        handler.removeCallbacksAndMessages(null)
        view?.let {
            try {
                (app.getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(it)
            } catch (_: Exception) {}
        }
        view = null
    }
}
