package com.kyalo.schoolmanagamentapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.model.SchoolEvent
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class EventsState {
    object Loading : EventsState()
    data class Success(val events: List<SchoolEvent>) : EventsState()
    data class Error(val message: String) : EventsState()
}

class EventsViewModel : ViewModel() {
    private val _eventsState = MutableStateFlow<EventsState>(EventsState.Loading)
    val eventsState = _eventsState.asStateFlow()

    init {
        fetchEvents()
    }

    fun fetchEvents() {
        viewModelScope.launch {
            _eventsState.value = EventsState.Loading
            try {
                // Fetching from Supabase 'events' table
                val events = SupabaseClient.client.postgrest["events"]
                    .select()
                    .decodeList<SchoolEvent>()
                _eventsState.value = EventsState.Success(events)
            } catch (e: Exception) {
                _eventsState.value = EventsState.Error(e.localizedMessage ?: "Failed to fetch events")
            }
        }
    }
}
