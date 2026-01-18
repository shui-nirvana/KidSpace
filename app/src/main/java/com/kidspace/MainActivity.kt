package com.kidspace

import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup

class MainActivity : ComponentActivity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var grid: RecyclerView
    private lateinit var btnFree: MaterialButton
    private lateinit var btnPaid: MaterialButton
    private lateinit var btnWhitelist: MaterialButton
    private lateinit var btnBlacklist: MaterialButton
    private lateinit var openWeb: MaterialButton
    private lateinit var openRN: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        prefs = getSharedPreferences("kidspace", MODE_PRIVATE)
        grid = findViewById(R.id.appGrid)
        btnFree = findViewById(R.id.btnFree)
        btnPaid = findViewById(R.id.btnPaid)
        btnWhitelist = findViewById(R.id.btnWhitelist)
        btnBlacklist = findViewById(R.id.btnBlacklist)
        openWeb = findViewById(R.id.openWeb)
        openRN = findViewById(R.id.openRN)

        val modeToggle = findViewById<MaterialButtonToggleGroup>(R.id.modeToggle)
        modeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val paid = checkedId == R.id.btnPaid
                prefs.edit().putBoolean("paid", paid).apply()
            }
        }
        val listModeToggle = findViewById<MaterialButtonToggleGroup>(R.id.listModeToggle)
        listModeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val whitelist = checkedId == R.id.btnWhitelist
                prefs.edit().putBoolean("whitelist", whitelist).apply()
            }
        }

        grid.layoutManager = GridLayoutManager(this, 4)
        grid.adapter = AppAdapter(loadDisplayApps()) { pkg ->
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) startActivity(intent)
        }

        openWeb.setOnClickListener {
            startActivity(Intent(this, SafeWebActivity::class.java))
        }
        openRN.setOnClickListener {
            startActivity(Intent(this, RNActivity::class.java))
        }

        ensurePermissions()
        startService(Intent(this, BlockService::class.java))
    }

    private fun loadDisplayApps(): List<AppItem> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        val all = pm.queryIntentActivities(intent, 0)
        val apps = all.map {
            val pkg = it.activityInfo.packageName
            val label = it.loadLabel(pm).toString()
            AppItem(label, pkg, it.activityInfo.loadIcon(pm))
        }.filter { it.packageName != applicationContext.packageName }
        val whitelist = prefs.getBoolean("whitelist", true)
        val allowed = defaultAllowed()
        val blocked = defaultBlocked()
        return if (whitelist) {
            apps.filter { allowed.contains(it.packageName) }
        } else {
            apps.filter { !blocked.contains(it.packageName) }
        }
    }

    private fun defaultAllowed(): Set<String> {
        return setOf(
            "com.android.chrome",
            "com.google.android.youtube",
            "com.google.android.apps.youtube.kids"
        )
    }

    private fun defaultBlocked(): Set<String> {
        return setOf(
            "com.facebook.katana",
            "com.instagram.android",
            "com.twitter.android"
        )
    }

    private fun ensurePermissions() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
        if (!hasUsageAccess()) {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            startActivity(intent)
        }
        if (!isAccessibilityEnabled()) {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
        }
    }

    private fun hasUsageAccess(): Boolean {
        return try {
            val appOps = getSystemService(android.app.AppOpsManager::class.java)
            val mode = appOps.noteOpNoThrow(
                "android:get_usage_stats",
                android.os.Process.myUid(),
                packageName
            )
            mode == android.app.AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        return enabled.contains("${packageName}/com.kidspace.BlockService")
    }
}

data class AppItem(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

class AppAdapter(
    private val items: List<AppItem>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<AppVH>() {
    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): AppVH {
        val v = android.view.LayoutInflater.from(parent.context)
            .inflate(android.R.layout.activity_list_item, parent, false)
        return AppVH(v)
    }
    override fun onBindViewHolder(holder: AppVH, position: Int) {
        val item = items[position]
        val iconView = holder.itemView.findViewById<android.widget.ImageView>(android.R.id.icon)
        val textView = holder.itemView.findViewById<android.widget.TextView>(android.R.id.text1)
        iconView.setImageDrawable(item.icon)
        textView.text = item.label
        holder.itemView.setOnClickListener { onClick(item.packageName) }
    }
    override fun getItemCount(): Int = items.size
}

class AppVH(v: android.view.View) : RecyclerView.ViewHolder(v)
