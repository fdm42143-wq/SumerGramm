package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.liquidGlassSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PasscodeLockScreen(onVerifyPin: (String) -> Boolean) {
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    fun pushDigit(d: String) {
        if (pin.length >= 4) return
        isError = false
        val next = pin + d
        pin = next
        if (next.length == 4) {
            if (!onVerifyPin(next)) {
                isError = true
                scope.launch {
                    delay(400)
                    pin = ""
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF5070D16))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 310.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF38BDF8).copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = "مقفل", tint = Color(0xFF38BDF8), modifier = Modifier.size(34.dp))
            }

            Spacer(Modifier.height(16.dp))
            Text("سومرگرام مقفل", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            Text("أدخل رمز المرور المكوّن من 4 أرقام", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))

            Spacer(Modifier.height(26.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { idx ->
                    val filled = idx < pin.length
                    val dotColor by animateColorAsState(
                        when {
                            isError -> Color(0xFFEF4444)
                            filled -> Color(0xFF38BDF8)
                            else -> Color.Transparent
                        },
                        label = "pinDot"
                    )
                    val borderColor = when {
                        isError -> Color(0xFFEF4444)
                        filled -> Color(0xFF38BDF8)
                        else -> Color.White.copy(alpha = 0.35f)
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(1.5.dp, borderColor, CircleShape)
                    )
                }
            }

            if (isError) {
                Spacer(Modifier.height(12.dp))
                Text("الرمز غير صحيح، حاول مجدداً", color = Color(0xFFF87171), style = MaterialTheme.typography.labelMedium)
            } else {
                Spacer(Modifier.height(28.dp))
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "" -> Spacer(Modifier.size(72.dp))
                                "DEL" -> Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            isError = false
                                            if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                        }
                                        .testTag("pin_delete"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "حذف رقم", tint = Color(0xFFCBD5E1))
                                }
                                else -> Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .liquidGlassSurface(cornerRadius = 36.dp, strong = false, elevation = 6.dp)
                                        .clickable { pushDigit(key) }
                                        .testTag("pin_key_$key"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(key, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
