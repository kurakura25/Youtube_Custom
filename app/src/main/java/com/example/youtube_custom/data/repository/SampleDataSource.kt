package com.example.youtube_custom.data.repository

import com.example.youtube_custom.data.model.AppNotification
import com.example.youtube_custom.data.model.Channel
import com.example.youtube_custom.data.model.Comment
import com.example.youtube_custom.data.model.User
import com.example.youtube_custom.data.model.Video
import com.example.youtube_custom.data.model.VideoCategories

object SampleDataSource {

    val defaultUser = User(
        id = "user_01",
        name = "Minh Anh Nguyễn",
        email = "minhanh.student@example.edu.vn",
        avatar = ""
    )

    val suggestedKeywords = listOf(
        "Jetpack Compose",
        "Nhạc Lofi Sài Gòn",
        "Kotlin MVVM",
        "Đà Lạt 4K",
        "Esports Việt Nam",
        "Tin công nghệ",
        "Học tiếng Anh",
        "Đánh giá laptop"
    )

    val channels = listOf(
        Channel(
            id = "ch_01",
            name = "Sài Gòn Sound Lab",
            avatar = "",
            subscriberCount = 482_000L,
            description = "Kênh chia sẻ nhạc Lofi, acoustic buổi đêm và hành trình sáng tác tại TP. Hồ Chí Minh.",
            handle = "@saigonsoundlab",
            badgeColorHex = 0xFF9F1239
        ),
        Channel(
            id = "ch_02",
            name = "Android Dev Việt Nam",
            avatar = "",
            subscriberCount = 195_000L,
            description = "Hướng dẫn lập trình Android thực chiến với Kotlin, Jetpack Compose, MVVM và Material Design 3.",
            handle = "@androiddevvn",
            badgeColorHex = 0xFF0F766E
        ),
        Channel(
            id = "ch_03",
            name = "Arena Gaming TV",
            avatar = "",
            subscriberCount = 1_240_000L,
            description = "Phân tích chiến thuật Esports, highlight giải đấu và trải nghiệm phần cứng gaming mới nhất.",
            handle = "@arenagamingtv",
            badgeColorHex = 0xFF1D4ED8
        ),
        Channel(
            id = "ch_04",
            name = "Bản Tin Số 24h",
            avatar = "",
            subscriberCount = 890_000L,
            description = "Tổng hợp nhanh tin tức công nghệ, kinh tế số, đời sống và chuyển đổi số tại Việt Nam.",
            handle = "@bantinso24h",
            badgeColorHex = 0xFFB91C1C
        ),
        Channel(
            id = "ch_05",
            name = "Học Viện Tự Học",
            avatar = "",
            subscriberCount = 318_000L,
            description = "Phương pháp học tập hiệu quả, ghi chú thông minh, ôn thi đại học và kỹ năng thuyết trình.",
            handle = "@hocvientuhoc",
            badgeColorHex = 0xFF4338CA
        ),
        Channel(
            id = "ch_06",
            name = "Góc Công Nghệ",
            avatar = "",
            subscriberCount = 625_000L,
            description = "Đánh giá chi tiết điện thoại, laptop cho sinh viên, phụ kiện bàn làm việc và thủ thuật Android.",
            handle = "@goccongnghe",
            badgeColorHex = 0xFF334155
        ),
        Channel(
            id = "ch_07",
            name = "Đi Để Trở Về",
            avatar = "",
            subscriberCount = 540_000L,
            description = "Vlog du lịch khám phá vùng cao, ẩm thực địa phương và những cung đường bình yên khắp Việt Nam.",
            handle = "@didetrove",
            badgeColorHex = 0xFF15803D
        ),
        Channel(
            id = "ch_08",
            name = "Chuyện Phim & Nhạc",
            avatar = "",
            subscriberCount = 276_000L,
            description = "Bình luận điện ảnh, giải mã âm nhạc đại chúng và podcast giải trí nhẹ nhàng mỗi cuối tuần.",
            handle = "@chuyenphimnhac",
            badgeColorHex = 0xFF9A3412
        )
    )

    val videos = listOf(
        Video(
            id = "v01",
            title = "Phiên nhạc Lofi Hoàng Hôn Sài Gòn – Nhạc không lời tập trung học bài",
            description = "Tuyển tập giai điệu Lo-fi pha tiếng mưa nhẹ và synthesizer analog thu trực tiếp tại phòng thu sân thượng quận 3. Phù hợp khi làm bài tập lớn, lập trình Kotlin hoặc đọc sách buổi tối.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            duration = "48:20",
            durationSeconds = 2900,
            views = 1_240_000L,
            uploadDate = "2 ngày trước",
            category = VideoCategories.MUSIC,
            channelId = "ch_01",
            likeCount = 34200,
            accentStartHex = 0xFF451A03,
            accentEndHex = 0xFF7C2D12,
            tagCode = "lofi"
        ),
        Video(
            id = "v02",
            title = "Xây dựng ứng dụng Android hoàn chỉnh với Kotlin & Jetpack Compose 2025",
            description = "Lộ trình chi tiết cách thiết kế giao diện Material Design 3, quản lý trạng thái bằng ViewModel + StateFlow, điều hướng Navigation Compose và lưu trữ ngoại tuyến bằng DataStore Preferences.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            duration = "32:15",
            durationSeconds = 1935,
            views = 248_500L,
            uploadDate = "4 ngày trước",
            category = VideoCategories.TECH,
            channelId = "ch_02",
            likeCount = 12800,
            accentStartHex = 0xFF0F172A,
            accentEndHex = 0xFF134E4A,
            tagCode = "compose"
        ),
        Video(
            id = "v03",
            title = "Phân tích chiến thuật chung kết Valorant Đông Nam Á – Pha đọc tình huống đỉnh cao",
            description = "Cùng bóc tách cách kiểm soát bản đồ, phối hợp kỹ năng và xử lý round thiếu tiền cực kỳ bản lĩnh ở trận đấu quyết định tối qua.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            duration = "18:42",
            durationSeconds = 1122,
            views = 612_000L,
            uploadDate = "1 ngày trước",
            category = VideoCategories.GAMING,
            channelId = "ch_03",
            likeCount = 24500,
            accentStartHex = 0xFF172554,
            accentEndHex = 0xFF312E81,
            tagCode = "gaming"
        ),
        Video(
            id = "v04",
            title = "Bản tin Công nghệ tuần này: Android mới, chip di động tiết kiệm pin và xu hướng AI",
            description = "Tổng hợp 5 tin tức công nghệ đáng chú ý nhất tuần qua dành cho sinh viên ngành CNTT và người dùng smartphone Android.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            duration = "11:08",
            durationSeconds = 668,
            views = 385_000L,
            uploadDate = "12 giờ trước",
            category = VideoCategories.NEWS,
            channelId = "ch_04",
            likeCount = 9100,
            accentStartHex = 0xFF450A0A,
            accentEndHex = 0xFF7F1D1D,
            tagCode = "news"
        ),
        Video(
            id = "v05",
            title = "Cách ghi chú Active Recall & Pomodoro giúp ôn thi cuối kỳ nhẹ nhàng gấp đôi",
            description = "Chia sẻ cách lập lịch ôn tập theo chu kỳ 50/10, kết hợp sơ đồ tư duy tối giản và thẻ nhớ lặp lại ngắt quãng để ghi nhớ kiến thức lâu dài.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            duration = "14:55",
            durationSeconds = 895,
            views = 186_000L,
            uploadDate = "5 ngày trước",
            category = VideoCategories.STUDY,
            channelId = "ch_05",
            likeCount = 8740,
            accentStartHex = 0xFF1E1B4B,
            accentEndHex = 0xFF3730A3,
            tagCode = "study"
        ),
        Video(
            id = "v06",
            title = "Một buổi sáng săn mây ở Cầu Đất Đà Lạt – Cung đường đồi thông đẹp như tranh",
            description = "Khởi hành từ 4 giờ 30 sáng chạy xe qua những triền chè mờ sương, nhâm nhi cà phê nóng trên đỉnh đồi và ghi lại trọn vẹn khung cảnh bình minh cao nguyên.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
            duration = "22:34",
            durationSeconds = 1354,
            views = 945_000L,
            uploadDate = "1 tuần trước",
            category = VideoCategories.ENTERTAINMENT,
            channelId = "ch_07",
            likeCount = 41300,
            accentStartHex = 0xFF064E3B,
            accentEndHex = 0xFF14532D,
            tagCode = "travel"
        ),
        Video(
            id = "v07",
            title = "Acoustic Đêm Muộn: 10 bản tình ca Việt phối lại bằng guitar mộc",
            description = "Album ngắn mộc mạc dành cho những tối thư giãn cuối tuần, thu âm không chỉnh sửa quá nhiều để giữ trọn cảm xúc tự nhiên của dây đàn.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
            duration = "36:12",
            durationSeconds = 2172,
            views = 423_000L,
            uploadDate = "2 tuần trước",
            category = VideoCategories.MUSIC,
            channelId = "ch_01",
            likeCount = 15200,
            accentStartHex = 0xFF4C0519,
            accentEndHex = 0xFF881337,
            tagCode = "guitar"
        ),
        Video(
            id = "v08",
            title = "Kiến trúc MVVM trong Android giải thích dễ hiểu qua ví dụ thực tế",
            description = "Hiểu rõ vai trò của Model, Repository, ViewModel và Compose UI để mã nguồn dự án sạch đẹp, dễ bảo trì và không bị rối khi thêm màn hình mới.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            duration = "24:10",
            durationSeconds = 1450,
            views = 132_400L,
            uploadDate = "6 ngày trước",
            category = VideoCategories.STUDY,
            channelId = "ch_02",
            likeCount = 6950,
            accentStartHex = 0xFF0F2942,
            accentEndHex = 0xFF0E7490,
            tagCode = "mvvm"
        ),
        Video(
            id = "v09",
            title = "Đánh giá laptop lập trình cho sinh viên dưới 18 triệu sau 6 tháng sử dụng",
            description = "Kiểm chứng thực tế thời lượng pin, độ bền bản lề, khả năng mở Android Emulator và tốc độ biên dịch Gradle trong điều kiện học tập hằng ngày.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            duration = "16:28",
            durationSeconds = 988,
            views = 309_000L,
            uploadDate = "3 ngày trước",
            category = VideoCategories.TECH,
            channelId = "ch_06",
            likeCount = 11400,
            accentStartHex = 0xFF18181B,
            accentEndHex = 0xFF3F3F46,
            tagCode = "laptop"
        ),
        Video(
            id = "v10",
            title = "Top 5 tựa game Indie thư giãn đáng chơi nhất cuối tuần trên PC và Mobile",
            description = "Từ giải đố nhẹ nhàng, xây dựng nông trại cho tới phiêu lưu nghệ thuật — những tựa game giúp xả stress tuyệt vời sau giờ học.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            duration = "13:47",
            durationSeconds = 827,
            views = 278_000L,
            uploadDate = "1 tuần trước",
            category = VideoCategories.GAMING,
            channelId = "ch_03",
            likeCount = 10300,
            accentStartHex = 0xFF2E1065,
            accentEndHex = 0xFF5B21B6,
            tagCode = "indie"
        ),
        Video(
            id = "v11",
            title = "Toàn cảnh hạ tầng giao thông đô thị mới ở miền Nam năm 2026",
            description = "Điểm lại tiến độ các tuyến metro, đường vành đai và tác động tích cực đến thời gian di chuyển của người dân lẫn sinh viên.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            duration = "09:50",
            durationSeconds = 590,
            views = 510_000L,
            uploadDate = "2 ngày trước",
            category = VideoCategories.NEWS,
            channelId = "ch_04",
            likeCount = 13600,
            accentStartHex = 0xFF1E293B,
            accentEndHex = 0xFF475569,
            tagCode = "city"
        ),
        Video(
            id = "v12",
            title = "Giải mã vì sao những bộ phim hoạt hình hay luôn chạm đến cảm xúc người lớn",
            description = "Một góc nhìn sâu sắc về nhịp kể chuyện, cách phối màu ánh sáng và âm thanh nền tạo nên sức sống bền bỉ cho điện ảnh hoạt hình.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            duration = "20:05",
            durationSeconds = 1205,
            views = 198_000L,
            uploadDate = "9 ngày trước",
            category = VideoCategories.ENTERTAINMENT,
            channelId = "ch_08",
            likeCount = 8900,
            accentStartHex = 0xFF7C2D12,
            accentEndHex = 0xFF9A3412,
            tagCode = "cinema"
        ),
        Video(
            id = "v13",
            title = "Bí quyết luyện nghe tiếng Anh giao tiếp 20 phút mỗi ngày từ podcast",
            description = "Hướng dẫn kỹ thuật shadowing đơn giản giúp cải thiện phát âm và phản xạ nghe hiểu ngay trên điện thoại khi di chuyển.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            duration = "15:18",
            durationSeconds = 918,
            views = 364_000L,
            uploadDate = "8 ngày trước",
            category = VideoCategories.STUDY,
            channelId = "ch_05",
            likeCount = 14800,
            accentStartHex = 0xFF14532D,
            accentEndHex = 0xFF065F46,
            tagCode = "english"
        ),
        Video(
            id = "v14",
            title = "Góc làm việc tối giản 1m2: Sắp xếp gọn gàng giúp tăng tập trung khi code",
            description = "Tour chi tiết cách đi dây ẩn, lựa chọn đèn bàn bảo vệ mắt, giá đỡ laptop và những phụ kiện vừa túi tiền sinh viên.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            duration = "12:40",
            durationSeconds = 760,
            views = 456_000L,
            uploadDate = "10 ngày trước",
            category = VideoCategories.TECH,
            channelId = "ch_06",
            likeCount = 19700,
            accentStartHex = 0xFF27272A,
            accentEndHex = 0xFF52525B,
            tagCode = "desk"
        ),
        Video(
            id = "v15",
            title = "Highlight giải đấu cộng đồng Mobile MOBA: Lội ngược dòng không tưởng",
            description = "Tình huống phòng thủ nhà chính ở phút 22 và pha giao tranh tổng mãn nhãn làm nổ tung khán đài trực tiếp cuối tuần qua.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
            duration = "10:14",
            durationSeconds = 614,
            views = 782_000L,
            uploadDate = "3 ngày trước",
            category = VideoCategories.GAMING,
            channelId = "ch_03",
            likeCount = 29400,
            accentStartHex = 0xFF0C4A6E,
            accentEndHex = 0xFF1E3A8A,
            tagCode = "moba"
        ),
        Video(
            id = "v16",
            title = "Nhạc Jazz nhẹ quán cà phê mưa – Danh sách phát cuối tuần thư thái",
            description = "Bộ sưu tập kèn saxophone và piano êm ái giúp không gian học tập hay đọc sách của bạn trở nên dịu dàng và dễ chịu hơn.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
            duration = "54:06",
            durationSeconds = 3246,
            views = 689_000L,
            uploadDate = "3 tuần trước",
            category = VideoCategories.MUSIC,
            channelId = "ch_08",
            likeCount = 22100,
            accentStartHex = 0xFF3B0764,
            accentEndHex = 0xFF581C87,
            tagCode = "jazz"
        )
    )

    val shorts = listOf(
        Video(
            id = "s01",
            title = "Mẹo phím tắt Android Studio giúp viết Compose nhanh hơn gấp 3 lần",
            description = "Nhấn Alt+Enter và dùng live template comp để tạo khung Composable trong tích tắc.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            duration = "0:48",
            durationSeconds = 48,
            views = 192_000L,
            uploadDate = "1 ngày trước",
            category = VideoCategories.TECH,
            channelId = "ch_02",
            likeCount = 18400,
            isShort = true,
            accentStartHex = 0xFF0F172A,
            accentEndHex = 0xFF0F766E,
            tagCode = "short_tech"
        ),
        Video(
            id = "s02",
            title = "Khoảnh khắc mây tràn qua đèo lúc 5 giờ 15 sáng ở Đà Lạt",
            description = "Không cần chỉnh màu cầu kỳ, ánh nắng đầu ngày đã đủ đẹp để lưu giữ trọn đời.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
            duration = "0:36",
            durationSeconds = 36,
            views = 540_000L,
            uploadDate = "2 ngày trước",
            category = VideoCategories.ENTERTAINMENT,
            channelId = "ch_07",
            likeCount = 46200,
            isShort = true,
            accentStartHex = 0xFF064E3B,
            accentEndHex = 0xFF92400E,
            tagCode = "short_travel"
        ),
        Video(
            id = "s03",
            title = "Đoạn guitar acoustic 30 giây nghe là thấy bình yên ngay",
            description = "Thử đeo tai nghe và hít một hơi thật sâu trước khi tiếp tục buổi học hôm nay nhé.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
            duration = "0:32",
            durationSeconds = 32,
            views = 328_000L,
            uploadDate = "3 ngày trước",
            category = VideoCategories.MUSIC,
            channelId = "ch_01",
            likeCount = 29800,
            isShort = true,
            accentStartHex = 0xFF4C0519,
            accentEndHex = 0xFF7C2D12,
            tagCode = "short_music"
        ),
        Video(
            id = "s04",
            title = "Pha xử lý 1 vs 4 không tưởng ở giây cuối cùng",
            description = "Khi cả đội đã nghĩ hết cơ hội thì sự bình tĩnh lại tạo nên kỳ tích.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            duration = "0:44",
            durationSeconds = 44,
            views = 815_000L,
            uploadDate = "18 giờ trước",
            category = VideoCategories.GAMING,
            channelId = "ch_03",
            likeCount = 63100,
            isShort = true,
            accentStartHex = 0xFF172554,
            accentEndHex = 0xFF1E40AF,
            tagCode = "short_gaming"
        ),
        Video(
            id = "s05",
            title = "Quy tắc 2 phút giúp hết trì hoãn mỗi khi mở sách ôn bài",
            description = "Chỉ cần tự nhủ làm đúng 2 phút đầu tiên, bộ não sẽ tự động vào guồng.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            duration = "0:55",
            durationSeconds = 55,
            views = 276_000L,
            uploadDate = "4 ngày trước",
            category = VideoCategories.STUDY,
            channelId = "ch_05",
            likeCount = 21500,
            isShort = true,
            accentStartHex = 0xFF1E1B4B,
            accentEndHex = 0xFF4338CA,
            tagCode = "short_study"
        ),
        Video(
            id = "s06",
            title = "3 thay đổi nhỏ giúp pin Android dùng trọn một ngày dài",
            description = "Bật Dark Mode trên màn hình OLED, kiểm soát app chạy nền và giới hạn làm mới không cần thiết.",
            thumbnail = "",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            duration = "0:41",
            durationSeconds = 41,
            views = 410_000L,
            uploadDate = "5 ngày trước",
            category = VideoCategories.NEWS,
            channelId = "ch_06",
            likeCount = 31900,
            isShort = true,
            accentStartHex = 0xFF450A0A,
            accentEndHex = 0xFF27272A,
            tagCode = "short_news"
        )
    )

    val comments = listOf(
        Comment("c01", "v01", "Hoàng Nam", "Nghe list này chạy deadline đồ án Android đến 2 giờ sáng cực kỳ cuốn luôn.", "3 giờ trước", 128),
        Comment("c02", "v01", "Thu Hà", "Cảm giác tiếng mưa hòa với synth ấm áp thật sự, cảm ơn kênh rất nhiều!", "1 ngày trước", 64),
        Comment("c03", "v02", "Tuấn Kiệt", "Video giải thích StateFlow và DataStore rất rõ ràng, mình áp dụng ngay vào bài tập cuối kỳ.", "5 giờ trước", 92),
        Comment("c04", "v02", "Lan Phương", "Anh làm thêm phần tối ưu hiệu năng LazyColumn khi cuộn danh sách dài nữa nhé!", "2 ngày trước", 41),
        Comment("c05", "v03", "Đức Minh", "Round pistol đầu tiên đọc tình huống quá đỉnh, xem lại vẫn thấy nổi da gà.", "8 giờ trước", 185),
        Comment("c06", "v04", "Ngọc Trâm", "Tóm tắt bản tin ngắn gọn, không lan man, rất dễ nắm bắt thông tin mỗi sáng.", "4 giờ trước", 37),
        Comment("c07", "v05", "Gia Bảo", "Mình áp dụng Pomodoro 50/10 được 2 tuần thấy tập trung tốt hơn hẳn.", "1 ngày trước", 56),
        Comment("c08", "v06", "Thảo Vy", "Góc máy quay đồi chè sáng sớm đẹp xuất sắc, cuối tuần chắc chắn phải lên Đà Lạt.", "2 ngày trước", 214),
        Comment("c09", "v07", "Quốc Huy", "Âm thanh guitar mộc nghe ấm và thật quá, thích nhất bản thứ ba.", "3 ngày trước", 73),
        Comment("c10", "v08", "Khánh Linh", "Cuối cùng cũng phân biệt rõ vai trò giữa Repository và ViewModel.", "1 ngày trước", 88),
        Comment("c11", "v09", "Văn Tiến", "Thông tin test chạy Android Emulator cực kỳ hữu ích cho tân sinh viên.", "6 giờ trước", 49),
        Comment("c12", "v10", "Mỹ Duyên", "Trò số 2 mình chơi rồi, nhạc nền hay với đồ họa dễ thương lắm.", "4 ngày trước", 33),
        Comment("c13", "s01", "Hữu Phước", "Quá tiện luôn, tiết kiệm bao nhiêu thao tác lặp lại!", "5 giờ trước", 112),
        Comment("c14", "s02", "Bảo Ngọc", "Biển mây đẹp quá, ước gì sáng mai được đứng ở đó.", "1 ngày trước", 95)
    )

    val notifications = listOf(
        AppNotification("n01", "Android Dev Việt Nam", "Đã đăng video mới: Xây dựng ứng dụng Android hoàn chỉnh với Kotlin & Jetpack Compose 2025", "1 giờ trước", "v02"),
        AppNotification("n02", "Sài Gòn Sound Lab", "Phiên nhạc Lofi Hoàng Hôn Sài Gòn đang được yêu thích tuần này", "4 giờ trước", "v01"),
        AppNotification("n03", "Bản Tin Số 24h", "Bản tin Công nghệ mới nhất đã sẵn sàng để xem", "12 giờ trước", "v04"),
        AppNotification("n04", "Arena Gaming TV", "Phân tích chiến thuật chung kết Valorant Đông Nam Á", "1 ngày trước", "v03")
    )

    val defaultSubscribedChannelIds = setOf("ch_01", "ch_02", "ch_04", "ch_07")

    fun getAllVideos(): List<Video> = videos + shorts

    fun getChannelById(id: String): Channel? = channels.find { it.id == id }
}
