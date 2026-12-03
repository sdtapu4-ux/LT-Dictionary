package com.example.core.ocr

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class OcrExtractionResult(
    val fullText: String,
    val words: List<String>
)

class OcrTextExtractor {
    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun extractFromBitmap(bitmap: Bitmap): OcrExtractionResult {
        val image = InputImage.fromBitmap(bitmap, 0)
        return processImage(image)
    }

    suspend fun extractFromUri(context: Context, uri: Uri): OcrExtractionResult {
        val image = InputImage.fromFilePath(context, uri)
        return processImage(image)
    }

    private suspend fun processImage(image: InputImage): OcrExtractionResult =
        suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val raw = visionText.text.trim()
                    val tokens = raw.split(Regex("[\\s,.;:!?\"'()\\[\\]{}]+"))
                        .map { it.trim() }
                        .filter { it.length >= 2 }
                        .distinct()
                    if (cont.isActive) {
                        cont.resume(OcrExtractionResult(fullText = raw, words = tokens))
                    }
                }
                .addOnFailureListener { error ->
                    if (cont.isActive) {
                        cont.resumeWithException(error)
                    }
                }
        }
}
