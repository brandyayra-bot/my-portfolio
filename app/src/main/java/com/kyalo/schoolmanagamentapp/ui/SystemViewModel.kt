package com.kyalo.schoolmanagamentapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

data class SchoolStats(
    val students: String = "0",
    val teachers: String = "0",
    val notices: String = "0",
    val users: String = "0",
    val events: String = "0"
)

class SystemViewModel : ViewModel() {
    private val _stats = MutableStateFlow(SchoolStats())
    val stats = _stats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        refreshStats()
    }

    fun refreshStats() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = SupabaseClient.client.postgrest.rpc("get_school_stats").decodeAs<JsonObject>()
                _stats.value = SchoolStats(
                    students = response["students"]?.jsonPrimitive?.content ?: "0",
                    teachers = response["teachers"]?.jsonPrimitive?.content ?: "0",
                    notices = response["notices"]?.jsonPrimitive?.content ?: "0",
                    users = response["users"]?.jsonPrimitive?.content ?: "0",
                    events = response["events"]?.jsonPrimitive?.content ?: "0"
                )
            } catch (e: Exception) {
                // Fallback to 0 if function doesn't exist yet
            } finally {
                _isLoading.value = false
            }
        }
    }
}
