package com.phoenix.tarayici

import android.webkit.WebView

class MedyaBilgi(val url: String, val tur: String)

class Tab(val web: WebView, val gizli: Boolean) {
    var baslik: String = "Yeni sekme"
    var url: String = ""
    var anaSayfada: Boolean = true
    val medyalar = mutableListOf<MedyaBilgi>()
}
