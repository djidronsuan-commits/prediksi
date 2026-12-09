package com.example.prediksisampah

// kode kelima
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//step 5
// Nama properti = nama kolom pada sheet "Dataset_1200"
data class Data(
    val Minggu: Int,
    val Tanggal: String,
    val Rumah: String,
    val Orang_Rumah: Int,
    val Rumah_RT: Int,
    val Penduduk_RT: Int,
    val Rumah_RW: Int,
    val Penduduk_RW: Int,
    val Target_kg: Double,
    val Sebelumnya_kg: Double,
    val Kg_per_orang_lalu: Double
)

/** Format angka ala Indonesia, 2 desimal, contoh: 11,31 */
fun formatKg(nilai: Number): String =
    String.format(Locale.forLanguageTag("id-ID"), "%.2f", nilai.toDouble())

// ---------- Pembantu pembacaan JSON (tahan terhadap perbedaan huruf besar/kecil, "_" dan angka berkoma) ----------

private fun normalisasiKunci(s: String) = s.lowercase().replace("_", "").replace(" ", "")

private fun JsonObject.cari(nama: String): JsonElement? {
    val target = normalisasiKunci(nama)
    for ((kunci, nilai) in entrySet()) {
        if (normalisasiKunci(kunci) == target) return nilai
    }
    return null
}

private fun JsonElement?.keDouble(): Double {
    val e = this ?: return 0.0
    if (e.isJsonNull || !e.isJsonPrimitive) return 0.0
    val p = e.asJsonPrimitive
    if (p.isNumber) return p.asDouble
    return p.asString.trim().replace(",", ".").toDoubleOrNull() ?: 0.0
}

private fun JsonElement?.keInt(): Int = keDouble().toInt()

private fun JsonElement?.keTeks(): String {
    val e = this ?: return ""
    if (e.isJsonNull || !e.isJsonPrimitive) return ""
    val p = e.asJsonPrimitive
    if (p.isNumber) {
        val angka = p.asDouble
        // Angka sebesar ini berarti tanggal dalam milidetik (epoch)
        return if (angka > 1e11) SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(angka.toLong()))
        else p.asString
    }
    val teks = p.asString.trim()
    // "2026-01-05T00:00:00.000Z" -> "2026-01-05"
    return if (teks.length > 10 && teks[4] == '-' && teks[10] == 'T') teks.substring(0, 10) else teks
}

private fun barisKeData(o: JsonObject): Data? {
    val rumah = o.cari("Rumah").keTeks()
    if (rumah.isBlank()) return null
    return Data(
        Minggu = o.cari("Minggu").keInt(),
        Tanggal = o.cari("Tanggal").keTeks(),
        Rumah = rumah,
        Orang_Rumah = o.cari("Orang_Rumah").keInt(),
        Rumah_RT = o.cari("Rumah_RT").keInt(),
        Penduduk_RT = o.cari("Penduduk_RT").keInt(),
        Rumah_RW = o.cari("Rumah_RW").keInt(),
        Penduduk_RW = o.cari("Penduduk_RW").keInt(),
        Target_kg = o.cari("Target_kg").keDouble(),
        Sebelumnya_kg = o.cari("Sebelumnya_kg").keDouble(),
        Kg_per_orang_lalu = o.cari("Kg_per_orang_lalu").keDouble()
    )
}

private fun parseArray(arr: JsonArray): List<Data> {
    if (arr.size() == 0) return emptyList()

    // Bentuk 1: [[header...], [nilai...], ...]  (hasil getValues() langsung)
    if (arr[0].isJsonArray) {
        val header = arr[0].asJsonArray.map { it.keTeks() }
        return (1 until arr.size()).mapNotNull { i ->
            val baris = arr[i]
            if (!baris.isJsonArray) return@mapNotNull null
            val obj = JsonObject()
            baris.asJsonArray.forEachIndexed { j, v -> if (j < header.size) obj.add(header[j], v) }
            barisKeData(obj)
        }
    }

    // Bentuk 2: [{...}, {...}]
    return arr.mapNotNull { if (it.isJsonObject) barisKeData(it.asJsonObject) else null }
}

fun parseData(element: JsonElement): List<Data> {
    return when {
        element.isJsonArray -> parseArray(element.asJsonArray)
        element.isJsonObject -> {
            val obj = element.asJsonObject
            val candidateKeys = listOf("data", "result", "items", "list", "rows", "results", "content")
            for (key in candidateKeys) {
                if (obj.has(key) && obj.get(key).isJsonArray) {
                    val parsed = parseArray(obj.get(key).asJsonArray)
                    if (parsed.isNotEmpty()) return parsed
                }
            }
            // Cadangan: ambil array pertama apa pun namanya
            for ((_, nilai) in obj.entrySet()) {
                if (nilai.isJsonArray) {
                    val parsed = parseArray(nilai.asJsonArray)
                    if (parsed.isNotEmpty()) return parsed
                }
            }
            // Satu baris saja
            barisKeData(obj)?.let { listOf(it) } ?: emptyList()
        }
        else -> emptyList()
    }
}
// kode kelima
