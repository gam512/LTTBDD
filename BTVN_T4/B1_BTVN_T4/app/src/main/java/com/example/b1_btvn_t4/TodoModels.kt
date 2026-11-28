package com.example.b1_btvn_t4

enum class IllustrationType { CHECKLIST, CATEGORY, BELL }

sealed class TodoPage(open val route: String, open val title: String) {
    abstract val description: String
}

data class SplashPage(
    override val title: String,
    override val description: String,
    val version: String,
    val durationMillis: Long
) : TodoPage("splash", title)

data class OnboardingPage(
    val index: Int,
    override val title: String,
    override val description: String,
    val illustration: IllustrationType,
    val buttonText: String
) : TodoPage("onboarding_$index", title)

data class HomePage(
    override val title: String,
    override val description: String
) : TodoPage("home", title)

data class TodoCategory(val name: String)
data class TodoReminder(val message: String)
data class TodoAppInfo(val name: String, val skipText: String)
