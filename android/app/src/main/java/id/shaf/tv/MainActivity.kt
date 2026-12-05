package id.shaf.tv

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * Layar utama Shaf: WebView layar penuh yang memuat halaman dari server mini lokal.
 * Tombol remote:
 *  - OK ditekan singkat  : saat layar sholat redup, tampilkan jadwal sebentar
 *  - OK ditahan 3 detik  : tampilkan QR untuk mengatur dari HP
 *  - Kembali             : tutup panel QR (aplikasi tidak keluar, cocok untuk mode kios)
 */
class MainActivity : Activity() {

    private lateinit var web: WebView
    private var okDownAt = 0L
    private var pairFired = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        LocalServer.start(applicationContext)

        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.loadWithOverviewMode = true
        web.settings.useWideViewPort = true
        web.isFocusable = true
        web.setBackgroundColor(0xFF0B0D14.toInt())
        web.webChromeClient = WebChromeClient()
        web.webViewClient = object : WebViewClient() {
            override fun onReceivedError(view: WebView?, errorCode: Int, description: String?, failingUrl: String?) {
                // Server belum siap: coba lagi sebentar lagi
                view?.postDelayed({ view.loadUrl(LocalServer.LOCAL_URL) }, 1500)
            }
        }
        setContentView(web)
        hideSystemUi()
        web.loadUrl(LocalServer.LOCAL_URL)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    @Suppress("DEPRECATION")
    private fun hideSystemUi() {
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
    }

    private fun js(code: String) = web.evaluateJavascript("try{$code}catch(e){}", null)

    private fun isOk(code: Int) = code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER ||
            code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (isOk(code)) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (event.repeatCount == 0) { okDownAt = event.eventTime; pairFired = false }
                if (!pairFired && event.eventTime - okDownAt >= 3000) { pairFired = true; js("window.shafKey&&shafKey.pair()") }
            } else if (event.action == KeyEvent.ACTION_UP) {
                if (!pairFired && event.eventTime - okDownAt < 1000) js("window.shafKey&&shafKey.ok()")
            }
            return true
        }
        if (code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE) {
            if (event.action == KeyEvent.ACTION_UP) js("window.shafKey&&shafKey.back()")
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onDestroy() {
        web.destroy()
        super.onDestroy()
    }
}
