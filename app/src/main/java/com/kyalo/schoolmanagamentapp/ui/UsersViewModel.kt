package com.kyalo.schoolmanagamentapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.model.UserProfile
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UsersState {
    data object Loading : UsersState()
    data class Success(val users: List<UserProfile>) : UsersState()
    data class Error(val message: String) : UsersState()
}

class UsersViewModel : ViewModel() {
    private val _usersState = MutableStateFlow<UsersState>(UsersState.Loading)
    val usersState = _usersState.asStateFlow()

    init {
        fetchUsers()
    }

    fun fetchUsers() {
        viewModelScope.launch {
            _usersState.value = UsersState.Loading
            try {
                val users = SupabaseClient.client.postgrest["profiles"].select().decodeList<UserProfile>()
                _usersState.value = UsersState.Success(users)
            } catch (e: Exception) {
                _usersState.value = UsersState.Error(e.localizedMessage ?: "Failed to fetch users")
            }
        }
    }
}
