package com.example.scheduler

import com.example.data.repository.ChatRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MessageDeliveryEngine(
    private val repository: ChatRepository,
    private val scope: CoroutineScope
) {
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private var tickerJob: Job? = null

    init {
        startDeliveryTicker()
    }

    fun setOnlineMode(online: Boolean) {
        _isOnline.value = online
        if (online) {
            // When transitioning to online, flush all pending offline messages!
            scope.launch(Dispatchers.IO) {
                repository.flushOfflineMessages()
                repository.processDueScheduledMessages(System.currentTimeMillis(), true)
            }
        }
    }

    private fun startDeliveryTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch(Dispatchers.IO) {
            while (isActive) {
                try {
                    val now = System.currentTimeMillis()
                    repository.processDueScheduledMessages(now, _isOnline.value)
                } catch (_: Exception) {
                }
                delay(1000) // check every second
            }
        }
    }
}
