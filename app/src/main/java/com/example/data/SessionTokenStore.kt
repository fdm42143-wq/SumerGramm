package com.example.data

import android.content.Context

/**
 * يحفظ فقط رمز جلسة الدخول (session_token) الصادر من Supabase
 * بدون أي تخزين محلي للرسائل أو القصص أو جهات الاتصال أو الملفات الشخصية (لا يوجد JSON محلي).
 */
class SessionTokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("sumergram_session", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("session_token", null)?.takeIf { it.isNotBlank() }
        set(value) {
            prefs.edit().apply {
                if (value.isNullOrBlank()) remove("session_token")
                else putString("session_token", value)
            }.apply()
        }

    fun clear() {
        prefs.edit().remove("session_token").apply()
    }
}
