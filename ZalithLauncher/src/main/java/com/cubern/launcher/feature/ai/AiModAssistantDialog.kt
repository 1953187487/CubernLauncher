package com.cubern.launcher.feature.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Cubernai AI 模组助手：翻译模组介绍/整合包 + 键位匹配分析并询问应用 */
@Composable
fun AiModAssistantDialog(modName: String, onDismiss: () -> Unit) {
    var desc by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(0) } // 0=翻译介绍 1=翻译整合包 2=键位分析
    var loading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cubernai · AI 模组助手", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("模组：" + modName, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Row {
                    TextButton(onClick = { mode = 0 }) { Text("翻译介绍") }
                    TextButton(onClick = { mode = 1 }) { Text("翻译整合包") }
                    TextButton(onClick = { mode = 2 }) { Text("键位匹配") }
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("模组介绍 / 整合包文本") }, maxLines = 5)
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { if (desc.isNotBlank()) loading = true }) { Text("开始分析") }
                if (loading) {
                    LaunchedEffect(mode) {
                        val r = withContext(Dispatchers.IO) {
                            when (mode) {
                                0 -> Cubernai.translateModDescription(desc)
                                1 -> Cubernai.translateModpack(desc)
                                else -> Cubernai.analyzeModKeymap(modName, desc, "默认键位布局")
                            }
                        }
                        result = r.getOrElse { "失败：" + it.message }
                        loading = false
                    }
                    Text("AI 处理中…", style = MaterialTheme.typography.bodySmall)
                }
                if (result.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(result, style = MaterialTheme.typography.bodyMedium)
                    if (mode == 2) {
                        TextButton(onClick = { /* 应用建议到控制布局，需导航支持 */ }) { Text("同意并应用键位喵") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
    )
}
