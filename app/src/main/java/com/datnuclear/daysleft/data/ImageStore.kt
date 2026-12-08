package com.datnuclear.daysleft.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class ImageStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun saveBackground(source: Uri): String? {
        val decoded = decode(source) ?: return null
        val scaled = scaleDown(decoded, MAX_EDGE)
        if (scaled !== decoded) decoded.recycle()
        val directory = File(context.filesDir, "backgrounds").apply { mkdirs() }
        val file = File(directory, "${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { stream ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        }
        if (scaled !== decoded) scaled.recycle()
        return "backgrounds/${file.name}"
    }

    fun delete(relativePath: String?) {
        if (relativePath.isNullOrBlank()) return
        File(context.filesDir, relativePath).delete()
    }

    fun file(relativePath: String?): File? {
        if (relativePath.isNullOrBlank()) return null
        val file = File(context.filesDir, relativePath)
        return file.takeIf { it.exists() }
    }

    private fun decode(source: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= 28) {
                val decoderSource = ImageDecoder.createSource(context.contentResolver, source)
                ImageDecoder.decodeBitmap(decoderSource) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = false
                }
            } else {
                context.contentResolver.openInputStream(source)?.use { input ->
                    val bytes = input.readBytes()
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
                    val orientation = ExifInterface(bytes.inputStream()).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL,
                    )
                    applyExif(bitmap, orientation)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun applyExif(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }

    private fun scaleDown(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxEdge) return bitmap
        val scale = maxEdge.toFloat() / longest
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    companion object {
        const val MAX_EDGE = 1000
        const val WIDGET_EDGE = 400
    }
}
