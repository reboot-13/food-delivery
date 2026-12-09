package com.example.fooddeliveryandroid.domain.connectionManager

import android.util.Log
import com.example.fooddeliveryandroid.data.remote.network.api.ConnectionApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectionMonitorImpl @Inject constructor(
    private val connectionApi: ConnectionApi,
): ConnectionMonitor{

    private val _connectionState = MutableStateFlow(ConnectionStatus.CONNECTED)
    override val connectionState = _connectionState.asStateFlow()

    val scope = CoroutineScope (
        SupervisorJob() + Dispatchers.IO
    )
    val  mutex = Mutex()
    var pollingJob: Job? = null


    override suspend fun onConnectionLost() {
        mutex.withLock {

            if (pollingJob != null) return

            _connectionState.value = ConnectionStatus.DISCONNECTED
            pollingJob = scope.launch {
                poleServer()
            }
            Log.d("Connection Status", " onConnectionLost: ${connectionState.value.name}")
        }
    }

    override suspend fun onConnectionRestored() {
        mutex.withLock {
            _connectionState.value = ConnectionStatus.CONNECTED
            pollingJob?.cancel()
            pollingJob = null
            Log.d("Connection Status", "onConnectionRestored: ${connectionState.value.name}")
        }
    }

    private suspend fun poleServer() {
        while (currentCoroutineContext().isActive) {
            Log.d("Connection Status", "POLLING SERVER: status - ${connectionState.value.name}, polling Job is Active - ${pollingJob?.isActive}")
            delay(5000)
            try {
                val response = connectionApi.checkConnection()
                if (response.isSuccessful) {
                    mutex.withLock {
                        if (pollingJob === currentCoroutineContext()[Job]) {
                            _connectionState.value = ConnectionStatus.CONNECTED
                            pollingJob?.cancel()
                            pollingJob = null
                        }
                    }
                    return
                }
            } catch (e: CancellationException) {
                throw e
            }
            catch (e: IOException) {

            }
        }
    }

}