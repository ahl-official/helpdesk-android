package com.ahl.helpdesk.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.ahl.helpdesk.data.api.AhlUserProfile
import com.ahl.helpdesk.data.api.LoginRequest
import com.ahl.helpdesk.data.api.NetworkClient
import com.ahl.helpdesk.data.api.VerifyOtpRequest
import com.ahl.helpdesk.data.model.User
import com.ahl.helpdesk.data.model.UserRole
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object AhlAuthRepository {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private var prefs: SharedPreferences? = null
    private var appContext: Context? = null
    private val gson = Gson()

    fun initPrefs(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("ahl_user_prefs", Context.MODE_PRIVATE)
            val cachedUser = loadUserFromPrefs()
            if (cachedUser != null) {
                _currentUser.value = cachedUser
            }
        }
    }

    private data class ApiErrorPayload(
        val error: String? = null,
        val message: String? = null
    )

    private fun extractErrorMessage(response: retrofit2.Response<*>, fallback: String): String {
        val rawError = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!rawError.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(rawError, ApiErrorPayload::class.java)
                val msg = parsed?.error ?: parsed?.message
                if (!msg.isNullOrBlank()) return msg
            } catch (_: Exception) {
                // Fall back to generic message if errorBody is not JSON
            }
        }
        return fallback
    }

    suspend fun requestOtp(waNumber: String): String? {
        _authError.value = null
        try {
            val response = NetworkClient.getService().login(LoginRequest(waNumber))
            if (response.isSuccessful && response.body()?.success == true) {
                return response.body()?.data?.sessionId
            } else {
                val bodyErr = response.body()?.error ?: response.body()?.message
                _authError.value = bodyErr ?: extractErrorMessage(response, "Failed to request OTP (${response.code()})")
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            _authError.value = when (e) {
                is java.net.SocketTimeoutException -> "Request timed out. Please check your connection and try again."
                else -> e.localizedMessage ?: "Network error"
            }
        }
        return null
    }

    suspend fun verifyOtp(sessionId: String, otp: String): Boolean {
        _authError.value = null
        try {
            val response = NetworkClient.getService().verifyOtp(VerifyOtpRequest(sessionId, otp))
            if (response.isSuccessful && response.body()?.success == true) {
                val profile = response.body()?.data?.user ?: response.body()?.user
                if (profile != null) {
                    val user = mapProfileToUser(profile)
                    saveUserToPrefs(user)
                    _currentUser.value = user
                    appContext?.let { com.ahl.helpdesk.notifications.HelpDeskNotificationHelper.registerCurrentFcmToken(it) }
                    return true
                }
            } else {
                val bodyErr = response.body()?.error ?: response.body()?.message
                _authError.value = bodyErr ?: extractErrorMessage(response, "OTP Verification failed (${response.code()})")
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            _authError.value = when (e) {
                is java.net.SocketTimeoutException -> "Request timed out. Please check your connection and try again."
                else -> e.localizedMessage ?: "Network error"
            }
        }
        return false
    }

    suspend fun restoreSession(): Boolean {
        val hasCookie = NetworkClient.getCookieJar()?.hasAhlSessionCookie() == true
        val cachedUser = loadUserFromPrefs()

        if (hasCookie || cachedUser != null) {
            try {
                val response = NetworkClient.getService().getProfile()
                if (response.isSuccessful && response.body()?.success == true) {
                    val profile = response.body()?.data?.user ?: response.body()?.user
                    if (profile != null) {
                        val user = mapProfileToUser(profile)
                        saveUserToPrefs(user)
                        _currentUser.value = user
                        appContext?.let { com.ahl.helpdesk.notifications.HelpDeskNotificationHelper.registerCurrentFcmToken(it) }
                        return true
                    }
                } else if (response.code() == 401 || response.code() == 403) {
                    clearLocalSession()
                    return false
                }
            } catch (_: Exception) {
                if (hasCookie && cachedUser != null) {
                    _currentUser.value = cachedUser
                    return true
                }
            }
        }
        clearLocalSession()
        return false
    }

    private fun clearLocalSession() {
        NetworkClient.getCookieJar()?.clearCookies()
        prefs?.edit()?.clear()?.apply()
        _currentUser.value = null
        AhlGrievanceRepository.clearCache()
    }

    fun logout() {
        val ctx = appContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (ctx != null) {
                    com.ahl.helpdesk.notifications.HelpDeskNotificationHelper.unregisterCurrentTokenSync(ctx)
                }
                NetworkClient.getService().logout()
            } catch (_: Exception) {}
            clearLocalSession()
        }
    }

    private fun mapProfileToUser(profile: AhlUserProfile): User {
        val isAdmin =
            !profile.uid.equals("user-vinitt", ignoreCase = true) &&
                    (profile.isHelpdeskAdmin == true ||
                            profile.isVoiceupAdmin == true ||
                            profile.role.equals("admin", ignoreCase = true))
        val isResolver =
            isAdmin || profile.uid == "user-amit"
        return User(
            id = profile.uid,
            employeeId = profile.uid,
            name = profile.name,
            email = profile.email ?: "${profile.uid}@company.com",
            role = if (isResolver) UserRole.RESOLVER else UserRole.EMPLOYEE,
            designation = profile.designation ?: "Employee",
            department = profile.department ?: "General"
        )
    }

    fun setMockUser(user: User) {
        saveUserToPrefs(user)
        _currentUser.value = user
    }

    private fun saveUserToPrefs(user: User) {
        prefs?.edit()?.putString("cached_user_json", gson.toJson(user))?.apply()
    }

    private fun loadUserFromPrefs(): User? {
        val json = prefs?.getString("cached_user_json", null) ?: return null
        return try {
            gson.fromJson(json, User::class.java)
        } catch (_: Exception) {
            null
        }
    }
}
