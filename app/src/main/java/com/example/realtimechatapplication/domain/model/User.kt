package com.example.realtimechatapplication.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
    val isOnline: Boolean = false,
    val lastSeenEpochMs: Long? = null,
)

