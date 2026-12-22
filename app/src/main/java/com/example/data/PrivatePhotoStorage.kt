package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class PhotoVaultFolder(val dirName: String, val tagLabel: String) {
    CUSTOMERS("pelanggan", "Pelanggan"),
    ASSETS("aset", "Aset"),
    CAPITALS("modal", "Modal"),
    SUPPLIES("bahan", "Produk/Bahan"),
    STAFF("karyawan", "Karyawan")
}

object PrivatePhotoStorage {

    private const val VAULT_ROOT = "private_vault"
    private const val CAMERA_TMP_DIR = "camera_tmp"
    private const val MAX_OUTPUT_EDGE_PX = 1600
    private val idLocale = Locale.forLanguageTag("id-ID")

    private fun vaultRootDir(context: Context): File {
        return File(context.filesDir, VAULT_ROOT).apply {
            if (!exists()) mkdirs()
            val noMedia = File(this, ".nomedia")
            if (!noMedia.exists()) runCatching { noMedia.createNewFile() }
        }
    }

    private fun folderDir(context: Context, folder: PhotoVaultFolder): File {
        return File(vaultRootDir(context), folder.dirName).apply {
            if (!exists()) mkdirs()
        }
    }

    fun createTempCameraCapture(context: Context): Pair<File, Uri> {
        val dir = File(context.cacheDir, CAMERA_TMP_DIR).apply { mkdirs() }
        val file = File(dir, "cap_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return file to uri
    }

    suspend fun saveWatermarkedFromTempFile(
        context: Context,
        tempFile: File,
        folder: PhotoVaultFolder,
        itemLabel: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!tempFile.exists() || tempFile.length() == 0L) {
                return@withContext Result.failure(IllegalStateException("Foto dari kamera tidak ditemukan."))
            }
            val orientation = runCatching {
                ExifInterface(tempFile.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val raw = decodeSampledBitmap(tempFile.absolutePath, MAX_OUTPUT_EDGE_PX)
                ?: return@withContext Result.failure(IllegalStateException("Gagal membaca file foto."))
            val rotated = applyExifOrientation(raw, orientation)
            if (rotated !== raw) raw.recycle()

            val stamped = applyHardiSalonWatermark(rotated, folder, itemLabel)
            if (stamped !== rotated) rotated.recycle()

            val outFile = File(folderDir(context, folder), "${folder.dirName}_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                stamped.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            stamped.recycle()
            Result.success(outFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { if (tempFile.exists()) tempFile.delete() }
        }
    }

    suspend fun saveWatermarkedFromUri(
        context: Context,
        uri: Uri,
        folder: PhotoVaultFolder,
        itemLabel: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val tmpDir = File(context.cacheDir, CAMERA_TMP_DIR).apply { mkdirs() }
        val tmpFile = File(tmpDir, "pick_${UUID.randomUUID()}.jpg")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tmpFile).use { output -> input.copyTo(output) }
            } ?: return@withContext Result.failure(IllegalStateException("Tidak dapat membuka foto terpilih."))

            saveWatermarkedFromTempFile(context, tmpFile, folder, itemLabel)
        } catch (e: Exception) {
            runCatching { if (tmpFile.exists()) tmpFile.delete() }
            Result.failure(e)
        }
    }

    fun deletePhotoSafe(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val target = File(path).canonicalFile
            val vault = File(context.filesDir, VAULT_ROOT).canonicalFile
            if (target.path.startsWith(vault.path) && target.exists()) {
                target.delete()
            }
        }
    }

    fun loadBitmap(path: String, maxEdgePx: Int = 900): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching { decodeSampledBitmap(file.absolutePath, maxEdgePx) }.getOrNull()
    }

    private fun decodeSampledBitmap(path: String, reqMaxEdge: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var inSampleSize = 1
        while (maxOf(rawW, rawH) / inSampleSize > reqMaxEdge * 2) {
            inSampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(path, opts) ?: return null
        val longest = maxOf(decoded.width, decoded.height)
        if (longest <= reqMaxEdge) return decoded
        val scale = reqMaxEdge.toFloat() / longest.toFloat()
        val scaled = Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).toInt().coerceAtLeast(1),
            (decoded.height * scale).toInt().coerceAtLeast(1),
            true
        )
        if (scaled !== decoded) decoded.recycle()
        return scaled
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun applyHardiSalonWatermark(
        source: Bitmap,
        folder: PhotoVaultFolder,
        itemLabel: String,
        timestamp: Date = Date()
    ): Bitmap {
        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(out)
        val w = out.width.toFloat()
        val h = out.height.toFloat()
        val minDim = minOf(w, h)

        val dateFmt = SimpleDateFormat("dd MMM yyyy", idLocale)
        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)
        val dateText = dateFmt.format(timestamp)
        val timeText = "${timeFmt.format(timestamp)} WIB"
        val cleanItem = itemLabel.trim().take(42)
        val metaLine = if (cleanItem.isNotBlank()) "${folder.tagLabel}: $cleanItem" else folder.tagLabel

        // 1. Subtle diagonal center watermark to discourage unattributed cropping
        val diagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(36, 255, 255, 255)
            textSize = (minDim * 0.085f).coerceAtLeast(24f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.save()
        canvas.rotate(-24f, w / 2f, h / 2f)
        canvas.drawText("HARDI SALON", w / 2f, h / 2f, diagPaint)
        canvas.restore()

        // 2. Crisp dark translucent stamp strip at bottom with brand, date, month, year & exact time
        val pad = (w * 0.036f).coerceAtLeast(16f)
        val titleSize = (minDim * 0.052f).coerceAtLeast(20f)
        val dateSize = (minDim * 0.038f).coerceAtLeast(16f)
        val metaSize = (minDim * 0.032f).coerceAtLeast(14f)
        val barHeight = pad * 2.1f + titleSize + dateSize + metaSize + pad * 0.55f
        val barTop = (h - barHeight).coerceAtLeast(0f)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(188, 22, 18, 16)
        }
        canvas.drawRect(RectF(0f, barTop, w, h), bgPaint)

        // Gold accent top line on the stamp bar
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(218, 175, 110)
            strokeWidth = (minDim * 0.006f).coerceAtLeast(3f)
        }
        canvas.drawLine(0f, barTop, w, barTop, accentPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 214, 162)
            textSize = titleSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = dateSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 240, 232, 224)
            textSize = metaSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 218, 175, 110)
            textSize = metaSize * 0.92f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val y1 = barTop + pad * 0.85f + titleSize
        val y2 = y1 + pad * 0.28f + dateSize
        val y3 = y2 + pad * 0.22f + metaSize

        canvas.drawText("HARDI SALON", pad, y1, brandPaint)
        canvas.drawText("ARSIP PRIVAT", w - pad, y1, badgePaint)
        canvas.drawText("$dateText  ·  $timeText", pad, y2, datePaint)
        canvas.drawText(metaLine, pad, y3, metaPaint)

        return out
    }
}
