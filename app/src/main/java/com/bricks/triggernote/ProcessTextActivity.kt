package com.bricks.triggernote
import android.content.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bricks.triggernote.data.SettingsStore
import com.bricks.triggernote.model.PromptAction
import com.bricks.triggernote.network.ModelRouter
import kotlinx.coroutines.launch
class ProcessTextActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val input = intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
        val readOnly = intent?.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true) ?: true
        val settings = SettingsStore(this).load()
        setContent {
            val scope = rememberCoroutineScope()
            var loading by remember { mutableStateOf(false) }; var err by remember { mutableStateOf<String?>(null) }; var preview by remember { mutableStateOf<String?>(null) }
            fun runAction(a: PromptAction) {
                if (input.isBlank()) { err = "No selected text"; return }
                loading = true; err = null
                scope.launch {
                    ModelRouter.transform(settings, a, input).onSuccess { out ->
                        loading = false
                        if (!readOnly) { setResult(RESULT_OK, Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, out)); finish() }
                        else { (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("TriggerNote", out)); preview = out }
                    }.onFailure { loading = false; err = it.message ?: "Request failed" }
                }
            }
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("TriggerNote", style = MaterialTheme.typography.titleLarge)
                        if (loading) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Running model...") }
                        err?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
                        preview?.let { Card(Modifier.fillMaxWidth()) { Text(it, Modifier.padding(12.dp)) }; Button({ finish() }) { Text("Done") } }
                            ?: run { settings.actions.forEach { a -> OutlinedButton({ runAction(a) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text("${a.trigger} • ${a.label}") } }; TextButton({ finish() }) { Text("Cancel") } }
                    }
                }
            }
        }
    }
}
