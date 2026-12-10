package com.example.blow_nexus.core.network

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

sealed class ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>()
    data class Failure(val error: ApiError) : ApiResult<Nothing>()
}

/** @property code mã lỗi của server (UNAUTHORIZED, VALIDATION_ERROR...) hoặc mã nội bộ (NETWORK, TIMEOUT...). */
data class ApiError(val code: String, val message: String?, val httpStatus: Int? = null) {
    companion object {
        const val NETWORK = "NETWORK"
        const val TIMEOUT = "TIMEOUT"
        const val PARSE = "PARSE"
        const val UNKNOWN = "UNKNOWN"
        const val NOT_ADMIN = "NOT_ADMIN"
    }
}

private data class ErrorEnvelope(val error: ErrorBody?)
private data class ErrorBody(
    val code: String?,
    val message: String?,
    @SerializedName("details") val details: Any?,
)

class ApiCaller(private val gson: Gson) {

    suspend fun <T> call(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        ApiResult.Failure(parseHttp(e))
    } catch (e: SocketTimeoutException) {
        ApiResult.Failure(ApiError(ApiError.TIMEOUT, null))
    } catch (e: IOException) {
        ApiResult.Failure(ApiError(ApiError.NETWORK, null))
    } catch (e: JsonParseException) {
        ApiResult.Failure(ApiError(ApiError.PARSE, null))
    } catch (e: Exception) {
        ApiResult.Failure(ApiError(ApiError.UNKNOWN, e.message))
    }

    private fun parseHttp(e: HttpException): ApiError {
        val raw = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
        val body = try { gson.fromJson(raw, ErrorEnvelope::class.java)?.error } catch (_: Exception) { null }
        return ApiError(body?.code ?: ApiError.UNKNOWN, body?.message, e.code())
    }
}
