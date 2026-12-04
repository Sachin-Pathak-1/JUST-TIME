package com.justtime.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.justtime.app.R
import com.justtime.app.data.JustTimePreferences
import com.justtime.app.data.JustTimeSettings
import com.justtime.app.data.TimeFormatOption
import com.justtime.app.data.TimeFormatter
import com.justtime.app.data.WidgetBackground
import com.justtime.app.data.WidgetFontStyle
import com.justtime.app.data.WidgetFontWeight
import com.justtime.app.ui.theme.JustTimeTheme
import com.justtime.app.widget.JustTimeWidgetProvider
import kotlinx.coroutines.launch
import java.time.Instant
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

private val PRESET_COLORS = listOf(
    0xFFFFFFFF.toInt(), // White
    0xFF111111.toInt(), // Near-black
    0xFF8E8E93.toInt(), // Neutral gray
    0xFFE5C07B.toInt(), // Warm sand
    0xFF61AFEF.toInt(), // Soft blue
    0xFF98C379.toInt(), // Soft green
    0xFFE06C75.toInt()  // Soft coral
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    var fontStyle by remember { mutableStateOf(WidgetFontStyle.SANS_LIGHT) }
    var fontWeight by remember { mutableStateOf(WidgetFontWeight.NORMAL) }
    var timeFormat by remember { mutableStateOf(TimeFormatOption.COMPACT_DHMS) }

    var savedFeedback by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showFormatMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val current = JustTimePreferences.getSnapshot(context)
        startMillis = current.startTimestampMillis
        textSizeSp = current.textSizeSp
        textColorArgb = current.textColorArgb
        background = current.background
        fontStyle = current.fontStyle
        fontWeight = current.fontWeight
        timeFormat = current.timeFormat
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF111111)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "JustTime logo",
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    text = "JustTime",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            // Live Preview Box
            val previewBg = when (background) {
                WidgetBackground.TRANSPARENT -> Color(0xFF2C2C2E)
                WidgetBackground.DARK -> Color(0xFF111111)
                WidgetBackground.LIGHT -> Color(0xFFF7F7F7)
            }
            val previewFamily = when (fontStyle) {
                WidgetFontStyle.SANS, WidgetFontStyle.SANS_LIGHT, WidgetFontStyle.CONDENSED -> FontFamily.SansSerif
                WidgetFontStyle.SERIF -> FontFamily.Serif
                WidgetFontStyle.MONOSPACE -> FontFamily.Monospace
            }
            val previewWeight = when {
                fontWeight == WidgetFontWeight.BOLD -> FontWeight.Bold
                fontStyle == WidgetFontStyle.SANS_LIGHT -> FontWeight.Light
                else -> FontWeight.Normal
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(previewBg)
                    .padding(vertical = 20.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = TimeFormatter.formatElapsed(startMillis, System.currentTimeMillis(), timeFormat),
                    color = Color(textColorArgb),
                    fontSize = textSizeSp.sp,
                    fontFamily = previewFamily,
                    fontWeight = previewWeight,
                    textAlign = TextAlign.Center
                )
            }

            // Starting Date & Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Starting date", style = MaterialTheme.typography.labelMedium)
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(startDateTime.toLocalDate().format(dateFormatter))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Starting time", style = MaterialTheme.typography.labelMedium)
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(startDateTime.toLocalTime().format(timeFormatter))
                    }
                }
            }

            // Time Format
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Time format", style = MaterialTheme.typography.labelMedium)
                Box {
                    OutlinedButton(
                        onClick = { showFormatMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${timeFormat.label}  (${timeFormat.example})")
                    }
                    DropdownMenu(
                        expanded = showFormatMenu,
                        onDismissRequest = { showFormatMenu = false }
                    ) {
                        TimeFormatOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(option.label, style = MaterialTheme.typography.bodyMedium)
                                        Text(option.example, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                },
                                onClick = {
                                    timeFormat = option
                                    showFormatMenu = false
                                    savedFeedback = false
                                }
                            )
                        }
                    }
                }
            }

            // Font Style
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Font style", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    WidgetFontStyle.entries.forEach { styleOption ->
                        FilterChip(
                            selected = fontStyle == styleOption,
                            onClick = {
                                fontStyle = styleOption
                                savedFeedback = false
                            },
                            label = { Text(styleOption.label) }
                        )
                    }
                }
            }

            // Font Weight
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Font weight", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WidgetFontWeight.entries.forEach { weightOption ->
                        FilterChip(
                            selected = fontWeight == weightOption,
                            onClick = {
                                fontWeight = weightOption
                                savedFeedback = false
                            },
                            label = { Text(weightOption.label) }
                        )
                    }
                }
            }

            // Text Size
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                    valueRange = 12f..44f
                )
            }

            // Text Color + Custom Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Text color", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PRESET_COLORS.forEach { argb ->
                        val selected = argb == textColorArgb
                        Box(
                            modifier = Modifier
                                .size(32.dp)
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
                    OutlinedButton(onClick = { showColorPicker = true }) {
                        Text("Custom")
                    }
                }
            }

            // Background
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    scope.launch {
                        JustTimePreferences.saveSettings(
                            context,
                            JustTimeSettings(
                                startTimestampMillis = startMillis,
                                textSizeSp = textSizeSp,
                                textColorArgb = textColorArgb,
                                background = background,
                                fontStyle = fontStyle,
                                fontWeight = fontWeight,
                                timeFormat = timeFormat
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

    if (showColorPicker) {
        CustomColorDialog(
            initialColorArgb = textColorArgb,
            onDismiss = { showColorPicker = false },
            onConfirm = { newArgb ->
                textColorArgb = newArgb
                savedFeedback = false
                showColorPicker = false
            }
        )
    }
}

@Composable
private fun CustomColorDialog(
    initialColorArgb: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val initial = Color(initialColorArgb)
    var red by remember { mutableFloatStateOf(initial.red * 255f) }
    var green by remember { mutableFloatStateOf(initial.green * 255f) }
    var blue by remember { mutableFloatStateOf(initial.blue * 255f) }
    var hexInput by remember {
        mutableStateOf(String.format("#%06X", initialColorArgb and 0xFFFFFF))
    }

    val currentColor = Color(
        red = red.roundToInt().coerceIn(0, 255),
        green = green.roundToInt().coerceIn(0, 255),
        blue = blue.roundToInt().coerceIn(0, 255),
        alpha = 255
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp), tonalElevation = 6.dp) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Custom color", style = MaterialTheme.typography.titleMedium)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(currentColor)
                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { input ->
                        hexInput = input
                        val cleaned = input.trim().removePrefix("#")
                        if (cleaned.length == 6) {
                            cleaned.toIntOrNull(16)?.let { rgb ->
                                red = ((rgb shr 16) and 0xFF).toFloat()
                                green = ((rgb shr 8) and 0xFF).toFloat()
                                blue = (rgb and 0xFF).toFloat()
                            }
                        }
                    },
                    label = { Text("Hex (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("R: ${red.roundToInt()}", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = red,
                    onValueChange = {
                        red = it
                        hexInput = String.format("#%02X%02X%02X", red.roundToInt(), green.roundToInt(), blue.roundToInt())
                    },
                    valueRange = 0f..255f
                )

                Text("G: ${green.roundToInt()}", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = green,
                    onValueChange = {
                        green = it
                        hexInput = String.format("#%02X%02X%02X", red.roundToInt(), green.roundToInt(), blue.roundToInt())
                    },
                    valueRange = 0f..255f
                )

                Text("B: ${blue.roundToInt()}", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = blue,
                    onValueChange = {
                        blue = it
                        hexInput = String.format("#%02X%02X%02X", red.roundToInt(), green.roundToInt(), blue.roundToInt())
                    },
                    valueRange = 0f..255f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(onClick = { onConfirm(currentColor.toArgb()) }) { Text("Apply") }
                }
            }
        }
    }
}
