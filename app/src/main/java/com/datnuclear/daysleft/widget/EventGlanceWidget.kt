package com.datnuclear.daysleft.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import kotlinx.coroutines.flow.first
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.width
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.datnuclear.daysleft.MainActivity
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.data.DaysLeftDatabase
import com.datnuclear.daysleft.data.ImageStore
import com.datnuclear.daysleft.data.toSnapshot
import com.datnuclear.daysleft.domain.CountCopy
import com.datnuclear.daysleft.domain.DateMath
import com.datnuclear.daysleft.domain.EventSnapshot
import com.datnuclear.daysleft.domain.EventSorting
import com.datnuclear.daysleft.domain.FreeTier
import com.datnuclear.daysleft.domain.NumberStyle
import com.datnuclear.daysleft.domain.Theme
import com.datnuclear.daysleft.domain.ThemeFont
import com.datnuclear.daysleft.domain.parseHexColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId

/**
 * Glance cannot draw arbitrary SwiftUI-style effects. Sunset uses a small
 * pre-rendered gradient bitmap. The other themes use a solid field plus an
 * accent, which is the stable equivalent of the iOS designs.
 */
open class EventGlanceWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(110.dp, 110.dp),
            DpSize(250.dp, 110.dp),
            DpSize(250.dp, 250.dp),
        ),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val model = withContext(Dispatchers.IO) { load(context, id) }
        provideContent { WidgetBody(model) }
    }

    private suspend fun load(context: Context, id: GlanceId): WidgetModel {
        return try {
            val database = DaysLeftDatabase.get(context)
            val zone = ZoneId.systemDefault()
            val now = Instant.now()
            val events = EventSorting.nearestFirst(
                database.events().getAll().map { it.toSnapshot() },
                now,
                zone,
            )
            val boundId = try {
                WidgetSchedule(context, database).boundEventId(id)
            } catch (_: Exception) {
                null
            }
            val selected = events.firstOrNull { it.id == boundId } ?: events.firstOrNull()
            WidgetModel(
                selected = selected,
                events = events,
                isPro = settingsPro(context),
                zoneId = zone.id,
                nowMillis = now.toEpochMilli(),
            )
        } catch (_: Exception) {
            WidgetModel(null, emptyList(), false, ZoneId.systemDefault().id, System.currentTimeMillis())
        }
    }
}

class SmallGlanceWidget : EventGlanceWidget()
class MediumGlanceWidget : EventGlanceWidget()
class LargeGlanceWidget : EventGlanceWidget()

data class WidgetModel(
    val selected: EventSnapshot?,
    val events: List<EventSnapshot>,
    val isPro: Boolean,
    val zoneId: String,
    val nowMillis: Long,
)

@Composable
private fun WidgetBody(model: WidgetModel) {
    val size = LocalSize.current
    val large = size.width >= 180.dp && size.height >= 180.dp
    if (model.events.isEmpty() || model.selected == null) {
        EmptyWidget()
        return
    }
    if (large && !FreeTier.canUseLargeWidget(model.isPro)) {
        LockedLarge(model.selected, model)
        return
    }
    if (large) {
        Column(
            modifier = GlanceModifier.fillMaxSize()
                .background(ColorProvider(Color(parseHexColor(Theme.byId(model.events.first().themeId).backgroundHexes.first()))))
                .cornerRadius(20.dp)
                .padding(8.dp),
        ) {
            model.events.take(4).forEach { event ->
                Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    EventLine(event, model, compact = true, expand = false)
                }
            }
        }
    } else {
        EventLine(model.selected, model, compact = size.height < 140.dp, expand = true)
    }
}

@Composable
private fun EventLine(event: EventSnapshot, model: WidgetModel, compact: Boolean, expand: Boolean = true) {
    val zone = ZoneId.of(model.zoneId)
    val now = Instant.ofEpochMilli(model.nowMillis)
    val result = DateMath.evaluate(event, now, zone)
    val theme = visibleTheme(event, model.isPro)
    val description = CountCopy.accessibility(event, result)
    Box(
        modifier = cardModifier(event, open = true, expand = expand)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.CenterStart,
    ) {
        ThemeBackground(theme, event)
        Column(modifier = GlanceModifier.fillMaxSize().padding(if (compact) 10.dp else 14.dp)) {
            Text(
                text = listOfNotNull(event.emoji, event.title).joinToString(" "),
                style = TextStyle(color = ColorProvider(Color(parseHexColor(theme.secondaryHex))), fontSize = 12.sp),
                maxLines = 1,
            )
            Text(
                text = CountCopy.heroNumber(result),
                style = TextStyle(
                    color = ColorProvider(Color(parseHexColor(theme.primaryHex))),
                    fontSize = if (theme.numberStyle == NumberStyle.POSTER) 42.sp else 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (theme.font == ThemeFont.SERIF) FontFamily.Serif else FontFamily.SansSerif,
                ),
                maxLines = 1,
            )
            Text(
                text = CountCopy.unitText(result, event.category),
                style = TextStyle(color = ColorProvider(Color(parseHexColor(theme.secondaryHex))), fontSize = 12.sp),
                maxLines = 1,
            )
            if (!compact && theme.numberStyle == NumberStyle.PROGRESS) {
                val fraction = DateMath.progress(event.createdAt, event.targetDate, now).toFloat().coerceIn(0.08f, 1f)
                val width = (LocalSize.current.width - 28.dp) * fraction
                Box(
                    modifier = GlanceModifier.padding(top = 8.dp).width(width).height(6.dp)
                        .background(ColorProvider(Color(parseHexColor(theme.accentHex)))),
                ) {}
            }
        }
    }
}

@Composable
private fun ThemeBackground(theme: Theme, event: EventSnapshot) {
    val context = LocalContext.current
    val photo = event.backgroundImagePath?.let { path ->
        decodeWidgetBitmap(File(context.filesDir, path))
    }
    if (photo != null) {
        Image(
            provider = ImageProvider(photo),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        return
    }
    if (theme.backgroundHexes.size >= 3) {
        Image(
            provider = ImageProvider(gradientBitmap(theme.id, theme.backgroundHexes)),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
    }
}

@Composable
private fun EmptyWidget() {
    val context = LocalContext.current
    Box(
        modifier = GlanceModifier.fillMaxSize()
            .background(ColorProvider(Color(0xFF1C1917)))
            .cornerRadius(20.dp)
            .clickable(actionStartActivity(appIntent(context, null)))
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = context.getString(R.string.widget_empty),
            style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp),
        )
    }
}

@Composable
private fun LockedLarge(event: EventSnapshot, model: WidgetModel) {
    Column(modifier = GlanceModifier.fillMaxSize()) {
        EventLine(event, model, compact = false)
        Text(
            text = LocalContext.current.getString(R.string.widget_large_locked),
            modifier = GlanceModifier.padding(8.dp),
            style = TextStyle(color = ColorProvider(Color.White), fontSize = 12.sp),
            maxLines = 2,
        )
    }
}

@Composable
private fun cardModifier(event: EventSnapshot, open: Boolean, expand: Boolean = true): GlanceModifier {
    val context = LocalContext.current
    val theme = Theme.byId(event.themeId)
    var modifier = (if (expand) GlanceModifier.fillMaxSize() else GlanceModifier.fillMaxSize())
        .background(ColorProvider(Color(parseHexColor(theme.backgroundHexes.first()))))
        .cornerRadius(if (expand) 20.dp else 12.dp)
    if (open) {
        modifier = modifier.clickable(actionStartActivity(appIntent(context, event.id)))
    }
    return modifier
}

private fun appIntent(context: Context, eventId: String?): Intent {
    val uri = if (eventId == null) "daysleft://list" else "daysleft://event/$eventId"
    return Intent(context, MainActivity::class.java).apply {
        data = Uri.parse(uri)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
}

private fun visibleTheme(event: EventSnapshot, isPro: Boolean): Theme {
    val theme = Theme.byId(event.themeId)
    return if (FreeTier.canUseTheme(theme.isPremium, isPro)) theme else Theme.sunset
}

private fun decodeWidgetBitmap(file: File): Bitmap? {
    if (!file.exists()) return null
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val sample = sampleSize(bounds.outWidth, bounds.outHeight, ImageStore.WIDGET_EDGE)
        BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
    } catch (_: Exception) {
        null
    }
}

private fun sampleSize(width: Int, height: Int, maxEdge: Int): Int {
    var sample = 1
    while (width / sample > maxEdge * 2 || height / sample > maxEdge * 2) sample *= 2
    return sample
}

private fun gradientBitmap(id: String, hexes: List<String>): Bitmap {
    synchronized(gradientCache) {
        gradientCache[id]?.let { return it }
        val bitmap = Bitmap.createBitmap(8, 64, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                8f,
                64f,
                hexes.map { parseHexColor(it) }.toIntArray(),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        Canvas(bitmap).drawRect(0f, 0f, 8f, 64f, paint)
        gradientCache[id] = bitmap
        return bitmap
    }
}

private val gradientCache = HashMap<String, Bitmap>()

open class CleanupReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget get() = EventGlanceWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val pending = goAsync()
        Thread {
            try {
                val dao = DaysLeftDatabase.get(context).widgets()
                kotlinx.coroutines.runBlocking {
                    appWidgetIds.forEach { dao.delete(it) }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}

class SmallWidgetReceiver : CleanupReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmallGlanceWidget()
}

class MediumWidgetReceiver : CleanupReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MediumGlanceWidget()
}

class LargeWidgetReceiver : CleanupReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LargeGlanceWidget()
}

private suspend fun settingsPro(context: Context): Boolean {
    val entry = dagger.hilt.android.EntryPointAccessors.fromApplication(
        context.applicationContext,
        WidgetSettingsEntry::class.java,
    )
    return entry.settings().isPro.first()
}

@dagger.hilt.EntryPoint
@dagger.hilt.InstallIn(dagger.hilt.components.SingletonComponent::class)
interface WidgetSettingsEntry {
    fun settings(): com.datnuclear.daysleft.data.SettingsStore
}
