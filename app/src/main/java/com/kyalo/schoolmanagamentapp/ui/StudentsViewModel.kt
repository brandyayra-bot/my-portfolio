package com.kyalo.schoolmanagamentapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.model.Student
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StudentsState {
    data object Loading : StudentsState()
    data class Success(val students: List<Student>) : StudentsState()
    data class Error(val message: String) : StudentsState()
}

class StudentsViewModel : ViewModel() {
    private val _studentsState = MutableStateFlow<StudentsState>(StudentsState.Loading)
    val studentsState = _studentsState.asStateFlow()

    init {
        fetchStudents()
    }

    fun fetchStudents() {
        viewModelScope.launch {
            _studentsState.value = StudentsState.Loading
            try {
                val students = SupabaseClient.client.postgrest["students"]
                    .select()
                    .decodeList<Student>()
                _studentsState.value = StudentsState.Success(students)
            } catch (e: Exception) {
                _studentsState.value = StudentsState.Error(e.localizedMessage ?: "Failed to fetch students")
            }
        }
    }
}
