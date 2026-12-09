package com.example.prediksisampah

//Code kesebelas

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ResultActivity : AppCompatActivity() {
    private lateinit var predictorSystem: PredictorSystem
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bagian atas gelap -> ikon status putih; bagian bawah terang -> ikon navigasi gelap
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_result)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inisialisasi TextView dan sistem prediksi
        resultText = findViewById(R.id.resultText)
        predictorSystem = PredictorSystem(this)
        findViewById<Button>(R.id.btnKembali).setOnClickListener { finish() }

        // Ambil data baris yang dipilih dari MainActivity
        val rumah = intent.getStringExtra("Rumah") ?: ""
        val tanggal = intent.getStringExtra("Tanggal") ?: ""
        val minggu = intent.getIntExtra("Minggu", 0)
        val orangRumah = intent.getIntExtra("Orang_Rumah", 0)
        val rumahRt = intent.getIntExtra("Rumah_RT", 0)
        val pendudukRt = intent.getIntExtra("Penduduk_RT", 0)
        val rumahRw = intent.getIntExtra("Rumah_RW", 0)
        val pendudukRw = intent.getIntExtra("Penduduk_RW", 0)
        val targetKg = intent.getDoubleExtra("Target_kg", 0.0)
        val sebelumnyaKg = intent.getDoubleExtra("Sebelumnya_kg", 0.0)
        val kgPerOrangLalu = intent.getDoubleExtra("Kg_per_orang_lalu", 0.0)

        val features = susunFitur(
            rumah, minggu, orangRumah, rumahRt, pendudukRt,
            rumahRw, pendudukRw, sebelumnyaKg, kgPerOrangLalu
        )

        // Dapatkan hasil prediksi (prediksi biasa: nilai kg, tanpa ambang batas)
        val resultPrediction = predictorSystem.getPrediction(features)

        val tvAktual = findViewById<TextView>(R.id.tvAktual)
        val tvSelisih = findViewById<TextView>(R.id.tvSelisih)
        val tvCatatan = findViewById<TextView>(R.id.tvCatatan)

        findViewById<TextView>(R.id.tvJudulRumah).text = "Rumah $rumah"
        findViewById<TextView>(R.id.tvDetail).text = buildString {
            appendLine("Minggu ke-$minggu · $tanggal")
            appendLine("Orang di rumah : $orangRumah")
            appendLine("RT : $rumahRt rumah, $pendudukRt penduduk")
            appendLine("RW : $rumahRw rumah, $pendudukRw penduduk")
            appendLine("Sampah minggu lalu : ${formatKg(sebelumnyaKg)} kg")
            append("Kg per orang (lalu) : ${formatKg(kgPerOrangLalu)} kg")
        }
        tvAktual.text = "${formatKg(targetKg)} kg"

        if (resultPrediction.isNotEmpty()) {
            val prediksi = resultPrediction[0]
            val selisih = prediksi - targetKg
            resultText.text = "${formatKg(prediksi)} kg"
            tvSelisih.text = String.format(java.util.Locale.forLanguageTag("id-ID"), "%+.2f kg", selisih)
            tvCatatan.text = "Model ${PredictorSystem.MODEL_FILE} · ${predictorSystem.jumlahInputModel} input"
        } else {
            resultText.text = "Gagal"
            tvSelisih.text = "-"
            tvCatatan.text = predictorSystem.pesanError ?: "Gagal memuat prediksi"
        }
    }

    /**
     * Menyusun 109 input untuk best_model.tflite (tanpa normalisasi / default):
     *  [0..7]    Minggu, Orang_Rumah, Rumah_RT, Penduduk_RT, Rumah_RW, Penduduk_RW,
     *            Sebelumnya_kg, Kg_per_orang_lalu
     *  [8..107]  one-hot nomor rumah R001..R100
     *  [108]     konstanta 1.0 (pengganti bias, karena model tidak punya bias)
     *
     * Jika susunan saat training berbeda, UBAH HANYA fungsi ini.
     */
    private fun susunFitur(
        rumah: String, minggu: Int, orangRumah: Int, rumahRt: Int, pendudukRt: Int,
        rumahRw: Int, pendudukRw: Int, sebelumnyaKg: Double, kgPerOrangLalu: Double
    ): Array<Any> {
        val fitur = ArrayList<Any>(JUMLAH_FITUR)
        fitur.add(minggu)
        fitur.add(orangRumah)
        fitur.add(rumahRt)
        fitur.add(pendudukRt)
        fitur.add(rumahRw)
        fitur.add(pendudukRw)
        fitur.add(sebelumnyaKg)
        fitur.add(kgPerOrangLalu)

        val nomorRumah = rumah.filter { it.isDigit() }.toIntOrNull() ?: 0
        for (i in 1..JUMLAH_RUMAH) fitur.add(if (i == nomorRumah) 1f else 0f)

        fitur.add(1f)
        return fitur.toTypedArray()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Bersihkan resource TFLite saat Activity dihapus untuk mencegah memory leak
        predictorSystem.close()
    }

    companion object {
        private const val JUMLAH_RUMAH = 100
        private const val JUMLAH_FITUR = 8 + JUMLAH_RUMAH + 1 // = 109
    }
}

// Code kesebelas
