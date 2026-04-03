package com.example.realtimechatapplication.data.local

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthTokenProvider @Inject constructor(
    tokenStore: TokenStore,
    appScope: CoroutineScope,
) {
    private val tokenRef = AtomicReference<String?>(null)

    init {
        appScope.launch {
            tokenStore.token
                .distinctUntilChanged()
                .collect { tokenRef.set(it) }
        }
    }

    fun tokenOrNull(): String? = tokenRef.get()
}

