package com.tom.rv2ide.actions.etc

import android.content.Context
import android.content.Intent
import android.view.MenuItem
import androidx.core.content.ContextCompat
import com.blankj.utilcode.util.KeyboardUtils
import com.tom.rv2ide.actions.ActionData
import com.tom.rv2ide.actions.EditorRelatedAction
import com.tom.rv2ide.actions.markInvisible
import com.tom.rv2ide.composestudio.ComposeStudioActivity
import com.tom.rv2ide.resources.R

class ComposeStudioAction(context: Context, override val order: Int) : EditorRelatedAction() {
  override val id: String = "ide.editor.composeStudio"

  init {
    label = "Compose Studio"
    icon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_edit)
  }

  override fun prepare(data: ActionData) {
    super.prepare(data)
    val file = data.getEditor()?.file
    if (file == null || !file.name.endsWith(".kt", ignoreCase = true)) {
      markInvisible()
      return
    }
    val activity = data.getActivity() ?: run {
      markInvisible()
      return
    }
    enabled = !activity.editorViewModel.isInitializing
    visible = true
  }

  override fun getShowAsActionFlags(data: ActionData): Int {
    val activity = data.getActivity() ?: return super.getShowAsActionFlags(data)
    return if (KeyboardUtils.isSoftInputVisible(activity)) {
      MenuItem.SHOW_AS_ACTION_IF_ROOM
    } else {
      MenuItem.SHOW_AS_ACTION_ALWAYS
    }
  }

  override suspend fun execAction(data: ActionData): Boolean {
    data.requireActivity().saveAll()
    return true
  }

  override fun postExec(data: ActionData, result: Any) {
    val activity = data.requireActivity()
    activity.composeStudioResultLauncher?.launch(
      Intent(activity, ComposeStudioActivity::class.java)
    )
  }
}