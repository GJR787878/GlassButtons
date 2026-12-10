package com.gjr.consumer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gjr.liquid.component.GlassTheme
import com.gjr.liquid.component.LiquidCard
import com.gjr.liquid.component.LiquidGlassButton
import com.gjr.liquid.component.LiquidNavItem
import com.gjr.liquid.component.LiquidNavigationRail
import com.gjr.liquid.component.LiquidSegmented
import com.gjr.liquid.component.LiquidSwitch
import com.gjr.liquid.component.glassContentSecondary
import com.gjr.liquid.component.rememberWindowPosture

/**
 * 消费者视角的编译冒烟：只用公开 API，不碰仓库内部实现。
 *
 * 只要这个文件能编过，说明「别人拿 Maven 坐标接入」这条路是通的：
 * 依赖能解析、Compose 编译器插件能对上、API 签名对得上、transitive 依赖（COUI / compose）完整。
 */
@Composable
fun ConsumerScreen() {
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    var switched by remember { mutableStateOf(true) }

    // 折叠屏 / 平板形态
    val posture = rememberWindowPosture()
    val hasHinge = posture.isSeparatingHinge

    GlassTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            LiquidNavigationRail(
                items = listOf(
                    LiquidNavItem(icon = Icons.Filled.Home, label = "首页"),
                    LiquidNavItem(icon = Icons.Filled.Star, label = "星标"),
                ),
                selectedIndex = selected,
                onSelected = { selected = it },
                expanded = expanded,
                onExpandedChange = { expanded = it },
            )

            LiquidCard(modifier = Modifier.fillMaxWidth()) {
                Text(text = "卡片标题", modifier = Modifier.padding(bottom = 4.dp))
                Text(text = "次要说明 ${if (hasHinge) "hinge" else "flat"}", color = glassContentSecondary())
            }

            LiquidSwitch(
                label = "开关",
                checked = switched,
                onCheckedChange = { switched = it },
            )

            LiquidSegmented(
                options = listOf("A", "B", "C"),
                selectedIndex = selected,
                onSelected = { selected = it },
            )

            LiquidGlassButton(text = "确认", onClick = {})
        }
    }
}
