package com.example.waterpass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

// Ini adalah "Ruang Kendali" utama aplikasi kita
class MainActivity : AppCompatActivity(), SensorEventListener {

    // Bertugas mengurusi semua sensor di HP
    private lateinit var sensorManager: SensorManager
    // Alat khusus untuk mendeteksi kalau HP miring (Akselerometer)
    private var accelerometer: Sensor? = null

    // Tempat untuk menampilkan tulisan angka derajat di layar
    private lateinit var tvDegree: TextView
    // Tempat untuk menampilkan gambar gelembung airnya
    private lateinit var bubbleView: BubbleView

    // Bagian ini dijalankan pertama kali saat aplikasi dibuka
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mengambil tampilan dari file desain (layout) yang sudah dibuat
        setContentView(R.layout.activity_main)

        // Mengenalkan tombol/tulisan di HP ke kode program kita
        tvDegree = findViewById(R.id.tvDegree)
        bubbleView = findViewById(R.id.bubbleView)

        // Minta izin ke sistem HP untuk pakai fitur sensor
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        // Cari alat pengukur kemiringan di dalam HP ini
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    // Bagian ini jalan saat kita sedang melihat layar aplikasi
    override fun onResume() {
        super.onResume()
        // Mulai suruh sensor bekerja dan lapor kalau ada gerakan
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    // Bagian ini jalan kalau kita keluar sebentar dari aplikasi atau buka aplikasi lain
    override fun onPause() {
        super.onPause()
        // Matikan sensor supaya baterai HP tidak boros
        sensorManager.unregisterListener(this)
    }

    // Fungsi ini otomatis jalan TERUS-MENERUS setiap kali HP goyang atau miring
    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            // Ambil data seberapa miring HP ke kiri-kanan (X) dan atas-bawah (Y)
            val x = it.values[0]
            val y = it.values[1]

            // Suruh gambar gelembung pindah posisi mengikuti kemiringan HP
            bubbleView.updateBubble(x, y)

            // Rumus matematika sederhana untuk menghitung angka derajat kemiringan
            val gravitasiBumi = 9.80665f 
            val totalMiring = sqrt((x * x + y * y).toDouble()).toFloat()
            // Pastikan angkanya tidak error saat dihitung
            val angkaNormal = (totalMiring / gravitasiBumi).coerceIn(0f, 1f)
            // Ubah hasil hitungan jadi angka derajat (seperti 0 sampai 90 derajat)
            val hasilDerajat = Math.toDegrees(kotlin.math.asin(angkaNormal.toDouble()))

            // Update tulisan derajat di layar HP (contoh: "Derajat: 5.0°")
            tvDegree.text = getString(R.string.degree_format, hasilDerajat)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}
