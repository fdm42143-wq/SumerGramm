# SumerGram (سومرگرام) — Android (Supabase Online)

تطبيق تواصل فوري عربي (RTL) مبني بـ **Kotlin** و **Jetpack Compose** و **Material 3**، ومربوط مباشرةً بقاعدة بيانات **Supabase** أونلاين بدون أي تخزين محلي (JSON).

## إعداد الربط بقاعدة بيانات Supabase

1. **تنفيذ مخطط قاعدة البيانات**:
   افتح **Supabase SQL Editor** في مشروعك، والصق محتوى الملف [`supabase_schema.sql`](supabase_schema.sql) ثم اضغط **Run**.
2. **ضبط مفاتيح الربط**:
   ضع القيم الحقيقية في **لوحة Secrets داخل AI Studio** (أو في ملف `.env` في جذر المشروع):
   ```properties
   SUPABASE_URL=https://YOUR_PROJECT_ID.supabase.co
   SUPABASE_ANON_KEY=YOUR_SUPABASE_ANON_KEY
   ```
   يتم قراءة الإعدادات تلقائياً داخل ملف [`app/src/main/java/com/example/data/SupabaseConfig.kt`](app/src/main/java/com/example/data/SupabaseConfig.kt) عبر `BuildConfig`.
3. **إعادة البناء والتشغيل**:
   ```bash
   ./gradlew assembleDebug
   ```

## المزايا المتصلة أونلاين بـ Supabase

- **المصادقة البسيطة والمباشرة**: تسجيل الدخول وإنشاء الحساب يعتمدان فقط على **الاسم (Name)**، **اسم المستخدم (Username)**، و**الرمز السري (Password)** مع تشفير كلمات المرور داخل PostgreSQL (`pgcrypto` bcrypt) عبر دوال `sg_register` و `sg_login` وعدم كشفها للعميل.
- **الرسائل والمحادثات**: حفظ وجلب فوري من جدولي `sg_chats` و `sg_messages` مع مزامنة تلقائية دورية، دعم الردود، التعديل، الحذف، التثبيت، التفاعلات، الاستطلاعات، وإعادة التوجيه.
- **القصص (Stories)**: نشر، مشاهدة، تفاعل، تثبيت، وحذف عبر جدول `sg_stories`.
- **جهات الاتصال والملفات الشخصية**: حفظ الأسماء المستعارة عبر `sg_contacts` وتعديل الملف الشخصي وصور الحساب عبر `sg_users`.
- **الوسائط**: رفع صور المحادثات، الصور الشخصية، صور القصص، والرسائل الصوتية إلى Supabase Storage Bucket (`sumergram-media`).
- **إدارة المطور والهدايا والسوق**: `custom_gifts`, `gift_market_listings`, `sg_ton_orders`, `sg_support_inbox`, `sg_reports`, `sg_stickers`, `sg_channel_logs`, `sg_app_settings`, و `sg_folders`.

## الأمان

- لا يتم حفظ أي بيانات مستخدمين أو رسائل في ملف JSON محلي.
- يُحفظ فقط رمز الجلسة (`session_token`) لاستعادة الدخول من الخادم عبر `sg_get_session`.
- جدولا `sg_auth` و `sg_sessions` محميان بـ RLS بدون سياسات قراءة مباشرة من العميل.
- يتم ترميز معاملات الاستعلام (URL encoding) قبل إرسالها إلى PostgREST.

## Build Output

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
