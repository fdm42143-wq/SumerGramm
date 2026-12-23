package com.example.data

import com.example.BuildConfig

/**
 * ملف إعدادات الربط مع Supabase — واضح وسهل التعديل.
 *
 * لربط التطبيق بمشروعك على Supabase:
 * 1) أضف المتغيرين التاليين في لوحة Secrets داخل AI Studio (أو في ملف .env في جذر المشروع):
 *      SUPABASE_URL=https://YOUR_PROJECT_ID.supabase.co
 *      SUPABASE_ANON_KEY=YOUR_SUPABASE_ANON_KEY
 * 2) نفّذ ملف supabase_schema.sql داخل Supabase SQL Editor.
 * 3) أعد بناء التطبيق وسيعمل أونلاين مباشرة.
 */
object SupabaseConfig {
    // تُقرأ القيم تلقائياً من BuildConfig (المصدر: ملف .env أو لوحة Secrets)
    val SUPABASE_URL: String = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
    val SUPABASE_ANON_KEY: String = BuildConfig.SUPABASE_ANON_KEY.trim()

    const val STORAGE_BUCKET: String = "sumergram-media"

    val isConfigured: Boolean
        get() = SUPABASE_URL.startsWith("https://") &&
            !SUPABASE_URL.contains("YOUR_PROJECT_ID") &&
            SUPABASE_ANON_KEY.length > 20 &&
            !SUPABASE_ANON_KEY.contains("YOUR_SUPABASE_ANON_KEY")

    val restUrl: String
        get() = "$SUPABASE_URL/rest/v1"

    val rpcUrl: String
        get() = "$SUPABASE_URL/rest/v1/rpc"

    val storageUploadBaseUrl: String
        get() = "$SUPABASE_URL/storage/v1/object/$STORAGE_BUCKET"

    val storagePublicBaseUrl: String
        get() = "$SUPABASE_URL/storage/v1/object/public/$STORAGE_BUCKET"

    const val NOT_CONFIGURED_MESSAGE =
        "لم يتم ضبط إعدادات Supabase بعد. أضف SUPABASE_URL و SUPABASE_ANON_KEY في لوحة Secrets (أو ملف .env) وأعد البناء."
}
