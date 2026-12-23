package com.focusloop.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.StatusBarManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.webkit.JavascriptInterface
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.webkit.WebViewAssetLoader
import java.io.File

class MainActivity : AppCompatActivity() {

    companion object {
        @Volatile
        var inForeground = false
        private const val HOST = "appassets.androidplatform.net"
        const val ACTION_TOGGLE = "com.focusloop.app.TOGGLE"
    }

    private lateinit var web: WebView
    private lateinit var topBar: View
    private lateinit var botBar: View
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    private val chooser = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val uris = if (r.resultCode == RESULT_OK && r.data != null)
            WebChromeClient.FileChooserParams.parseResult(r.resultCode, r.data) else null
        fileCallback?.onReceiveValue(uris)
        fileCallback = null
    }

    private var pendingBackup: String? = null
    private var pageReady = false
    private var pendingToggle = false

    private val createBackup = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val data = pendingBackup
        pendingBackup = null
        var ok = false
        if (uri != null && data != null) {
            try {
                contentResolver.openOutputStream(uri, "wt")?.use { it.write(data.toByteArray(Charsets.UTF_8)) }
                ok = true
            } catch (_: Exception) { }
        }
        if (uri != null || data != null) web.evaluateJavascript("window.__saved&&window.__saved($ok)", null)
    }

    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Alarm.ensureChannel(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)

        val loader = WebViewAssetLoader.Builder()
            .setDomain(HOST)
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        web = WebView(this)
        // Two thin strips behind the system bars, so the top can match the page and the
        // bottom can match the tab bar (they are different colors in the app).
        topBar = View(this)
        botBar = View(this)
        val root = FrameLayout(this)
        root.addView(web, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.addView(topBar, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP))
        root.addView(botBar, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM))
        setContentView(root)
        // Apps targeting Android 15+ draw edge-to-edge, so keep the web content clear of the
        // status bar, navigation bar, camera cutout and on-screen keyboard.
        ViewCompat.setOnApplyWindowInsetsListener(web) { v, insets ->
            val i = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            v.setPadding(i.left, i.top, i.right, i.bottom)
            val sb = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            topBar.layoutParams.height = sb.top
            botBar.layoutParams.height = sb.bottom
            topBar.requestLayout()
            botBar.requestLayout()
            WindowInsetsCompat.CONSUMED
        }
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mediaPlaybackRequiresUserGesture = false
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                loader.shouldInterceptRequest(request.url)

            override fun onPageFinished(view: WebView, url: String) {
                pageReady = true
                runToggle()
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.host == HOST) return false
                try { startActivity(Intent(Intent.ACTION_VIEW, request.url)) } catch (_: Exception) { }
                return true
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            // WebView ignores JavaScript confirm/alert/prompt unless the app shows them itself.
            override fun onJsAlert(view: WebView, url: String, message: String, result: JsResult): Boolean {
                AlertDialog.Builder(this@MainActivity)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm() }
                    .setOnCancelListener { result.confirm() }
                    .show()
                return true
            }

            override fun onJsConfirm(view: WebView, url: String, message: String, result: JsResult): Boolean {
                AlertDialog.Builder(this@MainActivity)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm() }
                    .setNegativeButton(android.R.string.cancel) { _, _ -> result.cancel() }
                    .setOnCancelListener { result.cancel() }
                    .show()
                return true
            }

            override fun onJsPrompt(
                view: WebView,
                url: String,
                message: String,
                defaultValue: String?,
                result: JsPromptResult
            ): Boolean {
                val input = EditText(this@MainActivity).apply { setText(defaultValue ?: "") }
                AlertDialog.Builder(this@MainActivity)
                    .setMessage(message)
                    .setView(input)
                    .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm(input.text.toString()) }
                    .setNegativeButton(android.R.string.cancel) { _, _ -> result.cancel() }
                    .setOnCancelListener { result.cancel() }
                    .show()
                return true
            }

            override fun onShowFileChooser(
                view: WebView,
                callback: ValueCallback<Array<Uri>>,
                params: FileChooserParams
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                return try {
                    // Don't filter by MIME type: backups saved on the phone are often tagged
                    // text/plain or octet-stream and would show greyed out otherwise.
                    val types = params.acceptTypes.filter { it.isNotBlank() }
                    val mime = if (types.isNotEmpty() && types.all { it.startsWith("audio/") }) "audio/*" else "*/*"
                    val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = mime
                    }
                    chooser.launch(pick)
                    true
                } catch (e: Exception) {
                    fileCallback = null
                    false
                }
            }
        }
        web.addJavascriptInterface(Bridge(), "Android")
        if (savedInstanceState == null) web.loadUrl("https://$HOST/assets/index.html")
        else web.restoreState(savedInstanceState)
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    /** The widget and the quick tile ask the app to start or pause the timer. */
    private fun handleIntent(i: Intent?) {
        if (i?.action == ACTION_TOGGLE) {
            i.action = null
            pendingToggle = true
            runToggle()
        }
    }

    private fun runToggle() {
        if (pageReady && pendingToggle) {
            pendingToggle = false
            web.evaluateJavascript("window.__nativeToggle&&window.__nativeToggle()", null)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    override fun onResume() {
        super.onResume()
        inForeground = true
        web.onResume()
        NotificationManagerCompat.from(this).cancel(Alarm.NOTIF_ID)
    }

    override fun onPause() {
        inForeground = false
        super.onPause()
    }

    /** Functions the web app can call as window.Android.* */
    inner class Bridge {
        @JavascriptInterface
        fun schedule(endAt: Double, title: String, text: String) {
            Alarm.schedule(this@MainActivity, endAt.toLong(), title, text)
        }

        @JavascriptInterface
        fun cancel() {
            Alarm.cancel(this@MainActivity)
        }

        @JavascriptInterface
        fun keepScreenOn(on: Boolean) {
            runOnUiThread {
                if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }

        /** Colors the status and navigation bars to match the app background. */
        @JavascriptInterface
        fun setBars(color: String, lightIcons: Boolean) {
            runOnUiThread {
                try {
                    val c = Color.parseColor(color)
                    // The area behind the (transparent) system bars shows the window background.
                    window.decorView.setBackgroundColor(c)
                    window.statusBarColor = c
                    window.navigationBarColor = c
                    val ctl = WindowInsetsControllerCompat(window, window.decorView)
                    ctl.isAppearanceLightStatusBars = lightIcons
                    ctl.isAppearanceLightNavigationBars = lightIcons
                } catch (_: Exception) { }
            }
        }

        /** Timer snapshot for the home-screen widget and the quick-settings tile. */
        @JavascriptInterface
        fun pushState(json: String) {
            FocusState.save(this@MainActivity, json)
            FocusWidget.refresh(this@MainActivity)
            FocusTileService.refresh(this@MainActivity)
        }

        @JavascriptInterface
        fun pinWidget(): Boolean {
            return try {
                val mgr = AppWidgetManager.getInstance(this@MainActivity)
                if (mgr.isRequestPinAppWidgetSupported) {
                    mgr.requestPinAppWidget(ComponentName(this@MainActivity, FocusWidget::class.java), null, null)
                } else {
                    false
                }
            } catch (_: Exception) {
                false
            }
        }

        @JavascriptInterface
        fun addTile(): Boolean {
            if (Build.VERSION.SDK_INT < 33) return false
            return try {
                val sbm = getSystemService(StatusBarManager::class.java)
                sbm.requestAddTileService(
                    ComponentName(this@MainActivity, FocusTileService::class.java),
                    getString(R.string.tile_label),
                    Icon.createWithResource(this@MainActivity, R.drawable.ic_tile),
                    mainExecutor
                ) { }
                true
            } catch (_: Exception) {
                false
            }
        }

        /** Top bar color, bottom bar color, and whether the bar icons should be dark. */
        @JavascriptInterface
        fun setBars2(top: String, bottom: String, lightIcons: Boolean) {
            runOnUiThread {
                try {
                    val t = Color.parseColor(top)
                    val b = Color.parseColor(bottom)
                    window.decorView.setBackgroundColor(t)
                    // Older Android versions (and some phone skins) paint these over the window,
                    // so they have to be set too or the theme's startup color shows through.
                    window.statusBarColor = t
                    window.navigationBarColor = b
                    if (Build.VERSION.SDK_INT >= 29) {
                        window.isStatusBarContrastEnforced = false
                        window.isNavigationBarContrastEnforced = false
                    }
                    topBar.setBackgroundColor(t)
                    botBar.setBackgroundColor(b)
                    val ctl = WindowInsetsControllerCompat(window, window.decorView)
                    ctl.isAppearanceLightStatusBars = lightIcons
                    ctl.isAppearanceLightNavigationBars = lightIcons
                } catch (_: Exception) { }
            }
        }

        @JavascriptInterface
        fun version(): String = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        } catch (_: Exception) { "" }

        @JavascriptInterface
        fun build(): String = try {
            val p = packageManager.getPackageInfo(packageName, 0)
            (if (Build.VERSION.SDK_INT >= 28) p.longVersionCode else @Suppress("DEPRECATION") p.versionCode.toLong()).toString()
        } catch (_: Exception) { "" }

        @JavascriptInterface
        fun saveFile(name: String, json: String) {
            runOnUiThread {
                try {
                    pendingBackup = json
                    createBackup.launch(name)
                } catch (_: Exception) {
                    pendingBackup = null
                    web.evaluateJavascript("window.__saved&&window.__saved(false)", null)
                }
            }
        }

        @JavascriptInterface
        fun share(name: String, json: String) {
            runOnUiThread {
                try {
                    val dir = File(cacheDir, "backups").apply { mkdirs() }
                    val file = File(dir, name.replace(Regex("[^A-Za-z0-9._-]"), "_"))
                    file.writeText(json)
                    val uri = FileProvider.getUriForFile(this@MainActivity, "$packageName.files", file)
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(send, "Save backup"))
                } catch (_: Exception) { }
            }
        }
    }
}
