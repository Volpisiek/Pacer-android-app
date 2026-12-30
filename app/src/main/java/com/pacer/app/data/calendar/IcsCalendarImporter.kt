package com.pacer.app.data.calendar

import java.io.InputStream
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

data class CalendarEvent(val key: String, val title: String, val date: LocalDate, val description: String?)

object IcsCalendarImporter {
    private val dateTime = DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmm[ss]")
        .withResolverStyle(ResolverStyle.STRICT)
    private val escapes = Regex("""\\([nN,;\\])""")
    private val properties = setOf("UID", "RECURRENCE-ID", "SUMMARY", "DESCRIPTION", "DTSTART", "STATUS")
    private const val MAX_BYTES = 16 * 1024 * 1024

    fun parse(input: InputStream, zone: ZoneId = ZoneId.systemDefault()): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        val fields = mutableMapOf<String, String>()
        var inside = false
        var depth = 0
        var tz: String? = null

        fun consume(line: String) {
            val header = line.substringBefore(':')
            val name = header.substringBefore(';').uppercase()
            val value = line.substringAfter(':', "")
            when {
                line.equals("BEGIN:VEVENT", true) -> {
                    inside = true
                    depth = 0
                    fields.clear()
                    tz = null
                }
                !inside -> return
                line.equals("END:VEVENT", true) -> {
                    inside = false
                    event(fields, tz, zone)?.let(events::add)
                }
                name == "BEGIN" -> depth++
                name == "END" -> depth--
                depth == 0 && name in properties -> {
                    fields[name] = value
                    if (name == "DTSTART") {
                        tz = header.split(';').find { it.startsWith("TZID=", true) }
                            ?.substringAfter('=')?.trim('"')
                    }
                }
            }
        }

        // Bound arbitrary documents accepted by the system picker, even without line breaks.
        val limited = object : java.io.FilterInputStream(input) {
            var total = 0
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                val count = super.read(buffer, offset, length)
                if (count > 0) total += count
                require(total <= MAX_BYTES)
                return count
            }
        }
        val logical = StringBuilder()
        limited.bufferedReader(Charsets.UTF_8).useLines { lines ->
            for (raw in lines) {
                val line = raw.removePrefix("\uFEFF")
                if (line.startsWith(' ') || line.startsWith('\t')) {
                    logical.append(line, 1, line.length)
                } else {
                    if (logical.isNotEmpty()) consume(logical.toString())
                    logical.clear().append(line)
                }
            }
        }
        consume(logical.toString())
        return events
    }

    private fun event(fields: Map<String, String>, tz: String?, zone: ZoneId): CalendarEvent? {
        if (fields["STATUS"].equals("CANCELLED", true)) return null
        val title = fields["SUMMARY"]?.let(::decode)?.takeIf { it.isNotBlank() } ?: return null
        val start = fields["DTSTART"]?.trim() ?: return null
        val date = try {
            if (start.length == 8) LocalDate.parse(start, DateTimeFormatter.BASIC_ISO_DATE)
            else {
                val local = LocalDateTime.parse(start.removeSuffix("Z"), dateTime)
                val source = when {
                    start.endsWith('Z') -> ZoneOffset.UTC
                    tz != null -> ZoneId.of(tz)
                    else -> zone
                }
                local.atZone(source).withZoneSameInstant(zone).toLocalDate()
            }
        } catch (_: DateTimeException) {
            return null
        }
        val uid = fields["UID"]?.trim()?.takeIf { it.isNotEmpty() }
        // Keep individual rows well below the Android SQLite cursor window limit.
        if (title.length > 4096 || (uid?.length ?: 0) > 4096 || (fields["RECURRENCE-ID"]?.length ?: 0) > 256) return null
        val key = if (uid != null) "uid:${uid.length}:$uid:${fields["RECURRENCE-ID"].orEmpty()}"
            else "local:$start:${tz.orEmpty()}:$title"
        return CalendarEvent(key, title, date, fields["DESCRIPTION"]?.let(::decode)?.take(65536)?.takeIf { it.isNotBlank() })
    }

    private fun decode(raw: String) = escapes.replace(raw) {
        when (val c = it.value.last()) {
            'n', 'N' -> "\n"
            else -> c.toString()
        }
    }.trim()
}
