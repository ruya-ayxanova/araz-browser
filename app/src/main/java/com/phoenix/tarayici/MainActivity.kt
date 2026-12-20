package com.phoenix.tarayici

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var adres: EditText
    private lateinit var ilerleme: ProgressBar
    private lateinit var anaSayfa: View
    private lateinit var anaBaslik: TextView
    private lateinit var kisayollar: GridLayout
    private lateinit var webKapsayici: FrameLayout
    private lateinit var sekmeListesi: View
    private lateinit var sekmeSatirlari: LinearLayout
    private lateinit var sayac: TextView

    private val sekmeler = mutableListOf<Tab>()
    private var aktif = 0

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        adres = findViewById(R.id.adres)
        ilerleme = findViewById(R.id.ilerleme)
        anaSayfa = findViewById(R.id.anaSayfa)
        anaBaslik = findViewById(R.id.anaBaslik)
        kisayollar = findViewById(R.id.kisayollar)
        webKapsayici = findViewById(R.id.webKapsayici)
        sekmeListesi = findViewById(R.id.sekmeListesi)
        sekmeSatirlari = findViewById(R.id.sekmeSatirlari)
        sayac = findViewById(R.id.sayac)

        adres.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                yukle(adres.text.toString())
                klavyeyiKapat()
                true
            } else {
                false
            }
        }

        findViewById<View>(R.id.btnGeri).setOnClickListener { geriGit() }

        findViewById<View>(R.id.btnIleri).setOnClickListener {
            val t = aktifSekme()
            if (t.web.canGoForward()) {
                t.anaSayfada = false
                t.web.goForward()
                gorunumuGuncelle()
            }
        }

        findViewById<View>(R.id.btnYenile).setOnClickListener {
            val t = aktifSekme()
            if (!t.anaSayfada) t.web.reload()
        }

        findViewById<View>(R.id.btnAna).setOnClickListener {
            val t = aktifSekme()
            t.anaSayfada = true
            gorunumuGuncelle()
            klavyeyiKapat()
        }

        findViewById<View>(R.id.btnSekmeler).setOnClickListener {
            klavyeyiKapat()
            listeyiYenile()
            sekmeListesi.visibility = View.VISIBLE
        }

        findViewById<View>(R.id.btnYeniSekme).setOnClickListener { yeniSekme(false) }
        findViewById<View>(R.id.btnYeniGizli).setOnClickListener { yeniSekme(true) }
        findViewById<View>(R.id.btnListeKapat).setOnClickListener {
            sekmeListesi.visibility = View.GONE
        }

        kisayollariOlustur()
        yeniSekme(false)
    }

    private fun dp(deger: Int): Int {
        return (deger * resources.displayMetrics.density).toInt()
    }

    private fun aktifSekme(): Tab = sekmeler[aktif]

    @SuppressLint("SetJavaScriptEnabled")
    private fun yeniSekme(gizli: Boolean) {
        val web = WebView(this)
        web.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        web.visibility = View.GONE

        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadWithOverviewMode = true
        web.settings.useWideViewPort = true
        web.settings.setSupportZoom(true)
        web.settings.builtInZoomControls = true
        web.settings.displayZoomControls = false

        if (gizli) {
            web.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            web.settings.saveFormData = false
        }

        val tab = Tab(web, gizli)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val sema = request.url.scheme ?: return true
                return sema != "http" && sema != "https"
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                tab.url = url
                if (tab === aktifSekme()) {
                    adres.setText(url)
                    ilerleme.progress = 0
                    ilerleme.visibility = View.VISIBLE
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (tab === aktifSekme()) {
                    ilerleme.visibility = View.GONE
                }
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if (tab === aktifSekme()) {
                    ilerleme.progress = newProgress
                }
            }

            override fun onReceivedTitle(view: WebView, title: String?) {
                if (!title.isNullOrEmpty()) tab.baslik = title
            }
        }

        webKapsayici.addView(web)
        sekmeler.add(tab)
        aktif = sekmeler.size - 1
        sekmeListesi.visibility = View.GONE
        gorunumuGuncelle()
    }

    private fun sekmeKapat(tab: Tab) {
        val i = sekmeler.indexOf(tab)
        if (i < 0) return

        tab.web.stopLoading()
        webKapsayici.removeView(tab.web)
        tab.web.destroy()
        sekmeler.removeAt(i)

        if (tab.gizli && sekmeler.none { it.gizli }) {
            gizliVeriyiTemizle()
        }

        if (sekmeler.isEmpty()) {
            yeniSekme(false)
            return
        }

        if (i < aktif) {
            aktif--
        } else if (aktif >= sekmeler.size) {
            aktif = sekmeler.size - 1
        }

        gorunumuGuncelle()
        listeyiYenile()
    }

    private fun gizliVeriyiTemizle() {
        val cerez = CookieManager.getInstance()
        cerez.removeAllCookies(null)
        cerez.flush()
        WebStorage.getInstance().deleteAllData()
        sekmeler.firstOrNull()?.web?.clearCache(true)
    }

    private fun gorunumuGuncelle() {
        val t = aktifSekme()

        for (s in sekmeler) {
            s.web.visibility =
                if (s === t && !t.anaSayfada) View.VISIBLE else View.GONE
        }
        anaSayfa.visibility = if (t.anaSayfada) View.VISIBLE else View.GONE
        ilerleme.visibility = View.GONE
        adres.setText(if (t.anaSayfada) "" else t.url)
        sayac.text = sekmeler.size.toString()

        if (t.gizli) {
            adres.setBackgroundResource(R.drawable.arama_gizli_bg)
            adres.setTextColor(0xFFFFFFFF.toInt())
            adres.setHintTextColor(0xFFBBBBBB.toInt())
            adres.hint = "Gizli sekme: ara veya adres yaz"
            anaSayfa.setBackgroundColor(0xFF2B2B2B.toInt())
            anaBaslik.setTextColor(0xFFFFFFFF.toInt())
            anaBaslik.text = "Gizli Sekme"
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            adres.setBackgroundResource(R.drawable.arama_bg)
            adres.setTextColor(0xFF000000.toInt())
            adres.setHintTextColor(0xFF777777.toInt())
            adres.hint = "Ara veya adres yaz"
            anaSayfa.setBackgroundColor(0xFFFFFFFF.toInt())
            anaBaslik.setTextColor(0xFF000000.toInt())
            anaBaslik.text = "Phoenix Tarayıcı"
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun listeyiYenile() {
        sekmeSatirlari.removeAllViews()

        for (tab in sekmeler.toList()) {
            val satir = LinearLayout(this)
            satir.orientation = LinearLayout.HORIZONTAL
            satir.gravity = Gravity.CENTER_VERTICAL
            satir.setBackgroundResource(R.drawable.kutucuk)
            satir.setPadding(dp(14), dp(4), dp(4), dp(4))

            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = dp(6)
            satir.layoutParams = lp

            val yazi = TextView(this)
            val ad = when {
                tab.anaSayfada -> "Yeni sekme"
                tab.baslik.isNotEmpty() -> tab.baslik
                else -> tab.url
            }
            yazi.text = (if (tab.gizli) "🕶 " else "") + ad
            yazi.textSize = 15f
            yazi.setTextColor(0xFF000000.toInt())
            yazi.maxLines = 1
            yazi.ellipsize = TextUtils.TruncateAt.END
            if (tab === aktifSekme()) yazi.setTypeface(null, Typeface.BOLD)
            yazi.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)

            val kapat = TextView(this)
            kapat.text = "✕"
            kapat.textSize = 18f
            kapat.setTextColor(0xFF000000.toInt())
            kapat.setPadding(dp(14), dp(12), dp(14), dp(12))
            kapat.setOnClickListener { sekmeKapat(tab) }

            satir.setOnClickListener {
                aktif = sekmeler.indexOf(tab)
                sekmeListesi.visibility = View.GONE
                gorunumuGuncelle()
            }

            satir.addView(yazi)
            satir.addView(kapat)
            sekmeSatirlari.addView(satir)
        }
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

        val t = aktifSekme()
        t.anaSayfada = false
        t.url = url
        gorunumuGuncelle()
        t.web.loadUrl(url)
    }

    private fun geriGit(): Boolean {
        val t = aktifSekme()
        if (t.anaSayfada) return false
        if (t.web.canGoBack()) {
            t.web.goBack()
        } else {
            t.anaSayfada = true
            gorunumuGuncelle()
        }
        return true
    }

    private fun klavyeyiKapat() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(adres.windowToken, 0)
        adres.clearFocus()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (sekmeListesi.visibility == View.VISIBLE) {
            sekmeListesi.visibility = View.GONE
        } else if (!geriGit()) {
            super.onBackPressed()
        }
    }
}
