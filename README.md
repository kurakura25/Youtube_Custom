# YouTube Custom — Ứng dụng Android (Kotlin & Jetpack Compose)

Ứng dụng Android mô phỏng nền tảng chia sẻ video **YouTube Custom** (`com.example.youtube_custom`), được xây dựng bằng **Kotlin**, **Jetpack Compose**, **Material Design 3**, kiến trúc **MVVM** và lưu trữ cục bộ bằng **Jetpack DataStore Preferences**.

> Dự án phục vụ học phần **Phát triển ứng dụng trên thiết bị di động (Android)** — Mã học phần: **TEE0419**.

## Mục lục

1. [Giới thiệu dự án](#1-giới-thiệu-dự-án)
2. [Thông tin tác giả](#2-thông-tin-tác-giả)
3. [Công nghệ sử dụng](#3-công-nghệ-sử-dụng)
4. [Chức năng chính](#4-chức-năng-chính)
5. [Giao diện ứng dụng](#5-giao-diện-ứng-dụng)
6. [Cấu trúc thư mục](#6-cấu-trúc-thư-mục)
7. [Hướng dẫn cài đặt](#7-hướng-dẫn-cài-đặt)
8. [Hướng dẫn biên dịch APK](#8-hướng-dẫn-biên-dịch-apk)
9. [Hướng dẫn sử dụng](#9-hướng-dẫn-sử-dụng)
10. [Kiến trúc hệ thống](#10-kiến-trúc-hệ-thống)
11. [Giới hạn của ứng dụng](#11-giới-hạn-của-ứng-dụng)
12. [Hướng phát triển](#12-hướng-phát-triển)


---

## 1. Giới thiệu dự án

- **Tên ứng dụng:** YouTube Custom
- **Application ID:** `com.example.youtube_custom`
- **Mô tả tổng quan:** Ứng dụng di động Android mô phỏng trải nghiệm duyệt, tìm kiếm, xem video, xem video dọc Shorts, quản lý kênh đăng ký, thư viện cá nhân và tùy chỉnh hồ sơ với giao diện hoàn toàn bằng tiếng Việt.
- **Mục tiêu xây dựng:** Áp dụng kiến thức lập trình Android hiện đại (Jetpack Compose, Material Design 3, Navigation Compose, StateFlow, MVVM, DataStore Preferences) vào một sản phẩm có cấu trúc rõ ràng, điều hướng mượt mà và xử lý dữ liệu tương tác thực tế.
- **Lý do lựa chọn đề tài:** Nền tảng video trực tuyến quen thuộc với người dùng và bao hàm nhiều bài toán thực tiễn của ứng dụng di động: danh sách cuộn dọc hiệu năng cao, bộ lọc danh mục, tìm kiếm có lịch sử, trình phát video có fallback, phân trang dọc (Shorts), lưu trạng thái cục bộ và chuyển đổi Light/Dark Mode.
- **Đối tượng sử dụng:** Giảng viên đánh giá học phần, sinh viên học lập trình Android bằng Kotlin/Compose và người dùng muốn tham khảo cấu trúc dự án MVVM đơn giản, sạch sẽ.

---

## 2. Thông tin tác giả

| Trường thông tin | Nội dung |
| --- | --- |
| **Họ và tên** | Từ Văn Hải |
| **Mã sinh viên** | K235480106022 |
| **Lớp** | 59KMT |
| **Học phần** | Phát triển ứng dụng trên thiết bị di động (Android) |
| **Mã học phần** | TEE0419 |


---

## 3. Công nghệ sử dụng

| Thành phần | Công nghệ / Thư viện | Phiên bản tham chiếu |
| --- | --- | --- |
| Ngôn ngữ | Kotlin | `2.0.21` |
| Framework giao diện | Jetpack Compose (BOM) | `2024.10.01` |
| Hệ thống thiết kế | Material Design 3 (`material3`, `material-icons-extended`) | Theo Compose BOM |
| Android Gradle Plugin | AGP | `8.7.3` |
| Điều hướng | Navigation Compose | `2.8.5` |
| Quản lý trạng thái | Lifecycle ViewModel Compose & `StateFlow` | `2.8.7` |
| Lưu trữ cục bộ | Jetpack DataStore Preferences | `1.1.1` |
| Tải ảnh | Coil Compose | `2.7.0` |
| Xử lý bất đồng bộ | Kotlinx Coroutines Android | `1.9.0` |
| SDK | `minSdk = 24`, `targetSdk = 35`, `compileSdk = 35` | Android 7.0 – 15 |
| IDE | Android Studio | Khuyến nghị Ladybug / mới hơn |

> Kho lưu trữ đồng thời có kèm bản xem trước tương tác trên web (`src/`, React + Vite + Tailwind CSS v4) để trải nghiệm nhanh giao diện và luồng nghiệp vụ ngay trên trình duyệt.

---

## 4. Chức năng chính

| STT | Chức năng | Mô tả chi tiết |
| --- | --- | --- |
| 1 | Trang chủ (Home) | Header với logo YouTube Custom, nút tìm kiếm, bảng thông báo, avatar hồ sơ; bộ lọc danh mục (`Tất cả`, `Âm nhạc`, `Gaming`, `Tin tức`, `Học tập`, `Công nghệ`, `Giải trí`); 16 video mẫu tỷ lệ 16:9 kèm thời lượng, avatar kênh, lượt xem, ngày đăng và menu 3 chấm. |
| 2 | Tìm kiếm | Tìm theo tiêu đề, mô tả và tên kênh; nút xóa từ khóa; lọc theo danh mục; lưu và xóa lịch sử tìm kiếm gần đây; gợi ý từ khóa; thông báo trạng thái trống khi không có kết quả. |
| 3 | Xem chi tiết video | Trình phát video mô phỏng ổn định (play/pause, thanh tua, phát lại, thời lượng); Like/Dislike loại trừ lẫn nhau; chia sẻ bằng Android `ACTION_SEND` Intent; lưu vào Xem sau; thêm vào Yêu thích; Đăng ký/Hủy đăng ký kênh; mô tả mở rộng; bình luận thời gian thực; danh sách video đề xuất. |
| 4 | Shorts | Giao diện video dọc toàn màn hình với `VerticalPager` để vuốt chuyển giữa 6 Shorts mẫu; hỗ trợ tìm kiếm Shorts, Like, mở bảng bình luận và gửi bình luận mới, chia sẻ và đăng ký kênh. |
| 5 | Đăng ký | Danh sách các kênh đã đăng ký kèm avatar, số người đăng ký và video mới nhất; nút hủy đăng ký; giao diện trống thân thiện khi chưa theo dõi kênh nào. |
| 6 | Thư viện | Chia thành 5 mục rõ ràng: Video đã xem gần đây, Video đã thích, Video đã lưu, Danh sách video yêu thích và Lịch sử xem. Cho phép xóa từng mục yêu thích/đã lưu/lịch sử và xác nhận trước khi xóa toàn bộ lịch sử xem. |
| 7 | Hồ sơ cá nhân | Hiển thị avatar, tên người dùng, email mẫu; hộp thoại chỉnh sửa hồ sơ có kiểm tra dữ liệu; công tắc Light Mode / Dark Mode; công tắc thông báo; hộp thoại giới thiệu và phiên bản `1.0.0`. |
| 8 | Lưu trữ ngoại tuyến | Toàn bộ trạng thái Like, Dislike, Đã lưu, Yêu thích, Đăng ký, Lịch sử xem, Lịch sử tìm kiếm, Bình luận mới, Hồ sơ, Dark Mode và Thông báo được lưu bằng DataStore Preferences. |

---

## 5. Giao diện ứng dụng

Trang chủ (Home) 


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/3433ac0e-d647-4236-afe4-1db6946778de" />

Tìm kiếm (Search) 


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/634f2179-1813-4578-87ed-1fabe039dfd2" />

Xem video (Video Detail)


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/5c492589-665f-48de-8e57-30a5c4288680" />

Shorts 

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/804e7335-e80f-405c-b084-bffefee58801" />

Đăng ký (Subscriptions) 


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/a87d6841-ec3f-4912-b9c2-b9f213fe3a39" />

Thư viện (Library) 


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/b47da3e9-229c-4ad6-8e75-10041d9013c2" />

Hồ sơ cá nhân (Profile) 


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/dcd7a984-6379-4ef8-9597-052087b7c2b5" />

---

## 6. Cấu trúc thư mục

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`: Cấu hình dự án Gradle cho Android.
- `app/build.gradle.kts`: Khai báo `applicationId = com.example.youtube_custom`, phiên bản SDK và danh sách dependency tương thích.
- `app/src/main/AndroidManifest.xml`: Khai báo quyền mạng và `MainActivity`.
- `app/src/main/java/com/example/youtube_custom/MainActivity.kt`: Điểm khởi chạy ứng dụng, tích hợp `YouTubeCustomTheme`, `Scaffold`, thanh điều hướng dưới cùng và `NavHost`.
- `app/src/main/java/com/example/youtube_custom/data/model/Models.kt`: Các data class `Video`, `Channel`, `Comment`, `User`, `SearchHistory`, `WatchHistoryEntry`, `AppNotification`, `VideoCategories`.
- `app/src/main/java/com/example/youtube_custom/data/repository/SampleDataSource.kt`: Dữ liệu mẫu phong phú gồm 16 video dài, 6 Shorts, 8 kênh, 14 bình luận và thông báo mẫu.
- `app/src/main/java/com/example/youtube_custom/data/repository/YouTubeRepository.kt`: Trung gian cung cấp dữ liệu và thao tác lưu trữ cho ViewModel.
- `app/src/main/java/com/example/youtube_custom/data/local/LocalPreferencesDataStore.kt`: Lưu trữ cục bộ bằng Jetpack DataStore Preferences và `org.json`.
- `app/src/main/java/com/example/youtube_custom/viewmodel/MainViewModel.kt`: Quản lý trạng thái toàn ứng dụng bằng `StateFlow`.
- `app/src/main/java/com/example/youtube_custom/ui/theme/`: Bảng màu (`Color.kt`), kiểu chữ (`Type.kt`) và giao diện Material Design 3 Sáng/Tối (`Theme.kt`).
- `app/src/main/java/com/example/youtube_custom/ui/navigation/ScreenRoutes.kt`: Khai báo route và các mục trên thanh điều hướng dưới cùng.
- `app/src/main/java/com/example/youtube_custom/ui/components/CommonComponents.kt`: Logo thương hiệu, TopBar, BottomBar, CategoryFilterRow, VideoCard, CompactVideoRow, EmptyStateView, BottomSheet tùy chọn và thông báo.
- `app/src/main/java/com/example/youtube_custom/ui/screens/`: 7 màn hình Jetpack Compose gồm `HomeScreen.kt`, `SearchScreen.kt`, `VideoDetailScreen.kt`, `ShortsScreen.kt`, `SubscriptionScreen.kt`, `LibraryScreen.kt`, `ProfileScreen.kt`.
- `app/src/main/java/com/example/youtube_custom/utils/`: Hàm định dạng tiếng Việt (`Formatters.kt`) và chia sẻ (`ShareUtils.kt`).
- `app/src/main/res/`: Chuỗi tiếng Việt, màu sắc, theme, launcher icon và quy tắc sao lưu.
- `images/`: Nơi lưu ảnh chụp màn hình thật khi chạy trên Emulator hoặc điện thoại.
- `nhatky.md`: Nhật ký quá trình thực hiện dự án.

---

## 7. Hướng dẫn cài đặt

### Bước 1: Cài đặt Android Studio
Tải và cài đặt phiên bản Android Studio mới nhất từ trang chủ Google Developers, kèm Android SDK API 35 và JDK 17 (tích hợp sẵn trong Android Studio).

### Bước 2: Clone repository từ GitHub
```bash
git clone https://github.com/kurakura25/Youtube_Custom
cd https://github.com/kurakura25/Youtube_Custom
```

### Bước 3: Mở dự án và đồng bộ Gradle
1. Mở Android Studio → chọn **Open** → chọn thư mục gốc của dự án (nơi có `settings.gradle.kts`).
2. Chờ Android Studio tải dependency và tự động thực hiện **Sync Project with Gradle Files**.
3. Nếu cần tải thủ công, nhấn biểu tượng con voi (**Sync Project with Gradle Files**) trên thanh công cụ.

### Bước 4: Chạy trên Android Emulator
1. Mở **Device Manager** → tạo hoặc khởi động một thiết bị ảo (khuyến nghị Pixel 6 trở lên, Android API 34/35).
2. Chọn cấu hình chạy `app` → nhấn nút **Run** (`Shift + F10`).

### Bước 5: Chạy trên điện thoại Android thật
1. Bật **Tùy chọn nhà phát triển (Developer options)** trên điện thoại.
2. Bật **Gỡ lỗi USB (USB debugging)**.
3. Kết nối điện thoại với máy tính bằng cáp USB, chấp nhận hộp thoại tin cậy máy tính.
4. Chọn thiết bị thật trên thanh công cụ Android Studio → nhấn **Run**.

---

## 8. Hướng dẫn biên dịch APK

Mở Terminal tại thư mục gốc của dự án Android và chạy lệnh:

- **macOS / Linux:**
  ```bash
  ./gradlew assembleDebug
  ```
- **Windows (PowerShell / CMD):**
  ```bat
  gradlew.bat assembleDebug
  ```

> Lưu ý: Nếu repository chưa có tệp nhị phân `gradlew` / `gradle-wrapper.jar`, hãy mở dự án bằng Android Studio một lần hoặc chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)** để Android Studio tự tạo Wrapper và biên dịch APK.

**Đường dẫn file APK đầu ra:**
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 9. Hướng dẫn sử dụng

1. **Duyệt & lọc video:** Tại màn hình **Trang chủ**, nhấn các nút danh mục (`Tất cả`, `Âm nhạc`, `Gaming`, `Tin tức`, `Học tập`, `Công nghệ`, `Giải trí`). Nhấn biểu tượng ba chấm trên mỗi video để lưu vào Xem sau, Yêu thích hoặc Chia sẻ.
2. **Tìm kiếm:** Nhấn biểu tượng kính lúp ở góc trên để mở màn hình Tìm kiếm. Nhập tiêu đề video hoặc tên kênh, lọc thêm theo danh mục, nhấn từ khóa gợi ý hoặc xóa từng mục lịch sử.
3. **Xem video & tương tác:** Nhấn vào bất kỳ video nào để mở màn hình Xem video. Sử dụng nút Phát/Tạm dừng, thanh tua, Like/Dislike, Chia sẻ, Lưu, Yêu thích, Đăng ký kênh, mở rộng mô tả và gửi bình luận mới.
4. **Xem Shorts:** Chọn tab **Shorts** trên thanh điều hướng dưới cùng, vuốt lên/xuống để chuyển video ngắn, nhấn kính lúp để lọc Shorts, nhấn Like/Bình luận/Chia sẻ hoặc Đăng ký kênh.
5. **Quản lý kênh đăng ký:** Chọn tab **Đăng ký** để xem danh sách kênh đang theo dõi cùng video mới nhất hoặc hủy đăng ký.
6. **Quản lý thư viện:** Chọn tab **Thư viện** để xem lại video đã xem gần đây, đã thích, đã lưu, yêu thích và lịch sử xem; xóa từng mục hoặc xác nhận xóa toàn bộ lịch sử.
7. **Cài đặt & giao diện tối:** Nhấn avatar ở góc trên bên phải màn hình Trang chủ để mở **Hồ sơ**, chỉnh sửa tên/email mẫu, bật/tắt **Dark Mode** hoặc **Thông báo**.

---

## 10. Kiến trúc hệ thống

Ứng dụng tuân thủ mô hình **MVVM (Model – View – ViewModel)** một chiều rõ ràng:

```text
UI (Jetpack Compose Screens & Components)
        │  gửi sự kiện người dùng / quan sát StateFlow
        ▼
ViewModel (MainViewModel & MainUiState)
        │  đọc dữ liệu mẫu & gọi suspend function lưu trạng thái
        ▼
Repository (YouTubeRepository)
        ├──────────────────────────────┐
        ▼                              ▼
Local Data (SampleDataSource)   Local Storage (LocalPreferencesDataStore)
```

---

## 11. Giới hạn của ứng dụng

- Đây là ứng dụng **mô phỏng YouTube** phục vụ mục đích học tập, **không phải sản phẩm chính thức của Google**.
- Không kết nối tài khoản Google/YouTube thật, không sử dụng YouTube Data API và không có Backend.
- Dữ liệu video, kênh, bình luận và thông báo là dữ liệu mẫu được khai báo sẵn trong ứng dụng.
- Trình phát video sử dụng chế độ mô phỏng trực quan đảm bảo hoạt động ổn định ngay cả khi không có kết nối mạng.

---

## 12. Hướng phát triển

- Tích hợp API video thực tế và phân trang dữ liệu từ máy chủ.
- Bổ sung đăng nhập và xác thực người dùng (Firebase Auth hoặc OAuth).
- Đồng bộ lịch sử xem, bình luận và danh sách yêu thích đa thiết bị.
- Nâng cấp thuật toán gợi ý video theo lịch sử tương tác.
- Tích hợp trình phát Media3 / ExoPlayer đầy đủ cho luồng video HLS/DASH, phụ đề và Picture-in-Picture.

---

