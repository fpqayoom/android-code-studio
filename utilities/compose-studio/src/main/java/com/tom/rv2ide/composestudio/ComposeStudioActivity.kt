package com.tom.rv2ide.composestudio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme

class ComposeStudioActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        ComposeStudioScreen { source ->
          setResult(RESULT_OK, Intent().putExtra(EXTRA_GENERATED_SOURCE, source))
          finish()
        }
      }
    }
  }

  companion object {
    const val EXTRA_GENERATED_SOURCE = "com.tom.rv2ide.composestudio.GENERATED_SOURCE"
  }
}