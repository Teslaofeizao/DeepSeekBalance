package com.example.deepseekbalancewidget.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.deepseekbalancewidget.data.api.DeepSeekApiClient
import com.example.deepseekbalancewidget.data.api.DeepSeekApiException
import com.example.deepseekbalancewidget.data.local.PreferencesManager
import androidx.glance.appwidget.updateAll
import com.example.deepseekbalancewidget.widget.BalanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * 余额刷新 Worker，负责调用 DeepSeek API 并更新 Widget
 *
 * 可通过两种方式触发：
 * 1. WorkManager 定时任务（30 分钟间隔）
 * 2. Widget 刷新按钮手动触发（一次性任务）
 */
class BalanceRefreshWorker(
  context: Context,
  params: WorkerParameters,
) : CoroutineWorker(context, params) {

  override suspend fun doWork(): Result {
    val prefs = PreferencesManager(applicationContext)
    val apiKey = prefs.getApiKey()

    // 没有 API Key 时跳过，保留旧数据
    if (apiKey.isNullOrBlank()) {
      Log.d(TAG, "未配置 API Key，跳过刷新")
      return Result.success()
    }

    return withContext(Dispatchers.IO) {
      try {
        val client = DeepSeekApiClient()
        val balance = client.fetchBalance(apiKey)

        // 缓存余额数据
        prefs.saveCachedBalance(balance)
        prefs.saveLastRefreshTime(System.currentTimeMillis())
        prefs.clearError()

        // 刷新所有 Widget 实例
        BalanceWidget().updateAll(applicationContext)

        Log.d(TAG, "余额刷新成功: ${balance.displayText}")
        Result.success()
      } catch (e: DeepSeekApiException) {
        Log.e(TAG, "API 错误: ${e.message}", e)
        prefs.saveLastError(e.message ?: "未知错误")
        BalanceWidget().updateAll(applicationContext)
        Result.failure()
      } catch (e: IOException) {
        Log.e(TAG, "网络错误: ${e.message}", e)
        prefs.saveLastError("网络连接失败，请检查网络")
        BalanceWidget().updateAll(applicationContext)
        Result.retry()
      }
    }
  }

  companion object {
    private const val TAG = "BalanceRefreshWorker"
    private const val PERIODIC_WORK_NAME = "balance_refresh_periodic"
    private const val ONETIME_WORK_NAME = "balance_refresh_onetime"

    /**
     * 注册定时刷新任务（30 分钟间隔）
     * 使用 KEEP 策略避免重复注册
     */
    fun schedulePeriodicRefresh(context: Context) {
      val request = PeriodicWorkRequestBuilder<BalanceRefreshWorker>(
        30, TimeUnit.MINUTES,
        15, TimeUnit.MINUTES, // flex 窗口
      ).build()

      WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        PERIODIC_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
    }

    /**
     * 触发一次性立即刷新（供刷新按钮调用）
     */
    fun triggerOneTimeRefresh(context: Context) {
      val request = OneTimeWorkRequestBuilder<BalanceRefreshWorker>()
        .addTag(ONETIME_WORK_NAME)
        .build()

      WorkManager.getInstance(context).enqueueUniqueWork(
        ONETIME_WORK_NAME,
        ExistingWorkPolicy.REPLACE,
        request,
      )
    }
  }
}
