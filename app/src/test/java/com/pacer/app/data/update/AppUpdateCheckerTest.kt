package com.pacer.app.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AppUpdateCheckerTest {
    @Test
    fun returnsUpdateInfoWhenRemoteVersionCodeIsNewer() {
        val json = """
            {"versionCode": 105, "versionName": "0.1.5", "apkUrl": "https://github.com/Volpisiek/Pacer-android-app/releases/latest/download/Pacer.apk"}
        """.trimIndent()

        val result = parseUpdateJson(jsonText = json, installedVersionCode = 104)

        assertNotNull(result)
        assertEquals(105, result?.versionCode)
        assertEquals("0.1.5", result?.versionName)
        assertEquals(
            "https://github.com/Volpisiek/Pacer-android-app/releases/latest/download/Pacer.apk",
            result?.apkUrl
        )
    }

    @Test
    fun returnsNullWhenInstalledVersionIsSameOrNewer() {
        val json = """
            {"versionCode": 105, "versionName": "0.1.5", "apkUrl": "https://github.com/Volpisiek/Pacer-android-app/releases/latest/download/Pacer.apk"}
        """.trimIndent()

        assertNull(parseUpdateJson(jsonText = json, installedVersionCode = 105))
        assertNull(parseUpdateJson(jsonText = json, installedVersionCode = 106))
    }

    @Test
    fun returnsNullForMalformedJsonOrNonHttpsUrl() {
        assertNull(parseUpdateJson("not json", installedVersionCode = 1))
        assertNull(
            parseUpdateJson(
                """{"versionCode": 105, "versionName": "0.1.5", "apkUrl": "http://example.com/Pacer.apk"}""",
                installedVersionCode = 1
            )
        )
    }
}
