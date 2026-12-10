package com.example.blow_nexus.core.network

import com.example.blow_nexus.core.session.SessionEndReason
import com.example.blow_nexus.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import org.json.JSONObject

/** Gắn Bearer token; khi server báo token hết hạn hoặc tài khoản bị khóa thì kết thúc phiên. */
class AuthInterceptor(private val session: SessionManager) : Interceptor {

    private val publicPaths = listOf("auth/login", "auth/forgot-password", "auth/reset-password")

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val isPublic = publicPaths.any { path.endsWith(it) }
        val token = session.token.value

        val authed = if (!isPublic && token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else request

        val response = chain.proceed(authed)
        if (!isPublic && token != null && (response.code == 401 || response.code == 403)) {
            val code = try {
                JSONObject(response.peekBody(8 * 1024).string()).getJSONObject("error").getString("code")
            } catch (_: Exception) { null }
            when {
                response.code == 401 && (code == "TOKEN_EXPIRED" || code == "UNAUTHORIZED") ->
                    session.invalidate(SessionEndReason.EXPIRED, onlyIfToken = token)
                response.code == 403 && code == "ACCOUNT_DISABLED" ->
                    session.invalidate(SessionEndReason.DISABLED, onlyIfToken = token)
            }
        }
        return response
    }
}
