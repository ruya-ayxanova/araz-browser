package com.phoenix.tarayici

import android.webkit.WebView

class Tab(val web: WebView, val gizli: Boolean) {
    var baslik: String = "Yeni sekme"
    var url: String = ""
    var anaSayfada: Boolean = true
}
