package com.example.ktt_task.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context,
) {

    private val prefs = context
        .getSharedPreferences("session", Context.MODE_PRIVATE)


    var currentUserId: String?
        get() = prefs.getString(KEY_CURRENT, null)
        private set(value) = prefs.edit().putString(KEY_CURRENT, value).apply()


    val signedInUserIds: Set<String>
        get() = prefs.getStringSet(KEY_SIGNED_IN, emptySet()).orEmpty()

    val isLoggedIn: Boolean
        get() = currentUserId != null


    fun signIn(userId: String) {
        prefs.edit()
            .putString(KEY_CURRENT, userId)
            .putStringSet(KEY_SIGNED_IN, signedInUserIds + userId)
            .apply()
    }


    fun switchTo(userId: String) {
        if (userId in signedInUserIds) {
            currentUserId = userId
        }
    }


    fun signOut() {
        val current = currentUserId ?: return
        prefs.edit()
            .putStringSet(KEY_SIGNED_IN, signedInUserIds - current)
            .remove(KEY_CURRENT)
            .apply()
    }

    private companion object {
        const val KEY_CURRENT = "current_user_id"
        const val KEY_SIGNED_IN = "signed_in_user_ids"
    }
}
