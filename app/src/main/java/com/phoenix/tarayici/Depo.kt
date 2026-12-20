package com.phoenix.tarayici

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Kayit(val baslik: String, val url: String, val zaman: Long)

class Depo(context: Context) {

    private val sp = context.getSharedPreferences("depo", Context.MODE_PRIVATE)

    private val GECMIS = "gecmis"
    private val YERIMI = "yerimi"
    private val SINIR = 500

    private fun oku(anahtar: String): MutableList<Kayit> {
        val sonuc = mutableListOf<Kayit>()
        try {
            val dizi = JSONArray(sp.getString(anahtar, "[]") ?: "[]")
            for (i in 0 until dizi.length()) {
                val o = dizi.getJSONObject(i)
                sonuc.add(Kayit(o.optString("b"), o.getString("u"), o.optLong("z")))
            }
        } catch (e: Exception) {
        }
        return sonuc
    }

    private fun yaz(anahtar: String, liste: List<Kayit>) {
        val dizi = JSONArray()
        for (k in liste) {
            val o = JSONObject()
            o.put("b", k.baslik)
            o.put("u", k.url)
            o.put("z", k.zaman)
            dizi.put(o)
        }
        sp.edit().putString(anahtar, dizi.toString()).apply()
    }

    // ---------- GEÇMİŞ (en yeni en üstte) ----------

    fun gecmis(): List<Kayit> = oku(GECMIS)

    fun gecmiseEkle(baslik: String, url: String) {
        val liste = oku(GECMIS)
        liste.removeAll { it.url == url }
        liste.add(0, Kayit(baslik.ifBlank { url }, url, System.currentTimeMillis()))
        while (liste.size > SINIR) liste.removeAt(liste.size - 1)
        yaz(GECMIS, liste)
    }

    fun gecmistenSil(url: String) {
        val liste = oku(GECMIS)
        liste.removeAll { it.url == url }
        yaz(GECMIS, liste)
    }

    fun gecmisiTemizle() {
        sp.edit().remove(GECMIS).apply()
    }

    // ---------- YER İMLERİ (en yeni en üstte) ----------

    fun yerImleri(): List<Kayit> = oku(YERIMI)

    fun yerImiVarMi(url: String): Boolean {
        if (url.isEmpty()) return false
        return oku(YERIMI).any { it.url == url }
    }

    fun yerImiEkle(baslik: String, url: String) {
        val liste = oku(YERIMI)
        liste.removeAll { it.url == url }
        liste.add(0, Kayit(baslik.ifBlank { url }, url, System.currentTimeMillis()))
        while (liste.size > SINIR) liste.removeAt(liste.size - 1)
        yaz(YERIMI, liste)
    }

    fun yerImiSil(url: String) {
        val liste = oku(YERIMI)
        liste.removeAll { it.url == url }
        yaz(YERIMI, liste)
    }
}
