package com.example.fooddeliveryandroid.domain.connectionManager

import kotlinx.coroutines.flow.StateFlow

interface ConnectionMonitor {
    val connectionState: StateFlow<ConnectionStatus>

    suspend fun onConnectionLost()

    suspend fun onConnectionRestored()
}