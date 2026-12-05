package com.example.voiceup.data.api

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.util.concurrent.ConcurrentHashMap

class PersistentCookieJar(context: Context) : CookieJar {

    private val prefs: SharedPreferences = context.getSharedPreferences("ahl_cookie_prefs", Context.MODE_PRIVATE)
    private val cookieMap = ConcurrentHashMap<String, MutableList<Cookie>>()

    init {
        try {
            loadCookiesFromPrefs()
        } catch (_: Exception) {
            prefs.edit().clear().apply()
        }
    }

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        try {
            val host = url.host
            val currentCookies = cookieMap.getOrPut(host) { mutableListOf() }

            for (cookie in cookies) {
                currentCookies.removeAll { it.name == cookie.name }
                currentCookies.add(cookie)
            }

            saveCookiesToPrefs()
        } catch (_: Exception) {}
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return try {
            val host = url.host
            val now = System.currentTimeMillis()
            val cookiesForHost = cookieMap[host] ?: return emptyList()

            val validCookies = cookiesForHost.filter { it.expiresAt > now }
            if (validCookies.size != cookiesForHost.size) {
                cookieMap[host] = validCookies.toMutableList()
                saveCookiesToPrefs()
            }

            validCookies
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearCookies() {
        cookieMap.clear()
        try {
            prefs.edit().clear().apply()
        } catch (_: Exception) {}
    }

    fun hasAhlSessionCookie(): Boolean {
        val now = System.currentTimeMillis()
        return cookieMap.values.flatten().any { it.name == "ahl_session" && it.expiresAt > now }
    }

    private fun saveCookiesToPrefs() {
        try {
            val editor = prefs.edit()
            for ((host, cookies) in cookieMap) {
                val serialized = cookies.joinToString(";") { "${it.name}=${it.value}|${it.domain}|${it.path}|${it.expiresAt}|${it.secure}|${it.httpOnly}" }
                editor.putString(host, serialized)
            }
            editor.apply()
        } catch (_: Exception) {}
    }

    private fun loadCookiesFromPrefs() {
        try {
            for ((host, value) in prefs.all) {
                val serialized = value as? String ?: continue
                val cookieList = mutableListOf<Cookie>()
                for (raw in serialized.split(";")) {
                    if (raw.isBlank()) continue
                    val parts = raw.split("|")
                    if (parts.size >= 6) {
                        val nameValue = parts[0].split("=")
                        if (nameValue.size == 2) {
                            try {
                                val domainHost = parts[1]
                                val builder = Cookie.Builder()
                                    .name(nameValue[0])
                                    .value(nameValue[1])
                                    .path(parts[2])
                                    .expiresAt(parts[3].toLongOrNull() ?: (System.currentTimeMillis() + 86400000L))

                                if (domainHost.isNotBlank()) {
                                    builder.hostOnlyDomain(domainHost)
                                }

                                if (parts[4].toBoolean()) builder.secure()
                                if (parts[5].toBoolean()) builder.httpOnly()

                                cookieList.add(builder.build())
                            } catch (_: Exception) {
                                // Ignore unparseable cookie
                            }
                        }
                    }
                }
                if (cookieList.isNotEmpty()) {
                    cookieMap[host] = cookieList
                }
            }
        } catch (_: Exception) {
            prefs.edit().clear().apply()
        }
    }
}
