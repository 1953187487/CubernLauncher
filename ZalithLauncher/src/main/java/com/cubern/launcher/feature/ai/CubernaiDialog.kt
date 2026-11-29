package com.cubern.launcher.feature.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Cubernai AI 键位助手：可配置服务商、可保存、可多轮对话 */
@Composable
fun CubernaiDialog(onDismiss: () -> Unit) {
    var url by remember { mutableStateOf(Cubernai.getApiUrl()) }
    var key by remember { mutableStateOf(Cubernai.getApiKey()) }
    var model by remember { mutableStateOf(Cubernai.getModel()) }
    var currentKeys by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    val scroll = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cubernai · AI 键位助手", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(scroll)) {
                Text("服务商配置（OpenAI 兼容）", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("API 地址") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("模型") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row {
                    Button(onClick = {
                        Cubernai.setConfig(url, key, model)
                        status = if (Cubernai.isConfigured()) "配置已保存" else "配置已保存（未填 Key）"
                    }) { Text("保存配置") }
                    Spacer(Modifier.padding(4.dp))
                    Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                Text("当前键位布局（可选）", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(value = currentKeys, onValueChange = { currentKeys = it }, label = { Text("描述现有键位") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
                Spacer(Modifier.height(8.dp))
                Text("对话", style = MaterialTheme.typography.titleSmall)
                messages.forEach { (who, text) ->
                    Text((if (who == "me") "我：" else "Cubernai：") + text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                }
                if (loading) Text("Cubernai 思考中…", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("向 AI 提问（键位/模组等）") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
                Row {
                    Button(onClick = {
                        if (input.isBlank()) return@Button
                        val q = input
                        input = ""
                        messages = messages + ("me" to q)
                        loading = true
                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                            val prompt = if (currentKeys.isNotBlank()) "当前键位：" + currentKeys + "
问题：" + q else q
                            val r = withContext(Dispatchers.IO) { Cubernai.ask(prompt) }
                            messages = messages + ("ai" to r.getOrElse { "失败：" + it.message })
                            loading = false
                        }
                    }, enabled = !loading) { Text("发送") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    )
}
