@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import com.example.blow_nexus.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

object ApiConfig {
    val BASE_URL: String get() = BuildConfig.API_BASE_URL.let { if (it.endsWith('/')) it else "$it/" }
}

interface EventApi {
    // UC24, UC25
    @GET("events")
    suspend fun events(
        @Query("status") status: String?,
        @Query("q") q: String?,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<EventListResponse>

    @GET("events/{id}")
    suspend fun event(@Path("id") id: Int): Response<EventResponse>

    // UC21, UC22, UC23 (chỉ BĐH)
    @POST("events")
    suspend fun createEvent(@Body body: EventRequest): Response<ActionResponse>

    @PUT("events/{id}")
    suspend fun updateEvent(@Path("id") id: Int, @Body body: EventRequest): Response<ActionResponse>

    @POST("events/{id}/cancel")
    suspend fun cancelEvent(@Path("id") id: Int, @Body body: CancelRequest): Response<ActionResponse>

    // UC26, UC27 (chỉ thành viên)
    @POST("events/{id}/registrations")
    suspend fun register(@Path("id") id: Int): Response<RegisterResponse>

    @DELETE("events/{id}/registrations/me")
    suspend fun unregister(@Path("id") id: Int): Response<EventResponse>

    // UC28 (chỉ BĐH)
    @GET("events/{id}/registrations")
    suspend fun registrations(
        @Path("id") id: Int,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<RegistrationListResponse>

    // V5
    @GET("notifications")
    suspend fun notifications(@Query("limit") limit: Int): Response<NotificationListResponse>

    @POST("notifications/read-all")
    suspend fun markAllRead(): Response<OkResponse>

    @POST("notifications/{id}/read")
    suspend fun markRead(@Path("id") id: Int): Response<OkResponse>
}

object ApiClient {
    val api: EventApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(Session.authInterceptor())
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EventApi::class.java)
    }
}
