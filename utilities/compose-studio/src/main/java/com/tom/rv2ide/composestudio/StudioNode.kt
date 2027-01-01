package com.tom.rv2ide.composestudio

import java.util.UUID

enum class StudioComponent(val title: String) {
  Text("Text"),
  Button("Button"),
  OutlinedButton("Outlined button"),
  TextField("Text field"),
  Image("Image"),
  Card("Card"),
  Row("Row"),
  Column("Column"),
  Spacer("Spacer")
}

data class StudioNode(
  val id: String = UUID.randomUUID().toString(),
  val type: StudioComponent,
  val text: String,
  val fontSize: Int = 18,
  val padding: Int = 8,
  val textColor: Long = 0xFF202124,
  val backgroundColor: Long = 0xFFF1F3F4
) {
  companion object {
    fun create(type: StudioComponent): StudioNode {
      val label = when (type) {
        StudioComponent.Text -> "Hello Compose"
        StudioComponent.Button -> "Continue"
        StudioComponent.OutlinedButton -> "Learn more"
        StudioComponent.TextField -> "Enter your name"
        StudioComponent.Image -> "Image placeholder"
        StudioComponent.Card -> "Card content"
        StudioComponent.Row -> "Row content"
        StudioComponent.Column -> "Column content"
        StudioComponent.Spacer -> "Spacer"
      }
      return StudioNode(type = type, text = label)
    }
  }
}