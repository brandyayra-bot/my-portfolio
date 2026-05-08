package com.kyalo.schoolmanagamentapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.model.Teacher
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class TeachersState {
    object Idle : TeachersState()
    object Loading : TeachersState()
    data class Success(val teachers: List<Teacher>) : TeachersState()
    data class Error(val message: String) : TeachersState()
}

class TeachersViewModel : ViewModel() {
    private val _teachersState = MutableStateFlow<TeachersState>(TeachersState.Idle)
    val teachersState = _teachersState.asStateFlow()

    init {
        fetchTeachers()
    }

    fun fetchTeachers() {
        viewModelScope.launch {
            _teachersState.value = TeachersState.Loading
            try {
                val teachers = SupabaseClient.client.postgrest["teachers"]
                    .select()
                    .decodeList<Teacher>()
                _teachersState.value = TeachersState.Success(teachers)
            } catch (e: Exception) {
                _teachersState.value = TeachersState.Error(e.localizedMessage ?: "Failed to fetch teachers")
            }
        }
    }

    fun addTeacher(teacher: Teacher, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _teachersState.value = TeachersState.Loading
            try {
                SupabaseClient.client.postgrest["teachers"].insert(teacher)
                fetchTeachers()
                onSuccess()
            } catch (e: Exception) {
                _teachersState.value = TeachersState.Error(e.localizedMessage ?: "Failed to add teacher")
            }
        }
    }
}
