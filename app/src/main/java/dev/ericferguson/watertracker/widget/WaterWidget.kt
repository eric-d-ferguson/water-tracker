package dev.ericferguson.watertracker.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.ericferguson.watertracker.MainActivity

/**
 * The "progress bar" widget: today's total, a progress bar, and two quick-add buttons. On one
 * row it sits in a line; given more height (the lock screen places it at about 4x3) the buttons
 * move under the bar and grow, so the widget doesn't look like a stretched strip.
 */
class WaterWidget : GlanceAppWidget() {
    // Exact so the layout can read the real size and switch to the stacked layout.
    override val sizeMode = SizeMode.Exact

    // Roughly a 4x1 cell on a phone, so the picker preview has realistic proportions.
    override val previewSizeMode = SizeMode.Responsive(setOf(DpSize(320.dp, 72.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideWaterContent(context) { state -> BarContent(state) }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideWaterPreview(context) { state -> BarContent(state) }
    }
}

class WaterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WaterWidget()
}

/** Heights from here up get the stacked layout; a one-row widget is well under it. */
private val STACKED_MIN_HEIGHT = 110.dp

@Composable
private fun BarContent(state: WidgetState) {
    val unit = state.unit
    val label = if (state.goalMet) {
        "${unit.format(state.totalMl)} · Goal reached!"
    } else {
        "${unit.fromMl(state.totalMl)} / ${unit.format(state.goalMl)}"
    }
    if (LocalSize.current.height >= STACKED_MIN_HEIGHT) {
        StackedBar(state, label)
    } else {
        RowBar(state, label)
    }
}

@Composable
private fun RowBar(state: WidgetState, label: String) {
    val unit = state.unit
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(24.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        // Tapping the text or bar opens the app.
        Column(modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity<MainActivity>())) {
            Text(
                text = label,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Spacer(GlanceModifier.height(6.dp))
            LinearProgressIndicator(
                progress = state.progress,
                color = GlanceTheme.colors.primary,
                backgroundColor = GlanceTheme.colors.primaryContainer,
                modifier = GlanceModifier.fillMaxWidth().height(8.dp).cornerRadius(4.dp),
            )
        }
        Spacer(GlanceModifier.width(12.dp))
        AddButton(state.buttons.firstMl, unit, GlanceModifier.size(width = 56.dp, height = 40.dp))
        Spacer(GlanceModifier.width(8.dp))
        AddButton(state.buttons.secondMl, unit, GlanceModifier.size(width = 56.dp, height = 40.dp))
    }
}

@Composable
private fun StackedBar(state: WidgetState, label: String) {
    val unit = state.unit
    Column(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(24.dp)
            .padding(16.dp),
    ) {
        // Tapping the text or bar opens the app.
        Column(modifier = GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>())) {
            Text(
                text = label,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Spacer(GlanceModifier.height(10.dp))
            LinearProgressIndicator(
                progress = state.progress,
                color = GlanceTheme.colors.primary,
                backgroundColor = GlanceTheme.colors.primaryContainer,
                modifier = GlanceModifier.fillMaxWidth().height(12.dp).cornerRadius(6.dp),
            )
        }
        Spacer(GlanceModifier.height(16.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            AddButton(state.buttons.firstMl, unit, GlanceModifier.defaultWeight().height(48.dp), fontSize = 18.sp)
            Spacer(GlanceModifier.width(12.dp))
            AddButton(state.buttons.secondMl, unit, GlanceModifier.defaultWeight().height(48.dp), fontSize = 18.sp)
        }
    }
}
