package com.pacer.app.data.model

enum class AppTheme(val storageKey: String) {
    PAPER("paper"),
    ANALOG("analog"),
    DARK_OLED("dark_oled");

    companion object {
        fun fromStorageKey(key: String?): AppTheme =
            entries.firstOrNull { it.storageKey == key } ?: PAPER
    }
}
