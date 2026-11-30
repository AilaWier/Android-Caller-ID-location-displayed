package com.example.calllocation

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        fun button(label: String, onClick: () -> Unit) {
            root.addView(Button(this).apply {
                text = label
                setOnClickListener { onClick() }
            })
        }

        root.addView(TextView(this).apply {
            text = "来电归属地状态检查"
            textSize = 22f
        })
        status = TextView(this).apply {
            textSize = 16f
            setPadding(0, pad / 2, 0, pad)
        }
        root.addView(status)

        button("1. 授予/检查悬浮窗权限") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        button("2. 设为/检查来电识别应用") {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 1)
            } else {
                status.text = "此设备不支持 Android 来电筛选角色，请检查系统电话应用设置。"
            }
        }

        val input = EditText(this).apply {
            hint = "输入号码，如 +8613800138000"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        val result = TextView(this).apply { textSize = 20f }
        root.addView(input)
        button("测试解析") {
            result.text = Locator.describe(input.text.toString(), "CN", this) ?: "未知：号码格式不正确或数据库未匹配"
        }
        root.addView(result)

        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    private fun refreshStatus() {
        val overlayGranted = Settings.canDrawOverlays(this)
        val rm = getSystemService(RoleManager::class.java)
        val roleAvailable = rm?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true
        val roleHeld = roleAvailable && rm?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        status.text = buildString {
            append("悬浮窗权限：")
            append(if (overlayGranted) "已授予" else "未授予（必须开启）")
            append("\n来电识别角色：")
            append(when {
                !roleAvailable -> "设备不支持"
                roleHeld -> "已启用"
                else -> "未启用（必须设为来电识别应用）"
            })
            append("\n\n如果任一项未启用，来电时都可能不会显示归属地。")
            append("\n完成设置后返回本应用，再拨打一通测试电话。")
        }
    }
}
