package com.example.deepseekbalancewidget.widget

import android.content.Context
import com.example.deepseekbalancewidget.data.model.BalanceData
import com.example.deepseekbalancewidget.data.local.PreferencesManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Widget 状态定义
 */
sealed interface WidgetState {
  /** 加载中 */
  data object Loading : WidgetState

  /** 未配置 API Key */
  data object NeedApiKey : WidgetState

  /** 成功获取余额 */
  data class Success(
    val data: BalanceData,
    val lastRefresh: String,
  ) : WidgetState

  /** 请求失败 */
  data class Error(
    val message: String,
    val lastRefresh: String? = null,
  ) : WidgetState

  companion object {
    /**
     * 从 SharedPreferences 读取当前状态
     */
    fun fromPreferences(context: Context): WidgetState {
      val prefs = PreferencesManager(context)

      // 无 API Key
      if (!prefs.hasApiKey()) return NeedApiKey

      val cached = prefs.getCachedBalance()
      val error = prefs.getLastError()
      val lastRefresh = prefs.getLastRefreshTime()

      // 有缓存的余额数据
      if (cached != null) {
        val timeStr = if (lastRefresh > 0) formatTime(lastRefresh) else ""
        return Success(
          data = cached,
          lastRefresh = timeStr,
        )
      }

      // 有错误信息
      if (!error.isNullOrBlank()) {
        val timeStr = if (lastRefresh > 0) formatTime(lastRefresh) else null
        return Error(error, timeStr)
      }

      // 首次使用，等待首次刷新
      return Loading
    }

    private fun formatTime(timestamp: Long): String {
      val sdf = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
      return sdf.format(Date(timestamp))
    }
  }
}
