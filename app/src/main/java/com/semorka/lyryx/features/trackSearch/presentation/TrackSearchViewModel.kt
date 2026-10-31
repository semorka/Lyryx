package com.semorka.lyryx.features.trackSearch.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.core.data.deezer.DeezerResponse
import com.semorka.lyryx.core.data.deezer.DeezerTrack
import com.semorka.lyryx.core.net.networkClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrackSearchViewModel: ViewModel(){
    private val _trackState = MutableStateFlow<List<DeezerTrack>>(emptyList())
    val trackState = _trackState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    var isLoading = _isLoading.asStateFlow()

    fun findTrack(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) {
            _trackState.value = emptyList()
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _trackState.value = emptyList()
            try {
                val response = networkClient.get("https://api.deezer.com/search") {
                    parameter("q", trimmedQuery)
                    header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    header("Accept", "application/json")
                }
                if (response.status.isSuccess()) {
                    val wrapper = response.body<DeezerResponse>()
                    println("Parsed tracks count: ${wrapper.data.size}")
                    _trackState.value = wrapper.data
                } else {
                    println("Deezer search failed with status: ${response.status}")
                    _trackState.value = emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                println("Deezer search error: ${e.message}")
                _trackState.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}