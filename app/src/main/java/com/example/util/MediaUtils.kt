package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import com.example.localization.AppStrings
import com.example.localization.ArabicAppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

enum class AttachmentMediaType {
    IMAGE,
    AUDIO,
    PDF,
    VIDEO,
    OTHER
}

data class AttachmentItem(
    val uri: Uri,
    val type: AttachmentMediaType,
    val mimeType: String,
    val name: String,
    val sizeText: String,
    val durationSeconds: Int? = null
)

object MediaUtils {

    fun getMediaType(mimeType: String?): AttachmentMediaType {
        if (mimeType == null) return AttachmentMediaType.OTHER
        return when {
            mimeType.startsWith("image/") -> AttachmentMediaType.IMAGE
            mimeType.startsWith("audio/") -> AttachmentMediaType.AUDIO
            mimeType == "application/pdf" || mimeType.contains("pdf") -> AttachmentMediaType.PDF
            mimeType.startsWith("video/") -> AttachmentMediaType.VIDEO
            else -> AttachmentMediaType.OTHER
        }
    }

    fun getFileName(context: Context, uri: Uri): String {
        var name = "file"
        try {
            if (uri.scheme == "content") {
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            name = it.getString(nameIndex) ?: name
                        }
                    }
                }
            } else {
                uri.lastPathSegment?.let { name = it }
            }
        } catch (_: Exception) {}
        return name
    }

    fun getFileSize(context: Context, uri: Uri): Long {
        var size: Long = 0
        try {
            if (uri.scheme == "content") {
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIndex != -1) {
                            size = it.getLong(sizeIndex)
                        }
                    }
                }
            }
            if (size <= 0) {
                context.contentResolver.openInputStream(uri)?.use {
                    size = it.available().toLong()
                }
            }
        } catch (_: Exception) {}
        return size
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
            kb >= 1.0 -> String.format(java.util.Locale.US, "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    suspend fun uriToBase64(context: Context, uri: Uri): Pair<String, String>? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            var mimeType = contentResolver.getType(uri) ?: "application/octet-stream"

            // Normalize mime type based on extension if octet-stream
            val fileName = getFileName(context, uri).lowercase()
            if (mimeType == "application/octet-stream") {
                mimeType = when {
                    fileName.endsWith(".pdf") -> "application/pdf"
                    fileName.endsWith(".mp3") -> "audio/mp3"
                    fileName.endsWith(".m4a") -> "audio/mp4"
                    fileName.endsWith(".wav") -> "audio/wav"
                    fileName.endsWith(".mp4") -> "video/mp4"
                    fileName.endsWith(".mov") -> "video/quicktime"
                    fileName.endsWith(".png") -> "image/png"
                    fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") -> "image/jpeg"
                    fileName.endsWith(".webp") -> "image/webp"
                    else -> mimeType
                }
            }

            val openStream: () -> java.io.InputStream? = {
                if (uri.scheme == "file") {
                    val path = uri.path
                    if (path != null) java.io.FileInputStream(java.io.File(path)) else null
                } else {
                    contentResolver.openInputStream(uri)
                }
            }

            // Image handling (scaled down to avoid excessive payload)
            if (mimeType.startsWith("image/")) {
                openStream()?.use { inputStream ->
                    val bitmap = BitmapFactory.decodeStream(inputStream) ?: return@withContext null
                    val scaledBitmap = scaleBitmapDown(bitmap, 1024)
                    val outputStream = ByteArrayOutputStream()
                    val format = if (mimeType.contains("png")) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                    scaledBitmap.compress(format, 85, outputStream)
                    val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                    return@withContext Pair(base64, mimeType)
                }
            }

            // Audio, Video, PDF handling: read stream directly
            openStream()?.use { inputStream ->
                val buffer = ByteArrayOutputStream()
                val data = ByteArray(16384)
                var nRead: Int
                // Limit to 20MB for safety
                var totalRead = 0
                val maxLimit = 20 * 1024 * 1024

                while (inputStream.read(data, 0, data.size).also { nRead = it } != -1) {
                    buffer.write(data, 0, nRead)
                    totalRead += nRead
                    if (totalRead > maxLimit) break
                }
                buffer.flush()
                val bytes = buffer.toByteArray()
                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                return@withContext Pair(base64, mimeType)
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val originalWidth = bitmap.width
        val originalHeight = bitmap.height
        val maxOriginal = max(originalWidth, originalHeight)
        if (maxOriginal <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / maxOriginal
        val newWidth = (originalWidth * scale).toInt()
        val newHeight = (originalHeight * scale).toInt()
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    fun saveBase64ImageToCache(context: Context, base64Data: String, prefix: String = "ai_image"): String? {
        return try {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            val dir = java.io.File(context.cacheDir, "ai_images").apply { mkdirs() }
            val file = java.io.File(dir, "${prefix}_${System.currentTimeMillis()}.png")
            java.io.FileOutputStream(file).use { it.write(bytes) }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun saveBitmapToCache(context: Context, bitmap: Bitmap, prefix: String = "ai_art"): String? {
        return try {
            val dir = java.io.File(context.cacheDir, "ai_images").apply { mkdirs() }
            val file = java.io.File(dir, "${prefix}_${System.currentTimeMillis()}.png")
            java.io.FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun createArtisticImageBitmap(
        prompt: String,
        style: String = "Realistic",
        strings: AppStrings = ArabicAppStrings
    ): Bitmap {
        val width = 800
        val height = 800
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)

        val hash = (prompt + style).hashCode()
        val r1 = (hash and 0xFF0000 shr 16).coerceIn(40, 240)
        val g1 = (hash and 0x00FF00 shr 8).coerceIn(40, 240)
        val b1 = (hash and 0x0000FF).coerceIn(40, 240)

        val r2 = (255 - r1).coerceIn(30, 220)
        val g2 = (255 - g1).coerceIn(30, 220)
        val b2 = (255 - b1).coerceIn(30, 220)

        val shader = android.graphics.LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(
                android.graphics.Color.rgb(r1, g1, b1),
                android.graphics.Color.rgb((r1 + r2) / 2, (g1 + g2) / 2, (b1 + b2) / 2),
                android.graphics.Color.rgb(r2, g2, b2)
            ),
            null,
            android.graphics.Shader.TileMode.CLAMP
        )

        val paint = android.graphics.Paint().apply {
            this.shader = shader
            isAntiAlias = true
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Draw decorative celestial geometric AI patterns
        val patternPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.argb(70, 255, 255, 255)
            this.style = android.graphics.Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        for (i in 1..6) {
            canvas.drawCircle(width / 2f, height / 2f, i * 65f, patternPaint)
        }

        // Draw style and prompt watermark
        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 34f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
            setShadowLayer(8f, 2f, 2f, android.graphics.Color.BLACK)
        }
        canvas.drawText("✨ Chat Flash AI Studio", width / 2f, height / 2f - 40f, textPaint)

        val subPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.argb(230, 255, 255, 255)
            textSize = 24f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            setShadowLayer(6f, 1f, 1f, android.graphics.Color.BLACK)
        }
        val shortPrompt = if (prompt.length > 36) prompt.take(34) + "..." else prompt
        canvas.drawText("\"$shortPrompt\"", width / 2f, height / 2f + 20f, subPaint)
        canvas.drawText("${strings.style}: $style", width / 2f, height / 2f + 70f, subPaint)

        return bitmap
    }

    /**
     * Saves an image directly into the device's Pictures / Gallery folder (MediaStore).
     */
    fun saveImageToGallery(context: Context, imageUri: Uri): Boolean {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = if (imageUri.scheme == "file") {
                java.io.FileInputStream(java.io.File(imageUri.path ?: ""))
            } else {
                contentResolver.openInputStream(imageUri)
            } ?: return false

            val filename = "ChatFlash_${System.currentTimeMillis()}.jpg"
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/ChatFlash")
                    put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val itemUri = contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false

            contentResolver.openOutputStream(itemUri)?.use { out ->
                inputStream.copyTo(out)
                out.flush()
            }
            inputStream.close()

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                values.clear()
                values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(itemUri, values, null, null)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Saves a video directly into the device's Movies / Gallery folder (MediaStore).
     */
    fun saveVideoToGallery(context: Context, videoUri: Uri): Boolean {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = if (videoUri.scheme == "file") {
                java.io.FileInputStream(java.io.File(videoUri.path ?: ""))
            } else {
                contentResolver.openInputStream(videoUri)
            } ?: return false

            val filename = "ChatFlash_Video_${System.currentTimeMillis()}.mp4"
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Video.Media.DISPLAY_NAME, filename)
                put(android.provider.MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    put(android.provider.MediaStore.Video.Media.RELATIVE_PATH, android.os.Environment.DIRECTORY_MOVIES + "/ChatFlash")
                    put(android.provider.MediaStore.Video.Media.IS_PENDING, 1)
                }
            }

            val itemUri = contentResolver.insert(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false

            contentResolver.openOutputStream(itemUri)?.use { out ->
                inputStream.copyTo(out)
                out.flush()
            }
            inputStream.close()

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                values.clear()
                values.put(android.provider.MediaStore.Video.Media.IS_PENDING, 0)
                contentResolver.update(itemUri, values, null, null)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

