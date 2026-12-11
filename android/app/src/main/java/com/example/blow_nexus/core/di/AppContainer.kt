package com.example.blow_nexus.core.di

import android.content.Context
import com.example.blow_nexus.BuildConfig
import com.example.blow_nexus.core.network.ApiCaller
import com.example.blow_nexus.core.network.AuthInterceptor
import com.example.blow_nexus.core.network.api.AuthApi
import com.example.blow_nexus.core.network.api.AttendanceApi
import com.example.blow_nexus.core.network.api.MeApi
import com.example.blow_nexus.core.network.api.MembersApi
import com.example.blow_nexus.core.network.api.LeaveRequestsApi
import com.example.blow_nexus.core.session.SessionManager
import com.example.blow_nexus.data.repository.AuthRepository
import com.example.blow_nexus.data.repository.AttendanceRepository
import com.example.blow_nexus.data.repository.MembersRepository
import com.example.blow_nexus.data.repository.LeaveRequestsRepository
import com.example.blow_nexus.data.repository.ProfileRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Nơi khởi tạo và giữ các đối tượng dùng chung (mạng, phiên đăng nhập, repository).
 * Dự án nhóm không dùng Hilt nên nối tay: thêm API/repository mới thì khai báo thêm ở đây.
 */
class AppContainer(context: Context) {

    val gson: Gson = GsonBuilder().serializeNulls().create()
    val session = SessionManager(context.applicationContext, gson)

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor(session))
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            }
        }
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    private val attendanceApi: AttendanceApi = retrofit.create(AttendanceApi::class.java)
    private val meApi: MeApi = retrofit.create(MeApi::class.java)
    private val membersApi: MembersApi = retrofit.create(MembersApi::class.java)
    private val leaveRequestsApi: LeaveRequestsApi = retrofit.create(LeaveRequestsApi::class.java)
    private val apiCaller = ApiCaller(gson)

    val authRepository = AuthRepository(authApi, apiCaller, session)
    val attendanceRepository = AttendanceRepository(attendanceApi, apiCaller)
    val profileRepository = ProfileRepository(meApi, apiCaller, session)
    val membersRepository = MembersRepository(membersApi, apiCaller)
    val leaveRequestsRepository = LeaveRequestsRepository(leaveRequestsApi, apiCaller)
}
