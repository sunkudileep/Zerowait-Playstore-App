package com.example.utils

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

class QrCodeAnalyzer(
    private val onQrCodeScanned: (String) -> Unit,
    private val debounceIntervalMs: Long = 2000L
) : ImageAnalysis.Analyzer {

    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()

    private val scanner = BarcodeScanning.getClient(options)

    private var lastScannedTimestamp: Long = 0L
    private var isScanningPaused: Boolean = false

    fun pauseScanning() {
        isScanningPaused = true
    }

    fun resumeScanning() {
        isScanningPaused = false
        lastScannedTimestamp = 0L
    }

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null && !isScanningPaused) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastScannedTimestamp < debounceIntervalMs) {
                imageProxy.close()
                return
            }

            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        val rawValue = barcode.rawValue
                        if (!rawValue.isNullOrBlank()) {
                            lastScannedTimestamp = System.currentTimeMillis()
                            Log.d("QrCodeAnalyzer", "Scanned QR code: $rawValue")
                            onQrCodeScanned(rawValue)
                            break
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("QrCodeAnalyzer", "Error scanning QR code with ML Kit", e)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
