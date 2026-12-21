package com.phoenix.tarayici

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadataRetriever
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.MimeTypeMap
import android.webkit.SslErrorHandler
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONTokener
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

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
    private lateinit var indirmeListesi: View
    private lateinit var indirmeSatirlari: LinearLayout
    private lateinit var indirme: IndirmeYoneticisi
    private lateinit var btnMedya: TextView

    private lateinit var ayarlar: SharedPreferences
    private lateinit var ayarPaneli: LinearLayout
    private lateinit var ayarReklamSatir: TextView
    private lateinit var ayarGeceSatir: TextView
    private lateinit var ayarMasaustuSatir: TextView
    private lateinit var ayarYerImiSatir: TextView
    private lateinit var ayarGecmisSatir: TextView
    private lateinit var ayarGizlilikSatir: TextView
    private lateinit var ayarBilgi: TextView
    private lateinit var btnAyar: TextView
    private lateinit var btnYer: TextView
    private lateinit var btnGuvenlik: TextView

    private lateinit var depo: Depo
    private lateinit var gecmisPaneli: LinearLayout
    private lateinit var gecmisSatirlari: LinearLayout
    private lateinit var yerImiPaneli: LinearLayout
    private lateinit var yerImiSatirlari: LinearLayout

    private lateinit var gizlilikPaneli: LinearLayout
    private lateinit var gizlilikSatirlari: LinearLayout
    private lateinit var gizCerezSatir: TextView
    private lateinit var gizHttpsSatir: TextView
    private lateinit var gizCikisSatir: TextView
    private lateinit var gizTemizleSatir: TextView

    // Medya indirme paneli (alttan açılan)
    private lateinit var medyaSheet: FrameLayout
    private lateinit var sheetIcerik: LinearLayout
    private lateinit var sheetKucuk: ImageView
    private lateinit var sheetSure: TextView
    private var sheetListe: List<MedyaBilgi> = emptyList()
    private var sheetSecim = 0
    private var sheetAd: String? = null
    private var sheetTab: Tab? = null
    private var sheetBitmap: Bitmap? = null
    private var sheetSureMs: Long = -1L
    private var sheetBoyutGorunum = HashMap<Int, TextView>()
    private val boyutlar = ConcurrentHashMap<String, Long>()

    @Volatile
    private var sheetToken = 0

    private lateinit var varsayilanUA: String
    private val masaustuSekmeler = mutableSetOf<Tab>()

    private var ucuncuCerezEngel = true
    private var httpsYukselt = true
    private var cikistaTemizle = false
    private val httpYukseltilen = mutableSetOf<String>()
    private val httpKalsin = mutableSetOf<String>()

    @Volatile
    private var reklamEngelle = true
    private var gece = false
    private val engellenen = AtomicInteger(0)

    private val sekmeler = mutableListOf<Tab>()
    private var aktif = 0

    private val handler = Handler(Looper.getMainLooper())
    private var bekleyenIndirme: (() -> Unit)? = null

    private val HATA_BASLIK = "Sayfa açılamadı"

    private val MASAUSTU_UA =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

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

    private val reklamAlanlari = hashSetOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "googletagservices.com", "adservice.google.com", "google-analytics.com",
        "adnxs.com", "adsrvr.org", "taboola.com", "outbrain.com", "criteo.com",
        "criteo.net", "rubiconproject.com", "pubmatic.com", "openx.net",
        "casalemedia.com", "moatads.com", "scorecardresearch.com", "quantserve.com",
        "amazon-adsystem.com", "advertising.com", "popads.net", "propellerads.com",
        "adsterra.com", "exoclick.com", "mgid.com", "revcontent.com",
        "smartadserver.com", "2mdn.net", "adform.net", "teads.tv", "yieldmo.com",
        "sharethrough.com", "media.net", "hotjar.com", "bat.bing.com",
        "ads.twitter.com", "analytics.twitter.com", "ads.linkedin.com",
        "an.facebook.com", "adcolony.com", "applovin.com", "chartboost.com",
        "inmobi.com", "mopub.com", "vungle.com", "startapp.com"
    )

    private val REKLAM_JS =
        """(function(){if(document.getElementById('phx-ads'))return;var s=document.createElement('style');s.id='phx-ads';s.textContent="ins.adsbygoogle,.adsbygoogle,[id^='google_ads_'],[id^='div-gpt-ad'],iframe[src*='doubleclick.net'],iframe[src*='googlesyndication.com'],iframe[src*='adnxs.com'],.ad-slot,.ad-banner,.ad-container,.advertisement,.sponsored-ad{display:none!important}";(document.head||document.documentElement).appendChild(s);})()"""

    private val REKLAM_KAPAT_JS =
        """(function(){var e=document.getElementById('phx-ads');if(e)e.remove();})()"""

    private val GECE_JS =
        """(function(){if(document.getElementById('phx-gece'))return;var s=document.createElement('style');s.id='phx-gece';s.textContent="html{filter:invert(1) hue-rotate(180deg)!important;background:#fff}img,video,picture,canvas,iframe{filter:invert(1) hue-rotate(180deg)!important}";(document.head||document.documentElement).appendChild(s);})()"""

    private val GECE_KAPAT_JS =
        """(function(){var e=document.getElementById('phx-gece');if(e)e.remove();})()"""

    private val indirmeYenileyici = object : Runnable {
        override fun run() {
            if (indirmeListesi.visibility == View.VISIBLE) {
                val aktifVar = indirmeListesiniYenile()
                if (aktifVar) handler.postDelayed(this, 1000)
            }
        }
    }

    private val bitisAlici = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            val b = indirme.liste().firstOrNull { it.id == id }
            if (b != null) {
                if (b.durum == DownloadManager.STATUS_SUCCESSFUL) {
                    Toast.makeText(this@MainActivity, "İndirme tamamlandı: ${b.ad}", Toast.LENGTH_LONG).show()
                } else if (b.durum == DownloadManager.STATUS_FAILED) {
                    Toast.makeText(this@MainActivity, "İndirme başarısız: ${b.ad}", Toast.LENGTH_LONG).show()
                }
            }
            if (indirmeListesi.visibility == View.VISIBLE) {
                indirmeListesiniYenile()
            }
        }
    }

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
        indirmeListesi = findViewById(R.id.indirmeListesi)
        indirmeSatirlari = findViewById(R.id.indirmeSatirlari)
        indirme = IndirmeYoneticisi(this)
        depo = Depo(this)
        varsayilanUA = WebSettings.getDefaultUserAgent(this)

        ayarlar = getSharedPreferences("ayarlar", Context.MODE_PRIVATE)
        reklamEngelle = ayarlar.getBoolean("reklam", true)
        gece = ayarlar.getBoolean("gece", false)
        ucuncuCerezEngel = ayarlar.getBoolean("ucuncuCerez", true)
        httpsYukselt = ayarlar.getBoolean("httpsYukselt", true)
        cikistaTemizle = ayarlar.getBoolean("cikistaTemizle", false)

        CookieManager.getInstance().setAcceptCookie(true)

        medyaDugmesiniOlustur()
        ayarPaneliniOlustur()
        guvenlikGostergesiniOlustur()
        gecmisPaneliniOlustur()
        yerImiPaneliniOlustur()
        gizlilikPaneliniOlustur()
        medyaSheetiOlustur()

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
            panelleriKapat()
            listeyiYenile()
            sekmeListesi.visibility = View.VISIBLE
        }

        findViewById<View>(R.id.btnIndirilenler).setOnClickListener {
            klavyeyiKapat()
            panelleriKapat()
            indirmeListesi.visibility = View.VISIBLE
            handler.removeCallbacks(indirmeYenileyici)
            handler.post(indirmeYenileyici)
        }

        findViewById<View>(R.id.btnYeniSekme).setOnClickListener { yeniSekme(false) }
        findViewById<View>(R.id.btnYeniGizli).setOnClickListener { yeniSekme(true) }
        findViewById<View>(R.id.btnListeKapat).setOnClickListener {
            sekmeListesi.visibility = View.GONE
        }
        findViewById<View>(R.id.btnIndirmeKapat).setOnClickListener {
            indirmeListesi.visibility = View.GONE
        }

        val filtre = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(bitisAlici, filtre, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(bitisAlici, filtre)
        }

        yeniSekme(false)
        temayiUygula()
    }

    override fun onDestroy() {
        if (isFinishing && cikistaTemizle) {
            verileriTemizle(true, true, true)
        }
        sheetToken++
        handler.removeCallbacksAndMessages(null)
        try {
            unregisterReceiver(bitisAlici)
        } catch (e: Exception) {
        }
        super.onDestroy()
    }

    private fun dp(deger: Int): Int {
        return (deger * resources.displayMetrics.density).toInt()
    }

    private fun aktifSekme(): Tab = sekmeler[aktif]

    private fun panelleriKapat() {
        ayarPaneli.visibility = View.GONE
        gecmisPaneli.visibility = View.GONE
        yerImiPaneli.visibility = View.GONE
        gizlilikPaneli.visibility = View.GONE
        sekmeListesi.visibility = View.GONE
        indirmeListesi.visibility = View.GONE
        medyaSheetiKapat()
    }

    // ---------- HATA SAYFASI VE ÇEVRİMDIŞI ----------

    // true: internet var, false: yok, null: bilinmiyor (izin yoksa vb.)
    private fun internetVar(): Boolean? {
        try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val ag = cm.activeNetwork ?: return false
            val yetenek = cm.getNetworkCapabilities(ag) ?: return false
            return yetenek.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            return null
        }
    }

    private fun htmlKacis(s: String): String {
        return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }

    private fun hataAciklama(kod: Int): Pair<String, String> {
        if (internetVar() == false) {
            return Pair(
                "Çevrimdışısın",
                "İnternet bağlantısı görünmüyor. Wi-Fi veya mobil veriyi açıp yeniden dene."
            )
        }
        return when (kod) {
            WebViewClient.ERROR_HOST_LOOKUP -> Pair(
                "Site bulunamadı",
                "Adres yanlış yazılmış olabilir veya internet bağlantın zayıf."
            )
            WebViewClient.ERROR_CONNECT -> Pair(
                "Bağlantı kurulamadı",
                "Siteye ulaşılamıyor. Site kapalı olabilir veya bağlantın kesilmiş olabilir."
            )
            WebViewClient.ERROR_TIMEOUT -> Pair(
                "Bağlantı zaman aşımına uğradı",
                "Site çok geç yanıt verdi. Biraz sonra yeniden dene."
            )
            WebViewClient.ERROR_IO -> Pair(
                "Veri alınamadı",
                "Bağlantı sırasında bir sorun oldu. Yeniden dene."
            )
            WebViewClient.ERROR_FAILED_SSL_HANDSHAKE -> Pair(
                "Güvenli bağlantı kurulamadı",
                "Siteyle güvenli (HTTPS) bağlantı kurulamadı."
            )
            WebViewClient.ERROR_REDIRECT_LOOP -> Pair(
                "Yönlendirme döngüsü",
                "Site sürekli başka sayfaya yönlendiriyor. Çerezleri temizlemeyi dene."
            )
            WebViewClient.ERROR_TOO_MANY_REQUESTS -> Pair(
                "Çok fazla istek",
                "Bir süre bekleyip yeniden dene."
            )
            else -> Pair(HATA_BASLIK, "Sayfa yüklenirken bir sorun oldu (hata kodu: $kod).")
        }
    }

    private fun hataSayfasi(url: String, baslik: String, aciklama: String): String {
        val u = htmlKacis(url)
        return """<!DOCTYPE html><html><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>$HATA_BASLIK</title>
<style>
body{margin:0;padding:48px 24px;font-family:sans-serif;background:#ffffff;color:#222222;text-align:center}
.ikon{font-size:64px}
h1{font-size:22px;margin:24px 0 8px}
p{font-size:15px;line-height:1.5;color:#555555;margin:8px 0}
.u{word-break:break-all;font-size:13px;color:#888888}
.b{display:inline-block;margin-top:28px;padding:12px 28px;background:#1E88E5;color:#ffffff;border-radius:24px;text-decoration:none;font-size:16px}
</style></head><body>
<div class="ikon">📡</div>
<h1>${htmlKacis(baslik)}</h1>
<p>${htmlKacis(aciklama)}</p>
<p class="u">$u</p>
<a class="b" href="$u">Yeniden dene</a>
</body></html>"""
    }

    // ---------- AYARLAR ----------

    private fun ayarSatiri(): TextView {
        val t = TextView(this)
        t.textSize = 16f
        t.setTextColor(0xFF000000.toInt())
        t.setBackgroundResource(R.drawable.kutucuk)
        t.setPadding(dp(16), dp(16), dp(16), dp(16))
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.bottomMargin = dp(8)
        t.layoutParams = lp
        return t
    }

    private fun ayarPaneliniOlustur() {
        val ustBar = adres.parent as LinearLayout

        btnYer = TextView(this)
        btnYer.text = "☆"
        btnYer.textSize = 24f
        btnYer.gravity = Gravity.CENTER
        btnYer.setTextColor(0xFF000000.toInt())
        val ylp = LinearLayout.LayoutParams(dp(44), dp(44))
        ylp.marginStart = dp(4)
        ustBar.addView(btnYer, ylp)
        btnYer.setOnClickListener { yerImiDegistir() }

        btnAyar = TextView(this)
        btnAyar.text = "⚙"
        btnAyar.textSize = 24f
        btnAyar.gravity = Gravity.CENTER
        btnAyar.setTextColor(0xFF000000.toInt())
        val ulp = LinearLayout.LayoutParams(dp(44), dp(44))
        ulp.marginStart = dp(4)
        ustBar.addView(btnAyar, ulp)
        btnAyar.setOnClickListener { ayarPaneliniAc() }

        ayarPaneli = LinearLayout(this)
        ayarPaneli.orientation = LinearLayout.VERTICAL
        ayarPaneli.setBackgroundColor(0xFFFFFFFF.toInt())
        ayarPaneli.isClickable = true
        ayarPaneli.visibility = View.GONE
        ayarPaneli.setPadding(dp(8), dp(8), dp(8), 0)

        val baslik = TextView(this)
        baslik.text = "Ayarlar"
        baslik.textSize = 20f
        baslik.setTypeface(null, Typeface.BOLD)
        baslik.setTextColor(0xFF000000.toInt())
        baslik.gravity = Gravity.CENTER
        baslik.setPadding(0, dp(8), 0, dp(16))

        ayarReklamSatir = ayarSatiri()
        ayarReklamSatir.setOnClickListener { reklamDegistir() }

        ayarGeceSatir = ayarSatiri()
        ayarGeceSatir.setOnClickListener { geceDegistir() }

        ayarMasaustuSatir = ayarSatiri()
        ayarMasaustuSatir.setOnClickListener { masaustuDegistir() }

        ayarYerImiSatir = ayarSatiri()
        ayarYerImiSatir.text = "★ Yer imleri"
        ayarYerImiSatir.setOnClickListener { yerImiPaneliniAc() }

        ayarGecmisSatir = ayarSatiri()
        ayarGecmisSatir.text = "🕘 Geçmiş"
        ayarGecmisSatir.setOnClickListener { gecmisPaneliniAc() }

        ayarGizlilikSatir = ayarSatiri()
        ayarGizlilikSatir.text = "🛡 Gizlilik ve güvenlik"
        ayarGizlilikSatir.setOnClickListener { gizlilikPaneliniAc() }

        ayarBilgi = TextView(this)
        ayarBilgi.textSize = 14f
        ayarBilgi.setTextColor(0xFF555555.toInt())
        ayarBilgi.setPadding(dp(8), dp(8), dp(8), dp(8))

        val bosluk = View(this)
        bosluk.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)

        val kapat = TextView(this)
        kapat.text = "Kapat"
        kapat.textSize = 16f
        kapat.gravity = Gravity.CENTER
        kapat.setTextColor(0xFF000000.toInt())
        kapat.setBackgroundColor(0xFFF3F3F3.toInt())
        kapat.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))
        kapat.setOnClickListener { ayarPaneli.visibility = View.GONE }

        ayarPaneli.addView(baslik)
        ayarPaneli.addView(ayarReklamSatir)
        ayarPaneli.addView(ayarGeceSatir)
        ayarPaneli.addView(ayarMasaustuSatir)
        ayarPaneli.addView(ayarYerImiSatir)
        ayarPaneli.addView(ayarGecmisSatir)
        ayarPaneli.addView(ayarGizlilikSatir)
        ayarPaneli.addView(ayarBilgi)
        ayarPaneli.addView(bosluk)
        ayarPaneli.addView(kapat)

        val kap = webKapsayici.parent as FrameLayout
        kap.addView(
            ayarPaneli,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        ayarMetinleriniGuncelle()
    }

    private fun ayarMetinleriniGuncelle() {
        ayarReklamSatir.text =
            "Reklam engelleyici: " + (if (reklamEngelle) "AÇIK ✓" else "KAPALI")
        ayarGeceSatir.text =
            "Gece modu: " + (if (gece) "AÇIK ✓" else "KAPALI")
        if (sekmeler.isNotEmpty()) {
            val acik = masaustuSekmeler.contains(aktifSekme())
            ayarMasaustuSatir.text =
                "Masaüstü sitesi (bu sekme): " + (if (acik) "AÇIK ✓" else "KAPALI")
        } else {
            ayarMasaustuSatir.text = "Masaüstü sitesi (bu sekme): KAPALI"
        }
        ayarBilgi.text =
            "Bu oturumda engellenen reklam/izleyici isteği: ${engellenen.get()}"
    }

    private fun ayarPaneliniAc() {
        klavyeyiKapat()
        panelleriKapat()
        ayarMetinleriniGuncelle()
        ayarPaneli.visibility = View.VISIBLE
    }

    private fun reklamDegistir() {
        reklamEngelle = !reklamEngelle
        ayarlar.edit().putBoolean("reklam", reklamEngelle).apply()
        for (s in sekmeler) {
            s.web.evaluateJavascript(if (reklamEngelle) REKLAM_JS else REKLAM_KAPAT_JS, null)
        }
        ayarMetinleriniGuncelle()
        Toast.makeText(this, "Tam etki için sayfayı yenile", Toast.LENGTH_SHORT).show()
    }

    private fun geceDegistir() {
        gece = !gece
        ayarlar.edit().putBoolean("gece", gece).apply()
        temayiUygula()
        ayarMetinleriniGuncelle()
    }

    private fun yerelKaranlik(): Boolean {
        return Build.VERSION.SDK_INT in 29..32
    }

    @Suppress("DEPRECATION")
    private fun karanlikUygula(web: WebView) {
        if (yerelKaranlik()) {
            web.settings.forceDark =
                if (gece) WebSettings.FORCE_DARK_ON else WebSettings.FORCE_DARK_OFF
        }
        web.setBackgroundColor(if (gece) 0xFF121212.toInt() else 0xFFFFFFFF.toInt())
    }

    private fun temayiUygula() {
        val yazi = if (gece) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()

        val kok = (webKapsayici.parent as View).parent as View
        kok.setBackgroundColor(if (gece) 0xFF121212.toInt() else 0xFFFFFFFF.toInt())

        val altBar = findViewById<View>(R.id.btnGeri).parent as LinearLayout
        altBar.setBackgroundColor(if (gece) 0xFF1F1F1F.toInt() else 0xFFF3F3F3.toInt())
        for (i in 0 until altBar.childCount) {
            val c = altBar.getChildAt(i)
            if (c is TextView) c.setTextColor(yazi)
        }
        sayac.setTextColor(yazi)
        sayac.background?.mutate()?.setTint(yazi)
        btnAyar.setTextColor(yazi)

        kisayollar.removeAllViews()
        kisayollariOlustur()

        for (s in sekmeler) {
            karanlikUygula(s.web)
            if (!yerelKaranlik()) {
                s.web.evaluateJavascript(if (gece) GECE_JS else GECE_KAPAT_JS, null)
            }
        }

        gorunumuGuncelle()
    }

    // ---------- GİZLİLİK VE GÜVENLİK ----------

    private fun guvenlikGostergesiniOlustur() {
        btnGuvenlik = TextView(this)
        btnGuvenlik.textSize = 18f
        btnGuvenlik.gravity = Gravity.CENTER
        btnGuvenlik.visibility = View.GONE

        val ustBar = adres.parent as LinearLayout
        val lp = LinearLayout.LayoutParams(dp(36), dp(44))
        ustBar.addView(btnGuvenlik, ustBar.indexOfChild(adres), lp)

        btnGuvenlik.setOnClickListener {
            val t = aktifSekme()
            if (t.url.startsWith("https://")) {
                Toast.makeText(this, "Bağlantı güvenli (HTTPS)", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "Bağlantı güvenli değil (HTTP). Şifre veya kart bilgisi girme.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun guvenlikGostergesiniGuncelle() {
        if (sekmeler.isEmpty()) return
        val t = aktifSekme()
        if (t.anaSayfada || t.url.isEmpty()) {
            btnGuvenlik.visibility = View.GONE
            return
        }
        btnGuvenlik.visibility = View.VISIBLE
        btnGuvenlik.text = if (t.url.startsWith("https://")) "🔒" else "⚠"
    }

    private fun gizlilikPaneliniOlustur() {
        gizlilikSatirlari = LinearLayout(this)

        gizCerezSatir = ayarSatiri()
        gizCerezSatir.setOnClickListener { ucuncuCerezDegistir() }

        gizHttpsSatir = ayarSatiri()
        gizHttpsSatir.setOnClickListener { httpsDegistir() }

        gizCikisSatir = ayarSatiri()
        gizCikisSatir.setOnClickListener { cikistaTemizleDegistir() }

        gizTemizleSatir = ayarSatiri()
        gizTemizleSatir.text = "🧹 Tarama verilerini temizle…"
        gizTemizleSatir.setOnClickListener { temizleDiyaloguGoster() }

        gizlilikSatirlari.addView(gizCerezSatir)
        gizlilikSatirlari.addView(gizHttpsSatir)
        gizlilikSatirlari.addView(gizCikisSatir)
        gizlilikSatirlari.addView(gizTemizleSatir)

        gizlilikPaneli = panelOlustur(
            "Gizlilik ve güvenlik",
            gizlilikSatirlari,
            null,
            null,
            { gizlilikPaneli.visibility = View.GONE }
        )
        gizlilikMetinleriniGuncelle()
    }

    private fun gizlilikMetinleriniGuncelle() {
        gizCerezSatir.text =
            "Üçüncü taraf çerezleri engelle: " + (if (ucuncuCerezEngel) "AÇIK ✓" else "KAPALI")
        gizHttpsSatir.text =
            "HTTP'yi HTTPS'e yükselt: " + (if (httpsYukselt) "AÇIK ✓" else "KAPALI")
        gizCikisSatir.text =
            "Çıkışta verileri temizle: " + (if (cikistaTemizle) "AÇIK ✓" else "KAPALI")
    }

    private fun gizlilikPaneliniAc() {
        klavyeyiKapat()
        panelleriKapat()
        gizlilikMetinleriniGuncelle()
        gizlilikPaneli.visibility = View.VISIBLE
    }

    private fun ucuncuCerezUygula(web: WebView) {
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, !ucuncuCerezEngel)
    }

    private fun ucuncuCerezDegistir() {
        ucuncuCerezEngel = !ucuncuCerezEngel
        ayarlar.edit().putBoolean("ucuncuCerez", ucuncuCerezEngel).apply()
        for (s in sekmeler) ucuncuCerezUygula(s.web)
        gizlilikMetinleriniGuncelle()
        Toast.makeText(
            this,
            "Sayfayı yenile. Bazı sitelerde giriş sorun çıkarırsa bunu kapat.",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun httpsDegistir() {
        httpsYukselt = !httpsYukselt
        ayarlar.edit().putBoolean("httpsYukselt", httpsYukselt).apply()
        if (!httpsYukselt) {
            httpYukseltilen.clear()
        }
        httpKalsin.clear()
        gizlilikMetinleriniGuncelle()
    }

    private fun cikistaTemizleDegistir() {
        cikistaTemizle = !cikistaTemizle
        ayarlar.edit().putBoolean("cikistaTemizle", cikistaTemizle).apply()
        gizlilikMetinleriniGuncelle()
        if (cikistaTemizle) {
            Toast.makeText(
                this,
                "Uygulamayı kapatınca (geri tuşuyla çıkınca) veriler silinir",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun temizleDiyaloguGoster() {
        val secenekler = arrayOf("Geçmiş", "Çerezler ve site verileri", "Önbellek")
        val secili = booleanArrayOf(true, true, true)

        AlertDialog.Builder(this)
            .setTitle("Neler temizlensin?")
            .setMultiChoiceItems(secenekler, secili) { _, i, isaretli ->
                secili[i] = isaretli
            }
            .setPositiveButton("Temizle") { _, _ ->
                if (!secili[0] && !secili[1] && !secili[2]) {
                    Toast.makeText(this, "Hiçbir şey seçilmedi", Toast.LENGTH_SHORT).show()
                } else {
                    verileriTemizle(secili[0], secili[1], secili[2])
                    Toast.makeText(
                        this,
                        "Temizlendi. Açık sayfalardaki oturumlar kapanabilir.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun verileriTemizle(gecmis: Boolean, cerez: Boolean, onbellek: Boolean) {
        if (gecmis) {
            depo.gecmisiTemizle()
        }
        if (cerez) {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
            WebStorage.getInstance().deleteAllData()
        }
        if (onbellek) {
            for (s in sekmeler) s.web.clearCache(true)
        }
    }

    // Adres http:// ise ve site daha önce HTTPS'te hata vermediyse https'e çevirir
    private fun httpsDuzelt(url: String): String {
        if (!httpsYukselt || !url.startsWith("http://")) return url
        val host = Uri.parse(url).host ?: return url
        if (httpKalsin.contains(host)) return url
        httpYukseltilen.add(host)
        return "https://" + url.substring(7)
    }

    // ---------- MASAÜSTÜ SİTESİ ----------

    private fun masaustuDegistir() {
        val t = aktifSekme()
        val aciliyor = !masaustuSekmeler.contains(t)
        if (aciliyor) masaustuSekmeler.add(t) else masaustuSekmeler.remove(t)

        t.web.settings.userAgentString = if (aciliyor) MASAUSTU_UA else varsayilanUA

        if (!t.anaSayfada) {
            t.web.reload()
            ayarPaneli.visibility = View.GONE
        }
        ayarMetinleriniGuncelle()
        Toast.makeText(
            this,
            if (aciliyor) "Masaüstü sitesi açık" else "Mobil site açık",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ---------- YER İMİ ----------

    private fun yerImiDugmesiniGuncelle() {
        if (sekmeler.isEmpty()) return
        val t = aktifSekme()
        val isli = !t.anaSayfada && depo.yerImiVarMi(t.url)
        btnYer.text = if (isli) "★" else "☆"
        btnYer.setTextColor(
            if (isli) 0xFFFFB300.toInt()
            else if (gece) 0xFFFFFFFF.toInt()
            else 0xFF000000.toInt()
        )
    }

    private fun yerImiDegistir() {
        val t = aktifSekme()
        if (t.anaSayfada || !t.url.startsWith("http")) {
            Toast.makeText(this, "Önce bir sayfa aç", Toast.LENGTH_SHORT).show()
            return
        }
        if (depo.yerImiVarMi(t.url)) {
            depo.yerImiSil(t.url)
            Toast.makeText(this, "Yer imi kaldırıldı", Toast.LENGTH_SHORT).show()
        } else {
            val b = t.web.title ?: ""
            depo.yerImiEkle(if (b.isNotEmpty() && b != HATA_BASLIK) b else t.url, t.url)
            Toast.makeText(this, "Yer imi eklendi", Toast.LENGTH_SHORT).show()
        }
        yerImiDugmesiniGuncelle()
    }

    // ---------- GEÇMİŞ VE YER İMİ PANELLERİ ----------

    private fun panelOlustur(
        baslikMetni: String,
        satirlar: LinearLayout,
        temizleMetni: String?,
        temizleIslem: (() -> Unit)?,
        kapatIslem: () -> Unit
    ): LinearLayout {
        val p = LinearLayout(this)
        p.orientation = LinearLayout.VERTICAL
        p.setBackgroundColor(0xFFFFFFFF.toInt())
        p.isClickable = true
        p.visibility = View.GONE
        p.setPadding(dp(8), dp(8), dp(8), 0)

        val baslik = TextView(this)
        baslik.text = baslikMetni
        baslik.textSize = 20f
        baslik.setTypeface(null, Typeface.BOLD)
        baslik.setTextColor(0xFF000000.toInt())
        baslik.gravity = Gravity.CENTER
        baslik.setPadding(0, dp(8), 0, dp(12))

        satirlar.orientation = LinearLayout.VERTICAL
        val sv = ScrollView(this)
        sv.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        sv.addView(
            satirlar,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val altBar = LinearLayout(this)
        altBar.orientation = LinearLayout.HORIZONTAL
        altBar.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))

        if (temizleMetni != null && temizleIslem != null) {
            val temizle = TextView(this)
            temizle.text = temizleMetni
            temizle.textSize = 16f
            temizle.gravity = Gravity.CENTER
            temizle.setTextColor(0xFFC62828.toInt())
            temizle.setBackgroundColor(0xFFF3F3F3.toInt())
            temizle.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            temizle.setOnClickListener { temizleIslem() }
            altBar.addView(temizle)
        }

        val kapat = TextView(this)
        kapat.text = "Kapat"
        kapat.textSize = 16f
        kapat.gravity = Gravity.CENTER
        kapat.setTextColor(0xFF000000.toInt())
        kapat.setBackgroundColor(0xFFE6E6E6.toInt())
        kapat.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        kapat.setOnClickListener { kapatIslem() }
        altBar.addView(kapat)

        p.addView(baslik)
        p.addView(sv)
        p.addView(altBar)

        val kap = webKapsayici.parent as FrameLayout
        kap.addView(
            p,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        return p
    }

    private fun kayitSatiri(
        baslikMetni: String,
        altMetin: String,
        ac: () -> Unit,
        sil: () -> Unit
    ): LinearLayout {
        val satir = LinearLayout(this)
        satir.orientation = LinearLayout.HORIZONTAL
        satir.gravity = Gravity.CENTER_VERTICAL
        satir.setBackgroundResource(R.drawable.kutucuk)
        satir.setPadding(dp(14), dp(8), dp(4), dp(8))

        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.bottomMargin = dp(6)
        satir.layoutParams = lp

        val sol = LinearLayout(this)
        sol.orientation = LinearLayout.VERTICAL
        sol.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)

        val ad = TextView(this)
        ad.text = baslikMetni
        ad.textSize = 15f
        ad.setTextColor(0xFF000000.toInt())
        ad.setTypeface(null, Typeface.BOLD)
        ad.maxLines = 1
        ad.ellipsize = TextUtils.TruncateAt.END

        val alt = TextView(this)
        alt.text = altMetin
        alt.textSize = 13f
        alt.setTextColor(0xFF555555.toInt())
        alt.maxLines = 1
        alt.ellipsize = TextUtils.TruncateAt.END

        sol.addView(ad)
        sol.addView(alt)

        val kapat = TextView(this)
        kapat.text = "✕"
        kapat.textSize = 18f
        kapat.setTextColor(0xFF000000.toInt())
        kapat.setPadding(dp(14), dp(12), dp(14), dp(12))
        kapat.setOnClickListener { sil() }

        satir.setOnClickListener { ac() }

        satir.addView(sol)
        satir.addView(kapat)
        return satir
    }

    private fun bosMetin(metin: String): TextView {
        val bos = TextView(this)
        bos.text = metin
        bos.textSize = 15f
        bos.setTextColor(0xFF777777.toInt())
        bos.gravity = Gravity.CENTER
        bos.setPadding(dp(16), dp(32), dp(16), dp(32))
        return bos
    }

    private fun gecmisPaneliniOlustur() {
        gecmisSatirlari = LinearLayout(this)
        gecmisPaneli = panelOlustur(
            "Geçmiş",
            gecmisSatirlari,
            "Tümünü temizle",
            {
                AlertDialog.Builder(this)
                    .setTitle("Geçmiş silinsin mi?")
                    .setMessage("Tüm geçmiş kayıtları silinecek.")
                    .setPositiveButton("Sil") { _, _ ->
                        depo.gecmisiTemizle()
                        gecmisiYenile()
                    }
                    .setNegativeButton("İptal", null)
                    .show()
            },
            { gecmisPaneli.visibility = View.GONE }
        )
    }

    private fun yerImiPaneliniOlustur() {
        yerImiSatirlari = LinearLayout(this)
        yerImiPaneli = panelOlustur(
            "Yer imleri",
            yerImiSatirlari,
            null,
            null,
            { yerImiPaneli.visibility = View.GONE }
        )
    }

    private fun gecmisPaneliniAc() {
        klavyeyiKapat()
        panelleriKapat()
        gecmisiYenile()
        gecmisPaneli.visibility = View.VISIBLE
    }

    private fun yerImiPaneliniAc() {
        klavyeyiKapat()
        panelleriKapat()
        yerImiListesiniYenile()
        yerImiPaneli.visibility = View.VISIBLE
    }

    private fun gecmisiYenile() {
        gecmisSatirlari.removeAllViews()
        val liste = depo.gecmis()
        if (liste.isEmpty()) {
            gecmisSatirlari.addView(bosMetin("Geçmiş boş"))
            return
        }
        val bicim = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
        for (k in liste) {
            val host = Uri.parse(k.url).host ?: k.url
            val alt = bicim.format(Date(k.zaman)) + " · " + host
            gecmisSatirlari.addView(
                kayitSatiri(
                    k.baslik,
                    alt,
                    {
                        gecmisPaneli.visibility = View.GONE
                        yukle(k.url)
                    },
                    {
                        depo.gecmistenSil(k.url)
                        gecmisiYenile()
                    }
                )
            )
        }
    }

    private fun yerImiListesiniYenile() {
        yerImiSatirlari.removeAllViews()
        val liste = depo.yerImleri()
        if (liste.isEmpty()) {
            yerImiSatirlari.addView(bosMetin("Henüz yer imi yok.\nBir sayfada üstteki ☆ düğmesine bas."))
            return
        }
        for (k in liste) {
            val host = Uri.parse(k.url).host ?: k.url
            yerImiSatirlari.addView(
                kayitSatiri(
                    k.baslik,
                    host,
                    {
                        yerImiPaneli.visibility = View.GONE
                        yukle(k.url)
                    },
                    {
                        depo.yerImiSil(k.url)
                        yerImiListesiniYenile()
                        yerImiDugmesiniGuncelle()
                    }
                )
            )
        }
    }

    // ---------- MEDYA ALGILAMA ----------

    private fun medyaDugmesiniOlustur() {
        btnMedya = TextView(this)
        btnMedya.gravity = Gravity.CENTER
        btnMedya.setTextColor(0xFFFFFFFF.toInt())
        btnMedya.textSize = 15f
        btnMedya.setTypeface(null, Typeface.BOLD)
        btnMedya.setPadding(dp(16), 0, dp(16), 0)
        btnMedya.elevation = dp(6).toFloat()

        val bg = GradientDrawable()
        bg.setColor(0xFF1E88E5.toInt())
        bg.cornerRadius = dp(22).toFloat()
        btnMedya.background = bg
        btnMedya.visibility = View.GONE

        val kap = webKapsayici.parent as FrameLayout
        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(44),
            Gravity.BOTTOM or Gravity.END
        )
        lp.setMargins(dp(16), dp(16), dp(16), dp(16))
        kap.addView(btnMedya, kap.indexOfChild(webKapsayici) + 1, lp)

        btnMedya.setOnClickListener { medyaListesiniGoster() }
    }

    private fun medyaDugmesiniGuncelle() {
        val t = aktifSekme()
        if (t.anaSayfada) {
            btnMedya.visibility = View.GONE
        } else {
            btnMedya.visibility = View.VISIBLE
            btnMedya.text =
                if (t.medyalar.isEmpty()) "⬇ Medya" else "⬇ Medya (${t.medyalar.size})"
        }
    }

    private fun medyaTuru(url: String): String? {
        val temiz = url.substringBefore('#').substringBefore('?').lowercase()
        val videolar = listOf(".mp4", ".webm", ".mkv", ".3gp", ".mov", ".m4v")
        val sesler = listOf(".mp3", ".m4a", ".aac", ".ogg", ".oga", ".wav", ".opus", ".flac")
        for (u in videolar) if (temiz.endsWith(u)) return "Video"
        for (u in sesler) if (temiz.endsWith(u)) return "Müzik"
        return null
    }

    private fun medyaEkle(tab: Tab, url: String, tur: String) {
        if (!url.startsWith("http")) return
        for (m in tab.medyalar) if (m.url == url) return
        if (tab.medyalar.size >= 30) tab.medyalar.removeAt(0)
        tab.medyalar.add(MedyaBilgi(url, tur))
        if (sekmeler.isNotEmpty() && tab === aktifSekme()) medyaDugmesiniGuncelle()
    }

    private fun sayfayiTara(tab: Tab, sonra: (() -> Unit)?) {
        val js = "(function(){var r=[];" +
                "document.querySelectorAll('video,audio,source').forEach(function(e){" +
                "var s=e.currentSrc||e.src;" +
                "if(s&&s.indexOf('http')===0){" +
                "var t=(e.tagName=='SOURCE'&&e.parentNode?e.parentNode.tagName:e.tagName).toLowerCase();" +
                "r.push({u:s,t:t});}});" +
                "return JSON.stringify(r);})()"

        tab.web.evaluateJavascript(js) { sonuc ->
            try {
                val ham = JSONTokener(sonuc).nextValue()
                if (ham is String) {
                    val dizi = JSONArray(ham)
                    for (i in 0 until dizi.length()) {
                        val o = dizi.getJSONObject(i)
                        val u = o.getString("u")
                        val tur = if (o.getString("t") == "audio") "Müzik" else "Video"
                        medyaEkle(tab, u, tur)
                    }
                }
            } catch (e: Exception) {
            }
            sonra?.invoke()
        }
    }

    private fun mimeTahmin(m: MedyaBilgi): String {
        val temiz = m.url.substringBefore('#').substringBefore('?')
        val uzanti = temiz.substringAfterLast('.', "").lowercase()
        var mime: String? = null
        if (uzanti.isNotEmpty() && uzanti.length <= 5) {
            mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(uzanti)
        }
        if (mime != null) return mime
        return if (m.tur == "Müzik") "audio/mpeg" else "video/mp4"
    }

    private fun medyaListesiniGoster() {
        val t = aktifSekme()
        if (t.anaSayfada) return

        sayfayiTara(t) {
            if (t.medyalar.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle("Medya bulunamadı")
                    .setMessage(
                        "Bu sayfada doğrudan indirilebilir video veya müzik dosyası görünmüyor.\n\n" +
                                "Videoyu oynatıp tekrar dene. Akış (YouTube gibi) veya korumalı videolar desteklenmez."
                    )
                    .setPositiveButton("Tamam", null)
                    .show()
            } else {
                medyaSheetiAc(t)
            }
        }
    }

    // ---------- MEDYA İNDİRME PANELİ (VidMate tarzı) ----------

    private fun medyaSheetiOlustur() {
        medyaSheet = FrameLayout(this)
        medyaSheet.setBackgroundColor(0x99000000.toInt())
        medyaSheet.isClickable = true
        medyaSheet.visibility = View.GONE
        medyaSheet.setOnClickListener { medyaSheetiKapat() }

        val kutu = LinearLayout(this)
        kutu.orientation = LinearLayout.VERTICAL
        kutu.isClickable = true
        val kbg = GradientDrawable()
        kbg.setColor(0xFF1C1C1E.toInt())
        val r = dp(20).toFloat()
        kbg.cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
        kutu.background = kbg
        kutu.setPadding(dp(12), dp(10), dp(12), dp(12))

        val tutamak = View(this)
        val tbg = GradientDrawable()
        tbg.setColor(0xFF555555.toInt())
        tbg.cornerRadius = dp(2).toFloat()
        tutamak.background = tbg
        val tlp = LinearLayout.LayoutParams(dp(40), dp(4))
        tlp.gravity = Gravity.CENTER_HORIZONTAL
        tlp.bottomMargin = dp(10)
        kutu.addView(tutamak, tlp)

        val sv = ScrollView(this)
        sheetIcerik = LinearLayout(this)
        sheetIcerik.orientation = LinearLayout.VERTICAL
        sv.addView(
            sheetIcerik,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        kutu.addView(
            sv,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (resources.displayMetrics.heightPixels * 0.45).toInt()
            )
        )

        val indir = TextView(this)
        indir.text = "⬇  İNDİR"
        indir.textSize = 18f
        indir.setTypeface(null, Typeface.BOLD)
        indir.setTextColor(0xFFFFFFFF.toInt())
        indir.gravity = Gravity.CENTER
        val ibg = GradientDrawable()
        ibg.setColor(0xFFF53B3B.toInt())
        ibg.cornerRadius = dp(26).toFloat()
        indir.background = ibg
        indir.setOnClickListener { sheetIndir() }
        val ilp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52))
        ilp.topMargin = dp(10)
        kutu.addView(indir, ilp)

        medyaSheet.addView(
            kutu,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            )
        )

        val kap = webKapsayici.parent as FrameLayout
        kap.addView(
            medyaSheet,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun medyaSheetiAc(t: Tab) {
        klavyeyiKapat()
        sheetToken++
        sheetTab = t
        sheetListe = t.medyalar.reversed()
        sheetSecim = 0
        sheetAd = null
        sheetBitmap = null
        sheetSureMs = -1L
        sheetiCiz()
        medyaSheet.visibility = View.VISIBLE
        boyutlariYukle(sheetToken)
        if (sheetListe.isNotEmpty()) onizlemeYukle(sheetListe[0])
    }

    private fun medyaSheetiKapat() {
        sheetToken++
        medyaSheet.visibility = View.GONE
    }

    private fun varsayilanAd(m: MedyaBilgi): String {
        return URLUtil.guessFileName(m.url, null, mimeTahmin(m))
    }

    private fun secenekEtiketi(m: MedyaBilgi): String {
        val ad = varsayilanAd(m)
        val uz = ad.substringAfterLast('.', "").uppercase()
        val bicim = if (uz.isNotEmpty() && uz.length <= 5) uz else m.tur
        return bicim + "  ·  " + ad
    }

    private fun boyutMetni(b: Long): String {
        if (b <= 0L) return "Boyut bilinmiyor"
        val gb = 1024.0 * 1024.0 * 1024.0
        val mb = 1024.0 * 1024.0
        return when {
            b >= gb -> String.format(Locale.getDefault(), "%.2f GB", b / gb)
            b >= mb -> String.format(Locale.getDefault(), "%.2f MB", b / mb)
            else -> String.format(Locale.getDefault(), "%.0f KB", b / 1024.0)
        }
    }

    private fun sureMetni(ms: Long): String {
        val s = ms / 1000
        val sa = s / 3600
        val dk = (s % 3600) / 60
        val sn = s % 60
        return if (sa > 0) {
            String.format(Locale.US, "%d:%02d:%02d", sa, dk, sn)
        } else {
            String.format(Locale.US, "%02d:%02d", dk, sn)
        }
    }

    private fun bolumBasligi(metin: String): TextView {
        val b = TextView(this)
        b.text = metin
        b.textSize = 17f
        b.setTypeface(null, Typeface.BOLD)
        b.setTextColor(0xFFFFFFFF.toInt())
        b.setPadding(dp(4), dp(12), dp(4), dp(6))
        return b
    }

    private fun sheetSecenek(i: Int, m: MedyaBilgi): LinearLayout {
        val secili = i == sheetSecim

        val satir = LinearLayout(this)
        satir.orientation = LinearLayout.VERTICAL
        satir.setPadding(dp(10), dp(8), dp(10), dp(8))
        if (secili) {
            val bg = GradientDrawable()
            bg.setColor(0xFF2A2A2C.toInt())
            bg.cornerRadius = dp(10).toFloat()
            satir.background = bg
        }
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.bottomMargin = dp(4)
        satir.layoutParams = lp

        val ust = TextView(this)
        ust.text = (if (secili) "◉  " else "○  ") + secenekEtiketi(m)
        ust.textSize = 16f
        ust.setTextColor(if (secili) 0xFFFF5252.toInt() else 0xFFFFFFFF.toInt())
        ust.maxLines = 1
        ust.ellipsize = TextUtils.TruncateAt.END

        val alt = TextView(this)
        val onceki = boyutlar[m.url]
        alt.text = if (onceki == null) "Boyut hesaplanıyor…" else boyutMetni(onceki)
        alt.textSize = 13f
        alt.setTextColor(if (secili) 0xFFFF5252.toInt() else 0xFF9A9A9A.toInt())
        alt.setPadding(dp(26), 0, 0, 0)
        sheetBoyutGorunum[i] = alt

        satir.addView(ust)
        satir.addView(alt)

        satir.setOnClickListener {
            sheetSecim = i
            sheetAd = null
            sheetBitmap = null
            sheetSureMs = -1L
            sheetiCiz()
            onizlemeYukle(sheetListe[i])
        }
        return satir
    }

    private fun sheetiCiz() {
        sheetIcerik.removeAllViews()
        sheetBoyutGorunum = HashMap()
        if (sheetListe.isEmpty()) return

        val m = sheetListe[sheetSecim]
        val ad = sheetAd ?: varsayilanAd(m)

        // Üst kart: önizleme + ad
        val kart = LinearLayout(this)
        kart.orientation = LinearLayout.HORIZONTAL
        val kartBg = GradientDrawable()
        kartBg.setColor(0xFF2A2A2C.toInt())
        kartBg.cornerRadius = dp(12).toFloat()
        kart.background = kartBg
        kart.setPadding(dp(10), dp(10), dp(10), dp(10))
        val klp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        klp.bottomMargin = dp(8)
        kart.layoutParams = klp

        val kucukKap = FrameLayout(this)
        val kbg = GradientDrawable()
        kbg.setColor(0xFF000000.toInt())
        kbg.cornerRadius = dp(8).toFloat()
        kucukKap.background = kbg
        kucukKap.clipToOutline = true

        sheetKucuk = ImageView(this)
        sheetKucuk.scaleType = ImageView.ScaleType.CENTER_CROP
        kucukKap.addView(
            sheetKucuk,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val simge = TextView(this)
        simge.text = if (m.tur == "Müzik") "🎵" else "▶"
        simge.textSize = 26f
        simge.setTextColor(0xFFFFFFFF.toInt())
        simge.gravity = Gravity.CENTER
        kucukKap.addView(
            simge,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        sheetSure = TextView(this)
        sheetSure.textSize = 11f
        sheetSure.setTextColor(0xFFFFFFFF.toInt())
        sheetSure.setPadding(dp(4), dp(1), dp(4), dp(1))
        sheetSure.setBackgroundColor(0x99000000.toInt())
        sheetSure.visibility = View.GONE
        val slp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.END
        )
        slp.setMargins(0, 0, dp(4), dp(4))
        kucukKap.addView(sheetSure, slp)

        kart.addView(kucukKap, LinearLayout.LayoutParams(dp(120), dp(68)))

        val sag = LinearLayout(this)
        sag.orientation = LinearLayout.VERTICAL
        val slp2 = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        slp2.marginStart = dp(12)
        sag.layoutParams = slp2

        val baslik = TextView(this)
        baslik.text = ad
        baslik.textSize = 16f
        baslik.setTypeface(null, Typeface.BOLD)
        baslik.setTextColor(0xFFFFFFFF.toInt())
        baslik.maxLines = 2
        baslik.ellipsize = TextUtils.TruncateAt.END

        val host = TextView(this)
        host.text = Uri.parse(m.url).host ?: ""
        host.textSize = 12f
        host.setTextColor(0xFF9A9A9A.toInt())
        host.maxLines = 1
        host.ellipsize = TextUtils.TruncateAt.END

        val yenidenAd = TextView(this)
        yenidenAd.text = "Tekrar isimlendir"
        yenidenAd.textSize = 15f
        yenidenAd.setTextColor(0xFF2196F3.toInt())
        yenidenAd.gravity = Gravity.END
        yenidenAd.setPadding(0, dp(10), 0, dp(4))
        yenidenAd.setOnClickListener { yenidenAdlandir() }

        sag.addView(baslik)
        sag.addView(host)
        sag.addView(yenidenAd)
        kart.addView(sag)

        sheetIcerik.addView(kart)

        // Şarkı ve video bölümleri
        val sarkilar = sheetListe.indices.filter { sheetListe[it].tur == "Müzik" }
        val videolar = sheetListe.indices.filter { sheetListe[it].tur != "Müzik" }

        if (sarkilar.isNotEmpty()) {
            sheetIcerik.addView(bolumBasligi("🎵  Şarkı"))
            for (i in sarkilar) sheetIcerik.addView(sheetSecenek(i, sheetListe[i]))
        }
        if (videolar.isNotEmpty()) {
            sheetIcerik.addView(bolumBasligi("🎬  Videolar"))
            for (i in videolar) sheetIcerik.addView(sheetSecenek(i, sheetListe[i]))
        }

        onizlemeyiUygula()
    }

    private fun onizlemeyiUygula() {
        if (!::sheetKucuk.isInitialized) return
        val b = sheetBitmap
        if (b != null) sheetKucuk.setImageBitmap(b)
        if (sheetSureMs > 0L) {
            sheetSure.text = sureMetni(sheetSureMs)
            sheetSure.visibility = View.VISIBLE
        } else {
            sheetSure.visibility = View.GONE
        }
    }

    private fun yenidenAdlandir() {
        if (sheetListe.isEmpty()) return
        val m = sheetListe[sheetSecim]
        val orijinal = varsayilanAd(m)

        val giris = EditText(this)
        giris.setText(sheetAd ?: orijinal)
        giris.setSelection(giris.text.length)

        AlertDialog.Builder(this)
            .setTitle("Dosya adı")
            .setView(giris)
            .setPositiveButton("Tamam") { _, _ ->
                var yeni = giris.text.toString().trim()
                    .replace(Regex("[\\\\/:*?\"<>|]"), "_")
                if (yeni.isNotEmpty()) {
                    val uz = orijinal.substringAfterLast('.', "")
                    if (!yeni.contains('.') && uz.isNotEmpty()) {
                        yeni = "$yeni.$uz"
                    }
                    sheetAd = yeni
                    sheetiCiz()
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun sheetIndir() {
        val t = sheetTab ?: return
        if (sheetListe.isEmpty()) return
        val m = sheetListe[sheetSecim]
        val ad = sheetAd ?: varsayilanAd(m)
        val ua = t.web.settings.userAgentString
        val referer = t.url
        medyaSheetiKapat()
        indirmeyiBaslat(m.url, ua, mimeTahmin(m), referer, ad)
    }

    // Dosya boyutunu sunucudan sorar (HEAD, olmazsa Range ile)
    private fun boyutBul(url: String, ua: String, ref: String): Long {
        try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.requestMethod = "HEAD"
            c.connectTimeout = 8000
            c.readTimeout = 8000
            c.instanceFollowRedirects = true
            c.setRequestProperty("User-Agent", ua)
            if (ref.isNotEmpty()) c.setRequestProperty("Referer", ref)
            val uzunluk = c.contentLengthLong
            c.disconnect()
            if (uzunluk > 0L) return uzunluk
        } catch (e: Exception) {
        }

        try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.requestMethod = "GET"
            c.connectTimeout = 8000
            c.readTimeout = 8000
            c.instanceFollowRedirects = true
            c.setRequestProperty("User-Agent", ua)
            c.setRequestProperty("Range", "bytes=0-0")
            if (ref.isNotEmpty()) c.setRequestProperty("Referer", ref)
            val aralik = c.getHeaderField("Content-Range")
            c.disconnect()
            if (aralik != null && aralik.contains("/")) {
                val toplam = aralik.substringAfterLast('/').trim().toLongOrNull()
                if (toplam != null && toplam > 0L) return toplam
            }
        } catch (e: Exception) {
        }

        return -1L
    }

    private fun boyutlariYukle(token: Int) {
        val liste = sheetListe
        val ua = sheetTab?.web?.settings?.userAgentString ?: varsayilanUA
        val ref = sheetTab?.url ?: ""

        Thread {
            val adet = minOf(liste.size, 12)
            for (i in 0 until adet) {
                if (token != sheetToken) break
                val url = liste[i].url
                val b: Long = boyutlar[url] ?: boyutBul(url, ua, ref).also { boyutlar[url] = it }
                runOnUiThread {
                    if (token == sheetToken) {
                        sheetBoyutGorunum[i]?.text = boyutMetni(b)
                    }
                }
            }
        }.start()
    }

    // Videodan bir kare ve süre almaya çalışır (olmazsa sessizce geçer)
    private fun onizlemeYukle(m: MedyaBilgi) {
        val secimNo = sheetSecim
        val token = sheetToken
        val ua = sheetTab?.web?.settings?.userAgentString ?: varsayilanUA
        val ref = sheetTab?.url ?: ""

        Thread {
            val r = MediaMetadataRetriever()
            try {
                val h = HashMap<String, String>()
                h["User-Agent"] = ua
                if (ref.isNotEmpty()) h["Referer"] = ref
                r.setDataSource(m.url, h)

                val sure = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: -1L
                var kare: Bitmap? = null
                if (m.tur != "Müzik") {
                    kare = r.getFrameAtTime(1000000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
                val sonKare = kare

                runOnUiThread {
                    if (token == sheetToken && secimNo == sheetSecim) {
                        sheetSureMs = sure
                        sheetBitmap = sonKare
                        onizlemeyiUygula()
                    }
                }
            } catch (e: Exception) {
            } finally {
                try {
                    r.release()
                } catch (e: Exception) {
                }
            }
        }.start()
    }

    // ---------- REKLAM ENGELLEME ----------

    private fun reklamMi(host: String): Boolean {
        var h = host.lowercase()
        while (true) {
            if (reklamAlanlari.contains(h)) return true
            val i = h.indexOf('.')
            if (i < 0) return false
            h = h.substring(i + 1)
        }
    }

    private fun sayfaBetikleri(tab: Tab) {
        if (!sekmeler.contains(tab)) return
        if (reklamEngelle) tab.web.evaluateJavascript(REKLAM_JS, null)
        if (gece && !yerelKaranlik()) tab.web.evaluateJavascript(GECE_JS, null)
        sayfayiTara(tab, null)
    }

    // ---------- SEKMELER ----------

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

        karanlikUygula(web)
        ucuncuCerezUygula(web)

        val tab = Tab(web, gizli)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val sema = request.url.scheme ?: return true

                if (sema == "http" && request.isForMainFrame) {
                    val eski = request.url.toString()
                    val yeni = httpsDuzelt(eski)
                    if (yeni != eski) {
                        view.loadUrl(yeni)
                        return true
                    }
                }

                return sema != "http" && sema != "https"
            }

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                if (reklamEngelle && !request.isForMainFrame) {
                    val host = request.url.host
                    if (host != null && reklamMi(host)) {
                        engellenen.incrementAndGet()
                        return WebResourceResponse(
                            "text/plain",
                            "utf-8",
                            ByteArrayInputStream(ByteArray(0))
                        )
                    }
                }

                if (request.method == "GET") {
                    val u = request.url.toString()
                    val tur = medyaTuru(u)
                    if (tur != null) {
                        runOnUiThread { medyaEkle(tab, u, tur) }
                    }
                }
                return null
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (!request.isForMainFrame) return

                val host = request.url.host ?: ""
                val adresMetni = request.url.toString()

                // HTTPS yükseltmesi başarısızsa önce HTTP'ye dönmeyi dene
                if (request.url.scheme == "https" && httpYukseltilen.contains(host)) {
                    httpYukseltilen.remove(host)
                    httpKalsin.add(host)
                    val eski = "http://" + adresMetni.substring(8)
                    Toast.makeText(
                        this@MainActivity,
                        "Bu site HTTPS desteklemiyor, HTTP ile açılıyor",
                        Toast.LENGTH_LONG
                    ).show()
                    view.loadUrl(eski)
                    return
                }

                depo.gecmistenSil(adresMetni)
                val aciklama = hataAciklama(error.errorCode)
                view.loadDataWithBaseURL(
                    adresMetni,
                    hataSayfasi(adresMetni, aciklama.first, aciklama.second),
                    "text/html",
                    "utf-8",
                    adresMetni
                )
            }

            override fun onReceivedSslError(
                view: WebView,
                handler: SslErrorHandler,
                error: SslError
            ) {
                handler.cancel()
                val adresMetni = error.url ?: ""
                if (adresMetni.isEmpty()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Güvenli olmayan sertifika, bağlantı engellendi",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
                depo.gecmistenSil(adresMetni)
                view.loadDataWithBaseURL(
                    adresMetni,
                    hataSayfasi(
                        adresMetni,
                        "Güvenli bağlantı kurulamadı",
                        "Sitenin güvenlik sertifikası geçersiz olduğu için bağlantı engellendi."
                    ),
                    "text/html",
                    "utf-8",
                    adresMetni
                )
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                tab.url = url
                tab.medyalar.clear()
                if (tab === aktifSekme()) {
                    adres.setText(url)
                    ilerleme.progress = 0
                    ilerleme.visibility = View.VISIBLE
                    medyaDugmesiniGuncelle()
                    yerImiDugmesiniGuncelle()
                    guvenlikGostergesiniGuncelle()
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (tab === aktifSekme()) {
                    ilerleme.visibility = View.GONE
                    yerImiDugmesiniGuncelle()
                    guvenlikGostergesiniGuncelle()
                }
                val baslik = view.title ?: ""
                if (!tab.gizli && url.startsWith("http") && baslik != HATA_BASLIK) {
                    depo.gecmiseEkle(baslik, url)
                }
                sayfaBetikleri(tab)
                handler.postDelayed({ sayfaBetikleri(tab) }, 3000)
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if (tab === aktifSekme()) {
                    ilerleme.progress = newProgress
                }
            }

            override fun onReceivedTitle(view: WebView, title: String?) {
                if (!title.isNullOrEmpty()) {
                    tab.baslik = title
                    if (!tab.gizli && tab.url.startsWith("http") && title != HATA_BASLIK) {
                        depo.gecmiseEkle(title, tab.url)
                    }
                }
            }
        }

        web.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            indirmeSor(url, userAgent, contentDisposition, mimeType, tab.url)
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

        masaustuSekmeler.remove(tab)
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
        medyaDugmesiniGuncelle()
        yerImiDugmesiniGuncelle()
        guvenlikGostergesiniGuncelle()

        val koyu = t.gizli || gece

        if (koyu) {
            adres.setBackgroundResource(R.drawable.arama_gizli_bg)
            adres.setTextColor(0xFFFFFFFF.toInt())
            adres.setHintTextColor(0xFFBBBBBB.toInt())
        } else {
            adres.setBackgroundResource(R.drawable.arama_bg)
            adres.setTextColor(0xFF000000.toInt())
            adres.setHintTextColor(0xFF777777.toInt())
        }

        adres.hint = if (t.gizli) "Gizli sekme: ara veya adres yaz" else "Ara veya adres yaz"

        anaSayfa.setBackgroundColor(
            if (t.gizli) 0xFF2B2B2B.toInt()
            else if (gece) 0xFF121212.toInt()
            else 0xFFFFFFFF.toInt()
        )
        anaBaslik.setTextColor(if (koyu) 0xFFFFFFFF.toInt() else 0xFF000000.toInt())
        anaBaslik.text = if (t.gizli) "Gizli Sekme" else "Phoenix Tarayıcı"

        if (t.gizli) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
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

    // ---------- İNDİRME ----------

    private fun indirmeSor(
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mime: String?,
        referer: String?
    ) {
        if (url.startsWith("blob:") || url.startsWith("data:")) {
            Toast.makeText(
                this,
                "Bu bağlantı türü (blob/data) henüz desteklenmiyor",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val dosyaAdi = URLUtil.guessFileName(url, contentDisposition, mime)

        AlertDialog.Builder(this)
            .setTitle("İndirilsin mi?")
            .setMessage(dosyaAdi)
            .setPositiveButton("İndir") { _, _ ->
                indirmeyiBaslat(url, userAgent, mime, referer, dosyaAdi)
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun indirmeyiBaslat(
        url: String,
        userAgent: String?,
        mime: String?,
        referer: String?,
        dosyaAdi: String
    ) {
        val yap = {
            try {
                indirme.baslat(url, userAgent, mime, referer, dosyaAdi)
                Toast.makeText(this, "İndirme başladı: $dosyaAdi", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "İndirme başlatılamadı: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        if (Build.VERSION.SDK_INT <= 28 &&
            checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            bekleyenIndirme = yap
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 100)
        } else {
            yap()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                bekleyenIndirme?.invoke()
            } else {
                Toast.makeText(this, "Depolama izni verilmedi, indirilemez", Toast.LENGTH_LONG).show()
            }
            bekleyenIndirme = null
        }
    }

    // Döndürdüğü değer: devam eden (aktif) indirme var mı
    private fun indirmeListesiniYenile(): Boolean {
        val liste = indirme.liste()
        indirmeSatirlari.removeAllViews()

        if (liste.isEmpty()) {
            val bos = TextView(this)
            bos.text = "Henüz indirme yok"
            bos.textSize = 15f
            bos.setTextColor(0xFF777777.toInt())
            bos.gravity = Gravity.CENTER
            bos.setPadding(dp(16), dp(32), dp(16), dp(32))
            indirmeSatirlari.addView(bos)
            return false
        }

        var aktifVar = false

        for (b in liste) {
            if (indirme.aktifMi(b)) aktifVar = true

            val satir = LinearLayout(this)
            satir.orientation = LinearLayout.HORIZONTAL
            satir.gravity = Gravity.CENTER_VERTICAL
            satir.setBackgroundResource(R.drawable.kutucuk)
            satir.setPadding(dp(14), dp(8), dp(4), dp(8))

            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = dp(6)
            satir.layoutParams = lp

            val sol = LinearLayout(this)
            sol.orientation = LinearLayout.VERTICAL
            sol.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)

            val ad = TextView(this)
            ad.text = b.ad
            ad.textSize = 15f
            ad.setTextColor(0xFF000000.toInt())
            ad.setTypeface(null, Typeface.BOLD)
            ad.maxLines = 1
            ad.ellipsize = TextUtils.TruncateAt.END

            val durum = TextView(this)
            durum.text = indirme.metin(b)
            durum.textSize = 13f
            durum.setTextColor(0xFF555555.toInt())

            sol.addView(ad)
            sol.addView(durum)

            val kapat = TextView(this)
            kapat.text = "✕"
            kapat.textSize = 18f
            kapat.setTextColor(0xFF000000.toInt())
            kapat.setPadding(dp(14), dp(12), dp(14), dp(12))
            kapat.setOnClickListener {
                indirme.kaldir(b)
                indirmeListesiniYenile()
            }

            satir.setOnClickListener {
                if (b.durum == DownloadManager.STATUS_SUCCESSFUL) {
                    dosyayiAc(b.id)
                }
            }

            satir.addView(sol)
            satir.addView(kapat)
            indirmeSatirlari.addView(satir)
        }

        return aktifVar
    }

    private fun dosyayiAc(id: Long) {
        val intent = indirme.acmaIntenti(id)
        if (intent == null) {
            Toast.makeText(this, "Dosya bulunamadı", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Bu dosyayı açacak uygulama yok", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Dosya açılamadı: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // ---------- GENEL ----------

    private fun kisayollariOlustur() {
        for ((isim, url) in siteler) {
            val kutu = TextView(this)
            kutu.text = isim
            kutu.gravity = Gravity.CENTER
            kutu.textSize = 14f
            if (gece) {
                val bg = GradientDrawable()
                bg.setColor(0xFF2C2C2C.toInt())
                bg.cornerRadius = dp(16).toFloat()
                kutu.background = bg
                kutu.setTextColor(0xFFFFFFFF.toInt())
            } else {
                kutu.setBackgroundResource(R.drawable.kutucuk)
                kutu.setTextColor(0xFF000000.toInt())
            }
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

        var url = if (metin.startsWith("http://") || metin.startsWith("https://")) {
            metin
        } else if (metin.contains(".") && !metin.contains(" ")) {
            "https://$metin"
        } else {
            "https://www.google.com/search?q=" + Uri.encode(metin)
        }

        url = httpsDuzelt(url)

        if (internetVar() == false) {
            Toast.makeText(this, "İnternet bağlantısı yok görünüyor", Toast.LENGTH_SHORT).show()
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
        if (medyaSheet.visibility == View.VISIBLE) {
            medyaSheetiKapat()
        } else if (ayarPaneli.visibility == View.VISIBLE) {
            ayarPaneli.visibility = View.GONE
        } else if (gizlilikPaneli.visibility == View.VISIBLE) {
            gizlilikPaneli.visibility = View.GONE
        } else if (gecmisPaneli.visibility == View.VISIBLE) {
            gecmisPaneli.visibility = View.GONE
        } else if (yerImiPaneli.visibility == View.VISIBLE) {
            yerImiPaneli.visibility = View.GONE
        } else if (indirmeListesi.visibility == View.VISIBLE) {
            indirmeListesi.visibility = View.GONE
        } else if (sekmeListesi.visibility == View.VISIBLE) {
            sekmeListesi.visibility = View.GONE
        } else if (!geriGit()) {
            super.onBackPressed()
        }
    }
}
