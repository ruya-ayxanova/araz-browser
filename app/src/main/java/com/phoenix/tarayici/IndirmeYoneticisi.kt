package com.phoenix.tarayici

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.text.format.Formatter
import android.webkit.CookieManager

class IndirmeBilgi(
    val id: Long,
    val ad: String,
    val durum: Int,
    val inen: Long,
    val toplam: Long
)

class IndirmeYoneticisi(private val ctx: Context) {

    private val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    private val prefs = ctx.getSharedPreferences("indirmeler", Context.MODE_PRIVATE)

    private fun idler(): MutableSet<String> {
        val kayitli = prefs.getStringSet("idler", null)
        return if (kayitli == null) HashSet() else HashSet(kayitli)
    }

    private fun idleriKaydet(set: Set<String>) {
        prefs.edit().putStringSet("idler", HashSet(set)).apply()
    }

    fun baslat(
        url: String,
        userAgent: String?,
        mime: String?,
        referer: String?,
        dosyaAdi: String
    ): Long {
        val istek = DownloadManager.Request(Uri.parse(url))
        istek.setTitle(dosyaAdi)
        istek.setDescription("Phoenix Tarayıcı")
        if (!mime.isNullOrEmpty()) istek.setMimeType(mime)

        val cerez = CookieManager.getInstance().getCookie(url)
        if (!cerez.isNullOrEmpty()) istek.addRequestHeader("Cookie", cerez)
        if (!userAgent.isNullOrEmpty()) istek.addRequestHeader("User-Agent", userAgent)
        if (!referer.isNullOrEmpty()) istek.addRequestHeader("Referer", referer)

        istek.setNotificationVisibility(
            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
        )
        istek.setAllowedOverMetered(true)
        istek.setAllowedOverRoaming(true)
        istek.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, dosyaAdi)

        val id = dm.enqueue(istek)
        val set = idler()
        set.add(id.toString())
        idleriKaydet(set)
        return id
    }

    fun liste(): List<IndirmeBilgi> {
        val set = idler()
        if (set.isEmpty()) return emptyList()

        val idDizi = LongArray(set.size)
        var n = 0
        for (s in set) {
            idDizi[n] = s.toLong()
            n++
        }

        val sonuc = ArrayList<IndirmeBilgi>()
        val c = dm.query(DownloadManager.Query().setFilterById(*idDizi))
        if (c != null) {
            c.use {
                val iId = it.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
                val iAd = it.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)
                val iDurum = it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                val iInen = it.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val iToplam = it.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                while (it.moveToNext()) {
                    sonuc.add(
                        IndirmeBilgi(
                            it.getLong(iId),
                            it.getString(iAd) ?: "dosya",
                            it.getInt(iDurum),
                            it.getLong(iInen),
                            it.getLong(iToplam)
                        )
                    )
                }
            }
        }

        // Sistemden silinmiş indirmeleri listemizden de temizle
        val bulunan = HashSet<String>()
        for (b in sonuc) bulunan.add(b.id.toString())
        if (bulunan.size != set.size) idleriKaydet(bulunan)

        return sonuc.sortedByDescending { it.id }
    }

    fun aktifMi(b: IndirmeBilgi): Boolean {
        return b.durum == DownloadManager.STATUS_PENDING ||
                b.durum == DownloadManager.STATUS_RUNNING ||
                b.durum == DownloadManager.STATUS_PAUSED
    }

    fun kaldir(b: IndirmeBilgi) {
        if (aktifMi(b)) {
            dm.remove(b.id)
        }
        val set = idler()
        set.remove(b.id.toString())
        idleriKaydet(set)
    }

    fun acmaIntenti(id: Long): Intent? {
        val uri = dm.getUriForDownloadedFile(id) ?: return null
        val mime = dm.getMimeTypeForDownloadedFile(id) ?: "*/*"
        val i = Intent(Intent.ACTION_VIEW)
        i.setDataAndType(uri, mime)
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        return i
    }

    fun metin(b: IndirmeBilgi): String {
        val inen = Formatter.formatShortFileSize(ctx, b.inen)
        val toplam = if (b.toplam > 0) Formatter.formatShortFileSize(ctx, b.toplam) else "?"
        return when (b.durum) {
            DownloadManager.STATUS_PENDING -> "Bekliyor..."
            DownloadManager.STATUS_RUNNING -> {
                if (b.toplam > 0) {
                    val yuzde = (b.inen * 100 / b.toplam).toInt()
                    "İniyor %$yuzde  ·  $inen / $toplam"
                } else {
                    "İniyor  ·  $inen"
                }
            }
            DownloadManager.STATUS_PAUSED -> "Bağlantı bekleniyor  ·  $inen / $toplam"
            DownloadManager.STATUS_SUCCESSFUL -> "Tamamlandı  ·  $toplam  (açmak için dokun)"
            DownloadManager.STATUS_FAILED -> "Başarısız oldu"
            else -> "Bilinmiyor"
        }
    }
}
