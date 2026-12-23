package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SupabaseConfig
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.LocalSumerColors

@Composable
fun AuthScreen(
    isDark: Boolean,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    isSupabaseConfigured: Boolean = true,
    showCancel: Boolean = false,
    onCancel: () -> Unit = {},
    onClearError: () -> Unit = {},
    onLogin: (username: String, password: String) -> Unit,
    onRegister: (name: String, username: String, password: String) -> Unit
) {
    val colors = LocalSumerColors.current
    var isRegister by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    val ambientBg = Brush.radialGradient(
        colors = if (isDark) {
            listOf(Color(0xFF0E2B4A), colors.bg, Color(0xFF090E1A))
        } else {
            listOf(Color(0xFFCDE3FA), colors.bg, Color(0xFFEAF2FC))
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (showCancel) {
            Surface(
                shape = CircleShape,
                color = colors.glassBgStrong,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .clickable { onCancel() }
                    .testTag("auth_cancel_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "إلغاء",
                        tint = colors.text,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("إلغاء", color = colors.text, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .shadow(18.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sumergram_icon),
                    contentDescription = "سومرگرام",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "سومرگرام",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                color = colors.text,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .liquidGlassSurface(cornerRadius = 26.dp, strong = true, elevation = 18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Simple Register / Login toggle
                    Surface(
                        shape = CircleShape,
                        color = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF0F172A).copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, colors.hairline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(true to "حساب جديد", false to "تسجيل الدخول").forEach { (reg, label) ->
                                val active = isRegister == reg
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(CircleShape)
                                        .background(if (active) colors.accent else Color.Transparent)
                                        .clickable(enabled = !isLoading) {
                                            isRegister = reg
                                            onClearError()
                                        }
                                        .testTag(if (reg) "auth_tab_register" else "auth_tab_login"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) Color.White else colors.textMuted,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.hairline,
                        focusedContainerColor = if (isDark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.7f),
                        unfocusedContainerColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.55f),
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text,
                        cursorColor = colors.accent
                    )

                    if (isRegister) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; onClearError() },
                            placeholder = { Text("الاسم", color = colors.textMuted) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.textMuted)
                            },
                            singleLine = true,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(18.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it; onClearError() },
                        placeholder = { Text("اسم المستخدم", color = colors.textMuted) },
                        leadingIcon = {
                            Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = colors.textMuted)
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_username_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; onClearError() },
                        placeholder = { Text("الرمز السري", color = colors.textMuted) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.textMuted)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showPass = !showPass },
                                modifier = Modifier.testTag("auth_toggle_password")
                            ) {
                                Icon(
                                    imageVector = if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "إظهار أو إخفاء الرمز السري",
                                    tint = colors.textMuted
                                )
                            }
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (!isSupabaseConfigured) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = SupabaseConfig.NOT_CONFIGURED_MESSAGE,
                                color = Color(0xFFF59E0B),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.danger.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = colors.danger,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isRegister) {
                                onRegister(name, username, password)
                            } else {
                                onLogin(username, password)
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "جارٍ الاتصال...",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = if (isRegister) "إنشاء حساب" else "دخول",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
