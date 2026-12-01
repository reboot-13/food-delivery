package com.example.fooddeliveryandroid.di

import com.example.fooddeliveryandroid.domain.connectionManager.ConnectionMonitor
import com.example.fooddeliveryandroid.domain.connectionManager.ConnectionMonitorImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class ConnectionModule {

    @Binds
    @Singleton
    abstract fun bindConnectionMonitor(
        implementation: ConnectionMonitorImpl
    ): ConnectionMonitor
}