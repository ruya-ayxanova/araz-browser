package com.phoenix.tarayici

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var adres: EditText
    private lateinit var ilerleme: ProgressBar
    private lateinit var anaSayfa: View
    private lateinit var web: WebView
    private lateinit var kisayollar: GridLayout

    private val siteler = listOf(
        "Google" to "https://www.google.com",
        "YouTube" to "https://m.youtube.com",
        "Facebook" to "https://m.facebook.com",
        "Instagram" to "https://www.instagram.com",
        "X" to "https://x.com",
        "Wikipedia" to "https://tr.wikipedia.org",
        "Haberler" to "https://news.google.com",
        "Hava Durumu" to "https://www.google.com/search?q=hava+durumu",
        "Harita" to "https://maps.google.com"
    )

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        adres = findViewById(R.id.adres)
        ilerleme = findViewById(R.id.ilerleme)
        anaSayfa = findViewById(R.id.anaSayfa)
        web = findViewById(R.id.web)
        kisayollar = findViewById(R.id.kisayollar)

        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadWithOverviewMode = true
        web.settings.useWideViewPort = true
        web.settings.setSupportZoom(true)
        web.settings.builtInZoomControls = true
        web.settings.displayZoomControls = false

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val sema = request.url.scheme ?: return true
                return sema != "http" && sema != "https"
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                adres.setText(url)
                ilerleme.progress = 0
                ilerleme.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView, url: String) {
                ilerleme.visibility = View.GONE
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                ilerleme.progress = newProgress
            }
        }

        adres.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                yukle(adres.text.toString())
                klavyeyiKapat()
                true
            } else {
                false
            }
        }

        findViewById<View>(R.id.btnGeri).setOnClickListener {
            if (web.visibility == View.VISIBLE) {
                if (web.canGoBack()) web.goBack() else anaSayfayaDon()
            }
        }
        findViewById<View>(R.id.btnIleri).setOnClickListener {
            if (web.canGoForward()) {
                web.visibility = View.VISIBLE
                anaSayfa.visibility = View.GONE
                web.goForward()
            }
        }
        findViewById<View>(R.id.btnYenile).setOnClickListener {
            if (web.visibility == View.VISIBLE) web.reload()
        }
        findViewById<View>(R.id.btnAna).setOnClickListener {
            anaSayfayaDon()
        }

        kisayollariOlustur()
    }

    private fun dp(deger: Int): Int {
        return (deger * resources.displayMetrics.density).toInt()
    }

    private fun kisayollariOlustur() {
        for ((isim, url) in siteler) {
            val kutu = TextView(this)
            kutu.text = isim
            kutu.gravity = Gravity.CENTER
            kutu.textSize = 14f
            kutu.setTextColor(0xFF000000.toInt())
            kutu.setBackgroundResource(R.drawable.kutucuk)
            kutu.setOnClickListener { yukle(url) }

            val p = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            )
            p.width = 0
            p.height = dp(80)
            p.setMargins(dp(6), dp(6), dp(6), dp(6))
            kutu.layoutParams = p
            kisayollar.addView(kutu)
        }
    }

    private fun yukle(girdi: String) {
        val metin = girdi.trim()
        if (metin.isEmpty()) return

        val url = if (metin.startsWith("http://") || metin.startsWith("https://")) {
            metin
        } else if (metin.contains(".") && !metin.contains(" ")) {
            "https://$metin"
        } else {
            "https://www.google.com/search?q=" + Uri.encode(metin)
        }

        anaSayfa.visibility = View.GONE
        web.visibility = View.VISIBLE
        web.loadUrl(url)
    }

    private fun anaSayfayaDon() {
        web.visibility = View.GONE
        anaSayfa.visibility = View.VISIBLE
        ilerleme.visibility = View.GONE
        adres.setText("")
        klavyeyiKapat()
    }

    private fun klavyeyiKapat() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(adres.windowToken, 0)
        adres.clearFocus()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (web.visibility == View.VISIBLE) {
            if (web.canGoBack()) web.goBack() else anaSayfayaDon()
        } else {
            super.onBackPressed()
        }
    }
}
