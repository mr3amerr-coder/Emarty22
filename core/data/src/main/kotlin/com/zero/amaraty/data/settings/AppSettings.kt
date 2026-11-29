package com.zero.amaraty.data.settings

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class AppSettings(
    val useArabicDigits: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLockEnabled: Boolean = false,
    val secureScreens: Boolean = false,
)
