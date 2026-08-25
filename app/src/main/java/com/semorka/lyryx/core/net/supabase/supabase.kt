package com.semorka.lyryx.core.net.supabase

import com.semorka.lyryx.BuildConfig
import com.semorka.lyryx.core.data.ApiConfig
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.ktor.client.plugins.HttpTimeout

@OptIn(SupabaseInternal::class)
val supabase = createSupabaseClient(
    supabaseUrl = ApiConfig.SUPABASE_URL,
    supabaseKey = ApiConfig.SUPABASE_KEY
) {
    install(Functions.Companion)

    httpConfig {
        install(HttpTimeout)
    }
}