package com.cubern.launcher.feature.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Cubernai 设置 + AI 键位建议对话框 */
@Composable
fun CubernaiDialog(onDismiss: () -> Unit) {
    var url by remember { mutableStateOf(Cubernai.getApiUrl()) }
    var key by remember { mutableStateOf(Cubernai.getApiKey()) }
    var model by remember { mutableStateOf(Cubernai.getModel()) }
    var result by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cubernai · AI 键位助手", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("自定义服务商（OpenAI 兼容）：", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("API 地址") }, singleLine = true)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key") }, singleLine = true)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("模型") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = {
                    Cubernai.setConfig(url, key, model)
                    loading = true
                }) { Text("保存配置") }
                TextButton(onClick = {
                    loading = true
                }) { Text("AI 生成键位建议") }
                if (loading) {
                    LaunchedEffect(Unit) {
                        val r = withContext(Dispatchers.IO) { Cubernai.suggestKeymap("当前为默认键位布局") }
                        result = r.getOrElse { "获取失败：" + it.message }
                        loading = false
                    }
                    Text("AI 思考中…", style = MaterialTheme.typography.bodySmall)
                }
                if (result.isNotBlank()) Text(result)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
    )
}
