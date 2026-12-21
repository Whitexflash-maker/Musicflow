package com.musicflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicflow.app.core.diagnostics.CrashLog
import com.musicflow.app.designsystem.theme.MusicflowTheme
import com.musicflow.app.navigation.MusicflowRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MusicflowTheme {
                var crashReport by remember { mutableStateOf(CrashLog.read(applicationContext)) }

                MusicflowRoot()

                crashReport?.let { report ->
                    val dismiss = {
                        CrashLog.clear(applicationContext)
                        crashReport = null
                    }
                    AlertDialog(
                        onDismissRequest = dismiss,
                        title = { Text(stringResource(R.string.crash_report_title)) },
                        text = {
                            Text(
                                text = report,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .heightIn(max = 360.dp)
                                    .verticalScroll(rememberScrollState()),
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = dismiss) {
                                Text(stringResource(R.string.crash_report_close))
                            }
                        },
                    )
                }
            }
        }
    }
}
