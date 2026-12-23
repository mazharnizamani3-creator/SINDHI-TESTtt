package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Clean Supabase Auth Email OTP / Password Reset integration structure.
 * Zero secrets are hardcoded. Plug in your Supabase Project URL and public Anon Key
 * from the Admin Panel (or configure below during your own build).
 */
class SupabaseAuthClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    companion object {
        // Optional build-time placeholder constants — leave blank when configuring via Admin Panel.
        const val PLACEHOLDER_SUPABASE_URL = ""
        const val PLACEHOLDER_SUPABASE_ANON_KEY = ""
    }

    fun isConfigured(url: String, anonKey: String): Boolean {
        val u = url.trim().ifBlank { PLACEHOLDER_SUPABASE_URL }
        val k = anonKey.trim().ifBlank { PLACEHOLDER_SUPABASE_ANON_KEY }
        return u.startsWith("https://") && k.isNotBlank()
    }

    suspend fun signUpWithEmailOtp(
        supabaseUrl: String,
        anonKey: String,
        email: String,
        password: String,
        fullName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val base = supabaseUrl.trim().trimEnd('/')
            val body = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
                put("data", JSONObject().put("full_name", fullName.trim()))
            }.toString()
            val req = Request.Builder()
                .url("$base/auth/v1/signup")
                .header("apikey", anonKey.trim())
                .header("Content-Type", "application/json")
                .post(body.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error(parseSupabaseError(resp.body?.string().orEmpty(), resp.code))
                }
            }
        }
    }

    suspend fun verifyEmailOtp(
        supabaseUrl: String,
        anonKey: String,
        email: String,
        code: String,
        type: String = "signup"
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val base = supabaseUrl.trim().trimEnd('/')
            val body = JSONObject().apply {
                put("email", email.trim())
                put("token", code.trim())
                put("type", type)
            }.toString()
            val req = Request.Builder()
                .url("$base/auth/v1/verify")
                .header("apikey", anonKey.trim())
                .header("Content-Type", "application/json")
                .post(body.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error(parseSupabaseError(resp.body?.string().orEmpty(), resp.code))
                }
            }
        }
    }

    suspend fun resendEmailOtp(
        supabaseUrl: String,
        anonKey: String,
        email: String,
        type: String = "signup"
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val base = supabaseUrl.trim().trimEnd('/')
            val body = JSONObject().apply {
                put("email", email.trim())
                put("type", type)
            }.toString()
            val req = Request.Builder()
                .url("$base/auth/v1/resend")
                .header("apikey", anonKey.trim())
                .header("Content-Type", "application/json")
                .post(body.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error(parseSupabaseError(resp.body?.string().orEmpty(), resp.code))
                }
            }
        }
    }

    suspend fun sendPasswordResetEmail(
        supabaseUrl: String,
        anonKey: String,
        email: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val base = supabaseUrl.trim().trimEnd('/')
            val body = JSONObject().put("email", email.trim()).toString()
            val req = Request.Builder()
                .url("$base/auth/v1/recover")
                .header("apikey", anonKey.trim())
                .header("Content-Type", "application/json")
                .post(body.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error(parseSupabaseError(resp.body?.string().orEmpty(), resp.code))
                }
            }
        }
    }

    private fun parseSupabaseError(body: String, code: Int): String = try {
        val obj = JSONObject(body)
        obj.optString("msg")
            .ifBlank { obj.optString("error_description") }
            .ifBlank { obj.optString("message") }
            .ifBlank { "Auth error (HTTP $code)" }
    } catch (_: Exception) {
        "Auth error (HTTP $code)"
    }
}
