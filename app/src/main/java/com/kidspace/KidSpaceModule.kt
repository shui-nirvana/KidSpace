package com.kidspace

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod

class KidSpaceModule(private val ctx: ReactApplicationContext) : ReactContextBaseJavaModule(ctx) {
    override fun getName() = "KidSpace"

    @ReactMethod
    fun setMode(paid: Boolean, whitelist: Boolean) {
        val sp = ctx.getSharedPreferences("kidspace", android.content.Context.MODE_PRIVATE)
        sp.edit().putBoolean("paid", paid).putBoolean("whitelist", whitelist).apply()
    }

    @ReactMethod
    fun startBlockingService() {
        val i = android.content.Intent(ctx, BlockService::class.java)
        ctx.startService(i)
    }
}
