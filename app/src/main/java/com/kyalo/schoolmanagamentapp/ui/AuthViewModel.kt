package com.kyalo.schoolmanagamentapp.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.model.UserProfile
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    private val _currentUserProfile = MutableStateFlow<UserProfile?>(null)
    val currentUserProfile = _currentUserProfile.asStateFlow()

    init {
        fetchCurrentUserProfile()
    }

    fun clearError() {
        _authState.value = AuthState.Idle
    }

    fun fetchCurrentUserProfile() {
        val user = SupabaseClient.client.auth.currentUserOrNull()
        if (user != null) {
            viewModelScope.launch {
                try {
                    val profile = SupabaseClient.client.postgrest["profiles"]
                        .select {
                            filter {
                                eq("id", user.id)
                            }
                        }.decodeSingle<UserProfile>()
                    _currentUserProfile.value = profile
                } catch (e: Exception) {
                    Log.e("AuthViewModel", "Profile fetch error: ${e.message}")
                }
            }
        }
    }

    fun signUp(email: String, password: String, name: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // The Database Trigger handles profile creation. 
                // We just need to send the metadata.
                SupabaseClient.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                    data = buildJsonObject {
                        put("full_name", name)
                        put("role", role)
                    }
                }
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                val errorMsg = mapError(e)
                Log.e("AuthViewModel", "SignUp Error: $errorMsg")
                _authState.value = AuthState.Error(errorMsg)
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                fetchCurrentUserProfile()
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error(mapError(e))
            }
        }
    }

    private fun mapError(e: Exception): String {
        val message = e.message ?: e.localizedMessage ?: ""
        return when {
            message.contains("Invalid login credentials", ignoreCase = true) -> "Incorrect email or password."
            message.contains("Email not confirmed", ignoreCase = true) -> "Please verify your email address first."
            message.contains("already registered", ignoreCase = true) -> "This email is already in use."
            message.contains("weak_password", ignoreCase = true) -> "Password must be at least 6 characters."
            message.contains("sb_publishable", ignoreCase = true) || message.contains("401", ignoreCase = true) -> "Invalid Supabase Key. Please check your configuration."
            message.isNotBlank() -> message
            else -> "Connection error. Please try again."
        }
    }

    fun uploadAvatar(context: Context, uri: Uri) {
        val user = SupabaseClient.client.auth.currentUserOrNull() ?: return
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: return@launch
                val fileName = "${user.id}_avatar.jpg"
                val bucket = SupabaseClient.client.storage["avatars"]
                
                bucket.upload(fileName, bytes) {
                    upsert = true
                }
                
                val publicUrl = bucket.publicUrl(fileName)
                
                SupabaseClient.client.postgrest["profiles"].update({
                    UserProfile::avatarUrl setTo publicUrl
                }) {
                    filter { eq("id", user.id) }
                }
                
                fetchCurrentUserProfile()
                _authState.value = AuthState.Idle
            } catch (e: Exception) {
                _authState.value = AuthState.Error(mapError(e))
            }
        }
    }

    fun updateProfileDetails(grade: String?, subject: String?) {
        val user = SupabaseClient.client.auth.currentUserOrNull() ?: return
        viewModelScope.launch {
            try {
                SupabaseClient.client.postgrest["profiles"].update({
                    if (grade != null) UserProfile::grade setTo grade
                    if (subject != null) UserProfile::subject setTo subject
                }) {
                    filter { eq("id", user.id) }
                }
                fetchCurrentUserProfile()
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Update details error: ${e.message}")
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.signOut()
                _currentUserProfile.value = null
                _authState.value = AuthState.Idle
            } catch (e: Exception) {
                Log.e("AuthViewModel", "SignOut error: ${e.message}")
            }
        }
    }
}
