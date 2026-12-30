package com.pacer.app

import com.pacer.app.data.calendar.IcsCalendarImporter
import com.pacer.app.data.model.AppTheme
import com.pacer.app.data.model.ClockFont
import com.pacer.app.data.model.CustomThemeConfig
import com.pacer.app.ui.theme.toPacerColors
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CalendarAndThemeTest {
    private fun parse(text: String) = IcsCalendarImporter.parse(
        text.trimIndent().byteInputStream(), ZoneId.of("Europe/Warsaw")
    )

    @Test fun foldedLinesEscapesAndAlarmAreHandled() {
        val file = """
            BEGIN:VCALENDAR
            BEGIN:VEVENT
            UID:abc
            DTSTART;VALUE=DATE:20260714
            SUMMARY:Wykład\, część
              druga
            DESCRIPTION:Pokój 1\nPiętro: 2
            BEGIN:VALARM
            DESCRIPTION:Reminder
            END:VALARM
            END:VEVENT
            END:VCALENDAR
        """
        val event = parse(file).single()
        assertEquals("Wykład, część druga", event.title)
        assertEquals("Pokój 1\nPiętro: 2", event.description)
        assertEquals(LocalDate.of(2026, 7, 14), event.date)
        assertEquals(event.key, parse(file.replace("Wykład", "Kurs")).single().key)
    }

    @Test fun localUtcAndNamedZonesUseDeviceDay() {
        val events = parse("""
            BEGIN:VEVENT
            SUMMARY:A
            DTSTART:20260714T233000Z
            END:VEVENT
            BEGIN:VEVENT
            SUMMARY:B
            DTSTART;TZID=America/New_York:20260714T230000
            END:VEVENT
            BEGIN:VEVENT
            SUMMARY:C
            DTSTART:20260714T2330
            END:VEVENT
        """)
        assertEquals(listOf(15, 15, 14), events.map { it.date.dayOfMonth })
    }

    @Test fun invalidDatesAndCancelledEventsAreSkipped() {
        val body = "BEGIN:VEVENT\nSUMMARY:A\nDTSTART:20260714\nEND:VEVENT"
        val file = body.replace("0714", "0230") + "\n" +
            body.replace("SUMMARY", "STATUS:CANCELLED\nSUMMARY") + "\n" + body
        assertEquals(parse(body).single().key, parse(file).single().key)
        assertNotEquals(parse(body).single().key, parse(body.replace("0714", "0715")).single().key)
    }

    @Test fun presetAndIndependentWidgetContrast() {
        val config = CustomThemeConfig(AppTheme.ANALOG, "#FFFFFF", widgetBase = AppTheme.PAPER)
        assertEquals(ClockFont.MONOSPACE, config.clockFont)
        assertEquals(Color.Black, config.toPacerColors().onAccent)
        assertEquals(Color.White, config.copy(accentHex = "#000000").toPacerColors().onAccent)
        assertEquals(AppTheme.PAPER.toPacerColors().background, config.toPacerColors(widget = true).background)
        assertEquals(config.base.toPacerColors().background, config.toPacerColors().background)
    }
}
