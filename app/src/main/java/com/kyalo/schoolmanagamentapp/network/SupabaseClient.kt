package com.kyalo.schoolmanagamentapp.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://bplqrfpzcytmakgccemg.supabase.co",
        supabaseKey = "sb_publishable_PRTN-GkaEGnYh3n0_G9LMw_9Bp77xmi"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }
}
