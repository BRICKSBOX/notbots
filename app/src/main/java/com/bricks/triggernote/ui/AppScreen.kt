package com.bricks.triggernote.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bricks.triggernote.data.SettingsStore
import com.bricks.triggernote.model.*
import java.util.UUID
@Composable
fun AppScreen(store: SettingsStore) {
    var s by remember { mutableStateOf(store.load()) }; var status by remember { mutableStateOf("Ready") }
    var tIn by remember { mutableStateOf("") }; var lIn by remember { mutableStateOf("") }; var pIn by remember { mutableStateOf("") }
    fun save(next: AppSettings, msg: String) { s = next; store.save(next); status = msg }
    Scaffold { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("TriggerNote", style = MaterialTheme.typography.headlineSmall); Text(status, style = MaterialTheme.typography.bodySmall) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(s.mode == RuntimeMode.LOCAL_GGUF, { save(s.copy(mode = RuntimeMode.LOCAL_GGUF), "Local GGUF") }, { Text("Local GGUF") })
                FilterChip(s.mode == RuntimeMode.BYOT_OPENAI, { save(s.copy(mode = RuntimeMode.BYOT_OPENAI), "BYOT") }, { Text("BYOT") })
            } }
            if (s.mode == RuntimeMode.LOCAL_GGUF) {
                item { OutlinedTextField(s.localEndpoint, { s = s.copy(localEndpoint = it) }, label = { Text("Local Endpoint") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(s.localModel, { s = s.copy(localModel = it) }, label = { Text("Local Model") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            } else {
                item { OutlinedTextField(s.remoteEndpoint, { s = s.copy(remoteEndpoint = it) }, label = { Text("Remote Endpoint") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(s.remoteModel, { s = s.copy(remoteModel = it) }, label = { Text("Remote Model") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(s.apiKey, { s = s.copy(apiKey = it) }, label = { Text("API Key") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            }
            item { Button({ save(s, "Saved") }, Modifier.fillMaxWidth()) { Text("Save Config") } }
            item { HorizontalDivider(); Text("Add Action", style = MaterialTheme.typography.titleMedium) }
            item { OutlinedTextField(tIn, { tIn = it }, label = { Text("Trigger (#rewrite)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(lIn, { lIn = it }, label = { Text("Label") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(pIn, { pIn = it }, label = { Text("System Prompt") }, modifier = Modifier.fillMaxWidth()) }
            item { Button({ val t = tIn.trim(); val p = pIn.trim(); if (t.isNotEmpty() && p.isNotEmpty()) { val trig = if (t.startsWith("#")) t else "#$t"; save(s.copy(actions = s.actions + PromptAction(UUID.randomUUID().toString(), trig, lIn.trim().ifEmpty { trig }, p)), "Added $trig"); tIn = ""; lIn = ""; pIn = "" } }, Modifier.fillMaxWidth()) { Text("Add Action") } }
            items(s.actions, key = { it.id }) { a -> Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) { Column(Modifier.weight(1f)) { Text("${a.trigger} — ${a.label}"); Text(a.systemPrompt, maxLines = 2, style = MaterialTheme.typography.bodySmall) }; TextButton({ save(s.copy(actions = s.actions.filterNot { it.id == a.id }), "Removed ${a.trigger}") }) { Text("Remove") } } } }
        }
    }
}
