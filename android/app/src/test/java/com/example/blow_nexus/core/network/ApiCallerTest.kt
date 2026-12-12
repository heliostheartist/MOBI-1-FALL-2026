package com.example.blow_nexus.core.network

import com.google.gson.Gson
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiCallerTest {
    private val caller = ApiCaller(Gson())

    @Test
    fun offlineRequestMapsToNetworkError() = runBlocking {
        val result = caller.call<Unit> { throw IOException("offline") }

        assertEquals(ApiError.NETWORK, (result as ApiResult.Failure).error.code)
    }

    @Test
    fun slowRequestMapsToTimeoutError() = runBlocking {
        val result = caller.call<Unit> { throw SocketTimeoutException("timeout") }

        assertEquals(ApiError.TIMEOUT, (result as ApiResult.Failure).error.code)
    }
}
