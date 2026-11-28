package com.cubern.launcher.feature.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** AI 翻译模组介绍 / 整合包文本对话框 */
@Composable
fun ModTranslateDialog(onDismiss: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cubernai · AI 翻译模组", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("粘贴模组介绍 / 整合包文本，AI 将翻译为中文：", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("原文") }, maxLines = 5)
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = {
                    if (input.isBlank()) return@TextButton
                    loading = true
                }) { Text("开始翻译") }
                if (loading) {
                    androidx.compose.runtime.LaunchedEffect(Unit) {
                        val r = withContext(Dispatchers.IO) { Cubernai.translate(input) }
                        output = r.getOrElse { "翻译失败：" + it.message }
                        loading = false
                    }
                    Text("AI 翻译中…", style = MaterialTheme.typography.bodySmall)
                }
                if (output.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("译文：", style = MaterialTheme.typography.bodySmall)
                    Text(output, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
    )
}
