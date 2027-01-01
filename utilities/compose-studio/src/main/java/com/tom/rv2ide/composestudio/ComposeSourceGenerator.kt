package com.tom.rv2ide.composestudio

object ComposeSourceGenerator {
  fun generate(nodes: List<StudioNode>): String = buildString {
    appendLine("import androidx.compose.foundation.layout.*")
    appendLine("import androidx.compose.material3.*")
    appendLine("import androidx.compose.runtime.Composable")
    appendLine("import androidx.compose.ui.Modifier")
    appendLine("import androidx.compose.ui.graphics.Color")
    appendLine("import androidx.compose.ui.unit.dp")
    appendLine("import androidx.compose.ui.unit.sp")
    appendLine()
    appendLine("@Composable")
    appendLine("fun GeneratedComposeScreen() {")
    appendLine("    Column(")
    appendLine("        modifier = Modifier.fillMaxSize().padding(16.dp),")
    appendLine("        verticalArrangement = Arrangement.spacedBy(12.dp)")
    appendLine("    ) {")
    if (nodes.isEmpty()) {
      appendLine("        Text(text = \"Start designing your screen\")")
    } else {
      nodes.forEach { node ->
        appendLine("        " + render(node))
      }
    }
    appendLine("    }")
    appendLine("}")
  }

  private fun render(node: StudioNode): String {
    val text = quote(node.text)
    val padding = node.padding.coerceIn(0, 64)
    val color = color(node.textColor)
    val background = color(node.backgroundColor)
    return when (node.type) {
      StudioComponent.Text ->
        "Text(text = $text, fontSize = \${node.fontSize.coerceIn(8, 72)}.sp, color = $color, modifier = Modifier.fillMaxWidth().padding(\${padding}.dp))"
      StudioComponent.Button ->
        "Button(onClick = {}, modifier = Modifier.fillMaxWidth().padding(\${padding}.dp)) { Text($text) }"
      StudioComponent.OutlinedButton ->
        "OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth().padding(\${padding}.dp)) { Text($text) }"
      StudioComponent.TextField ->
        "OutlinedTextField(value = $text, onValueChange = {}, label = { Text($text) }, modifier = Modifier.fillMaxWidth().padding(\${padding}.dp))"
      StudioComponent.Image ->
        "Box(modifier = Modifier.fillMaxWidth().height(120.dp).padding(\${padding}.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { Text(\"Image placeholder\") }"
      StudioComponent.Card ->
        "Card(modifier = Modifier.fillMaxWidth().padding(\${padding}.dp), colors = CardDefaults.cardColors(containerColor = $background)) { Text(text = $text, modifier = Modifier.padding(16.dp), color = $color) }"
      StudioComponent.Row ->
        "Row(modifier = Modifier.fillMaxWidth().padding(\${padding}.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text($text); Text(\"Item 2\") }"
      StudioComponent.Column ->
        "Column(modifier = Modifier.fillMaxWidth().padding(\${padding}.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { Text($text); Text(\"Supporting text\") }"
      StudioComponent.Spacer ->
        "Spacer(modifier = Modifier.fillMaxWidth().height(\${(padding + 8).coerceIn(8, 96)}.dp))"
    }
  }

  private fun quote(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"")
      .replace("\n", "\\n").replace("\r", "\\r") + "\""

  private fun color(value: Long): String =
    "Color(0x" + value.toString(16).uppercase().padStart(8, '0') + ")"
}