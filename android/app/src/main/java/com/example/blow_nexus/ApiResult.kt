package com.example.clb

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/** Kết quả gọi API: thành công có dữ liệu, thất bại có mã lỗi + thông báo tiếng Việt + lỗi từng ô (nếu có). */
sealed class ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>()
    data class Failure(
        val code: String,
        val message: String,
        val fields: Map<String, String> = emptyMap(),
        val httpStatus: Int = 0
    ) : ApiResult<Nothing>()
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Failure -> this
}

private data class ErrorBody(val code: String?, val message: String?, val fields: Map<String, String>?)
private data class ErrorEnvelope(val error: ErrorBody?)

private fun <T> parseError(r: Response<T>): ApiResult.Failure {
    val raw = try { r.errorBody()?.string() } catch (e: Exception) { null }
    val parsed = try { Gson().fromJson(raw, ErrorEnvelope::class.java)?.error } catch (e: Exception) { null }
    val message = parsed?.message ?: when (r.code()) {
        401 -> "Phiên đăng nhập đã hết hạn"
        403 -> "Bạn không có quyền thực hiện thao tác này"
        404 -> "Không tìm thấy dữ liệu"
        in 500..599 -> "Máy chủ đang gặp sự cố, thử lại sau"
        else -> "Có lỗi xảy ra (${r.code()})"
    }
    return ApiResult.Failure(parsed?.code ?: "HTTP_${r.code()}", message, parsed?.fields.orEmpty(), r.code())
}

/** Bọc mọi lệnh gọi Retrofit: không bao giờ ném lỗi mạng ra ngoài, luôn trả về ApiResult. */
suspend fun <T> safeCall(block: suspend () -> Response<T>): ApiResult<T> =
    try {
        val r = block()
        val body = r.body()
        when {
            r.isSuccessful && body != null -> ApiResult.Success(body)
            r.isSuccessful -> ApiResult.Failure("EMPTY_BODY", "Máy chủ trả về dữ liệu trống", httpStatus = r.code())
            else -> parseError(r)
        }
    } catch (e: CancellationException) {
        throw e                       // huỷ coroutine (đóng màn hình) thì không được nuốt
    } catch (e: IOException) {
        ApiResult.Failure("NETWORK", "Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại.")
    } catch (e: Exception) {
        ApiResult.Failure("UNKNOWN", e.message ?: "Có lỗi xảy ra")
    }
