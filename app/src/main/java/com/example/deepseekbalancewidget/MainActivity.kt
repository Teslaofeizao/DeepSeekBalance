package com.example.deepseekbalancewidget

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.deepseekbalancewidget.data.api.DeepSeekApiClient
import com.example.deepseekbalancewidget.data.api.DeepSeekApiException
import com.example.deepseekbalancewidget.data.local.PreferencesManager
import com.example.deepseekbalancewidget.databinding.ActivityMainBinding
import com.example.deepseekbalancewidget.widget.BalanceWidget
import com.example.deepseekbalancewidget.worker.BalanceRefreshWorker
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 主界面：API Key 配置 + 余额预览
 *
 * 用户在此输入 DeepSeek API Key 并手动刷新查看余额，
 * 配置完成后可将桌面小组件添加到小米 HyperOS 桌面。
 */
class MainActivity : AppCompatActivity() {

  private lateinit var binding: ActivityMainBinding
  private lateinit var prefs: PreferencesManager
  private val dateFormat = SimpleDateFormat("MM/dd HH:mm:ss", Locale.getDefault())

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    binding = ActivityMainBinding.inflate(layoutInflater)
    setContentView(binding.root)

    ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
      val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
      v.setPadding(
        v.paddingLeft + systemBars.left,
        v.paddingTop + systemBars.top,
        v.paddingRight + systemBars.right,
        v.paddingBottom + systemBars.bottom,
      )
      insets
    }

    prefs = PreferencesManager(this)

    initViews()
    initWorkManager()
    loadBalancePreview()
  }

  private fun initViews() {
    // 回显已保存的 API Key
    val savedKey = prefs.getApiKey()
    if (!savedKey.isNullOrBlank()) {
      binding.etApiKey.setText(savedKey)
      binding.tvKeyStatus.text = getString(R.string.status_configured)
      binding.btnClearKey.visibility = View.VISIBLE
    }

    // 保存按钮
    binding.btnSaveKey.setOnClickListener {
      val key = binding.etApiKey.text?.toString()?.trim() ?: ""
      if (key.isBlank()) {
        Toast.makeText(this, "请输入有效的 API Key", Toast.LENGTH_SHORT).show()
        return@setOnClickListener
      }
      prefs.saveApiKey(key)
      binding.tvKeyStatus.text = getString(R.string.status_configured)
      binding.btnClearKey.visibility = View.VISIBLE
      Toast.makeText(this, "API Key 已保存", Toast.LENGTH_SHORT).show()

      // 保存后自动刷新一次
      refreshBalance()
      // 更新 Widget
      lifecycleScope.launch(Dispatchers.IO) {
        BalanceWidget().updateAll(this@MainActivity)
      }
    }

    // 清除按钮
    binding.btnClearKey.setOnClickListener {
      prefs.clearApiKey()
      binding.etApiKey.text?.clear()
      binding.tvKeyStatus.text = getString(R.string.status_not_configured)
      binding.btnClearKey.visibility = View.GONE
      Toast.makeText(this, "API Key 已清除", Toast.LENGTH_SHORT).show()

      // 重置余额显示
      resetBalanceDisplay()
      lifecycleScope.launch(Dispatchers.IO) {
        BalanceWidget().updateAll(this@MainActivity)
      }
    }

    // 刷新按钮
    binding.btnRefresh.setOnClickListener {
      if (!prefs.hasApiKey()) {
        Toast.makeText(this, "请先配置 API Key", Toast.LENGTH_SHORT).show()
        return@setOnClickListener
      }
      refreshBalance()
    }
  }

  /** 初始化 WorkManager 定时刷新任务 */
  private fun initWorkManager() {
    BalanceRefreshWorker.schedulePeriodicRefresh(this)
  }

  /** 从缓存加载余额预览 */
  private fun loadBalancePreview() {
    val cached = prefs.getCachedBalance()
    val lastRefresh = prefs.getLastRefreshTime()

    if (cached != null) {
      updateBalanceUI(cached, lastRefresh)
    } else if (!prefs.hasApiKey()) {
      binding.tvTotalBalance.text = "—"
      binding.tvLastRefresh.text = ""
    } else {
      binding.tvTotalBalance.text = getString(R.string.text_loading)
      binding.tvLastRefresh.text = ""
      // 有 Key 但无缓存，自动刷新一次
      refreshBalance()
    }
  }

  /** 执行余额刷新（网络请求） */
  private fun refreshBalance() {
    binding.btnRefresh.isEnabled = false
    binding.tvTotalBalance.text = getString(R.string.text_loading)
    binding.tvLastRefresh.text = ""

    lifecycleScope.launch {
      try {
        val balance = withContext(Dispatchers.IO) {
          val apiKey = prefs.getApiKey()
            ?: throw DeepSeekApiException("未配置 API Key")
          val client = DeepSeekApiClient()
          client.fetchBalance(apiKey)
        }

        // 缓存
        val now = System.currentTimeMillis()
        prefs.saveCachedBalance(balance)
        prefs.saveLastRefreshTime(now)
        prefs.clearError()

        updateBalanceUI(balance, now)

        // 更新 Widget
        withContext(Dispatchers.IO) {
          BalanceWidget().updateAll(this@MainActivity)
        }

        Toast.makeText(
          this@MainActivity,
          "余额已刷新",
          Toast.LENGTH_SHORT,
        ).show()
      } catch (e: DeepSeekApiException) {
        prefs.saveLastError(e.message ?: "未知错误")
        withContext(Dispatchers.IO) {
          BalanceWidget().updateAll(this@MainActivity)
        }
        Toast.makeText(
          this@MainActivity,
          e.message,
          Toast.LENGTH_LONG,
        ).show()
        // 尝试回显缓存数据
        loadBalancePreview()
      } catch (e: IOException) {
        prefs.saveLastError("网络连接失败")
        withContext(Dispatchers.IO) {
          BalanceWidget().updateAll(this@MainActivity)
        }
        Toast.makeText(
          this@MainActivity,
          "网络连接失败，请检查网络",
          Toast.LENGTH_LONG,
        ).show()
        loadBalancePreview()
      } finally {
        binding.btnRefresh.isEnabled = true
      }
    }
  }

  /** 更新余额显示 */
  private fun updateBalanceUI(balanceData: com.example.deepseekbalancewidget.data.model.BalanceData, lastRefresh: Long) {
    binding.tvTotalBalance.text = balanceData.displayText
    binding.layoutBalanceDetail.visibility = View.VISIBLE

    binding.tvGrantedBalance.text =
      "¥${formatAmount(balanceData.grantedBalance)}"
    binding.tvToppedUpBalance.text =
      "¥${formatAmount(balanceData.toppedUpBalance)}"

    if (lastRefresh > 0) {
      binding.tvLastRefresh.text =
        "上次更新 ${dateFormat.format(Date(lastRefresh))}"
    }
  }

  /** 重置余额显示 */
  private fun resetBalanceDisplay() {
    binding.tvTotalBalance.text = "—"
    binding.layoutBalanceDetail.visibility = View.GONE
    binding.tvLastRefresh.text = ""
  }

  private fun formatAmount(amount: String): String {
    return if (amount.endsWith(".00")) {
      amount.substringBefore(".00")
    } else {
      amount
    }
  }
}
