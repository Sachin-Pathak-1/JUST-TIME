package com.justtime.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.justtime.app.data.JustTimePreferences
import com.justtime.app.ui.theme.JustTimeTheme
import com.justtime.app.widget.JustTimeWidgetProvider
import kotlinx.coroutines.launch

class WidgetMenuActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            JustTimeTheme {
                WidgetPopupMenu(
                    onSettingsClick = {
                        val intent = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(intent)
                        finish()
                    },
                    onResetClick = {
                        lifecycleScope.launch {
                            JustTimePreferences.resetStartToNow(applicationContext)
                            JustTimeWidgetProvider.updateAllWidgetsNow(applicationContext)
                            JustTimeWidgetProvider.ensureServiceRunningIfWidgetsExist(applicationContext)
                            finish()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun WidgetPopupMenu(
    onSettingsClick: () -> Unit,
    onResetClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 6.dp,
        modifier = Modifier.width(180.dp)
    ) {
        Column {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSettingsClick)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            )
            HorizontalDivider(thickness = 0.5.dp)
            Text(
                text = "Reset",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onResetClick)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }
    }
}
