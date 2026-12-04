package com.justtime.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.justtime.app.data.JustTimePreferences
import com.justtime.app.data.JustTimeSettings
import com.justtime.app.data.WidgetBackground
import com.justtime.app.ui.theme.JustTimeTheme
import com.justtime.app.widget.JustTimeWidgetProvider
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JustTimeTheme {
                SettingsScreen(
                    onSaved = {
                        JustTimeWidgetProvider.updateAllWidgetsNow(applicationContext)
                        JustTimeWidgetProvider.ensureServiceRunningIfWidgetsExist(applicationContext)
                    }
                )
            }
        }
    }
}

private val COLOR_OPTIONS = listOf(
    0xFFFFFFFF.toInt(), // White
    0xFF111111.toInt(), // Near-black
    0xFF8E8E93.toInt(), // Neutral gray
    0xFFE5C07B.toInt(), // Warm sand
    0xFF61AFEF.toInt()  // Soft blue
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(onSaved: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val zone = remember { ZoneId.systemDefault() }

    var loaded by remember { mutableStateOf(false) }
    var startMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var textSizeSp by remember { mutableFloatStateOf(JustTimePreferences.DEFAULT_TEXT_SIZE_SP) }
    var textColorArgb by remember { mutableIntStateOf(JustTimePreferences.DEFAULT_TEXT_COLOR_ARGB) }
    var background by remember { mutableStateOf(WidgetBackground.DARK) }
    var savedFeedback by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val current = JustTimePreferences.getSnapshot(context)
        startMillis = current.startTimestampMillis
        textSizeSp = current.textSizeSp
        textColorArgb = current.textColorArgb
        background = current.background
        loaded = true
    }

    val startDateTime = remember(startMillis) {
        LocalDateTime.ofInstant(Instant.ofEpochMilli(startMillis), zone)
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }

    Scaffold { innerPadding ->
        if (!loaded) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "JustTime",
                style = MaterialTheme.typography.headlineSmall
            )

            // Starting Date
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Starting date", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(startDateTime.toLocalDate().format(dateFormatter))
                }
            }

            // Starting Time
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Starting time", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(startDateTime.toLocalTime().format(timeFormatter))
                }
            }

            // Text Size
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Text size: ${textSizeSp.roundToInt()} sp",
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = textSizeSp,
                    onValueChange = {
                        textSizeSp = it
                        savedFeedback = false
                    },
                    valueRange = 14f..44f
                )
            }

            // Text Color
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Text color", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    COLOR_OPTIONS.forEach { argb ->
                        val selected = argb == textColorArgb
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else Color.Gray.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    textColorArgb = argb
                                    savedFeedback = false
                                }
                        )
                    }
                }
            }

            // Background
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Background", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WidgetBackground.entries.forEach { option ->
                        FilterChip(
                            selected = background == option,
                            onClick = {
                                background = option
                                savedFeedback = false
                            },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        JustTimePreferences.saveSettings(
                            context,
                            JustTimeSettings(
                                startTimestampMillis = startMillis,
                                textSizeSp = textSizeSp,
                                textColorArgb = textColorArgb,
                                background = background
                            )
                        )
                        onSaved()
                        savedFeedback = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (savedFeedback) "Saved" else "Save settings")
            }
        }
    }

    if (showDatePicker) {
        val initialUtcMillis = startDateTime.toLocalDate()
            .atStartOfDay(ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()
        val dateState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selected = dateState.selectedDateMillis
                        if (selected != null) {
                            val newDate = Instant.ofEpochMilli(selected)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            val updated = LocalDateTime.of(newDate, startDateTime.toLocalTime())
                            startMillis = updated.atZone(zone).toInstant().toEpochMilli()
                            savedFeedback = false
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = startDateTime.hour,
            initialMinute = startDateTime.minute,
            is24Hour = true
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(shape = RoundedCornerShape(16.dp), tonalElevation = 6.dp) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(state = timeState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                        TextButton(
                            onClick = {
                                val newTime = LocalTime.of(timeState.hour, timeState.minute, 0)
                                val updated = LocalDateTime.of(startDateTime.toLocalDate(), newTime)
                                startMillis = updated.atZone(zone).toInstant().toEpochMilli()
                                savedFeedback = false
                                showTimePicker = false
                            }
                        ) { Text("OK") }
                    }
                }
            }
        }
    }
}
