# Module Đăng nhập / Hồ sơ (Long) trong app Android của nhóm

Code của Long nằm cùng project `android/` với giao diện quản trị của nhóm, dùng chung package `com.example.blow_nexus`.

## Cách hai phần khớp nhau
- `NexusActivity` là cửa vào (LAUNCHER): Chào mừng → Đăng nhập → Quên mật khẩu → Hồ sơ. Dùng Navigation Component, theme `Theme.BlowNexus`.
- `MainActivity` (giao diện quản trị của nhóm, không sửa) được mở từ màn tổng quan Ban chủ nhiệm (`AdminHomeFragment`, nút "Mở giao diện quản trị của nhóm") sau khi owner/exec đăng nhập.
- Tài nguyên của module này đặt tên riêng để không trùng: `values/nexus_*.xml`, màu chính là `brand_primary` (không phải `primary` của nhóm), layout `activity_nexus.xml`.
- Không dùng Hilt (project nhóm không có): đối tượng dùng chung khai báo ở `core/di/AppContainer.kt`; ViewModel tạo bằng `by appViewModels { ... }`.
- Cần thêm API/repository: khai báo trong `AppContainer`, rồi truyền vào ViewModel qua `appViewModels`.


XML + Kotlin, MVVM + Repository + Retrofit. Backend: thư mục `blow-nexus-backend` (Node.js + PostgreSQL), hợp đồng API ở `API.md`.

> **Lưu ý:** dự án được viết và kiểm tra tĩnh (XML hợp lệ, mọi id/string/drawable đều có định nghĩa, 21 unit test logic đạt) nhưng **chưa được build bằng Android Studio và chưa chạy trên máy/giả lập**. Lần đầu mở có thể cần sửa vài lỗi nhỏ khi Gradle sync/build.

## Mở và chạy
1. Android Studio mới nhất, Gradle JDK 21. Chọn **Open** → thư mục `android` của repo (đã có wrapper Gradle 9.6, AGP 9.4.1).
2. Chạy backend (xem README backend): `npm run db:init && npm run db:seed -- --demo && npm start` (cổng 3000).
3. Giả lập Android gọi máy host qua `http://10.0.2.2:3000/api/v1/` – đã đặt sẵn trong `gradle.properties` (`API_BASE_URL_DEBUG`). Máy thật: đổi thành IP LAN của máy chạy backend. Bản release: điền `API_BASE_URL_RELEASE` (HTTPS).
4. Chạy test: `./gradlew testDebugUnitTest`.

## Màn đã làm
| Mã | Màn | Fragment |
|---|---|---|
| 01 | Chào mừng | `ui/welcome/WelcomeFragment` |
| 02 / QT-09 | Đăng nhập thành viên / Ban chủ nhiệm (cùng một Fragment, đối số `isAdmin`) | `ui/auth/LoginFragment` |
| 03 | Quên mật khẩu + nhập mã đặt lại | `ForgotPasswordFragment`, `ResetPasswordFragment` |
| 10 | Hồ sơ cá nhân: sửa SĐT, đổi mật khẩu, lịch sử, đăng xuất | `ui/profile/*` |
| 10 (tiếp) | Đổi ảnh đại diện: chạm ảnh trên thẻ hồ sơ → chọn ảnh → tự thu nhỏ/nén JPEG ≤ 2 MB → `POST /me/avatar` | `ProfileFragment`, `core/ui/AvatarProcessor` |
| QT-18 | Tài khoản Chủ nhiệm (chỉ owner vào được) → mở QT-23 | `ui/admin/OwnerAccountFragment` |
| QT-21 | Khóa tài khoản (UI dữ liệu giả, chưa gọi API) → quay về QT-19 | `ui/admin/LockAccountFragment` |

Các màn của người khác đang là **placeholder** (`ui/common/PlaceholderFragment`): Home, Events, Scan, Notifications, AdminHome (QT-19), MemberDetail, TransferOwnership (QT-23). AdminHome có hai nút tắt để thử QT-18 và QT-21.

## Cấu trúc
- `core/logic` – kiểm tra dữ liệu, tính số liệu hồ sơ, định dạng (Kotlin thuần, có test trong `src/test`).
- `core/network` – Retrofit, `AuthInterceptor` (gắn token; 401/403 ACCOUNT_DISABLED thì kết thúc phiên), `ApiCaller` đổi lỗi `{error:{code,message}}` thành `ApiResult`.
- `core/session` – `SessionManager`: token + hồ sơ lưu mã hóa (EncryptedSharedPreferences).
- `data/repository` – `AuthRepository`, `ProfileRepository`.
- `ui/<màn>` – Fragment + ViewModel. Điều hướng: `res/navigation/nav_graph.xml`.

## Thêm màn mới (cho các bạn)
1. Tạo Fragment (kế thừa `ViewBindingFragment`) và layout.
2. Trong `nav_graph.xml` đổi `android:name` của destination placeholder tương ứng sang Fragment mới.
3. Muốn API mới: thêm hàm vào interface trong `core/network/api`, DTO vào `dto/ApiModels.kt`, gọi qua `ApiCaller.call { }` trong repository.
4. Màn thêm vào thanh dưới: sửa `res/menu/bottom_nav_menu.xml` và tập `topLevel` trong `MainActivity`.

## Ảnh đại diện khi chạy giả lập
Server trả `avatar_url` theo biến `PUBLIC_URL` trong `.env` của backend. Với giả lập đặt `PUBLIC_URL=http://10.0.2.2:3000` (máy thật: `http://<IP-LAN>:3000`), nếu để `localhost` thì app không tải được ảnh.

## Build APK release
1. Tạo keystore: `keytool -genkeypair -v -keystore blownexus-release.jks -alias blownexus -keyalg RSA -keysize 2048 -validity 10000`
2. Sao chép `keystore.properties.example` thành `keystore.properties` và điền mật khẩu (file này và `*.jks` đã nằm trong `.gitignore`, không commit).
3. Điền `API_BASE_URL_RELEASE` (HTTPS) trong `gradle.properties`.
4. `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`. Không có `keystore.properties` thì bản release không được ký.

## Quy ước
- Đăng nhập xong: `popUpTo(nav_graph) inclusive` rồi vào Home (thành viên) hoặc AdminHome (owner/exec). Đăng xuất / phiên hết hạn: khởi động lại Activity về màn Chào mừng.
- Đổi mật khẩu thành công: server cấp token mới, app thay ngay (đã xử lý trong `AuthRepository.changePassword`).
- Chuỗi hiển thị nằm hết trong `res/values/strings.xml`; màu/kiểu trong `colors.xml`, `styles.xml`.

## Việc còn lại
- Thay `welcome_illustration.png` và `ic_app_logo.png` (đang là ảnh cắt tạm từ mockup) bằng bản xuất từ Figma.
- QT-21 chưa nối API: cần `PATCH /members/{id}/status` kèm `reason`.
- Chưa bật thông báo đẩy (FCM) nên `POST /auth/logout` chưa gửi `fcm_token`.
