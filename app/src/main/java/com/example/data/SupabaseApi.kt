package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

data class SupabaseAuthResult(
    val token: String,
    val user: SGUser
)

data class SupabaseBootstrapData(
    val users: List<SGUser>,
    val chats: List<SGChat>,
    val messages: Map<String, List<SGMessage>>,
    val stories: List<SGStory>,
    val contactAliases: Map<String, String>,
    val folders: List<CustomFolder>,
    val stickers: List<SGSticker>,
    val reports: List<SGReport>,
    val customGifts: List<GiftCatalogItem>,
    val marketListings: List<GiftMarketListing>,
    val tonOrders: List<TonPaymentOrder>,
    val supportInbox: List<SupportInboxItem>,
    val settings: SGAppSettings
)

class SupabaseApi {

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun ensureConfigured(): Result<Unit> {
        return if (SupabaseConfig.isConfigured) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException(SupabaseConfig.NOT_CONFIGURED_MESSAGE))
        }
    }

    private suspend fun request(
        urlStr: String,
        method: String = "GET",
        body: String? = null,
        prefer: String? = null,
        contentType: String = "application/json; charset=UTF-8"
    ): Result<String> = withContext(Dispatchers.IO) {
        ensureConfigured().onFailure { return@withContext Result.failure(it) }
        var conn: HttpURLConnection? = null
        try {
            val url = URL(urlStr)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 12_000
                readTimeout = 15_000
                setRequestProperty("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}")
                setRequestProperty("Accept", "application/json")
                if (prefer != null) {
                    setRequestProperty("Prefer", prefer)
                }
                if (body != null) {
                    setRequestProperty("Content-Type", contentType)
                    doOutput = true
                    outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                Result.success(text)
            } else {
                val msg = extractErrorMessage(text, code)
                Result.failure(IllegalStateException(msg))
            }
        } catch (e: Exception) {
            val fallback = when {
                e.message?.contains("Unable to resolve host") == true -> "تعذر الاتصال بالإنترنت أو بخادم Supabase"
                e.message?.contains("timeout", ignoreCase = true) == true -> "انتهت مهلة الاتصال بخادم Supabase"
                else -> e.message ?: "حدث خطأ أثناء الاتصال بالخادم"
            }
            Result.failure(IllegalStateException(fallback))
        } finally {
            conn?.disconnect()
        }
    }

    private fun extractErrorMessage(body: String, code: Int): String {
        if (body.isBlank()) return "خطأ في الاتصال بالخادم ($code)"
        return try {
            val obj = sgJson.parseToJsonElement(body).jsonObject
            obj.strOrNull("error")
                ?: obj.strOrNull("message")
                ?: obj.strOrNull("hint")
                ?: "خطأ في الاتصال بالخادم ($code)"
        } catch (_: Exception) {
            "خطأ في الاتصال بالخادم ($code)"
        }
    }

    private suspend fun getArray(tableAndQuery: String): Result<List<JsonObject>> {
        val url = "${SupabaseConfig.restUrl}/$tableAndQuery"
        return request(url).mapCatching { raw ->
            if (raw.isBlank()) emptyList()
            else sgJson.parseToJsonElement(raw).jsonArray.mapNotNull { it as? JsonObject }
        }
    }

    private suspend fun upsertRow(table: String, row: JsonObject, onConflict: String? = null): Result<Unit> {
        val query = if (!onConflict.isNullOrBlank()) "?on_conflict=${enc(onConflict)}" else ""
        return request(
            urlStr = "${SupabaseConfig.restUrl}/$table$query",
            method = "POST",
            body = row.toString(),
            prefer = "resolution=merge-duplicates,return=minimal"
        ).map { Unit }
    }

    private suspend fun patchRows(table: String, filter: String, patch: JsonObject): Result<Unit> {
        return request(
            urlStr = "${SupabaseConfig.restUrl}/$table?$filter",
            method = "PATCH",
            body = patch.toString(),
            prefer = "return=minimal"
        ).map { Unit }
    }

    private suspend fun deleteRows(table: String, filter: String): Result<Unit> {
        return request(
            urlStr = "${SupabaseConfig.restUrl}/$table?$filter",
            method = "DELETE",
            prefer = "return=minimal"
        ).map { Unit }
    }

    // ==================== AUTH RPCs (server-side bcrypt in PostgreSQL) ====================
    suspend fun register(name: String, username: String, password: String): Result<SupabaseAuthResult> {
        val payload = buildJsonObject {
            put("p_name", name.trim())
            put("p_username", username.trim().trimStart('@').lowercase())
            put("p_password", password)
        }
        return request(
            urlStr = "${SupabaseConfig.rpcUrl}/sg_register",
            method = "POST",
            body = payload.toString()
        ).mapCatching { raw ->
            val obj = sgJson.parseToJsonElement(raw).jsonObject
            obj.strOrNull("error")?.let { throw IllegalStateException(it) }
            val token = obj.strOrNull("token") ?: throw IllegalStateException("تعذر إنشاء جلسة الدخول")
            val userObj = obj["user"]?.jsonObject ?: throw IllegalStateException("بيانات المستخدم غير متوفرة")
            SupabaseAuthResult(token = token, user = SupabaseMappers.userFromJson(userObj))
        }
    }

    suspend fun login(username: String, password: String): Result<SupabaseAuthResult> {
        val payload = buildJsonObject {
            put("p_username", username.trim().trimStart('@').lowercase())
            put("p_password", password)
        }
        return request(
            urlStr = "${SupabaseConfig.rpcUrl}/sg_login",
            method = "POST",
            body = payload.toString()
        ).mapCatching { raw ->
            val obj = sgJson.parseToJsonElement(raw).jsonObject
            obj.strOrNull("error")?.let { throw IllegalStateException(it) }
            val token = obj.strOrNull("token") ?: throw IllegalStateException("تعذر إنشاء جلسة الدخول")
            val userObj = obj["user"]?.jsonObject ?: throw IllegalStateException("بيانات المستخدم غير متوفرة")
            SupabaseAuthResult(token = token, user = SupabaseMappers.userFromJson(userObj))
        }
    }

    suspend fun getSession(token: String): Result<SGUser> {
        val payload = buildJsonObject { put("p_token", token) }
        return request(
            urlStr = "${SupabaseConfig.rpcUrl}/sg_get_session",
            method = "POST",
            body = payload.toString()
        ).mapCatching { raw ->
            val obj = sgJson.parseToJsonElement(raw).jsonObject
            obj.strOrNull("error")?.let { throw IllegalStateException(it) }
            val userObj = obj["user"]?.jsonObject ?: throw IllegalStateException("session_expired")
            SupabaseMappers.userFromJson(userObj)
        }
    }

    suspend fun logout(token: String) {
        val payload = buildJsonObject { put("p_token", token) }
        request(urlStr = "${SupabaseConfig.rpcUrl}/sg_logout", method = "POST", body = payload.toString())
    }

    suspend fun syncAuthUsername(userId: String, username: String): Result<Unit> {
        val payload = buildJsonObject {
            put("p_user_id", userId)
            put("p_username", username.trim().trimStart('@').lowercase())
        }
        return request(
            urlStr = "${SupabaseConfig.rpcUrl}/sg_sync_username",
            method = "POST",
            body = payload.toString()
        ).map { Unit }
    }

    // ==================== BOOTSTRAP & SYNC ====================
    suspend fun fetchBootstrap(currentUserId: String): Result<SupabaseBootstrapData> = coroutineScope {
        ensureConfigured().onFailure { return@coroutineScope Result.failure(it) }
        try {
            val usersDeferred = async { getArray("sg_users?select=*&order=created_at.asc") }
            val chatsDeferred = async { getArray("sg_chats?select=*&order=last_message_at.desc.nullslast") }
            val storiesDeferred = async { getArray("sg_stories?select=*&order=created_at.desc") }
            val contactsDeferred = async { getArray("sg_contacts?select=*&owner_id=eq.${enc(currentUserId)}") }
            val foldersDeferred = async { getArray("sg_folders?select=*&owner_id=eq.${enc(currentUserId)}") }
            val stickersDeferred = async { getArray("sg_stickers?select=*&order=created_at.asc") }
            val reportsDeferred = async { getArray("sg_reports?select=*&order=created_at.desc") }
            val giftsDeferred = async { getArray("custom_gifts?select=*&order=created_at.desc") }
            val marketDeferred = async { getArray("gift_market_listings?select=*&order=created_at.desc") }
            val tonDeferred = async { getArray("sg_ton_orders?select=*&order=created_at.desc") }
            val supportDeferred = async { getArray("sg_support_inbox?select=*&order=created_at.asc") }
            val settingsDeferred = async { getArray("sg_app_settings?select=*&id=eq.global") }

            val users = usersDeferred.await().getOrThrow().map(SupabaseMappers::userFromJson)
            val allChats = chatsDeferred.await().getOrThrow().map(SupabaseMappers::chatFromJson)
            // Strict privacy & chat isolation: never expose other users' private chats or saved messages
            val chats = allChats.filter { c ->
                when (c.type) {
                    ChatType.saved -> c.ownerId == currentUserId
                    ChatType.private -> currentUserId in c.memberIds
                    ChatType.group, ChatType.channel ->
                        c.ownerId == currentUserId ||
                            currentUserId in c.memberIds ||
                            (!c.isPrivateChannel && !c.username.isNullOrBlank())
                }
            }
            val stories = storiesDeferred.await().getOrDefault(emptyList()).map(SupabaseMappers::storyFromJson)
            val contactsMap = contactsDeferred.await().getOrDefault(emptyList())
                .associate { it.str("contact_user_id") to it.str("alias") }
                .filterKeys { it.isNotBlank() }
            val folders = foldersDeferred.await().getOrDefault(emptyList()).map(SupabaseMappers::folderFromJson)
            val stickers = stickersDeferred.await().getOrDefault(emptyList()).map(SupabaseMappers::stickerFromJson)
            val reports = reportsDeferred.await().getOrDefault(emptyList()).map(SupabaseMappers::reportFromJson)
            val customGifts = giftsDeferred.await().getOrDefault(emptyList()).map(SupabaseMappers::giftCatalogFromJson)
            val marketListings = marketDeferred.await().getOrDefault(emptyList()).mapNotNull(SupabaseMappers::marketFromJson)
            val tonOrders = tonDeferred.await().getOrDefault(emptyList()).map(SupabaseMappers::tonOrderFromJson)
            val supportInbox = supportDeferred.await().getOrDefault(emptyList()).map(SupabaseMappers::supportFromJson)
            val settings = settingsDeferred.await().getOrDefault(emptyList()).firstOrNull()
                ?.let(SupabaseMappers::settingsFromJson) ?: SGAppSettings()

            // Fetch messages strictly scoped per isolated chatId
            val messagesMap = chats.take(40).map { c ->
                async {
                    val msgs = fetchMessages(c.id).getOrDefault(emptyList()).filter { it.chatId == c.id }
                    c.id to msgs
                }
            }.awaitAll().toMap()

            Result.success(
                SupabaseBootstrapData(
                    users = users,
                    chats = chats,
                    messages = messagesMap,
                    stories = stories,
                    contactAliases = contactsMap,
                    folders = folders,
                    stickers = stickers,
                    reports = reports,
                    customGifts = customGifts,
                    marketListings = marketListings,
                    tonOrders = tonOrders,
                    supportInbox = supportInbox,
                    settings = settings
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchMessages(chatId: String): Result<List<SGMessage>> {
        return getArray("sg_messages?select=*&chat_id=eq.${enc(chatId)}&order=created_at.asc")
            .map { rows -> rows.map(SupabaseMappers::messageFromJson).filter { it.chatId == chatId } }
    }

    suspend fun fetchChatsForUser(currentUserId: String): Result<List<SGChat>> =
        getArray("sg_chats?select=*&order=last_message_at.desc.nullslast").map { rows ->
            rows.map(SupabaseMappers::chatFromJson).filter { c ->
                when (c.type) {
                    ChatType.saved -> c.ownerId == currentUserId
                    ChatType.private -> currentUserId in c.memberIds
                    ChatType.group, ChatType.channel ->
                        c.ownerId == currentUserId ||
                            currentUserId in c.memberIds ||
                            (!c.isPrivateChannel && !c.username.isNullOrBlank())
                }
            }
        }

    suspend fun fetchUsers(): Result<List<SGUser>> =
        getArray("sg_users?select=*&order=created_at.asc").map { it.map(SupabaseMappers::userFromJson) }

    suspend fun fetchStories(): Result<List<SGStory>> =
        getArray("sg_stories?select=*&order=created_at.desc").map { it.map(SupabaseMappers::storyFromJson) }

    suspend fun fetchChannelLogs(chatId: String): Result<List<ChannelRecentAction>> =
        getArray("sg_channel_logs?select=*&chat_id=eq.${enc(chatId)}&order=created_at.desc&limit=80")
            .map { it.map(SupabaseMappers::channelLogFromJson) }

    // ==================== MUTATIONS ====================
    suspend fun upsertUser(user: SGUser): Result<Unit> =
        upsertRow("sg_users", SupabaseMappers.userToJson(user), onConflict = "id")

    suspend fun patchUser(userId: String, patch: JsonObject): Result<Unit> =
        patchRows("sg_users", "id=eq.${enc(userId)}", patch)

    suspend fun deleteUser(userId: String): Result<Unit> =
        deleteRows("sg_users", "id=eq.${enc(userId)}")

    suspend fun upsertContact(ownerId: String, contactUserId: String, alias: String): Result<Unit> =
        upsertRow(
            table = "sg_contacts",
            row = buildJsonObject {
                put("owner_id", ownerId)
                put("contact_user_id", contactUserId)
                put("alias", alias.trim())
            },
            onConflict = "owner_id,contact_user_id"
        )

    suspend fun deleteContact(ownerId: String, contactUserId: String): Result<Unit> =
        deleteRows("sg_contacts", "owner_id=eq.${enc(ownerId)}&contact_user_id=eq.${enc(contactUserId)}")

    suspend fun upsertChat(chat: SGChat): Result<Unit> =
        upsertRow("sg_chats", SupabaseMappers.chatToJson(chat), onConflict = "id")

    suspend fun patchChat(chatId: String, patch: JsonObject): Result<Unit> =
        patchRows("sg_chats", "id=eq.${enc(chatId)}", patch)

    suspend fun deleteChat(chatId: String): Result<Unit> =
        deleteRows("sg_chats", "id=eq.${enc(chatId)}")

    suspend fun insertMessage(msg: SGMessage): Result<Unit> =
        upsertRow("sg_messages", SupabaseMappers.messageToJson(msg), onConflict = "id")

    suspend fun patchMessage(messageId: String, patch: JsonObject): Result<Unit> =
        patchRows("sg_messages", "id=eq.${enc(messageId)}", patch)

    suspend fun deleteMessage(messageId: String): Result<Unit> =
        deleteRows("sg_messages", "id=eq.${enc(messageId)}")

    suspend fun insertStory(story: SGStory): Result<Unit> =
        upsertRow("sg_stories", SupabaseMappers.storyToJson(story), onConflict = "id")

    suspend fun patchStory(storyId: String, patch: JsonObject): Result<Unit> =
        patchRows("sg_stories", "id=eq.${enc(storyId)}", patch)

    suspend fun deleteStory(storyId: String): Result<Unit> =
        deleteRows("sg_stories", "id=eq.${enc(storyId)}")

    suspend fun replaceFolders(ownerId: String, folders: List<CustomFolder>): Result<Unit> {
        deleteRows("sg_folders", "owner_id=eq.${enc(ownerId)}")
        folders.forEach { f ->
            upsertRow("sg_folders", SupabaseMappers.folderToJson(f, ownerId), onConflict = "id")
                .onFailure { return Result.failure(it) }
        }
        return Result.success(Unit)
    }

    suspend fun insertSticker(sticker: SGSticker): Result<Unit> =
        upsertRow("sg_stickers", SupabaseMappers.stickerToJson(sticker), onConflict = "id")

    suspend fun deleteSticker(stickerId: String): Result<Unit> =
        deleteRows("sg_stickers", "id=eq.${enc(stickerId)}")

    suspend fun insertReport(report: SGReport): Result<Unit> =
        upsertRow("sg_reports", SupabaseMappers.reportToJson(report), onConflict = "id")

    suspend fun upsertCustomGift(gift: GiftCatalogItem): Result<Unit> =
        upsertRow("custom_gifts", SupabaseMappers.giftCatalogToJson(gift), onConflict = "id")

    suspend fun deleteCustomGift(giftId: String): Result<Unit> =
        deleteRows("custom_gifts", "id=eq.${enc(giftId)}")

    suspend fun insertMarketListing(listing: GiftMarketListing): Result<Unit> =
        upsertRow("gift_market_listings", SupabaseMappers.marketToJson(listing), onConflict = "id")

    suspend fun deleteMarketListing(listingId: String): Result<Unit> =
        deleteRows("gift_market_listings", "id=eq.${enc(listingId)}")

    suspend fun insertTonOrder(order: TonPaymentOrder): Result<Unit> =
        upsertRow("sg_ton_orders", SupabaseMappers.tonOrderToJson(order), onConflict = "id")

    suspend fun patchTonOrder(orderId: String, status: TonOrderStatus, resolvedAt: Long): Result<Unit> =
        patchRows(
            "sg_ton_orders",
            "id=eq.${enc(orderId)}",
            buildJsonObject {
                put("status", status.name)
                put("resolved_at", resolvedAt)
            }
        )

    suspend fun insertSupportItem(item: SupportInboxItem): Result<Unit> =
        upsertRow("sg_support_inbox", SupabaseMappers.supportToJson(item), onConflict = "id")

    suspend fun insertChannelLog(log: ChannelRecentAction): Result<Unit> =
        upsertRow("sg_channel_logs", SupabaseMappers.channelLogToJson(log), onConflict = "id")

    suspend fun patchAppSettings(settings: SGAppSettings): Result<Unit> =
        upsertRow(
            "sg_app_settings",
            buildJsonObject {
                put("id", "global")
                put("allow_registration", settings.allowRegistration)
                put("welcome_notice", settings.welcomeNotice)
                put("app_name", settings.appName)
                put("maintenance_mode", settings.maintenanceMode)
                put("ton_wallet", settings.tonWallet)
            },
            onConflict = "id"
        )

    // ==================== STORAGE UPLOAD (Images & Voice Notes) ====================
    suspend fun uploadMedia(bytes: ByteArray, objectPath: String, mimeType: String): Result<String> = withContext(Dispatchers.IO) {
        ensureConfigured().onFailure { return@withContext Result.failure(it) }
        var conn: HttpURLConnection? = null
        try {
            val safePath = objectPath.trimStart('/').replace("..", "")
            val url = URL("${SupabaseConfig.storageUploadBaseUrl}/$safePath")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}")
                setRequestProperty("Content-Type", mimeType)
                setRequestProperty("x-upsert", "true")
                doOutput = true
                outputStream.use { it.write(bytes) }
            }
            val code = conn.responseCode
            if (code in 200..299) {
                Result.success("${SupabaseConfig.storagePublicBaseUrl}/$safePath")
            } else {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                Result.failure(IllegalStateException(extractErrorMessage(err, code)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "تعذر رفع الملف إلى Supabase Storage"))
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
