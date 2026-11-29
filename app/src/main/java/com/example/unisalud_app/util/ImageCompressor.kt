package com.example.unisalud_app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

object ImageCompressor {
    fun compressUriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return null
            compressBitmapToBase64(originalBitmap)
        } catch (e: Exception) {
            null
        }
    }

    fun compressBytesToBase64(bytes: ByteArray): String? {
        return try {
            val originalBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            compressBitmapToBase64(originalBitmap)
        } catch (e: Exception) {
            null
        }
    }

    fun compressBitmapToBase64(originalBitmap: Bitmap): String {
        val maxDimension = 1024
        val width = originalBitmap.width
        val height = originalBitmap.height

        val scaledBitmap = if (width > maxDimension || height > maxDimension) {
            val ratio = width.toFloat() / height.toFloat()
            val newWidth: Int
            val newHeight: Int
            if (width > height) {
                newWidth = maxDimension
                newHeight = (maxDimension / ratio).toInt()
            } else {
                newHeight = maxDimension
                newWidth = (maxDimension * ratio).toInt()
            }
            Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true)
        } else {
            originalBitmap
        }

        var quality = 70
        var byteArray: ByteArray
        do {
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            byteArray = outputStream.toByteArray()
            quality -= 10
        } while (byteArray.size > 700 * 1024 && quality >= 20)

        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    fun base64ToBitmap(base64Str: String): Bitmap? {
        return try {
            val decodedBytes = Base64.decode(base64Str, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: Exception) {
            null
        }
    }
}
