package com.kyalo.schoolmanagamentapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.model.Student
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StudentState {
    object Idle : StudentState()
    object Loading : StudentState()
    data class Success(val students: List<Student>) : StudentState()
    data class Error(val message: String) : StudentState()
}

class StudentViewModel : ViewModel() {
    private val _studentState = MutableStateFlow<StudentState>(StudentState.Idle)
    val studentState = _studentState.asStateFlow()

    init {
        fetchStudents()
    }

    fun fetchStudents(query: String? = null) {
        viewModelScope.launch {
            _studentState.value = StudentState.Loading
            try {
                val result = if (query.isNullOrBlank()) {
                    SupabaseClient.client.postgrest["students"].select().decodeList<Student>()
                } else {
                    SupabaseClient.client.postgrest["students"]
                        .select {
                            filter {
                                ilike("name", "%$query%")
                            }
                        }.decodeList<Student>()
                }
                _studentState.value = StudentState.Success(result)
            } catch (e: Exception) {
                _studentState.value = StudentState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

    fun addStudent(student: Student) {
        viewModelScope.launch {
            _studentState.value = StudentState.Loading
            try {
                SupabaseClient.client.postgrest["students"].insert(student)
                fetchStudents()
                _studentState.value = StudentState.Idle
            } catch (e: Exception) {
                _studentState.value = StudentState.Error(e.localizedMessage ?: "Failed to add student")
            }
        }
    }
}
