//package com.example.realtimechatapplication.data.repository
//
//import com.example.realtimechatapplication.data.local.TokenStore
//import com.example.realtimechatapplication.data.remote.api.AuthApi
//import com.example.realtimechatapplication.data.remote.api.dto.LoginRequest
//import com.example.realtimechatapplication.data.remote.api.dto.OtpRequest
//import com.example.realtimechatapplication.data.remote.api.dto.RegisterRequest
//import com.example.realtimechatapplication.domain.model.User
//import com.example.realtimechatapplication.domain.repository.AuthRepository
//import retrofit2.HttpException
//import javax.inject.Inject
//import javax.inject.Singleton
//
//@Singleton
//class AuthRepositoryImpl @Inject constructor(
//    private val api: AuthApi,
//    private val tokenStore: TokenStore,
//) : AuthRepository {
//    override suspend fun register(name: String, email: String, password: String): Result<Unit> {
//        return runCatching {
//            val body = RegisterRequest(name = name, email = email, password = password)
//            val res = callWith404Fallback(
//                primary = { api.register(body) },
//                fallback = { api.register(body) },
//            )
//            check(res.) { res.message ?: "Registration failed" }
//        }
//    }
//
//    override suspend fun login(email: String, password: String): Result<User> {
//        return runCatching {
//            val body = LoginRequest(email = email, password = password)
//            val res = callWith404Fallback(
//                primary = { api.login(body) },
//                fallback = { api.login(body) },
//            )
//            tokenStore.saveToken(res.token)
//            tokenStore.saveUser(id = res.user.id, name = res.user.name, email = res.user.email)
//            User(
//                id = res.user.id,
//                name = res.user.name,
//                email = res.user.email,
//                avatarUrl = res.user.avatarUrl,
//            )
//        }
//    }
//
//    override suspend fun verifyOtp(email: String, otp: String): Result<Unit> {
//        return runCatching {
//            val res = api.verifyEmail(email, otp)
//            check( res.message ?: "Email verification failed" })
//        }
//    }
//
//    override suspend fun logout(): Result<Unit> {
//        return runCatching {
//            tokenStore.clear()
//        }
//    }
//
//
//    private suspend fun <T> callWith404Fallback(
//        primary: suspend () -> T,
//        fallback: suspend () -> T,
//    ): T {
//        return try {
//            primary()
//        } catch (e: HttpException) {
//            if (e.code() == 404) fallback() else throw e
//        }
//    }
//}


package com.example.realtimechatapplication.data.repository

import com.example.realtimechatapplication.data.local.TokenStore
import com.example.realtimechatapplication.data.remote.api.AuthApi
import com.example.realtimechatapplication.data.remote.api.dto.LoginRequest
import com.example.realtimechatapplication.data.remote.api.dto.OtpRequest
import com.example.realtimechatapplication.data.remote.api.dto.RegisterRequest
import com.example.realtimechatapplication.data.remote.api.dto.VerifyOtp
import com.example.realtimechatapplication.domain.model.User
import com.example.realtimechatapplication.domain.repository.AuthRepository
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenStore: TokenStore,
) : AuthRepository {

    override suspend fun register(
        name: String,
        email: String,
        password: String
    ): Result<Unit> {
        return runCatching {
            val body = RegisterRequest(
                name = name,
                email = email,
                password = password
            )

            val res = callWith404Fallback(
                primary = { api.register(body) },
                fallback = { api.register(body) },
            )

            // Backend does NOT return `success`, so validate via message
        }
    }

//    override suspend fun login(
//        email: String,
//        password: String
//    ): Result<User> {
//        return runCatching {
//            val body = LoginRequest(email, password)
//
//            val res = callWith404Fallback(
//                primary = { api.login(body) },
//                fallback = { api.login(body) },
//            )
//
//            tokenStore.saveToken(res.token)
//            tokenStore.saveUser(
//                id = res.user.id,
//                name = res.user.name,
//                email = res.user.email
//            )
//
//            User(
//                id = res.user.id,
//                name = res.user.name,
//                email = res.user.email,
//                avatarUrl = res.user.avatarUrl
//            )
//        }
//    }

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val body = LoginRequest(email, password)
            val res = api.login(body) // no fallback needed

            tokenStore.saveToken(res.token)
            tokenStore.saveUser(
                id = res.user.id,
                name = res.user.name,
                email = res.user.email
            )

            Result.success(
                User(
                    id = res.user.id,
                    name = res.user.name,
                    email = res.user.email,
                    avatarUrl = res.user.avatarUrl
                )
            )
        } catch (e: HttpException) {
            val errorMsg = try {
                val json = e.response()?.errorBody()?.string()
                if (!json.isNullOrEmpty()) {
                    org.json.JSONObject(json).getString("message") // <--- this reads "Invalid email or password"
                } else {
                    "Login failed"
                }
            } catch (ex: Exception) {
                "Login failed"
            }
            Result.failure(Exception(errorMsg))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Login failed"))
        }
    }

    override suspend fun requestOtp(email: String): Result<Unit> {
        return runCatching {
            api.requestOtp(OtpRequest(email))
        }
    }

    override suspend fun verifyOtp(
        email: String,
        otp: String
    ): Result<Unit> {
        return runCatching {
            api.verifyOtp(VerifyOtp(email, otp))
        }
    }




//    override suspend fun verifyOtp(
//        email: String,
//        otp: String
//    ): Result<Unit> {
//        return runCatching {
//            val res = api.(email, otp)
//
//            // Backend returns message only
//        }
//    }

    override suspend fun logout(): Result<Unit> {
        return runCatching {
            runCatching { api.logout() } // backend may return 400 for already-invalid sessions
            tokenStore.clear() // clear local data
        }
    }

    override suspend fun logoutAll(): Result<Unit> {
        return runCatching {
            runCatching { api.logoutAll() }
            tokenStore.clear()
        }
    }

    private suspend fun <T> callWith404Fallback(
        primary: suspend () -> T,
        fallback: suspend () -> T,
    ): T {
        return try {
            primary()
        } catch (e: HttpException) {
            if (e.code() == 404) fallback() else throw e
        }
    }
}