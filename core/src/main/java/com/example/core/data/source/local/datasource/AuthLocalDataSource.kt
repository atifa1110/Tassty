package com.example.core.data.source.local.datasource

import com.example.core.data.source.local.datastore.AppSessionDataStore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthLocalDataSource @Inject constructor(
    private val dataStore: AppSessionDataStore
) {
    suspend fun getAccessToken(): String? {
        return dataStore.appSession
            .map { it.tokens.accessToken }
            .firstOrNull()
    }
}