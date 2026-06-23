package com.example.deepseekbalancewidget.data.model

import org.json.JSONObject

/**
 * DeepSeek API 余额数据模型
 *
 * @param totalBalance 总余额（字符串，保留两位小数）
 * @param grantedBalance 赠送余额
 * @param toppedUpBalance 充值余额
 * @param currency 货币类型（CNY / USD）
 * @param isAvailable 账户是否有足够余额
 */
data class BalanceData(
  val totalBalance: String,
  val grantedBalance: String,
  val toppedUpBalance: String,
  val currency: String,
  val isAvailable: Boolean,
) {
  companion object {
    /**
     * 从 DeepSeek API 的 JSON 响应解析余额数据
     *
     * 响应格式示例：
     * {
     *   "is_available": true,
     *   "balance_infos": [{
     *     "currency": "CNY",
     *     "total_balance": "10.00",
     *     "granted_balance": "0.00",
     *     "topped_up_balance": "10.00"
     *   }]
     * }
     */
    fun fromJson(json: JSONObject): BalanceData {
      val balanceArray = json.getJSONArray("balance_infos")
      val firstBalance = if (balanceArray.length() > 0) {
        balanceArray.getJSONObject(0)
      } else {
        JSONObject()
      }

      return BalanceData(
        totalBalance = firstBalance.optString("total_balance", "0.00"),
        grantedBalance = firstBalance.optString("granted_balance", "0.00"),
        toppedUpBalance = firstBalance.optString("topped_up_balance", "0.00"),
        currency = firstBalance.optString("currency", "CNY"),
        isAvailable = json.optBoolean("is_available", false),
      )
    }
  }

  /** 格式化的余额显示文本（含货币符号） */
  val displayText: String
    get() {
      val symbol = when (currency) {
        "USD" -> "$"
        else -> "¥"
      }
      return "$symbol$totalBalance"
    }
}
