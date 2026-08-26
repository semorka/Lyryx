package com.semorka.lyryx.features.trackSearch.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.core.data.deezer.DeezerResponse
import com.semorka.lyryx.core.data.deezer.DeezerTrack
import com.semorka.lyryx.core.net.networkClient
import io.ktor.client.call.body
import io.ktor.client.request.get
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
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = networkClient.get("https://api.deezer.com/search") {
                    parameter("q", query)
                }
                println("Deezer response status: ${response.status}")
                val rawBody = response.body<String>()
                println("Deezer response body: $rawBody")
                
                if (response.status.isSuccess()) {
                    val wrapper = response.body<DeezerResponse>()
                    println("Parsed tracks count: ${wrapper.data.size}")
                    _trackState.value = wrapper.data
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