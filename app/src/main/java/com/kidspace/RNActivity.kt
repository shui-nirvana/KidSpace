package com.kidspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.facebook.react.ReactInstanceManager
import com.facebook.react.ReactRootView
import com.facebook.react.shell.MainReactPackage
import com.facebook.soloader.SoLoader
import com.reactnativecommunity.webview.RNCWebViewPackage

class RNActivity : ComponentActivity() {
    private lateinit var reactRootView: ReactRootView
    private lateinit var reactInstanceManager: ReactInstanceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SoLoader.init(applicationContext, false)
        reactRootView = ReactRootView(this)
        reactInstanceManager = ReactInstanceManager.builder()
            .setApplication(application)
            .setCurrentActivity(this)
            .setBundleAssetName("index.android.bundle")
            .setJSMainModulePath("index")
            .addPackage(MainReactPackage())
            .addPackage(RNCWebViewPackage())
            .addPackage(KidSpacePackage())
            .setUseDeveloperSupport(BuildConfig.DEBUG)
            .setInitialLifecycleState(com.facebook.react.common.LifecycleState.RESUMED)
            .build()

        reactRootView.startReactApplication(reactInstanceManager, "KidSpaceApp", null)
        setContentView(reactRootView)
    }

    override fun onPause() {
        super.onPause()
        reactInstanceManager.onHostPause(this)
    }
    override fun onResume() {
        super.onResume()
        reactInstanceManager.onHostResume(this, null)
    }
    override fun onDestroy() {
        super.onDestroy()
        reactInstanceManager.onHostDestroy(this)
    }
}
