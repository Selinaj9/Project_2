package com.example.project2

import android.content.Context
import android.icu.util.Calendar
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class SimpleDate(val year: Int, val month: Int, val day: Int) {
    val approxDays: Int get() = (year * 366) + (month * 31) + day

    companion object {
        fun fromCalendar(cal: Calendar) = SimpleDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }
}

@Serializable
data class CalendarData(
    val reminder: Set<SimpleDate> = emptySet()
)

object CalendarSerializer : Serializer<CalendarData> {
    override val defaultValue: CalendarData = CalendarData()

    override suspend fun readFrom(input: InputStream): CalendarData {
        val jsonString = input.readBytes().decodeToString()
        if (jsonString.isBlank()) {
            return defaultValue
        }
        return try {
            Json.decodeFromString(
                deserializer = CalendarData.serializer(),
                string = jsonString
            )
        } catch (exception: SerializationException) {
            throw CorruptionException("Cannot read JSON data.", exception)
        }
    }

    override suspend fun writeTo(t: CalendarData, output: OutputStream) {
        output.write(
            Json.encodeToString(CalendarData.serializer(), t).encodeToByteArray()
        )
    }
}

val Context.calendarDataStore by dataStore(
    fileName = "calendar_data.json",
    serializer = CalendarSerializer
)