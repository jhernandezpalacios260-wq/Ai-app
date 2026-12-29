package com.example.data.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.model.AspectRatioOption
import com.example.data.model.AvatarProfile
import com.example.data.model.VisualStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object MediaExporter {

    suspend fun renderStyledComposite(
        context: Context,
        avatar: AvatarProfile,
        style: VisualStyle,
        aspectRatio: AspectRatioOption,
        prompt: String,
        useAvatarPhoto: Boolean,
        variationSeed: Int = 0,
        addWatermark: Boolean = true
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = aspectRatio.widthPx
        val height = aspectRatio.heightPx
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // Base dark fill
        canvas.drawColor(Color.parseColor("#0B0E14"))

        // Load source artwork with center-crop
        val source = BitmapFactory.decodeResource(context.resources, avatar.imageRes)
        if (source != null) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            val colorMatrix = ColorMatrix().apply {
                setSaturation(style.saturation)
                val contrast = style.contrast + (variationSeed * 0.04f)
                val translate = (-0.5f * contrast + 0.5f) * 255f
                val contrastMatrix = ColorMatrix(
                    floatArrayOf(
                        contrast, 0f, 0f, 0f, translate,
                        0f, contrast, 0f, 0f, translate,
                        0f, 0f, contrast, 0f, translate,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                postConcat(contrastMatrix)
            }
            paint.colorFilter = ColorMatrixColorFilter(colorMatrix)

            // Center crop calculation
            val srcRatio = source.width.toFloat() / source.height.toFloat()
            val dstRatio = width.toFloat() / height.toFloat()
            val srcRect = if (srcRatio > dstRatio) {
                val cropW = (source.height * dstRatio).toInt()
                val x = ((source.width - cropW) / 2).coerceAtLeast(0)
                Rect(x, 0, x + cropW, source.height)
            } else {
                val cropH = (source.width / dstRatio).toInt()
                val y = ((source.height - cropH) / 2).coerceAtLeast(0)
                Rect(0, y, source.width, y + cropH)
            }
            paint.alpha = if (useAvatarPhoto) 255 else 185
            canvas.drawBitmap(source, srcRect, Rect(0, 0, width, height), paint)
            source.recycle()
        }

        // Apply cinematic style tint overlay
        val tintPaint = Paint().apply {
            val tintColor = style.tintHex.toInt()
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    tintColor,
                    Color.TRANSPARENT,
                    adjustAlpha(avatar.accentHex.toInt(), 0.28f + variationSeed * 0.06f)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), tintPaint)

        // Subtle atmospheric bokeh circles for non-avatar text mode or variations
        if (!useAvatarPhoto || variationSeed > 0) {
            val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val orbColors = intArrayOf(
                Color.parseColor("#6366F1"),
                Color.parseColor("#06B6D4"),
                Color.parseColor("#8B5CF6")
            )
            for (i in 0..2) {
                val cx = width * (0.2f + ((i * 0.31f + variationSeed * 0.17f) % 0.65f))
                val cy = height * (0.18f + ((i * 0.27f + variationSeed * 0.13f) % 0.55f))
                val r = width * (0.25f + i * 0.08f)
                orbPaint.shader = RadialGradient(
                    cx, cy, r,
                    adjustAlpha(orbColors[(i + variationSeed) % orbColors.size], 0.22f),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r, orbPaint)
            }
        }

        // Bottom vignette gradient for legible metadata badge
        val vignettePaint = Paint().apply {
            shader = LinearGradient(
                0f, height * 0.68f, 0f, height.toFloat(),
                Color.TRANSPARENT,
                Color.argb(215, 11, 14, 20),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, height * 0.68f, width.toFloat(), height.toFloat(), vignettePaint)

        // Subtle corner badge indicating style & sample mode
        val pad = width * 0.045f
        if (addWatermark) {
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(175, 15, 19, 28)
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(140, 99, 102, 241)
                setStyle(Paint.Style.STROKE)
                strokeWidth = 2f
            }
            val label = "LUNA AI · ${style.label.uppercase()} · EJEMPLO"
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = (width * 0.028f).coerceIn(18f, 34f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val textW = textPaint.measureText(label)
            val rect = RectF(pad, pad, pad + textW + pad * 1.1f, pad + textPaint.textSize * 2.1f)
            canvas.drawRoundRect(rect, 16f, 16f, badgePaint)
            canvas.drawRoundRect(rect, 16f, 16f, borderPaint)
            canvas.drawText(label, rect.left + pad * 0.55f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)
        }

        // Caption strip at bottom if prompt provided
        val snippet = prompt.trim().replace("\n", " ").take(68)
        if (snippet.isNotEmpty()) {
            val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(230, 243, 244, 246)
                textSize = (width * 0.03f).coerceIn(18f, 34f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val suffix = if (prompt.trim().length > 68) "…" else ""
            canvas.drawText("$snippet$suffix", pad, height - pad * 0.9f, captionPaint)
        }

        result
    }

    suspend fun saveBitmapToInternalAndGallery(
        context: Context,
        bitmap: Bitmap,
        filePrefix: String,
        exportToPublicGallery: Boolean
    ): Pair<String, Uri?> = withContext(Dispatchers.IO) {
        val fileName = "${filePrefix}_${System.currentTimeMillis()}.jpg"
        val dir = File(context.filesDir, "luna_creations").apply { mkdirs() }
        val localFile = File(dir, fileName)
        FileOutputStream(localFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }

        var publicUri: Uri? = null
        if (exportToPublicGallery && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LunaAI")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val inserted = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (inserted != null) {
                resolver.openOutputStream(inserted)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(inserted, values, null, null)
                publicUri = inserted
            }
        }

        localFile.absolutePath to publicUri
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (255 * factor).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
