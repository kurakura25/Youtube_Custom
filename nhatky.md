# Nhật ký thực hiện dự án — YouTube Custom

> Tài liệu này ghi nhận trung thực tiến trình thiết kế và xây dựng ứng dụng Android **YouTube Custom** (`com.example.youtube_custom`) phục vụ học phần **TEE0419** (Lớp **59KMT**). Các bước cần thực hiện trên máy cá nhân (Android Studio, biên dịch APK, chạy Emulator/điện thoại thật, đẩy mã nguồn lên GitHub) được ghi rõ trạng thái chưa kiểm chứng để sinh viên cập nhật kèm minh chứng thực tế sau khi hoàn tất.

---

## 1. Ý tưởng ban đầu

- Mục tiêu: Xây dựng một ứng dụng Android mô phỏng nền tảng xem video với thương hiệu riêng **YouTube Custom**, có giao diện hiện đại theo Material Design 3 (tông đỏ, trắng, đen, hỗ trợ Light/Dark Mode), hoàn toàn bằng tiếng Việt.
- Phạm vi cốt lõi: Đảm bảo 7 màn hình tương tác thật (`Home`, `Search`, `VideoDetail`, `Shorts`, `Subscriptions`, `Library`, `Profile`), tối thiểu 15 video mẫu, 8 kênh, 10 bình luận, không phụ thuộc API YouTube thật hay Backend.
- Ảnh minh họa (nếu có): `![Phác thảo ý tưởng ban đầu](images/home.png)` *(cập nhật ảnh thật sau khi chụp)*

## 2. Quá trình xây dựng prompt

- Xác định rõ thông tin dự án: Application ID `com.example.youtube_custom`, Kotlin + Jetpack Compose, kiến trúc MVVM đơn giản, lưu trữ cục bộ bằng DataStore Preferences.
- Cụ thể hóa từng màn hình, từng nút chức năng (không để nút trang trí), cấu trúc thư mục mã nguồn và yêu cầu chất lượng.
- Bổ sung yêu cầu viết tài liệu `README.md`, `nhatky.md` và không tự ý điền thông tin cá nhân chưa được cung cấp.

## 3. Quá trình sử dụng Google AI Studio

- Khởi tạo dự án **YouTube Custom** thông qua mô tả yêu cầu chi tiết và kế hoạch triển khai (`implementation_plan.md`).
- Rà soát phương án giao nhận kép: tạo song song mã nguồn Android Studio Kotlin/Compose đầy đủ cùng bản xem trước tương tác trên web để dễ kiểm tra luồng nghiệp vụ và giao diện trực quan trước khi đưa sang Android Studio.
- Ảnh minh họa (nếu có): *(chèn ảnh quá trình làm việc trên Google AI Studio vào thư mục `images/`)*

## 4. Quá trình tạo mã nguồn

- **Đã tạo trong dự án:**
  - Cấu hình Gradle (`settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties`, `app/proguard-rules.pro`).
  - `AndroidManifest.xml` và bộ tài nguyên `res/` (chuỗi tiếng Việt, màu sắc, theme, launcher icon, backup rules).
  - Tầng dữ liệu: `Models.kt`, `SampleDataSource.kt` (16 video dài + 6 Shorts + 8 kênh + 14 bình luận + 4 thông báo), `YouTubeRepository.kt`, `LocalPreferencesDataStore.kt` (DataStore Preferences + `org.json`).
  - Tầng logic & tiện ích: `MainViewModel.kt`, `Formatters.kt`, `ShareUtils.kt`.
  - Tầng giao diện Compose: `Theme.kt`, `Color.kt`, `Type.kt`, `ScreenRoutes.kt`, `CommonComponents.kt` và toàn bộ 7 màn hình (`HomeScreen`, `SearchScreen`, `VideoDetailScreen`, `ShortsScreen`, `SubscriptionScreen`, `LibraryScreen`, `ProfileScreen`) cùng `MainActivity.kt`.
  - Bản xem trước tương tác trên web (`src/`) đồng bộ dữ liệu, chủ đề Sáng/Tối và chức năng lưu trữ cục bộ (`localStorage`).

## 5. Quá trình đưa mã nguồn lên GitHub

- **Trạng thái:** Chưa thực hiện / Cần cập nhật sau khi đẩy lên GitHub.
- Các bước dự kiến:
  1. Tạo repository mới trên GitHub.
  2. Chạy `git init`, `git add .`, `git commit -m "Initial commit: YouTube Custom Android app"`.
  3. Liên kết remote và đẩy nhánh chính lên GitHub.
- Ảnh minh họa (chèn sau khi hoàn tất): *(ví dụ: `images/github-repo.png`)*

## 6. Quá trình mở dự án bằng Android Studio

- **Trạng thái:** Chưa kiểm chứng thực tế trên máy cá nhân (môi trường tạo mã hiện tại là sandbox web, không chạy Android Studio GUI).
- Các bước cần thực hiện và chụp minh chứng:
  1. Mở thư mục gốc bằng Android Studio (cần JDK 17 và Android SDK API 35).
  2. Chờ Gradle Sync hoàn tất và kiểm tra không có lỗi dependency.
  3. Nếu thiếu `gradlew` / `gradle-wrapper.jar`, để Android Studio tự tạo Wrapper khi Sync hoặc Build.
- Ảnh minh họa (chèn sau khi hoàn tất): *(ví dụ: `images/android-studio-sync.png`)*

## 7. Quá trình biên dịch APK

- **Trạng thái:** Chưa biên dịch file `app-debug.apk` thực tế trong môi trường sandbox này.
- Lệnh biên dịch dự kiến khi mở trên máy cá nhân:
  ```bash
  ./gradlew assembleDebug
  ```
- Đầu ra kỳ vọng: `app/build/outputs/apk/debug/app-debug.apk`.
- Ảnh minh họa (chèn sau khi hoàn tất): *(ví dụ: `images/build-apk-success.png`)*

## 8. Quá trình chạy thử trên Android Emulator hoặc điện thoại thật

- **Trạng thái:** Chưa chạy thử trên Android Emulator hoặc điện thoại Android vật lý trong môi trường này.
- Danh sách ảnh cần chụp và lưu vào thư mục `images/` sau khi chạy thật:
  - `images/home.png` — Trang chủ
  - `images/search.png` — Tìm kiếm
  - `images/video-detail.png` — Xem chi tiết video
  - `images/shorts.png` — Shorts
  - `images/subscription.png` — Đăng ký
  - `images/library.png` — Thư viện
  - `images/profile.png` — Hồ sơ cá nhân

## 9. Đánh giá kết quả và khó khăn gặp phải

### Điểm đã hoàn thành trong kho mã nguồn
- Cấu trúc dự án Android Kotlin/Jetpack Compose rõ ràng theo mô hình MVVM.
- Đầy đủ 7 màn hình tương tác, dữ liệu mẫu tiếng Việt phong phú và cơ chế lưu trữ cục bộ ngoại tuyến.
- Bản xem trước web tương tác trực tiếp đã sẵn sàng để trình diễn nhanh các luồng giao diện và chế độ Sáng/Tối.

### Hạn chế & việc cần hoàn thiện thêm
- Cần mở trực tiếp bằng Android Studio trên máy cá nhân để chạy Gradle Sync, kiểm tra biên dịch Kotlin thực tế, sinh file `app-debug.apk` và chụp đủ 7 ảnh màn hình thật vào thư mục `images/`.
- Trình phát video hiện hoạt động ở chế độ mô phỏng an toàn để tránh lỗi đường dẫn video mạng bị chặn hoặc mất kết nối; có thể nâng cấp lên Media3/ExoPlayer ở phiên bản sau.
- Cần cập nhật thông tin cá nhân (`[NHẬP HỌ TÊN]`, `[NHẬP MSSV]`) trong `README.md` trước khi nộp học phần.
