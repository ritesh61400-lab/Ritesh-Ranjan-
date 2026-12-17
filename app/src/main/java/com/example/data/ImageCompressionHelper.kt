package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class ImagePickResult {
    data class Success(val dataUri: String, val sizeKb: Int) : ImagePickResult()
    data class TooLargeOrFailed(val message: String) : ImagePickResult()
}

object ImageCompressionHelper {

    private const val MAX_DIMENSION_PX = 600
    private const val MAX_BASE64_CHARS = 260_000 // ~195 KB binary JPEG limit

    suspend fun compressUriToDataUri(context: Context, uri: Uri): ImagePickResult =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.applicationContext.contentResolver
                val boundsOptions = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOptions)
                }

                if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                    return@withContext ImagePickResult.TooLargeOrFailed(
                        "Could not read the selected image file. Please try another photo."
                    )
                }

                val sampleSize = calculateInSampleSize(
                    boundsOptions.outWidth,
                    boundsOptions.outHeight,
                    MAX_DIMENSION_PX,
                    MAX_DIMENSION_PX
                )

                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }

                val decoded = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
                } ?: return@withContext ImagePickResult.TooLargeOrFailed(
                    "Unable to decode the selected image."
                )

                val scaled = scaleBitmapIfNeeded(decoded, MAX_DIMENSION_PX)
                if (scaled !== decoded) {
                    decoded.recycle()
                }

                var encoded: String? = null
                var byteLength = 0
                for (quality in listOf(75, 55, 40)) {
                    val baos = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                    val bytes = baos.toByteArray()
                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    if (b64.length <= MAX_BASE64_CHARS) {
                        encoded = "data:image/jpeg;base64,$b64"
                        byteLength = bytes.size
                        break
                    }
                }
                scaled.recycle()

                if (encoded == null) {
                    ImagePickResult.TooLargeOrFailed(
                        "This image is too large for local storage even after compression. Please pick a smaller image or paste an image URL."
                    )
                } else {
                    ImagePickResult.Success(
                        dataUri = encoded,
                        sizeKb = (byteLength / 1024).coerceAtLeast(1)
                    )
                }
            } catch (_: OutOfMemoryError) {
                ImagePickResult.TooLargeOrFailed(
                    "This image requires too much memory to process. Please select a smaller photo."
                )
            } catch (_: Exception) {
                ImagePickResult.TooLargeOrFailed(
                    "Could not process the selected image. Please try another photo."
                )
            }
        }

    fun decodeDataUriBytes(dataUri: String?): ByteArray? {
        if (dataUri.isNullOrBlank() || !dataUri.startsWith("data:image/")) return null
        return try {
            val commaIndex = dataUri.indexOf(',')
            if (commaIndex == -1 || commaIndex + 1 >= dataUri.length) return null
            val b64 = dataUri.substring(commaIndex + 1)
            Base64.decode(b64, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(
        width: Int,
        height: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDim && height <= maxDim) return bitmap
        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (width >= height) {
            targetWidth = maxDim
            targetHeight = (maxDim / ratio).toInt().coerceAtLeast(1)
        } else {
            targetHeight = maxDim
            targetWidth = (maxDim * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }
}
