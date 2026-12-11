package com.example.blow_nexus.core.session

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.blow_nexus.core.network.dto.UserDto
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SessionEndReason { EXPIRED, DISABLED }

/** Lưu token và hồ sơ đăng nhập, mã hóa trên máy. */
class SessionManager(
    private val context: Context,
    private val gson: Gson,
) {
    private val prefs: SharedPreferences = openPrefs()

    private val _token = MutableStateFlow(prefs.getString(KEY_TOKEN, null))
    private val _user = MutableStateFlow(readUser())
    private val _events = MutableSharedFlow<SessionEndReason>(extraBufferCapacity = 1)

    val token: StateFlow<String?> = _token.asStateFlow()
    val user: StateFlow<UserDto?> = _user.asStateFlow()
    /** Phát khi phiên bị server kết thúc (hết hạn / khóa). Activity lắng nghe để quay về màn đăng nhập. */
    val events: SharedFlow<SessionEndReason> = _events.asSharedFlow()

    val isLoggedIn: Boolean get() = _token.value != null && _user.value != null
    val isPending: Boolean get() = _user.value?.status == "pending"
    val isAdmin: Boolean get() = _user.value?.let { (it.role == "owner" || it.role == "exec") && it.status == "active" } == true
    val isOwner: Boolean get() = _user.value?.let { it.role == "owner" && it.status == "active" } == true

    fun save(token: String, user: UserDto) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_USER, gson.toJson(user)).apply()
        _token.value = token
        _user.value = user
    }

    fun updateToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
        _token.value = token
    }

    fun updateUser(user: UserDto) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply()
        _user.value = user
    }

    fun clear() {
        prefs.edit().clear().apply()
        _token.value = null
        _user.value = null
    }

    /** @param onlyIfToken chỉ xóa nếu token hiện tại vẫn là token đã gây lỗi (tránh xóa nhầm phiên mới). */
    fun invalidate(reason: SessionEndReason, onlyIfToken: String? = null) {
        if (onlyIfToken != null && _token.value != onlyIfToken) return
        clear()
        _events.tryEmit(reason)
    }

    private fun readUser(): UserDto? = try {
        prefs.getString(KEY_USER, null)?.let { gson.fromJson(it, UserDto::class.java) }
    } catch (_: Exception) { null }

    private fun openPrefs(): SharedPreferences {
        fun create(): SharedPreferences {
            val key = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
            return EncryptedSharedPreferences.create(
                context, FILE, key,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }
        return try {
            create()
        } catch (e: Exception) {
            // Khóa bị hỏng (khôi phục máy, đổi khóa màn hình...): xóa file cũ và tạo lại, người dùng chỉ phải đăng nhập lại.
            context.deleteSharedPreferences(FILE)
            create()
        }
    }

    private companion object {
        const val FILE = "blow_nexus_session"
        const val KEY_TOKEN = "token"
        const val KEY_USER = "user"
    }
}
