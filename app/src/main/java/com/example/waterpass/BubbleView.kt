package com.example.waterpass

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.min
import kotlin.math.sqrt

// Ini adalah "Kertas Gambar" khusus untuk menggambar gelembung kita
class BubbleView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    // Simpan posisi gelembung (X untuk kiri-kanan, Y untuk atas-bawah)
    private var bubbleX = 0f
    private var bubbleY = 0f

    // "Pensil" untuk menggambar lingkaran bingkai
    private val circlePaint = Paint().apply {
        color = Color.GRAY
        style = Paint.Style.STROKE // Hanya gambar garis pinggir saja
        strokeWidth = 8f           // Tebal garisnya
        isAntiAlias = true         // Biar garisnya mulus tidak kasar
    }

    // "Kuas" untuk mewarnai gelembung air
    private val bubblePaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL   // Warnai seluruh isi lingkarannya
        isAntiAlias = true
    }

    // Fungsi untuk memindahkan posisi gelembung sesuai goyangan HP
    fun updateBubble(x: Float, y: Float) {
        // Ubah laporan sensor HP jadi angka yang dimengerti gambar kita
        // Pakai tanda minus (-) supaya gelembung bergerak ke arah yang benar
        bubbleX = -x / 9.8f
        bubbleY = y / 9.8f

        // Pastikan gelembung tidak "kabur" keluar dari lingkaran bingkai
        val jarakDariTengah = sqrt((bubbleX * bubbleX + bubbleY * bubbleY).toDouble()).toFloat()
        if (jarakDariTengah > 1f) {
            bubbleX /= jarakDariTengah
            bubbleY /= jarakDariTengah
        }
        
        // Suruh HP untuk menghapus gambar lama dan menggambar ulang posisi gelembung yang baru
        invalidate()
    }

    // Bagian yang benar-benar "melukis" di layar HP
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Cari titik tengah layar
        val tengahX = width / 2f
        val tengahY = height / 2f
        // Tentukan seberapa besar lingkaran wadahnya
        val jariJariWadah = min(width, height) / 3f

        // Gambar lingkaran abu-abu di tengah layar sebagai wadah airnya
        canvas.drawCircle(tengahX, tengahY, jariJariWadah, circlePaint)

        // Tentukan ukuran gelembung hijaunya
        val ukuranGelembung = 40f
        // Hitung jarak paling jauh gelembung boleh bergerak
        val batasGerak = jariJariWadah - ukuranGelembung

        // Hitung posisi akhir gelembung di layar
        val posisiGambarX = tengahX + (bubbleX * batasGerak)
        val posisiGambarY = tengahY + (bubbleY * batasGerak)

        // Gambar gelembung hijau di posisi tersebut
        canvas.drawCircle(posisiGambarX, posisiGambarY, ukuranGelembung, bubblePaint)
    }
}
