package com.nishanth.glance_sample


import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.Text
import androidx.glance.text.TextStyle

// Key for storing counter value
private val COUNT_KEY = intPreferencesKey("count")

// ✅ Counter Widget Implementation (no stateDefinition in constructor anymore)
class CounterWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            CounterWidgetContent()
        }
    }
}

@Composable
fun CounterWidgetContent() {
    // Read current counter value from Glance state
    val prefs = currentState<Preferences>()
    val count = prefs[COUNT_KEY] ?: 0

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(16.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
    ) {
        // Show the current count
        Text(
            text = "Counter: $count",
            style = TextStyle(
                fontSize = 18.sp
            )

        )

        Spacer(GlanceModifier.height(8.dp))

        // Button to increment counter
        Button(
            text = "Increment",
            onClick = actionRunCallback<IncrementAction>()
        )
        Spacer(modifier = GlanceModifier.width(8.dp))

        Button(
            text = "Reset",
            onClick = actionRunCallback<ResetAction>()
        )
    }
}

class ResetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[COUNT_KEY] = 0
            }
        }
        CounterWidget().update(context, glanceId)
    }
}

// ✅ Action that runs when button is clicked
class IncrementAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            val current = prefs[COUNT_KEY] ?: 0
            prefs.toMutablePreferences().apply {
                this[COUNT_KEY] = current + 1
            }
        }

        // Refresh widget
        CounterWidget().update(context, glanceId)
    }
}

// ✅ Receiver that hooks widget into Android system
class CounterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CounterWidget()
}



