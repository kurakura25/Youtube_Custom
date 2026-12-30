# Nhật ký thực hiện dự án — YouTube Custom

---



## 1. Ý tưởng ban đầu

- Mục tiêu: Xây dựng một ứng dụng Android mô phỏng nền tảng xem video với thương hiệu riêng **YouTube Custom**, có giao diện hiện đại theo Material Design 3 (tông đỏ, trắng, đen, hỗ trợ Light/Dark Mode), hoàn toàn bằng tiếng Việt.
- Phạm vi cốt lõi: Đảm bảo 7 màn hình tương tác thật (`Home`, `Search`, `VideoDetail`, `Shorts`, `Subscriptions`, `Library`, `Profile`), tối thiểu 15 video mẫu, 8 kênh, 10 bình luận, không phụ thuộc API YouTube thật hay Backend.


## 2. Quá trình xây dựng prompt

- Xác định rõ thông tin dự án: Application ID `com.example.youtube_custom`, Kotlin + Jetpack Compose, kiến trúc MVVM đơn giản, lưu trữ cục bộ bằng DataStore Preferences.
- Cụ thể hóa từng màn hình, từng nút chức năng (không để nút trang trí), cấu trúc thư mục mã nguồn và yêu cầu chất lượng.

Xây dựng prompt

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/b823b363-70fa-44d0-ba90-e73a60f087fe" />

Đưa ý tưởng và các yêu cầu vào một công cụ AI (ChatGPT, Claude, Gemini…).

Mô tả rõ yêu cầu về giao diện, luật chơi hoặc chức năng, và các yêu cầu khác.

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/d57f7e8e-1115-4e2c-8e99-7594a03573bb" />

Trao đổi qua lại để tinh chỉnh, cho đến khi có một prompt hoàn chỉnh dùng cho Google AI Studio.


 
## 3. Quá trình sử dụng Google AI Studio

- Khởi tạo dự án **YouTube Custom** thông qua mô tả yêu cầu chi tiết và kế hoạch triển khai (`implementation_plan.md`).
- Rà soát phương án giao nhận kép: tạo song song mã nguồn Android Studio Kotlin/Compose đầy đủ cùng bản xem trước tương tác trên web để dễ kiểm tra luồng nghiệp vụ và giao diện trực quan trước khi đưa sang Android Studio.


Sinh mã nguồn bằng Google AI Studio

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/e8fbbe75-0623-47b6-81a7-91fd498a8faa" />

Dán prompt đã tinh chỉnh vào AI Studio.

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/1ff14d8a-76dd-4a67-924c-8f609632b7c7" />

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/01e35b81-a600-4833-bf05-11717fc2c3a5" />

Cho AI Studio sinh mã nguồn ứng dụng và file README.md giới thiệu dự án và tác giả.



## 4. Quá trình tạo mã nguồn

- **Đã tạo trong dự án:**
  - Cấu hình Gradle (`settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties`, `app/proguard-rules.pro`).
  - `AndroidManifest.xml` và bộ tài nguyên `res/` (chuỗi tiếng Việt, màu sắc, theme, launcher icon, backup rules).
  - Tầng dữ liệu: `Models.kt`, `SampleDataSource.kt` (16 video dài + 6 Shorts + 8 kênh + 14 bình luận + 4 thông báo), `YouTubeRepository.kt`, `LocalPreferencesDataStore.kt` (DataStore Preferences + `org.json`).
  - Tầng logic & tiện ích: `MainViewModel.kt`, `Formatters.kt`, `ShareUtils.kt`.
  - Tầng giao diện Compose: `Theme.kt`, `Color.kt`, `Type.kt`, `ScreenRoutes.kt`, `CommonComponents.kt` và toàn bộ 7 màn hình (`HomeScreen`, `SearchScreen`, `VideoDetailScreen`, `ShortsScreen`, `SubscriptionScreen`, `LibraryScreen`, `ProfileScreen`) cùng `MainActivity.kt`.
  - Bản xem trước tương tác trên web (`src/`) đồng bộ dữ liệu, chủ đề Sáng/Tối và chức năng lưu trữ cục bộ (`localStorage`).

## 5. Quá trình đưa mã nguồn lên GitHub

- Các bước dự kiến:
  1. Tạo repository mới trên GitHub.
  2. Chạy `git init`, `git add .`, `git commit -m "Initial commit: YouTube Custom Android app"`.
  3. Liên kết remote và đẩy nhánh chính lên GitHub.

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/13dcf264-e527-4bef-924a-ed8daab62bcc" />

Đăng nhập tài khoản

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/fb1c4d2f-719c-481d-8095-01bfdd23ac5c" />

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/9bddcbd2-9f99-48d6-b703-93be0c378c17" />

Tạo repo và kết nối


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/c7a7cd88-04b6-4c1e-a928-5e11322b1ff2" />

Push mã nguồn lên GitHub.

## 6. Quá trình mở dự án bằng Android Studio

- Các bước cần thực hiện và chụp minh chứng:
  1. Mở thư mục gốc bằng Android Studio (cần JDK 17 và Android SDK API 35).
  2. Chờ Gradle Sync hoàn tất và kiểm tra không có lỗi dependency.
  3. Nếu thiếu `gradlew` / `gradle-wrapper.jar`, để Android Studio tự tạo Wrapper khi Sync hoặc Build.

## Bước 1: Cài đặt Android Studio

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/2cb2ff7d-fbfe-41f4-9ae7-04ca58d34356" />

Tải và cài đặt phiên bản Android Studio mới nhất từ trang chủ Google Developers, kèm Android SDK API 35 và JDK 17 (tích hợp sẵn trong Android Studio).

### Bước 2: Clone repository từ GitHub
```bash
git clone https://github.com/kurakura25/Youtube_Custom

cd Youtube_Custom
```

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/dcc4cedb-6b89-44ea-9066-71214ec6347f" />

### Bước 3: Mở dự án và đồng bộ Gradle

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/40228d8d-72a0-4150-8c1c-c4dfa2f53f53" />


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/cb00be75-6c5d-4455-a67c-cfbd42738848" />


## 7. Quá trình biên dịch APK

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/88d3d8dc-4a15-4edf-82ee-bfb4b6f81448" />

Biên dịch thành file APK

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/e91d4770-bc52-42eb-934d-09a3e322df06" />

Chuyển APK lên máy ảo

## 8. Quá trình chạy thử trên Android Emulator (máy ảo)

Cài đặt máy ảo


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/91662f68-67cf-4478-aa56-c8de2ff0b488" />


  - `images/home.png` — Trang chủ

 <img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/57a8e3c5-5fb5-44e2-99a0-4ab4110fb1c6" />
  
  - `images/search.png` — Tìm kiếm
<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/aa29aba0-9d0d-4814-9724-c4e46c810bfc" />

  
  - `images/video-detail.png` — Xem chi tiết video
 <img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/e4641a03-4a69-42d3-879a-3528e9e441ae" />

  
 
  - `images/shorts.png` — Shorts
 <img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/45ed3a19-697d-415f-836f-486074c09e00" />

  
  - `images/subscription.png` — Đăng ký
  <img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/f12c2393-211e-4a39-a678-cde51f79c6e6" />

  
  - `images/library.png` — Thư viện

<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/3b6eff7e-031e-43ae-a4f7-8564614b772a" />

  - `images/profile.png` — Hồ sơ cá nhân


<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/3b162d52-1e58-41e7-bae3-01211bc1693f" />

## 9. Đánh giá kết quả và khó khăn gặp phải

### Điểm đã hoàn thành trong kho mã nguồn
- Cấu trúc dự án Android Kotlin/Jetpack Compose rõ ràng theo mô hình MVVM.
- Đầy đủ 7 màn hình tương tác, dữ liệu mẫu tiếng Việt phong phú và cơ chế lưu trữ cục bộ ngoại tuyến.
- Bản xem trước web tương tác trực tiếp đã sẵn sàng để trình diễn nhanh các luồng giao diện và chế độ Sáng/Tối.

### Hạn chế & việc cần hoàn thiện thêm

- Trình phát video hiện hoạt động ở chế độ mô phỏng an toàn để tránh lỗi đường dẫn video mạng bị chặn hoặc mất kết nối; có thể nâng cấp lên Media3/ExoPlayer ở phiên bản sau.
