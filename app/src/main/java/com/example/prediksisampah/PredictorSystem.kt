package com.example.prediksisampah

// code ketiga

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class PredictorSystem(context: Context) {
    private var interpreter: Interpreter? = null

    /** Jumlah input yang diminta model (best_model.tflite = 109). 0 jika model gagal dimuat. */
    var jumlahInputModel: Int = 0
        private set

    /** Pesan error terakhir (null jika semuanya normal). Ditampilkan di layar hasil. */
    var pesanError: String? = null
        private set

    init {
        try {
            // Inisialisasi model saat class dipanggil
            val model = loadModelFile(context, MODEL_FILE)
            val options = Interpreter.Options()
            interpreter = Interpreter(model, options).also {
                val shape = it.getInputTensor(0).shape()
                jumlahInputModel = if (shape.size > 1) shape[1] else shape[0]
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing TFLite interpreter", e)
            pesanError = "Model $MODEL_FILE gagal dimuat: ${e.message}"
        }
    }

    // Fungsi untuk memuat file dari folder assets
    private fun loadModelFile(context: Context, modelName: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    // Fungsi untuk mendapatkan prediksi
    fun getPrediction(userFeatures: Array<Any>): FloatArray {
        val currentInterpreter = interpreter ?: run {
            Log.w(TAG, "Interpreter is not initialized")
            return FloatArray(0)
        }

        return try {
            // Jumlah fitur harus sama persis dengan input model (tidak diam-diam dipotong/ditambah nol)
            if (userFeatures.size != jumlahInputModel) {
                pesanError = "Model meminta $jumlahInputModel input, tetapi aplikasi menyiapkan ${userFeatures.size}."
                Log.e(TAG, pesanError!!)
                return FloatArray(0)
            }

            val outputShape = currentInterpreter.getOutputTensor(0).shape()
            val outputSize = if (outputShape.isNotEmpty()) outputShape.last() else 1
            val output = arrayOf(FloatArray(outputSize))

            val features = FloatArray(userFeatures.size) { i ->
                when (val v = userFeatures[i]) {
                    is Number -> v.toFloat()
                    is String -> v.toFloatOrNull() ?: 0.0f
                    else -> 0.0f
                }
            }

            currentInterpreter.run(arrayOf(features), output)
            pesanError = null
            output[0]
        } catch (e: Exception) {
            Log.e(TAG, "Error running inference", e)
            pesanError = "Gagal menjalankan model: ${e.message}"
            FloatArray(0)
        }
    }

    // Selalu tutup interpreter untuk menghindari kebocoran memori (memory leak)
    fun close() {
        try {
            interpreter?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error closing interpreter", e)
        }
        interpreter = null
    }

    companion object {
        private const val TAG = "PredictorSystem"
        const val MODEL_FILE = "best_model.tflite"
    }
}

// code ketiga
