package com.kidspace

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.LayoutInflater
import android.view.WindowManager
import android.view.View
import android.widget.TextView
import android.content.SharedPreferences

class BlockService : AccessibilityService() {
    private var overlayView: View? = null
    private lateinit var wm: WindowManager
    private lateinit var prefs: SharedPreferences

    override fun onServiceConnected() {
        wm = getSystemService(WindowManager::class.java)
        prefs = getSharedPreferences("kidspace", MODE_PRIVATE)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString() ?: return
            val whitelist = prefs.getBoolean("whitelist", true)
            val allowed = setOf(
                "com.kidspace",
                "com.android.chrome",
                "com.google.android.youtube",
                "com.google.android.apps.youtube.kids"
            )
            val blocked = setOf(
                "com.facebook.katana",
                "com.instagram.android",
                "com.twitter.android"
            )
            val shouldBlock = if (whitelist) !allowed.contains(pkg) else blocked.contains(pkg)
            if (shouldBlock) showOverlay(pkg) else hideOverlay()
        }
    }

    override fun onInterrupt() {}

    private fun showOverlay(pkg: String) {
        if (overlayView != null) return
        val v = LayoutInflater.from(this).inflate(R.layout.view_block_overlay, null)
        val tv = v.findViewById<TextView>(R.id.blockText)
        tv.text = "已屏蔽此应用：$pkg"
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            android.graphics.PixelFormat.TRANSLUCENT
        )
        wm.addView(v, params)
        overlayView = v
        v.setOnClickListener {
            hideOverlay()
            val home = android.content.Intent(android.content.Intent.ACTION_MAIN)
            home.addCategory(android.content.Intent.CATEGORY_HOME)
            home.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(home)
        }
    }

    private fun hideOverlay() {
        val v = overlayView ?: return
        wm.removeView(v)
        overlayView = null
    }
}
