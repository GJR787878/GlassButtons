package com.gjr.glassbutton.demo

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.darkColorScheme

/**
 * 全屏二级界面（导航一 · 选项五），原 Java 版逐项迁到 Compose：
 * 标题 + 说明 + 3 个互斥选项（状态持久化）+ 底部「返回」。
 */
class SecondScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            COUITheme(colors = darkColorScheme()) {
                SecondScreen()
            }
        }
    }
}

@Composable
private fun SecondScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("demo_prefs", Context.MODE_PRIVATE) }
    val scheme = COUITheme.colorScheme
    var selected by remember { mutableIntStateOf(prefs.getInt("t1_second_sel", 0)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 32.dp),
    ) {
        Text(
            text = L.t(context, "second_title"),
            color = scheme.labelPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 24.dp),
        )
        Text(
            text = L.t(context, "second_sub"),
            color = scheme.labelSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        for (i in 0 until 3) {
            val isSelected = selected == i
            val shape = RoundedCornerShape(28.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(shape)
                    .background(
                        if (isSelected) scheme.primary.copy(alpha = 0.18f) else scheme.cardBackground,
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
                    .clickable {
                        selected = i
                        prefs.edit().putInt("t1_second_sel", i).apply()
                    }
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .border(
                            2.dp,
                            if (isSelected) scheme.primary else scheme.labelSecondary,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(scheme.primary),
                        )
                    }
                }
                Text(
                    text = L.secondOpt(context, i + 1),
                    color = if (isSelected) scheme.primary else scheme.labelPrimary,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(start = 14.dp),
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        val shape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(scheme.cardBackground)
                .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
                .clickable { (context as? android.app.Activity)?.finish() }
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = L.t(context, "back"), color = scheme.labelPrimary, fontSize = 17.sp)
        }
    }
}
