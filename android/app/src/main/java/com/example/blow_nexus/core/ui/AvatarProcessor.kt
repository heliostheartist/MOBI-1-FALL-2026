package com.example.blow_nexus.core.ui

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

/** Thu nhỏ và nén ảnh chọn từ máy về JPEG ≤ 2 MB (giới hạn của server) trước khi tải lên. */
object AvatarProcessor {
    private const val MAX_SIDE = 1024
    const val MAX_BYTES = 2 * 1024 * 1024

    /** @return null nếu không đọc được ảnh. Chạy trên luồng nền (đọc file, nén ảnh). */
    fun toJpeg(resolver: ContentResolver, uri: Uri): ByteArray? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null
        else {
            var sample = 1
            while (bounds.outWidth / sample > MAX_SIDE * 2 || bounds.outHeight / sample > MAX_SIDE * 2) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            decoded?.let { compress(scaleDown(it)) }
        }
    } catch (e: Exception) {
        null
    }

    private fun scaleDown(src: Bitmap): Bitmap {
        val longest = maxOf(src.width, src.height)
        if (longest <= MAX_SIDE) return src
        val f = MAX_SIDE.toFloat() / longest
        return Bitmap.createScaledBitmap(src, (src.width * f).toInt(), (src.height * f).toInt(), true)
    }

    private fun compress(bmp: Bitmap): ByteArray? {
        var q = 90
        while (q >= 40) {
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, q, out)
            if (out.size() <= MAX_BYTES) return out.toByteArray()
            q -= 10
        }
        return null
    }
}
