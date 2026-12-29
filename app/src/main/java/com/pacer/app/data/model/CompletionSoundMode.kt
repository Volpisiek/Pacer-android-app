package com.pacer.app.data.model

enum class CompletionSoundMode(val storageKey: String) {
    GONG("gong"),
    PHONK_MEME("phonk_meme"),
    VIBRATION_ONLY("vibration_only"),
    SILENT("silent");

    companion object {
        fun fromStorageKey(key: String?): CompletionSoundMode =
            entries.firstOrNull { it.storageKey == key } ?: GONG
    }
}
