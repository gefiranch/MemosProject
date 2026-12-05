package com.example.memosproject.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull

data class AuthProfile(
    val username: String?,
    val email: String?
)

/** Email/password authentication without any OTP or email-verification screen. */
class AuthRepository(private val supabase: SupabaseClient) {
    val sessionStatus: Flow<SessionStatus> get() = supabase.auth.sessionStatus

    suspend fun register(email: String, username: String, password: String) {
        // Supabase automatically establishes a session ONLY when Confirm email is disabled.
        supabase.auth.signUpWith(Email) {
            this.email = email.trim().lowercase()
            this.password = password
            data = buildJsonObject { put("username", username.trim()) }
        }
    }

    suspend fun login(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email.trim().lowercase()
            this.password = password
        }
    }

    fun hasSession(): Boolean = supabase.auth.currentSessionOrNull() != null

    fun currentEmail(): String? = supabase.auth.currentUserOrNull()?.email

    /** Read the signed-in user's public auth fields from the current Supabase session. */
    fun currentProfile(): AuthProfile? {
        val user = supabase.auth.currentUserOrNull() ?: return null
        val username = user.userMetadata?.get("username")?.jsonPrimitive?.contentOrNull
            ?.trim()?.takeIf(String::isNotEmpty)
        return AuthProfile(username = username, email = user.email)
    }

    suspend fun logout() {
        supabase.auth.signOut()
    }
}
