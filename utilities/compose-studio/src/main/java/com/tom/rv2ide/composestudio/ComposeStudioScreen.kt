package com.tom.rv2ide.composestudio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ComposeStudioScreen(onInsert: (String) -> Unit) {
  var nodes by remember {
    mutableStateOf(
      listOf(
        StudioNode.create(StudioComponent.Text),
        StudioNode.create(StudioComponent.Button)
      )
    )
  }
  var selectedId by remember { mutableStateOf(nodes.first().id) }
  var showCode by remember { mutableStateOf(false) }
  val selected = nodes.firstOrNull { it.id == selectedId } ?: nodes.firstOrNull()
  val generated = remember(nodes) { ComposeSourceGenerator.generate(nodes) }
  val colors = listOf(0xFFF1F3F4, 0xFFE8EAF6, 0xFFE0F2F1, 0xFFFFF3E0, 0xFFFFEBEE)

  fun updateSelected(transform: (StudioNode) -> StudioNode) {
    nodes = nodes.map { if (it.id == selectedId) transform(it) else it }
  }

  fun add(type: StudioComponent) {
    val node = StudioNode.create(type)
    nodes = nodes + node
    selectedId = node.id
    showCode = false
  }

  fun moveSelected(delta: Int) {
    val index = nodes.indexOfFirst { it.id == selectedId }
    val target = index + delta
    if (index < 0 || target !in nodes.indices) return
    val copy = nodes.toMutableList()
    val item = copy.removeAt(index)
    copy.add(target, item)
    nodes = copy
  }

  Column(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Compose Studio", style = MaterialTheme.typography.titleLarge)
        Text("Visual Jetpack Compose designer", style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      TextButton(onClick = { showCode = !showCode }) {
        Text(if (showCode) "Design" else "Code")
      }
      Button(onClick = { onInsert(generated) }) {
        Text("Insert")
      }
    }

    if (showCode) {
      Text(
        "Generated Kotlin Compose",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
      )
      Surface(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
      ) {
        Text(
          generated,
          modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp
        )
      }
    } else {
      Text(
        "PREVIEW",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 6.dp)
      )
      Surface(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
      ) {
        Column(
          modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          nodes.forEach { node ->
            PreviewNode(node, node.id == selectedId) { selectedId = node.id }
          }
          if (nodes.isEmpty()) {
            Text("Choose a component below to start building.")
          }
        }
      }

      Text(
        "COMPONENTS",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp)
      )
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
          .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        StudioComponent.entries.forEach { type ->
          AssistChip(onClick = { add(type) }, label = { Text(type.title) })
        }
      }

      if (selected != null) {
        HorizontalDivider(modifier = Modifier.padding(top = 10.dp))
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("PROPERTIES", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
          TextButton(onClick = { moveSelected(-1) }) { Text("↑") }
          TextButton(onClick = { moveSelected(1) }) { Text("↓") }
          TextButton(onClick = {
            nodes = nodes.filterNot { it.id == selectedId }
            selectedId = nodes.firstOrNull()?.id.orEmpty()
          }) { Text("Delete") }
        }
        OutlinedTextField(
          value = selected.text,
          onValueChange = { value -> updateSelected { it.copy(text = value) } },
          label = { Text("Text / content") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Font size", modifier = Modifier.weight(1f))
          TextButton(onClick = { updateSelected { it.copy(fontSize = (it.fontSize - 1).coerceAtLeast(8)) } }) { Text("−") }
          Text("\${selected.fontSize} sp")
          TextButton(onClick = { updateSelected { it.copy(fontSize = (it.fontSize + 1).coerceAtMost(72)) } }) { Text("+") }
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Padding", modifier = Modifier.weight(1f))
          TextButton(onClick = { updateSelected { it.copy(padding = (it.padding - 2).coerceAtLeast(0)) } }) { Text("−") }
          Text("\${selected.padding} dp")
          TextButton(onClick = { updateSelected { it.copy(padding = (it.padding + 2).coerceAtMost(64)) } }) { Text("+") }
        }
        Text("Background", style = MaterialTheme.typography.labelSmall,
          modifier = Modifier.padding(start = 16.dp, top = 4.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          colors.forEach { value ->
            Box(
              modifier = Modifier.size(34.dp).background(Color(value), RoundedCornerShape(10.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                .clickable { updateSelected { it.copy(backgroundColor = value) } }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PreviewNode(node: StudioNode, selected: Boolean, onSelect: () -> Unit) {
  val outline = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
  val frame = Modifier.fillMaxWidth().border(
    width = if (selected) 2.dp else 1.dp,
    color = outline,
    shape = RoundedCornerShape(12.dp)
  ).clickable(onClick = onSelect).padding(node.padding.dp)

  when (node.type) {
    StudioComponent.Text -> Text(node.text, modifier = frame, fontSize = node.fontSize.sp,
      color = Color(node.textColor))
    StudioComponent.Button -> Box(frame, contentAlignment = Alignment.Center) {
      Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text(node.text) }
    }
    StudioComponent.OutlinedButton -> Box(frame, contentAlignment = Alignment.Center) {
      OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text(node.text) }
    }
    StudioComponent.TextField -> Box(frame) {
      OutlinedTextField(value = node.text, onValueChange = {}, enabled = false,
        modifier = Modifier.fillMaxWidth(), label = { Text(node.text) })
    }
    StudioComponent.Image -> Box(frame.height(112.dp).background(Color(node.backgroundColor)),
      contentAlignment = Alignment.Center) { Text("Image placeholder") }
    StudioComponent.Card -> Card(
      modifier = frame,
      colors = CardDefaults.cardColors(containerColor = Color(node.backgroundColor))
    ) { Text(node.text, modifier = Modifier.padding(12.dp), color = Color(node.textColor)) }
    StudioComponent.Row -> Row(frame, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(node.text); Text("Item 2")
    }
    StudioComponent.Column -> Column(frame, verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(node.text); Text("Supporting text", style = MaterialTheme.typography.bodySmall)
    }
    StudioComponent.Spacer -> Box(frame.height(28.dp), contentAlignment = Alignment.Center) {
      Text("Spacer", style = MaterialTheme.typography.labelSmall)
    }
  }
}