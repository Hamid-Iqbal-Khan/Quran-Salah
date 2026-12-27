package com.hamidiqbal.quransalah.data.backup

import android.accounts.Account
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.util.Log
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.hamidiqbal.quransalah.data.local.QuranDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Personal data backup to the user's OWN Google Drive, in the hidden "app data" folder that only this app
 * can see (scope drive.appdata). Nothing here goes to the app's Firebase.
 *
 * Backed up: Quran Last Seen & bookmarks, reading history, favourite Surahs/Paras, prayer tracker,
 * Hadith "continue reading" and settings, prayer reminder settings, shop cart.
 */
object DriveBackup {
    private const val TAG = "DriveBackup"
    private const val FILE_NAME = "quran-salah-backup.json"
    private const val SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    private const val STATE_PREFS = "drive_backup_state"

    /** Preference files that are copied to the backup (whole files). */
    private val PREF_FILES = listOf("quran_favorites", "hadith_library", "prayer_reminder_prefs", "shop_cart")

    /** Room tables that are copied (the mosque cache is not: it's re-downloaded by location). */
    private val TABLES = listOf("bookmarks", "last_read", "reading_history", "salah_records")

    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val bgScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    data class BackupInfo(val fileId: String, val modifiedTime: String, val sizeBytes: Long)

    sealed class Status {
        object Idle : Status()
        object Working : Status()
        data class Done(val message: String) : Status()
        data class Error(val message: String) : Status()
    }

    private val _status = MutableStateFlow<Status>(Status.Idle)
    val status: StateFlow<Status> = _status.asStateFlow()

    private val _driveEmail = MutableStateFlow<String?>(null)
    /** Google account whose Drive holds this user's backup (null = not connected). */
    val driveEmail: StateFlow<String?> = _driveEmail.asStateFlow()

    private val _lastBackupAt = MutableStateFlow(0L)
    val lastBackupAt: StateFlow<Long> = _lastBackupAt.asStateFlow()

    private var appUserId: String? = null

    private fun state(ctx: Context) = ctx.applicationContext.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)

    /** Call when the signed-in user changes (null = signed out). */
    fun setUser(ctx: Context, uid: String?) {
        appUserId = uid
        val p = state(ctx)
        _driveEmail.value = uid?.let { p.getString("email_$it", null) }
        _lastBackupAt.value = uid?.let { p.getLong("last_$it", 0L) } ?: 0L
    }

    /** True once we've asked this user (after sign-in on this phone) whether to restore. */
    fun wasRestoreOffered(ctx: Context, uid: String) = state(ctx).getBoolean("offered_$uid", false)
    fun markRestoreOffered(ctx: Context, uid: String) = state(ctx).edit().putBoolean("offered_$uid", true).apply()

    fun clearStatus() {
        _status.value = Status.Idle
    }

    // ------------------------------------------------------------------ Authorization

    fun authorizationRequest(email: String? = _driveEmail.value): AuthorizationRequest {
        val b = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(SCOPE)))
        if (!email.isNullOrBlank()) b.setAccount(Account(email, "com.google"))
        return b.build()
    }

    /**
     * Gets an access token without showing anything. Returns null when the user must approve
     * (first time, or permission was removed) — the UI then shows Google's consent screen.
     */
    suspend fun silentToken(ctx: Context): String? {
        if (_driveEmail.value == null) return null
        return try {
            val result = Identity.getAuthorizationClient(ctx).authorize(authorizationRequest()).await()
            if (result.hasResolution()) null else result.accessToken
        } catch (e: Exception) {
            Log.w(TAG, "silent auth: ${e.message}")
            null
        }
    }

    /** After consent: remembers which Google account the backup lives in. */
    suspend fun onAuthorized(ctx: Context, result: AuthorizationResult): String? {
        val token = result.accessToken ?: return null
        val email = withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url("https://www.googleapis.com/drive/v3/about?fields=user(emailAddress)")
                    .header("Authorization", "Bearer $token").build()
                http.newCall(req).execute().use { r ->
                    if (!r.isSuccessful) null
                    else JSONObject(r.body?.string().orEmpty()).optJSONObject("user")?.optString("emailAddress")
                }
            }.getOrNull()
        }
        if (!email.isNullOrBlank()) {
            _driveEmail.value = email
            appUserId?.let { state(ctx).edit().putString("email_$it", email).apply() }
        }
        return token
    }

    fun disconnect(ctx: Context) {
        appUserId?.let { state(ctx).edit().remove("email_$it").apply() }
        _driveEmail.value = null
    }

    // ------------------------------------------------------------------ Drive files

    suspend fun findBackup(token: String): BackupInfo? = withContext(Dispatchers.IO) {
        val url = "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder" +
            "&q=" + java.net.URLEncoder.encode("name='$FILE_NAME'", "UTF-8") +
            "&fields=" + java.net.URLEncoder.encode("files(id,modifiedTime,size)", "UTF-8") +
            "&orderBy=modifiedTime%20desc"
        val req = Request.Builder().url(url).header("Authorization", "Bearer $token").build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw IllegalStateException(driveError(r.code, r.body?.string().orEmpty()))
            val f = JSONObject(r.body?.string().orEmpty()).optJSONArray("files")?.optJSONObject(0) ?: return@use null
            BackupInfo(f.getString("id"), f.optString("modifiedTime"), f.optString("size").toLongOrNull() ?: 0L)
        }
    }

    /** Uploads this phone's data. [onlyIfChanged] skips the upload when nothing changed since last time. */
    suspend fun backup(ctx: Context, token: String, onlyIfChanged: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        val payload = export(ctx)
        val hash = sha256(payload.toString().replace(Regex("\"createdAt\":\\d+"), ""))
        val uid = appUserId
        if (onlyIfChanged && uid != null && state(ctx).getString("hash_$uid", null) == hash) return@withContext true
        val bytes = payload.toString().toByteArray()
        val existing = findBackup(token)
        val json = "application/json".toMediaType()
        val req = if (existing == null) {
            val meta = JSONObject().put("name", FILE_NAME).put("parents", JSONArray().put("appDataFolder"))
            val body = MultipartBody.Builder().setType("multipart/related".toMediaType())
                .addPart(meta.toString().toRequestBody(json))
                .addPart(bytes.toRequestBody(json))
                .build()
            Request.Builder().url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
                .header("Authorization", "Bearer $token").post(body).build()
        } else {
            Request.Builder().url("https://www.googleapis.com/upload/drive/v3/files/${existing.fileId}?uploadType=media")
                .header("Authorization", "Bearer $token").patch(bytes.toRequestBody(json)).build()
        }
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw IllegalStateException(driveError(r.code, r.body?.string().orEmpty()))
        }
        val now = System.currentTimeMillis()
        _lastBackupAt.value = now
        uid?.let { state(ctx).edit().putLong("last_$it", now).putString("hash_$it", hash).apply() }
        true
    }

    /** Downloads the backup and replaces this phone's personal data with it. The app must restart afterwards. */
    suspend fun restore(ctx: Context, token: String): Boolean = withContext(Dispatchers.IO) {
        val info = findBackup(token) ?: return@withContext false
        val req = Request.Builder().url("https://www.googleapis.com/drive/v3/files/${info.fileId}?alt=media")
            .header("Authorization", "Bearer $token").build()
        val text = http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw IllegalStateException(driveError(r.code, r.body?.string().orEmpty()))
            r.body?.string().orEmpty()
        }
        import(ctx, JSONObject(text))
        appUserId?.let { state(ctx).edit().remove("hash_$it").apply() }
        true
    }

    /** Called when the app goes to the background: quiet backup if connected and something changed. */
    fun autoBackup(ctx: Context) {
        val app = ctx.applicationContext
        if (appUserId == null || _driveEmail.value == null) return
        bgScope.launch {
            try {
                val token = silentToken(app) ?: return@launch
                backup(app, token, onlyIfChanged = true)
            } catch (e: Exception) {
                Log.w(TAG, "auto backup: ${e.message}")
            }
        }
    }

    private fun driveError(code: Int, body: String = ""): String {
        val err = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
        val msg = err?.optString("message").orEmpty()
        val reason = err?.optJSONArray("errors")?.optJSONObject(0)?.optString("reason").orEmpty()
        Log.w(TAG, "Drive error $code $reason: $msg")
        return when {
            reason == "accessNotConfigured" || msg.contains("has not been used", true) || msg.contains("is disabled", true) ->
                "Google Drive backup isn't switched on for this app yet (Drive API is disabled in the app's Google Cloud project)."
            code == 401 -> "Google Drive permission expired. Tap \"Back up now\" to connect again."
            reason == "insufficientPermissions" || msg.contains("insufficient", true) ->
                "Google Drive permission wasn't fully given. Tap \"Back up now\" and allow access."
            code == 403 -> "Google Drive refused the request: ${msg.ifBlank { "access denied" }}"
            code == 404 -> "Backup not found."
            else -> "Google Drive error ($code). Check your internet connection and try again."
        }
    }

    // ------------------------------------------------------------------ Local data <-> JSON

    private fun export(ctx: Context): JSONObject {
        val root = JSONObject().put("version", 1).put("createdAt", System.currentTimeMillis())
        val prefs = JSONObject()
        PREF_FILES.forEach { name ->
            val p = ctx.getSharedPreferences(name, Context.MODE_PRIVATE)
            val o = JSONObject()
            p.all.forEach { (k, v) ->
                val e = when (v) {
                    is Boolean -> JSONObject().put("t", "b").put("v", v)
                    is Int -> JSONObject().put("t", "i").put("v", v)
                    is Long -> JSONObject().put("t", "l").put("v", v)
                    is Float -> JSONObject().put("t", "f").put("v", v.toDouble())
                    is String -> JSONObject().put("t", "s").put("v", v)
                    is Set<*> -> JSONObject().put("t", "ss").put("v", JSONArray(v.map { it.toString() }))
                    else -> null
                }
                if (e != null) o.put(k, e)
            }
            prefs.put(name, o)
        }
        root.put("prefs", prefs)

        val db = QuranDatabase.getDatabase(ctx).openHelper.readableDatabase
        val tables = JSONObject()
        TABLES.forEach { t ->
            val limit = if (t == "reading_history") " ORDER BY timestamp DESC LIMIT 500" else ""
            val rows = JSONArray()
            db.query("SELECT * FROM $t$limit").use { c -> while (c.moveToNext()) rows.put(rowToJson(c)) }
            tables.put(t, rows)
        }
        root.put("tables", tables)
        return root
    }

    private fun rowToJson(c: Cursor): JSONObject {
        val o = JSONObject()
        for (i in 0 until c.columnCount) {
            val name = c.getColumnName(i)
            when (c.getType(i)) {
                Cursor.FIELD_TYPE_INTEGER -> o.put(name, c.getLong(i))
                Cursor.FIELD_TYPE_FLOAT -> o.put(name, c.getDouble(i))
                Cursor.FIELD_TYPE_STRING -> o.put(name, c.getString(i))
                Cursor.FIELD_TYPE_NULL -> o.put(name, JSONObject.NULL)
                else -> {}
            }
        }
        return o
    }

    private fun import(ctx: Context, root: JSONObject) {
        root.optJSONObject("prefs")?.let { prefs ->
            PREF_FILES.forEach { name ->
                val o = prefs.optJSONObject(name) ?: return@forEach
                val ed = ctx.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear()
                o.keys().forEach { k ->
                    val e = o.getJSONObject(k)
                    when (e.optString("t")) {
                        "b" -> ed.putBoolean(k, e.getBoolean("v"))
                        "i" -> ed.putInt(k, e.getInt("v"))
                        "l" -> ed.putLong(k, e.getLong("v"))
                        "f" -> ed.putFloat(k, e.getDouble("v").toFloat())
                        "s" -> ed.putString(k, e.getString("v"))
                        "ss" -> {
                            val a = e.getJSONArray("v")
                            ed.putStringSet(k, (0 until a.length()).map { a.getString(it) }.toSet())
                        }
                    }
                }
                ed.commit()
            }
        }
        root.optJSONObject("tables")?.let { tables ->
            val db = QuranDatabase.getDatabase(ctx).openHelper.writableDatabase
            db.beginTransaction()
            try {
                TABLES.forEach { t ->
                    val rows = tables.optJSONArray(t) ?: return@forEach
                    db.execSQL("DELETE FROM $t")
                    for (i in 0 until rows.length()) {
                        val r = rows.getJSONObject(i)
                        val cv = ContentValues()
                        r.keys().forEach { k ->
                            when (val v = r.get(k)) {
                                JSONObject.NULL -> cv.putNull(k)
                                is Int -> cv.put(k, v.toLong())
                                is Long -> cv.put(k, v)
                                is Double -> cv.put(k, v)
                                is Boolean -> cv.put(k, if (v) 1L else 0L)
                                else -> cv.put(k, v.toString())
                            }
                        }
                        db.insert(t, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE, cv)
                    }
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    private fun sha256(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    /** Restarts the app so every screen reloads the restored data. */
    fun restartApp(ctx: Context) {
        val intent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        ctx.startActivity(intent)
        Runtime.getRuntime().exit(0)
    }
}
