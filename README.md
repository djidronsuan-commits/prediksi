# PrediksiSampah

Aplikasi Android (Kotlin) yang mengambil data sampah rumah tangga dari Google Apps Script,
menampilkannya per halaman, lalu memprediksi berat sampah (kg) dengan model TensorFlow Lite.

## Cara membuka
Android Studio -> File -> Open -> pilih folder `PrediksiSampah` -> tunggu Gradle Sync -> Run.
Perlu koneksi internet (untuk sync Gradle dan untuk mengambil data).

## 14 langkah dosen -> letak kodenya
| Kode | File |
|---|---|
| 1 | `app/build.gradle.kts` (noCompress tflite) |
| 2 | `app/build.gradle.kts` (dependencies) |
| 3 | `PredictorSystem.kt` |
| 4 | `ApiService.kt` |
| 5 | `Data.kt` |
| 6 | `DataAdapter.kt` |
| 7 | `res/layout/item_data.xml` |
| 8 | `res/layout/activity_main.xml` |
| 9 | `res/layout/activity_result.xml` |
| 10 | `RetrofitClient.kt` (URL Apps Script) |
| 11 | `ResultActivity.kt` |
| 12 | `gradle.properties` |
| 13 | `AndroidManifest.xml` (izin INTERNET) |
| 14 | `MainActivity.kt` |

Setiap bagian diberi komentar penanda `code ke...` seperti di project dosen.

## Perbaikan dibanding project dosen
- `ResultActivity` didaftarkan di `AndroidManifest.xml` (sebelumnya tidak, aplikasi crash saat item diklik).
- Tombol "Sebelumnya" ditambahkan; paging tetap memakai `_page` dan `_limit`.
- Jika Apps Script mengabaikan `_page`/`_limit` dan mengirim semua baris, aplikasi memotong per halaman sendiri.
- Parser JSON menerima bentuk `[...]`, `{"data":[...]}`, dan `[[header],[nilai]...]`, angka berkoma, dan tanggal ISO.
- Jumlah input tidak lagi dipotong/ditambah nol diam-diam: jika tidak cocok dengan model, layar hasil menampilkan pesan.

## Model: best_model.tflite
- Input 109 angka, output 1 angka, satu lapisan Dense tanpa bias.
- Susunan input yang dipakai aplikasi (default, tanpa normalisasi) ada di fungsi `susunFitur()` pada `ResultActivity.kt`:
  `[0..7]` Minggu, Orang_Rumah, Rumah_RT, Penduduk_RT, Rumah_RW, Penduduk_RW, Sebelumnya_kg, Kg_per_orang_lalu;
  `[8..107]` one-hot Rumah R001..R100; `[108]` konstanta 1.
- Jika saat training susunannya berbeda atau memakai normalisasi, ubah hanya fungsi itu.
- Catatan: bobot pada file model saat ini tampak masih acak (belum dilatih), jadi hasil prediksi belum bermakna.
  Ganti file `app/src/main/assets/best_model.tflite` dengan model terlatih dengan nama yang sama.
