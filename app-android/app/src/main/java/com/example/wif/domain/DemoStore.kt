package com.example.wif.domain

import kotlinx.coroutines.flow.Flow

interface DemoStore {
    val data: Flow<DemoData>
    suspend fun update(transform: (DemoData) -> DemoData)
}
