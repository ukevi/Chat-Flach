package com.example.data.repository

import android.accounts.AccountManager
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlin.math.absoluteValue
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class GoogleUser(
    val id: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null,
    val idToken: String? = null,
    val isVerified: Boolean = true,
    val avatarIndex: Int = 0,
    val lastActive: Long = System.currentTimeMillis(),
    val isGuest: Boolean = false
)

val GUEST_USER = GoogleUser(
    id = "guest_user",
    displayName = "Guest",
    email = "guest@chatflash.local",
    avatarIndex = 1,
    isGuest = true,
    lastActive = System.currentTimeMillis()
)

class AuthRepository(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE).also {
        purgeRemovedPersonalAccount(it)
    }

    private fun purgeRemovedPersonalAccount(sharedPrefs: SharedPreferences) {
        val removedEmail = "kevenhh121@gmail.com"
        val editor = sharedPrefs.edit()
        var changed = false

        val activeEmail = sharedPrefs.getString(KEY_ACTIVE_USER_EMAIL, null)
        val userEmail = sharedPrefs.getString(KEY_USER_EMAIL, null)
        if (activeEmail.equals(removedEmail, ignoreCase = true) || userEmail.equals(removedEmail, ignoreCase = true)) {
            editor.remove(KEY_ACTIVE_USER_EMAIL)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_NAME)
                .remove(KEY_USER_EMAIL)
                .putBoolean(KEY_HAS_CHOSEN_AUTH, false)
                .putBoolean(KEY_IS_GUEST, false)
            changed = true
        }

        val registered = sharedPrefs.getStringSet(KEY_REGISTERED_EMAILS, null)
        if (registered != null && registered.any { it.equals(removedEmail, ignoreCase = true) }) {
            editor.putStringSet(
                KEY_REGISTERED_EMAILS,
                registered.filterNot { it.equals(removedEmail, ignoreCase = true) }.toSet()
            )
            changed = true
        }

        val savedJson = sharedPrefs.getString(KEY_SAVED_ACCOUNTS_JSON, null)
        if (!savedJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(savedJson)
                val filtered = JSONArray()
                var removedAny = false
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    if (obj.optString("email").equals(removedEmail, ignoreCase = true)) {
                        removedAny = true
                    } else {
                        filtered.put(obj)
                    }
                }
                if (removedAny) {
                    editor.putString(KEY_SAVED_ACCOUNTS_JSON, filtered.toString())
                    changed = true
                }
            } catch (_: Exception) {
            }
        }

        if (changed) {
            editor.apply()
        }
    }

    private val _savedAccounts = MutableStateFlow<List<GoogleUser>>(loadSavedAccounts())
    val savedAccounts: StateFlow<List<GoogleUser>> = _savedAccounts.asStateFlow()

    private val _currentUser = MutableStateFlow<GoogleUser?>(loadActiveUser())
    val currentUser: StateFlow<GoogleUser?> = _currentUser.asStateFlow()

    private val _lastLoginTimestamp = MutableStateFlow<Long>(if (_currentUser.value != null) System.currentTimeMillis() else 0L)
    val lastLoginTimestamp: StateFlow<Long> = _lastLoginTimestamp.asStateFlow()

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    val hasChosenAuth: Boolean
        get() = prefs.getBoolean(KEY_HAS_CHOSEN_AUTH, false)

    private fun GoogleUser.toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("id", id)
        obj.put("displayName", displayName)
        obj.put("email", email)
        obj.put("photoUrl", photoUrl ?: "")
        obj.put("idToken", idToken ?: "")
        obj.put("isVerified", isVerified)
        obj.put("avatarIndex", avatarIndex)
        obj.put("lastActive", lastActive)
        obj.put("isGuest", isGuest)
        return obj
    }

    private fun JSONObject.toGoogleUser(): GoogleUser {
        return GoogleUser(
            id = optString("id", optString("email")),
            displayName = optString("displayName", "User"),
            email = optString("email"),
            photoUrl = optString("photoUrl").takeIf { it.isNotBlank() },
            idToken = optString("idToken").takeIf { it.isNotBlank() },
            isVerified = optBoolean("isVerified", true),
            avatarIndex = optInt("avatarIndex", 0),
            lastActive = optLong("lastActive", System.currentTimeMillis()),
            isGuest = optBoolean("isGuest", false)
        )
    }

    private fun getDeviceGoogleAccounts(): List<GoogleUser> {
        val list = mutableListOf<GoogleUser>()
        try {
            val am = AccountManager.get(context)
            val accounts = am.getAccountsByType("com.google")
            for (acc in accounts) {
                val email = acc.name
                if (!email.isNullOrBlank() && email.contains("@") && !email.equals("kevenhh121@gmail.com", ignoreCase = true)) {
                    val displayName = email.substringBefore("@")
                        .replace(".", " ")
                        .split(" ")
                        .joinToString(" ") { part ->
                            part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                        }
                    list.add(
                        GoogleUser(
                            id = email,
                            displayName = displayName,
                            email = email,
                            avatarIndex = (email.hashCode().absoluteValue % 6),
                            isGuest = false,
                            lastActive = System.currentTimeMillis()
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.d("AuthRepository", "Device accounts lookup: ${e.message}")
        }
        return list
    }

    private fun loadSavedAccounts(): List<GoogleUser> {
        val deviceAccounts = getDeviceGoogleAccounts()
        val jsonStr = prefs.getString(KEY_SAVED_ACCOUNTS_JSON, null)
        val savedList = mutableListOf<GoogleUser>()
        if (!jsonStr.isNullOrBlank()) {
            try {
                val array = JSONArray(jsonStr)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val user = obj.toGoogleUser()
                    if (!user.isGuest && user.email.isNotBlank() && !user.email.equals("kevenhh121@gmail.com", ignoreCase = true)) {
                        savedList.add(user)
                    }
                }
            } catch (e: Exception) {
                Log.e("AuthRepository", "Failed to parse saved accounts", e)
            }
        }

        val merged = mutableListOf<GoogleUser>()
        for (acc in deviceAccounts) {
            if (merged.none { it.email.equals(acc.email, ignoreCase = true) }) {
                merged.add(acc)
            }
        }
        for (acc in savedList) {
            if (merged.none { it.email.equals(acc.email, ignoreCase = true) }) {
                merged.add(acc)
            }
        }
        saveAccountsList(merged)
        return merged
    }

    fun addDeviceAccount(email: String, name: String? = null): GoogleUser {
        val displayName = name ?: email.substringBefore("@")
            .replace(".", " ")
            .split(" ")
            .joinToString(" ") { part ->
                part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
        val user = GoogleUser(
            id = email,
            displayName = displayName,
            email = email,
            avatarIndex = (email.hashCode().absoluteValue % 6),
            isGuest = false,
            lastActive = System.currentTimeMillis()
        )
        val current = _savedAccounts.value.toMutableList()
        val index = current.indexOfFirst { it.email.equals(email, ignoreCase = true) }
        if (index >= 0) {
            current[index] = user
        } else {
            current.add(0, user)
        }
        saveAccountsList(current)
        _savedAccounts.value = current
        switchAccount(user)
        return user
    }

    private fun loadActiveUser(): GoogleUser? {
        val hasChosen = prefs.getBoolean(KEY_HAS_CHOSEN_AUTH, false)
        if (!hasChosen) {
            return null // Show Gateway so user can choose Login / Guest / Create Account
        }

        val isGuest = prefs.getBoolean(KEY_IS_GUEST, false)
        if (isGuest) {
            return GUEST_USER
        }

        val accounts = loadSavedAccounts()
        val activeEmail = prefs.getString(KEY_ACTIVE_USER_EMAIL, null)
        return if (activeEmail != null) {
            accounts.find { it.email.equals(activeEmail, ignoreCase = true) } ?: accounts.firstOrNull()
        } else {
            accounts.firstOrNull()
        }
    }

    private fun saveAccountsList(accounts: List<GoogleUser>) {
        val array = JSONArray()
        accounts.filterNot { it.isGuest }.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_SAVED_ACCOUNTS_JSON, array.toString()).apply()
    }

    /**
     * Signs in as a guest (temporary session, not saved across uninstalls).
     */
    fun signInAsGuest(guestDisplayName: String = GUEST_USER.displayName): GoogleUser {
        val guest = GUEST_USER.copy(displayName = guestDisplayName, lastActive = System.currentTimeMillis())
        prefs.edit()
            .putBoolean(KEY_HAS_CHOSEN_AUTH, true)
            .putBoolean(KEY_IS_GUEST, true)
            .putString(KEY_ACTIVE_USER_EMAIL, guest.email)
            .apply()

        _currentUser.value = guest
        _lastLoginTimestamp.value = System.currentTimeMillis()
        _authError.value = null
        return guest
    }

    /**
     * Switches the active session to the chosen account.
     */
    fun switchAccount(user: GoogleUser) {
        val accounts = _savedAccounts.value.toMutableList()
        val index = accounts.indexOfFirst { it.email.equals(user.email, ignoreCase = true) }
        val updatedUser = user.copy(lastActive = System.currentTimeMillis(), isGuest = false)

        if (index >= 0) {
            accounts[index] = updatedUser
        } else {
            accounts.add(0, updatedUser)
        }

        saveAccountsList(accounts)
        prefs.edit()
            .putBoolean(KEY_HAS_CHOSEN_AUTH, true)
            .putBoolean(KEY_IS_GUEST, false)
            .putString(KEY_ACTIVE_USER_EMAIL, updatedUser.email)
            .putString(KEY_USER_ID, updatedUser.id)
            .putString(KEY_USER_NAME, updatedUser.displayName)
            .putString(KEY_USER_EMAIL, updatedUser.email)
            .apply()

        _savedAccounts.value = accounts
        _currentUser.value = updatedUser
        _lastLoginTimestamp.value = System.currentTimeMillis()
        _authError.value = null
    }

    /**
     * Creates a permanent account and switches to it.
     */
    fun createPermanentAccount(
        name: String,
        email: String,
        avatarIndex: Int = 0,
        photoUrl: String? = null
    ): GoogleUser {
        val trimmedEmail = email.trim()
        val trimmedName = if (name.isNotBlank()) name.trim() else trimmedEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

        val newUser = GoogleUser(
            id = trimmedEmail,
            displayName = trimmedName,
            email = trimmedEmail,
            avatarIndex = avatarIndex,
            isGuest = false,
            photoUrl = photoUrl ?: "https://lh3.googleusercontent.com/a/default-user",
            lastActive = System.currentTimeMillis()
        )

        markAccountRegistered(trimmedEmail)
        switchAccount(newUser)
        return newUser
    }

    fun markAccountRegistered(email: String) {
        val trimmed = email.trim().lowercase()
        if (trimmed.isBlank() || trimmed.contains("guest")) return
        val currentSet = prefs.getStringSet(KEY_REGISTERED_EMAILS, emptySet())?.toMutableSet()
            ?: mutableSetOf()
        currentSet.add(trimmed)
        prefs.edit().putStringSet(KEY_REGISTERED_EMAILS, currentSet).apply()
    }

    fun isAccountRegisteredLocally(email: String): Boolean {
        val trimmed = email.trim().lowercase()
        if (trimmed.isBlank()) return false
        val currentSet = prefs.getStringSet(KEY_REGISTERED_EMAILS, emptySet()) ?: emptySet()
        return currentSet.contains(trimmed)
    }

    fun addOrUpdateAccount(
        name: String,
        email: String,
        avatarIndex: Int = 0,
        photoUrl: String? = null
    ): GoogleUser {
        return createPermanentAccount(name, email, avatarIndex, photoUrl)
    }

    /**
     * Removes an account from the saved list.
     */
    fun removeAccount(email: String) {
        val accounts = _savedAccounts.value.filterNot { it.email.equals(email, ignoreCase = true) }
        saveAccountsList(accounts)
        _savedAccounts.value = accounts

        if (_currentUser.value?.email.equals(email, ignoreCase = true)) {
            val next = accounts.firstOrNull()
            if (next != null) {
                switchAccount(next)
            } else {
                prefs.edit().remove(KEY_ACTIVE_USER_EMAIL).apply()
                _currentUser.value = null
            }
        }
    }

    fun clearError() {
        _authError.value = null
    }

    /**
     * Google One-Tap Credential Manager sign in
     */
    suspend fun signInWithGoogle(
        activityContext: Context,
        serverClientId: String? = null,
        cancelledMessage: String = "Account selection cancelled",
        unavailableMessage: String = "Google Sign-In is unavailable on this device. Please create or enter an account manually.",
        onSuccess: (GoogleUser) -> Unit,
        onError: (String) -> Unit
    ) {
        _isSigningIn.value = true
        _authError.value = null

        withContext(Dispatchers.IO) {
            try {
                val credentialManager = CredentialManager.create(activityContext)
                val resolvedClientId = serverClientId
                    ?: runCatching {
                        val resId = activityContext.resources.getIdentifier("default_web_client_id", "string", activityContext.packageName)
                        if (resId != 0) activityContext.getString(resId) else null
                    }.getOrNull()
                    ?: "599840048003-vd3k2kgmmht2vvv905kmr8cc4loe0fgd.apps.googleusercontent.com"

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(resolvedClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = activityContext
                )

                val credential = result.credential
                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val email = googleIdTokenCredential.id
                    val displayName = googleIdTokenCredential.displayName ?: email.substringBefore("@")
                    val photoUrl = googleIdTokenCredential.profilePictureUri?.toString()
                    val user = GoogleUser(
                        id = email,
                        displayName = displayName,
                        email = email,
                        photoUrl = photoUrl,
                        idToken = googleIdTokenCredential.idToken,
                        isGuest = false
                    )
                    withContext(Dispatchers.Main) {
                        switchAccount(user)
                        _isSigningIn.value = false
                        onSuccess(user)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _isSigningIn.value = false
                        _authError.value = unavailableMessage
                        onError(unavailableMessage)
                    }
                }
            } catch (e: GetCredentialCancellationException) {
                withContext(Dispatchers.Main) {
                    _isSigningIn.value = false
                    _authError.value = cancelledMessage
                    onError(cancelledMessage)
                }
            } catch (e: Exception) {
                Log.w("AuthRepository", "CredentialManager failed: ${e.message}")
                withContext(Dispatchers.Main) {
                    _isSigningIn.value = false
                    _authError.value = unavailableMessage
                    onError(unavailableMessage)
                }
            }
        }
    }

    fun signInDirectly(name: String, email: String, photoUrl: String? = null) {
        createPermanentAccount(name, email, 0, photoUrl)
        _isSigningIn.value = false
        _authError.value = null
    }

    suspend fun signOut(activityContext: Context) {
        withContext(Dispatchers.IO) {
            try {
                val credentialManager = CredentialManager.create(activityContext)
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("AuthRepository", "Failed to clear credential state: ${e.message}")
            }
            prefs.edit()
                .remove(KEY_ACTIVE_USER_EMAIL)
                .remove(KEY_IS_GUEST)
                .apply()
            withContext(Dispatchers.Main) {
                _currentUser.value = null
                _lastLoginTimestamp.value = 0L
            }
        }
    }

    companion object {
        private const val KEY_SAVED_ACCOUNTS_JSON = "saved_accounts_json"
        private const val KEY_ACTIVE_USER_EMAIL = "active_user_email"
        private const val KEY_HAS_CHOSEN_AUTH = "has_chosen_auth"
        private const val KEY_IS_GUEST = "is_guest_mode"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_REGISTERED_EMAILS = "registered_emails_set"
    }
}
