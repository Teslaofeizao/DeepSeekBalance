package com.example.deepseekbalancewidget.data.api

import com.example.deepseekbalancewidget.data.model.BalanceData
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * DeepSeek API 客户端，封装余额查询 HTTP 请求
 */
class DeepSeekApiClient {

  private val client = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .build()

  /**
   * 查询 DeepSeek 账户余额
   *
   * @param apiKey DeepSeek API Key
   * @return BalanceData 余额数据
   * @throws IOException 网络异常
   * @throws DeepSeekApiException API 返回错误（如鉴权失败）
   */
  fun fetchBalance(apiKey: String): BalanceData {
    val request = Request.Builder()
      .url(BALANCE_API_URL)
      .header("Authorization", "Bearer $apiKey")
      .header("Accept", "application/json")
      .get()
      .build()

    val response = client.newCall(request).execute()

    if (!response.isSuccessful) {
      val errorMsg = when (response.code) {
        401 -> "API Key 无效，请检查后重试"
        403 -> "无权访问该接口"
        429 -> "请求频率过高，请稍后重试"
        else -> "请求失败 (${response.code})"
      }
      response.close()
      throw DeepSeekApiException(errorMsg, response.code)
    }

    val bodyStr = response.body?.string()
    response.close()

    if (bodyStr.isNullOrBlank()) {
      throw DeepSeekApiException("服务器返回空数据", -1)
    }

    return try {
      BalanceData.fromJson(JSONObject(bodyStr))
    } catch (e: Exception) {
      throw DeepSeekApiException("数据解析失败: ${e.message}", -1)
    }
  }

  companion object {
    private const val BALANCE_API_URL = "https://api.deepseek.com/user/balance"
  }
}

/**
 * DeepSeek API 异常，携带 HTTP 状态码或自定义错误码
 */
class DeepSeekApiException(
  message: String,
  val code: Int = -1,
) : Exception(message)
