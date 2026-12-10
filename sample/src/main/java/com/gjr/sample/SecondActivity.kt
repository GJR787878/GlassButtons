package com.gjr.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.gjr.liquid.component.LocalGlassTokens
import com.gjr.liquid.component.glassContentSecondary
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.darkColorScheme

/** 全屏二级界面：标题 + 说明 + 三个互斥选项 + 返回。 */
class SecondActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            COUITheme(colors = darkColorScheme()) {
                Box(modifier = Modifier.fillMaxSize().background(COUITheme.colorScheme.background)) {
                    Page()
                }
            }
        }
    }
}

@Composable
private fun Page() {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    val prefs = remember { context.getSharedPreferences("sample_prefs", android.content.Context.MODE_PRIVATE) }
    var selected by remember { mutableIntStateOf(prefs.getInt("second_radio", 0)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 56.dp, bottom = 32.dp),
    ) {
        Text(
            text = Str.t(context, "second_title"),
            color = scheme.labelPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = Str.t(context, "second_sub"),
            color = glassContentSecondary(),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
        )

        for (i in 0..2) {
            val isSelected = selected == i
            val shape = RoundedCornerShape(28.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(shape)
                    .background(if (isSelected) scheme.primary.copy(alpha = 0.18f) else LocalGlassTokens.current.surfaceColor)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
                    .clickable {
                        selected = i
                        prefs.edit().putInt("second_radio", i).apply()
                    }
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (isSelected) scheme.primary else glassContentSecondary(), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(scheme.primary))
                    }
                }
                Text(
                    text = Str.t(context, "radio${i + 1}"),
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
                .background(LocalGlassTokens.current.surfaceColor)
                .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
                .clickable { (context as? android.app.Activity)?.finish() }
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = Str.t(context, "back"), color = scheme.labelPrimary, fontSize = 17.sp)
        }
    }
}
