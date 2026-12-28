package com.example.rickandmorty.dataSource

import kotlinx.coroutines.flow.Flow

interface NetworkMonitor {
    val observeNetworkStatus: Flow<Boolean>
}