package com.example.fooddeliveryandroid.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryandroid.domain.connectionManager.ConnectionMonitor
import com.example.fooddeliveryandroid.domain.connectionManager.ConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


@HiltViewModel
class MainScaffoldViewModel @Inject constructor(
    private val connectionMonitor: ConnectionMonitor
): ViewModel() {

    val connectionState = connectionMonitor.connectionState
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            ConnectionStatus.CONNECTED
        )
}