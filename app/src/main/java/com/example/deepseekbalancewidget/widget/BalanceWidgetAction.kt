package com.example.deepseekbalancewidget.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.deepseekbalancewidget.worker.BalanceRefreshWorker

/**
 * Widget 点击刷新的 ActionCallback
 *
 * 用户点击 Widget 上的刷新按钮时触发，
 * 通过 WorkManager 发起一次性余额查询任务。
 */
class RefreshWidgetCallback : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    BalanceRefreshWorker.triggerOneTimeRefresh(context)
  }
}
