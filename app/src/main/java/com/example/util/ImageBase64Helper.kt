package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object ImageBase64Helper {

    private const val MAX_DIMENSION = 1024
    private const val JPEG_QUALITY = 76

    /**
     * Copies a selected or captured image URI into app cache, rotating per EXIF and resizing
     * to <=1024px so Base64 upload to Google Apps Script Drive stays compact and reliable.
     */
    fun copyAndCompressUriToCache(context: Context, uri: Uri): String? {
        return runCatching {
            val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val rotationDegrees = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
            }.getOrDefault(0f)

            val rotated = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
                    .also { if (it !== rawBitmap) rawBitmap.recycle() }
            } else {
                rawBitmap
            }

            val scaled = scaleDown(rotated, MAX_DIMENSION)
            if (scaled !== rotated) rotated.recycle()

            val dir = File(context.cacheDir, "photos").apply { mkdirs() }
            val outFile = File(dir, "sapu_photo_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            }
            scaled.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    /**
     * Encodes a local JPEG file into the exact data URL format expected by GAS regex:
     * /^data:(image\/\w+);base64,(.+)$/
     */
    fun filePathToDataUrl(path: String): String {
        return runCatching {
            val file = File(path)
            if (!file.exists()) return ""
            val bytes = file.readBytes()
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        }.getOrDefault("")
    }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = w.toFloat() / h.toFloat()
        val (targetW, targetH) = if (ratio > 1f) {
            maxDim to (maxDim / ratio).toInt().coerceAtLeast(1)
        } else {
            (maxDim * ratio).toInt().coerceAtLeast(1) to maxDim
        }
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    fun createCameraPhotoUri(context: Context): Uri {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val photoFile = File(dir, "cam_${System.currentTimeMillis()}.jpg")
        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }
}
