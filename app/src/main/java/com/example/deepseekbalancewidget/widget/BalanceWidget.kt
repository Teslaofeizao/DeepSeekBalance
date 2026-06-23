package com.example.deepseekbalancewidget.widget

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.deepseekbalancewidget.MainActivity
import com.example.deepseekbalancewidget.R

class BalanceWidget : GlanceAppWidget() {

  override val sizeMode: SizeMode = SizeMode.Single

  @SuppressLint("RestrictedApi")
  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val state = WidgetState.fromPreferences(context)

    provideContent {
      GlanceTheme {
        // 主容器
        Box(
          modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_bg))
            .clickable(onClick = actionStartActivity(
              Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
              }
            ))
            .padding(16.dp)
            .cornerRadius(16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(modifier = GlanceModifier.fillMaxSize()) {
            // 头部区域 - Logo + 标题 + 刷新按钮
            Row(
              modifier = GlanceModifier.fillMaxWidth(),
              verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
              // DeepSeek Logo 区域
              Box(
                modifier = GlanceModifier
                  .width(32.dp)
                  .height(32.dp),
                contentAlignment = Alignment.Center,
              ) {
                Image(
                  provider = ImageProvider(R.drawable.deepseek_icon),
                  contentDescription = "DeepSeek Logo",
                  modifier = GlanceModifier
                    .width(32.dp)
                    .height(32.dp)
                )
              }

              Spacer(GlanceModifier.width(8.dp))

              // 标题
              Text(
                text = "DeepSeek",
                style = TextStyle(
                  color = ColorProvider(R.color.deepseek_on_surface),
                  fontWeight = FontWeight.Medium,
                ),
              )

              Spacer(GlanceModifier.defaultWeight())

              // 副标题
              Text(
                text = "余额",
                style = TextStyle(color = ColorProvider(R.color.deepseek_on_surface_variant)),
              )

              Spacer(GlanceModifier.width(8.dp))

              // 刷新按钮
              Image(
                provider = ImageProvider(R.drawable.ic_refresh),
                contentDescription = "刷新",
                colorFilter = ColorFilter.tint(ColorProvider(R.color.deepseek_primary)),
                modifier = GlanceModifier
                  .width(24.dp)
                  .height(24.dp)
                  .clickable(
                    onClick = actionRunCallback(RefreshWidgetCallback::class.java)
                  ),
              )
            }

            Spacer(GlanceModifier.height(20.dp))

            // 主内容区域 - 余额显示
            Box(
              modifier = GlanceModifier.fillMaxWidth().fillMaxHeight(),
              contentAlignment = Alignment.Center,
            ) {
              when (state) {
                is WidgetState.Loading -> {
                  Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                    Text(
                      "查询中...",
                      style = TextStyle(color = ColorProvider(R.color.deepseek_on_surface_variant)),
                    )
                  }
                }
                is WidgetState.NeedApiKey -> {
                  Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                    // 钥匙图标容器
                    Box(
                      modifier = GlanceModifier
                        .width(48.dp)
                        .height(48.dp)
                        .background(ColorProvider(R.color.deepseek_primary_container)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text("🔑")
                    }
                    Spacer(GlanceModifier.height(8.dp))
                    Text(
                      "点击配置 API Key",
                      style = TextStyle(
                        color = ColorProvider(R.color.deepseek_on_surface),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                      ),
                    )
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                      "打开应用 → 输入 Key → 保存",
                      style = TextStyle(
                        color = ColorProvider(R.color.deepseek_on_surface_variant),
                        textAlign = TextAlign.Center,
                      ),
                    )
                  }
                }
                is WidgetState.Success -> {
                  Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                    // 主余额数字
                    Text(
                      state.data.displayText,
                      style = TextStyle(
                        color = ColorProvider(R.color.deepseek_primary),
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        textAlign = TextAlign.Center,
                      ),
                    )
                    Spacer(GlanceModifier.height(8.dp))
                    
                    // 余额详情
                    Row(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                      Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                        Text(
                          "充值",
                          style = TextStyle(
                            color = ColorProvider(R.color.deepseek_on_surface_variant),
                          ),
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                          "¥${formatAmount(state.data.toppedUpBalance)}",
                          style = TextStyle(
                            color = ColorProvider(R.color.deepseek_on_surface),
                            fontWeight = FontWeight.Medium,
                          ),
                        )
                      }
                      Spacer(GlanceModifier.width(24.dp))
                      // 分隔线
                      Box(
                        modifier = GlanceModifier
                          .width(1.dp)
                          .height(32.dp)
                          .background(ColorProvider(R.color.deepseek_border)),
                        contentAlignment = Alignment.Center,
                      ) {
                      }
                      Spacer(GlanceModifier.width(24.dp))
                      Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                        Text(
                          "赠送",
                          style = TextStyle(
                            color = ColorProvider(R.color.deepseek_on_surface_variant),
                          ),
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                          "¥${formatAmount(state.data.grantedBalance)}",
                          style = TextStyle(
                            color = ColorProvider(R.color.deepseek_accent),
                            fontWeight = FontWeight.Medium,
                          ),
                        )
                      }
                    }
                    
                    if (state.lastRefresh.isNotBlank()) {
                      Spacer(GlanceModifier.height(8.dp))
                      Text(
                        "更新于 ${state.lastRefresh}",
                        style = TextStyle(color = ColorProvider(R.color.deepseek_on_surface_variant)),
                      )
                    }
                  }
                }
                is WidgetState.Error -> {
                  Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                    Box(
                      modifier = GlanceModifier
                        .width(48.dp)
                        .height(48.dp)
                        .background(ColorProvider(R.color.deepseek_error)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text("⚠️")
                    }
                    Spacer(GlanceModifier.height(8.dp))
                    Text(
                      state.message,
                      style = TextStyle(
                        color = ColorProvider(R.color.deepseek_on_surface),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                      ),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  private fun formatAmount(amount: String): String {
    return if (amount.endsWith(".00")) amount.substringBefore(".00") else amount
  }
}
