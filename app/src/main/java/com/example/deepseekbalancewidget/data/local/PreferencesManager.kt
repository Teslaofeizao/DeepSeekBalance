package com.example.deepseekbalancewidget.data.local

import android.content.Context
import com.example.deepseekbalancewidget.data.model.BalanceData
import org.json.JSONObject

/**
 * SharedPreferences 封装，管理 API Key 与余额缓存
 */
class PreferencesManager(context: Context) {

  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  // ==================== API Key ====================

  /** 获取已保存的 DeepSeek API Key，未配置时返回 null */
  fun getApiKey(): String? {
    val key = prefs.getString(KEY_API_KEY, null)
    return if (key.isNullOrBlank()) null else key
  }

  /** 保存 API Key */
  fun saveApiKey(key: String) {
    prefs.edit().putString(KEY_API_KEY, key.trim()).apply()
  }

  /** 清除已保存的 API Key */
  fun clearApiKey() {
    prefs.edit().remove(KEY_API_KEY).apply()
  }

  /** API Key 是否已配置 */
  fun hasApiKey(): Boolean = !getApiKey().isNullOrBlank()

  // ==================== 余额缓存 ====================

  /** 获取缓存的余额数据，无缓存时返回 null */
  fun getCachedBalance(): BalanceData? {
    val jsonStr = prefs.getString(KEY_BALANCE_DATA, null) ?: return null
    return try {
      BalanceData.fromJson(JSONObject(jsonStr))
    } catch (e: Exception) {
      null
    }
  }

  /** 将余额数据缓存到本地 */
  fun saveCachedBalance(balance: BalanceData) {
    val json = JSONObject().apply {
      put("is_available", balance.isAvailable)
      put("balance_infos", org.json.JSONArray().apply {
        put(JSONObject().apply {
          put("total_balance", balance.totalBalance)
          put("granted_balance", balance.grantedBalance)
          put("topped_up_balance", balance.toppedUpBalance)
          put("currency", balance.currency)
        })
      })
    }
    prefs.edit().putString(KEY_BALANCE_DATA, json.toString()).apply()
  }

  // ==================== 刷新时间 ====================

  /** 获取上次刷新成功的时间戳（毫秒），未刷新过返回 0 */
  fun getLastRefreshTime(): Long {
    return prefs.getLong(KEY_LAST_REFRESH, 0L)
  }

  /** 记录刷新成功的时间戳 */
  fun saveLastRefreshTime(timeMillis: Long) {
    prefs.edit().putLong(KEY_LAST_REFRESH, timeMillis).apply()
  }

  // ==================== 错误信息 ====================

  /** 获取上次的错误信息 */
  fun getLastError(): String? {
    return prefs.getString(KEY_LAST_ERROR, null)
  }

  /** 保存错误信息 */
  fun saveLastError(message: String) {
    prefs.edit().putString(KEY_LAST_ERROR, message).apply()
  }

  /** 清除错误信息 */
  fun clearError() {
    prefs.edit().remove(KEY_LAST_ERROR).apply()
  }

  companion object {
    private const val PREFS_NAME = "deepseek_widget_prefs"
    private const val KEY_API_KEY = "api_key"
    private const val KEY_BALANCE_DATA = "balance_data"
    private const val KEY_LAST_REFRESH = "last_refresh"
    private const val KEY_LAST_ERROR = "last_error"
  }
}
