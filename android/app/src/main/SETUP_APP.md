# Nối app với API (V4, V5 phía app)

## 1. Thư viện (build.gradle của module app)
```kotlin
dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-ktx:1.9.3")
    // đã có từ trước: material, recyclerview, appcompat, core-ktx
}
```
Android Studio gợi ý bản mới hơn thì cứ dùng. Cần `minSdk 24` trở lên (định dạng giờ ISO có múi giờ).

## 2. AndroidManifest.xml
```xml
<uses-permission android:name="android.permission.INTERNET" />
<application android:theme="@style/Theme.Clb"
             android:usesCleartextTraffic="true" ...>   <!-- cho phép http:// khi chạy thử -->
```
Khai báo 4 activity như trong `AndroidManifest_snippet.xml`.

## 3. Trỏ app tới server
Sửa `BASE_URL` trong `ApiClient.kt`:
- Máy ảo: `http://10.0.2.2:3000/` (mặc định)
- Điện thoại thật cắm cáp: chạy `adb reverse tcp:3000 tcp:3000`, rồi dùng `http://localhost:3000/`
- Điện thoại thật qua Wi-Fi: dùng IP máy tính, ví dụ `http://192.168.1.10:3000/`

## 4. Chạy thử
1. Server: `npm run db:init` rồi `npm start` (trong `.env` để `DEV_LOGIN=true`).
2. Mở app: tự đăng nhập tài khoản thành viên mẫu (id 2). Nhấn giữ tiêu đề để đổi sang BĐH (id 1).
3. Khi có module đăng nhập thật: gọi `Session.set(token, userId, role)` sau khi đăng nhập, rồi tắt `DEV_LOGIN` trên server.

## 5. Cấu trúc code
```
Giao diện (Activity)  ->  ViewModel  ->  EventRepository  ->  ApiClient (Retrofit)  ->  Server
```
- `EventListViewModel`, `EventDetailViewModel`, `EventFormViewModel`, `RegistrationListViewModel`, `NotificationViewModel`
- Màn hình chỉ vẽ theo `state` và gửi thao tác cho ViewModel; xoay màn hình không mất dữ liệu.
