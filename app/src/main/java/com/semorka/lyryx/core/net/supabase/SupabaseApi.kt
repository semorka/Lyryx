package com.semorka.lyryx.core.net.supabase

import com.semorka.lyryx.core.net.ApiConfig
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.storage.Storage
import io.ktor.client.plugins.HttpTimeout

@OptIn(SupabaseInternal::class)
val supabase = createSupabaseClient(
    supabaseUrl = ApiConfig.SUPABASE_URL,
    supabaseKey = ApiConfig.SUPABASE_KEY
) {
    install(Functions)
    install(Storage)
    install(Auth)

    httpConfig {
        install(HttpTimeout) {
            requestTimeoutMillis = 600_000
            connectTimeoutMillis = 30_000
            socketTimeoutMillis = 600_000
        }
    }
}