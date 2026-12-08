package com.datnuclear.daysleft.sharing

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.domain.CountCopy
import com.datnuclear.daysleft.domain.DateMathResult
import com.datnuclear.daysleft.domain.EventSnapshot
import com.datnuclear.daysleft.domain.Theme
import com.datnuclear.daysleft.domain.parseHexColor
import java.io.File
import java.io.FileOutputStream

object ShareRenderer {
    fun share(context: Context, event: EventSnapshot, result: DateMathResult, story: Boolean) {
        val width = 1080
        val height = if (story) 1920 else 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        draw(bitmap, event, result)
        val directory = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(directory, "daysleft-${event.id}.jpg")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        bitmap.recycle()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newRawUri("", uri)
        }
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_chooser)))
    }

    private fun draw(bitmap: Bitmap, event: EventSnapshot, result: DateMathResult) {
        val theme = Theme.byId(event.themeId)
        val canvas = Canvas(bitmap)
        val colors = theme.backgroundHexes.map { parseHexColor(it) }.toIntArray()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                bitmap.width.toFloat(),
                bitmap.height.toFloat(),
                if (colors.size == 1) intArrayOf(colors[0], colors[0]) else colors,
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat(), paint)
        val primary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseHexColor(theme.primaryHex)
            textAlign = Paint.Align.LEFT
            typeface = if (theme.font == com.datnuclear.daysleft.domain.ThemeFont.SERIF) Typeface.SERIF else Typeface.DEFAULT_BOLD
        }
        val secondary = Paint(primary).apply { color = parseHexColor(theme.secondaryHex) }
        val title = listOfNotNull(event.emoji, event.title).joinToString(" ")
        secondary.textSize = 54f
        canvas.drawText(title.take(48), 80f, bitmap.height * 0.38f, secondary)
        primary.textSize = 220f
        canvas.drawText(CountCopy.heroNumber(result), 80f, bitmap.height * 0.55f, primary)
        secondary.textSize = 64f
        canvas.drawText(CountCopy.unitText(result, event.category), 80f, bitmap.height * 0.63f, secondary)
        val breakdown = CountCopy.breakdown(result)
        if (breakdown.isNotBlank()) {
            secondary.textSize = 42f
            canvas.drawText(breakdown, 80f, bitmap.height * 0.70f, secondary)
        }
        secondary.textSize = 36f
        secondary.alpha = 180
        val mark = "DaysLeft"
        val markWidth = secondary.measureText(mark)
        canvas.drawText(mark, bitmap.width - markWidth - 64f, bitmap.height - 72f, secondary)
    }
}
