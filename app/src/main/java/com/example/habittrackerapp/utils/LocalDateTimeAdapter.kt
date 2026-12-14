package com.example.habittrackerapp.utils

import com.google.gson.*
import java.lang.reflect.Type
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class LocalDateTimeAdapter :
    JsonDeserializer<LocalDateTime>,
    JsonSerializer<LocalDateTime> {

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): LocalDateTime {

        val dateString = json.asString

        return try {
            OffsetDateTime.parse(
                dateString,
                DateTimeFormatter.ISO_DATE_TIME
            ).atZoneSameInstant(
                ZoneId.systemDefault()
            ).toLocalDateTime()

        } catch (e: Exception) {
            LocalDateTime.parse(
                dateString,
                DateTimeFormatter.ISO_DATE_TIME
            )
        }
    }

    override fun serialize(
        src: LocalDateTime?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?
    ): JsonElement {
        return JsonPrimitive(
            src?.format(DateTimeFormatter.ISO_DATE_TIME)
        )
    }
}
