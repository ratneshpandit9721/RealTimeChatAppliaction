package com.example.realtimechatapplication.di
import com.example.realtimechatapplication.BuildConfig
import com.example.realtimechatapplication.data.local.AuthTokenProvider
import com.example.realtimechatapplication.data.remote.api.AuthApi
import com.example.realtimechatapplication.data.remote.api.ChatApi
import com.example.realtimechatapplication.data.remote.api.UserApi
import com.example.realtimechatapplication.data.remote.socket.ChatSocket
import com.example.realtimechatapplication.data.remote.socket.SocketIoChatSocket
import com.example.realtimechatapplication.data.repository.AuthRepositoryImpl
import com.example.realtimechatapplication.data.repository.ChatRepositoryImpl
import com.example.realtimechatapplication.domain.repository.AuthRepository
import com.example.realtimechatapplication.domain.repository.ChatRepository
import com.example.realtimechatapplication.domain.usecase.LoginUseCase
import com.example.realtimechatapplication.domain.usecase.ObserveChatListUseCase
import com.example.realtimechatapplication.domain.usecase.ObserveMessagesUseCase
import com.example.realtimechatapplication.domain.usecase.RegisterUseCase
import com.example.realtimechatapplication.domain.usecase.RequestOtpUseCase
import com.example.realtimechatapplication.domain.usecase.SendMessageUseCase
import com.example.realtimechatapplication.domain.usecase.VerifyOtpUseCase
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideOkHttp(tokenProvider: AuthTokenProvider): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = tokenProvider.tokenOrNull()
                val req = chain.request().newBuilder().apply {
                    if (!token.isNullOrBlank()) addHeader("Authorization", "Bearer $token")
                }.build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttp: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)

    @Provides
    @Singleton
    fun provideChatApi(retrofit: Retrofit): ChatApi = retrofit.create(ChatApi::class.java)

    @Provides
    @Singleton
    fun provideChatSocket(impl: SocketIoChatSocket): ChatSocket = impl

    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    @Provides
    @Singleton
    fun provideChatRepository(impl: ChatRepositoryImpl): ChatRepository = impl

    @Provides fun provideRegister(repo: AuthRepository) = RegisterUseCase(repo)
    @Provides fun provideLogin(repo: AuthRepository) = LoginUseCase(repo)
   @Provides fun provideRequestOtp(repo: AuthRepository) = RequestOtpUseCase (repo)
    @Provides fun provideVerifyOtp(repo: AuthRepository) = VerifyOtpUseCase(repo)

    @Provides fun provideObserveChatList(repo: ChatRepository) = ObserveChatListUseCase(repo)
    @Provides fun provideObserveMessages(repo: ChatRepository) = ObserveMessagesUseCase(repo)
    @Provides fun provideSendMessage(repo: ChatRepository) = SendMessageUseCase(repo)
}

