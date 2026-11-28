package com.example.b1_btvn_t4

class TodoRepository {
    val appInfo = TodoAppInfo("UTH Todo", "Bỏ qua")

    val splash = SplashPage(
        title = "UTH Todo",
        description = "Quản lý công việc của bạn dễ dàng hơn",
        version = "Version 1.0",
        durationMillis = 2000L
    )

    val onboarding = listOf(
        OnboardingPage(
            0,
            "Mọi việc, gọn trong một chỗ",
            "Ghi lại những việc cần làm và quản lý công việc mỗi ngày một cách dễ dàng.",
            IllustrationType.CHECKLIST,
            "Tiếp tục"
        ),
        OnboardingPage(
            1,
            "Sắp xếp công việc khoa học",
            "Phân loại công việc để bạn luôn biết điều gì cần ưu tiên.",
            IllustrationType.CATEGORY,
            "Tiếp tục"
        ),
        OnboardingPage(
            2,
            "Không bỏ lỡ việc quan trọng",
            "Nhận lời nhắc đúng lúc và hoàn thành kế hoạch của bạn.",
            IllustrationType.BELL,
            "Bắt đầu ngay"
        )
    )

    val home = HomePage("UTH Todo", "Chào mừng bạn đến với ứng dụng quản lý công việc!")
    val categories = listOf(TodoCategory("Học tập"), TodoCategory("Cuộc sống"))
    val reminder = TodoReminder("Ôn bài Toán lúc 19:00")
}
