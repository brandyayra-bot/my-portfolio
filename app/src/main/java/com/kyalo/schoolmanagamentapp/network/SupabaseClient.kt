package com.kyalo.schoolmanagamentapp.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://bplqrfpzcytmakgccemg.supabase.co", // TODO: Replace the placeholder below with your actual 'anon' key from Supabase Dashboard
        // Replace the placeholder below with your actual project API key (the 'anon' key starting with eyJ)
        supabaseKey = "PASTE_YOUR_EYJ_KEY_HERE"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Realtime)
    }
}
