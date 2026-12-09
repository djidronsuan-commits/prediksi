package com.example.prediksisampah

//code ke empatbelas
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: DataAdapter
    private lateinit var tvStatus: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var btnMuat: Button
    private lateinit var btnSebelumnya: Button

    private val jumlahPerHalaman = 10
    private var halaman = 0          // halaman yang sedang tampil (0 = belum ada)
    private var sedangMuat = false

    // Cadangan: jika Apps Script mengabaikan _page/_limit dan mengirim SEMUA baris,
    // data disimpan lalu dipotong per halaman di sisi aplikasi.
    private var semuaData: List<Data>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Bagian atas gelap -> ikon status putih; bagian bawah terang -> ikon navigasi gelap
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvStatus = findViewById(R.id.tvStatus)
        recycler = findViewById(R.id.recyclerView)
        btnMuat = findViewById(R.id.btnMuat)
        btnSebelumnya = findViewById(R.id.btnSebelumnya)

        adapter = DataAdapter { data ->
            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra("Rumah", data.Rumah)
                putExtra("Tanggal", data.Tanggal)
                putExtra("Minggu", data.Minggu)
                putExtra("Orang_Rumah", data.Orang_Rumah)
                putExtra("Rumah_RT", data.Rumah_RT)
                putExtra("Penduduk_RT", data.Penduduk_RT)
                putExtra("Rumah_RW", data.Rumah_RW)
                putExtra("Penduduk_RW", data.Penduduk_RW)
                putExtra("Target_kg", data.Target_kg)
                putExtra("Sebelumnya_kg", data.Sebelumnya_kg)
                putExtra("Kg_per_orang_lalu", data.Kg_per_orang_lalu)
            }
            startActivity(intent)
        }
        recycler.adapter = adapter
        btnMuat.setOnClickListener { muatHalaman(halaman + 1) }
        btnSebelumnya.setOnClickListener { muatHalaman(halaman - 1) }
        perbaruiTombol()

        muatHalaman(1) // muat halaman pertama saat aplikasi dibuka
    }

    private fun perbaruiTombol() {
        btnMuat.isEnabled = !sedangMuat
        btnSebelumnya.isEnabled = !sedangMuat && halaman > 1
    }

    // GET + pagination (mendukung maju dan mundur)
    private fun muatHalaman(tujuan: Int) {
        if (sedangMuat || tujuan < 1) return
        sedangMuat = true
        perbaruiTombol()
        tvStatus.text = "Memuat halaman $tujuan..."
        lifecycleScope.launch {
            try {
                val newItems = ambilHalaman(tujuan)

                if (newItems.isNotEmpty()) {
                    adapter.setData(newItems) // Ganti data dengan halaman baru
                    halaman = tujuan
                    recycler.scrollToPosition(0) // Scroll ke atas
                    tvStatus.text = "Halaman $halaman · ${newItems.size} data · mulai dari rumah ${newItems.first().Rumah}"
                } else {
                    tvStatus.text = "Tidak ada data lagi."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                tvStatus.text = "Tidak ada koneksi internet"
            } catch (e: HttpException) {
                tvStatus.text = "Server error: ${e.code()}"
            } catch (e: JsonParseException) {
                tvStatus.text = "Respons bukan JSON. Pastikan Web App dideploy dengan akses \"Anyone\"."
            } catch (e: Exception) {
                tvStatus.text = "Terjadi kesalahan: ${e.message}"
            } finally {
                sedangMuat = false
                perbaruiTombol()
            }
        }
    }

    private suspend fun ambilHalaman(tujuan: Int): List<Data> {
        semuaData?.let { return potong(it, tujuan) }

        val element = RetrofitClient.api.ambilData(tujuan, jumlahPerHalaman)
        val items = parseData(element)

        // Server mengirim lebih banyak dari yang diminta -> server tidak memakai _page/_limit
        if (items.size > jumlahPerHalaman) {
            semuaData = items
            return potong(items, tujuan)
        }
        return items
    }

    private fun potong(daftar: List<Data>, halamanKe: Int): List<Data> =
        daftar.drop((halamanKe - 1) * jumlahPerHalaman).take(jumlahPerHalaman)
}
//code ke empatbelas
