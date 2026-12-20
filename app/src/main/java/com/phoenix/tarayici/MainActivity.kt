package com.phoenix.tarayici

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val yazi = TextView(this)
        yazi.text = "Phoenix Tarayıcı çalışıyor"
        yazi.textSize = 22f
        yazi.setTextColor(Color.BLACK)
        yazi.gravity = Gravity.CENTER
        setContentView(yazi)
    }
}
