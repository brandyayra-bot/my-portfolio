package com.kyalo.schoolmanagamentapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyalo.schoolmanagamentapp.model.Notice
import com.kyalo.schoolmanagamentapp.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed class NoticeState {
    object Idle : NoticeState()
    object Loading : NoticeState()
    data class Success(val notices: List<Notice>) : NoticeState()
    data class Error(val message: String) : NoticeState()
}

class NoticeViewModel : ViewModel() {
    private val _noticeState = MutableStateFlow<NoticeState>(NoticeState.Idle)
    val noticeState = _noticeState.asStateFlow()

    init {
        fetchNotices()
        listenToNotices()
    }

    fun fetchNotices() {
        viewModelScope.launch {
            try {
                val notices = SupabaseClient.client.postgrest["notices"]
                    .select()
                    .decodeList<Notice>()
                _noticeState.value = NoticeState.Success(notices.sortedByDescending { it.id })
            } catch (e: Exception) {
                _noticeState.value = NoticeState.Error(e.localizedMessage ?: "Failed to fetch notices")
            }
        }
    }

    fun postNotice(title: String, content: String, category: String) {
        viewModelScope.launch {
            try {
                val notice = Notice(title = title, content = content, category = category)
                SupabaseClient.client.postgrest["notices"].insert(notice)
                // Realtime will trigger the refresh for everyone
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    private fun listenToNotices() {
        val channel = SupabaseClient.client.channel("notices-changes")
        val flow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "notices"
        }

        flow.onEach {
            fetchNotices()
        }.launchIn(viewModelScope)

        viewModelScope.launch {
            channel.subscribe()
        }
    }
}
