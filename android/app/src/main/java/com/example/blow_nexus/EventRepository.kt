@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

data class ActionResult(val event: Event, val notified: Int)
data class RegistrationPage(val eventName: String, val capacity: Int, val registered: Int, val items: List<Registration>)
data class NotificationPage(val items: List<NotificationDto>, val unread: Int)

/** Nơi duy nhất app nói chuyện với server. ViewModel chỉ gọi lớp này, không đụng tới Retrofit. */
object EventRepository {
    private val api get() = ApiClient.api

    suspend fun devLogin(userId: Int): ApiResult<DevLoginResponse> =
        safeCall { api.devLogin(DevLoginRequest(userId)) }

    /** UC24: danh sách theo tab (lấy hết các trang, mỗi trang 50). */
    suspend fun events(filter: EventStatus, query: String): ApiResult<List<Event>> {
        val status = when (filter) {
            EventStatus.UPCOMING -> "upcoming"
            EventStatus.ONGOING -> "ongoing"
            EventStatus.ENDED, EventStatus.CANCELLED -> "ended"
        }
        val all = mutableListOf<Event>()
        var page = 1
        while (true) {
            val r = safeCall { api.events(status, query.ifBlank { null }, page, 50) }
            if (r is ApiResult.Failure) return r
            val body = (r as ApiResult.Success).data
            all += body.items.map { it.toEvent() }
            if (body.items.isEmpty() || all.size >= body.total || page >= 10) return ApiResult.Success(all)
            page++
        }
    }

    /** UC25 */
    suspend fun event(id: Int): ApiResult<Event> =
        safeCall { api.event(id) }.map { it.event.toEvent() }

    /** UC21 */
    suspend fun create(req: EventRequest): ApiResult<ActionResult> =
        safeCall { api.createEvent(req) }.map { ActionResult(it.event.toEvent(), it.notifiedCount) }

    /** UC22 */
    suspend fun update(id: Int, req: EventRequest): ApiResult<ActionResult> =
        safeCall { api.updateEvent(id, req) }.map { ActionResult(it.event.toEvent(), it.notifiedCount) }

    /** UC23 */
    suspend fun cancel(id: Int, reason: String): ApiResult<ActionResult> =
        safeCall { api.cancelEvent(id, CancelRequest(reason.trim().ifBlank { null })) }
            .map { ActionResult(it.event.toEvent(), it.notifiedCount) }

    /** UC26: trả luôn sự kiện đã cập nhật để màn hình đổi ngay, không cần gọi thêm. */
    suspend fun register(id: Int): ApiResult<Event> =
        safeCall { api.register(id) }.map { it.event.toEvent() }

    /** UC27 */
    suspend fun unregister(id: Int): ApiResult<Event> =
        safeCall { api.unregister(id) }.map { it.event.toEvent() }

    /** UC28 */
    suspend fun registrations(id: Int): ApiResult<RegistrationPage> =
        safeCall { api.registrations(id, 1, 200) }.map { res ->
            RegistrationPage(res.event.name, res.event.capacity, res.event.registeredCount,
                res.items.map { it.toRegistration() })
        }

    // ----- V5 -----
    suspend fun notifications(): ApiResult<NotificationPage> =
        safeCall { api.notifications(20) }.map { NotificationPage(it.items, it.unreadCount) }

    suspend fun markAllRead(): ApiResult<OkResponse> = safeCall { api.markAllRead() }
}
