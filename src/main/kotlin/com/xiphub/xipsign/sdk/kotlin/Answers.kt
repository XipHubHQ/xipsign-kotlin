@file:OptIn(ExperimentalSerializationApi::class)

package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.infrastructure.URIAdapter
import com.xiphub.xipsign.sdk.kotlin.model.ApiError
import java.net.URI
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialKind
import kotlinx.serialization.descriptors.StructureKind
import kotlinx.serialization.descriptors.getContextualDescriptor
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.serializer

/**
 * The answer couldn't be read: a body that isn't the API's, or a status its document doesn't give.
 * It holds the status, and nothing else of the answer.
 */
class UnreadableAnswer(val statusCode: Int) : SerializationException(Messages.UNREADABLE)

// How an answer, a refusal and a webhook's event are read, made here whole, so that nothing else in
// the process changes it: a member the document names as required is refused where it is missing, a
// null is taken only where the document lets that member be null, as the API sends one, and a member
// the API has added since this SDK was made is read and dropped, but for one of a filled value,
// which is handed on (FilledValue.kt).
@PublishedApi
internal val answerJson: Json = Json {
    serializersModule = SerializersModule {
        contextual(OffsetDateTime::class, Rfc3339)
        contextual(LocalDate::class, Day)
        contextual(URI::class, URIAdapter)
        contextual(JsonElement::class, JsonElement.serializer())
    }
    explicitNulls = true
    ignoreUnknownKeys = true
}

// Reads a body as what the document says it holds. Each member is held to the JSON type the document
// gives it before it is decoded, since kotlinx.serialization takes some values of another type: a
// number or a boolean written in quotes, and in a tree, a bare word such as yes. A body that doesn't
// fit, or doesn't decode, throws.
@PublishedApi
internal fun <T> readStrictly(deserializer: DeserializationStrategy<T>, body: String): T {
    val tree = answerJson.parseToJsonElement(body)
    if (!fits(tree, deserializer.descriptor)) {
        throw SerializationException("A member isn't of the type the document gives it.")
    }
    return answerJson.decodeFromJsonElement(deserializer, tree)
}

// An answer, read as readStrictly reads it, as the type the call answers.
@PublishedApi
internal inline fun <reified T> readAnswer(body: String): T =
    readStrictly(answerJson.serializersModule.serializer<T>(), body)

// The API's refusal in a body, read by its schema; none where the body is anything else, one that
// only looks like a refusal among them. An error keeps a body only where this reads it.
@PublishedApi
internal fun readRefusal(body: String): ApiError? =
    try {
        readStrictly(ApiError.serializer(), body)
    } catch (unread: Exception) {
        null
    }

// A date-time in RFC 3339's form: the date, T, the time with its seconds and any fraction, and Z or
// the offset in hours and minutes, T and Z in either case. java.time's ISO_OFFSET_DATE_TIME takes
// more than that: a time with no seconds, an offset in hours alone, without its colon or with its
// seconds, and a year past four digits. So the form is held first, and java.time reads what passes,
// refusing a month, a day, an hour or a minute that can't be. java.time reads a fraction to the
// nanosecond, so the digits past the ninth, which RFC 3339 allows and no OffsetDateTime holds, are
// dropped before it reads; and it holds no offset past 18 hours, which no place keeps, so it refuses
// one.
internal object Rfc3339 : KSerializer<OffsetDateTime> {
    private val FORM =
        Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}[Tt][0-9]{2}:[0-9]{2}:[0-9]{2}([.][0-9]+)?([Zz]|[+-][0-9]{2}:[0-9]{2})")

    // A fraction's first nine digits, and the digits after them.
    private val PAST_NANOSECONDS = Regex("([.][0-9]{9})[0-9]+")

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.xiphub.xipsign.sdk.kotlin.Rfc3339", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): OffsetDateTime {
        val text = decoder.decodeString()
        if (!FORM.matches(text)) {
            throw SerializationException("A date-time isn't in RFC 3339's form.")
        }
        return OffsetDateTime.parse(PAST_NANOSECONDS.replace(text, "$1"), DateTimeFormatter.ISO_OFFSET_DATE_TIME)
    }

    override fun serialize(encoder: Encoder, value: OffsetDateTime) =
        encoder.encodeString(DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(value))
}

// A day as the API writes one, yyyy-mm-dd: the form is held first, since java.time reads a year of
// more digits or with a sign, and then java.time refuses a month or a day that can't be.
internal object Day : KSerializer<LocalDate> {
    private val FORM = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.xiphub.xipsign.sdk.kotlin.Day", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): LocalDate {
        val text = decoder.decodeString()
        if (!FORM.matches(text)) {
            throw SerializationException("A day isn't in yyyy-mm-dd form.")
        }
        return LocalDate.parse(text)
    }

    override fun serialize(encoder: Encoder, value: LocalDate) = encoder.encodeString(value.toString())
}

// A JSON number; and an integer as the API writes one, in digits alone. A schema counts 1.0 and 1e3 as
// integers too; the API writes neither, and kotlinx.serialization reads no fraction into a Long.
private val NUMBER = Regex("-?(0|[1-9][0-9]*)([.][0-9]+)?([eE][+-]?[0-9]+)?")
private val INTEGER = Regex("-?(0|[1-9][0-9]*)")

// The name kotlinx.serialization gives the descriptor of a JsonElement, which holds any JSON.
private val ANY_JSON: String = JsonElement.serializer().descriptor.serialName

// Whether a value is of the JSON type a descriptor gives it: a string a string, a boolean true or
// false unquoted, a number a number unquoted, an object an object and an array an array, each member
// and item in turn, and null only where it may be null. A member the model doesn't name is held to
// being JSON at all. The depth it goes to is the models', whatever the body's.
internal fun fits(value: JsonElement, descriptor: SerialDescriptor): Boolean {
    if (value is JsonNull) {
        return descriptor.isNullable
    }
    return when (descriptor.kind) {
        SerialKind.CONTEXTUAL -> contextual(descriptor)?.let { fits(value, it) } == true
        PrimitiveKind.STRING, SerialKind.ENUM -> value is JsonPrimitive && value.isString
        PrimitiveKind.BOOLEAN ->
            value is JsonPrimitive && !value.isString && (value.content == "true" || value.content == "false")
        PrimitiveKind.BYTE, PrimitiveKind.SHORT, PrimitiveKind.INT, PrimitiveKind.LONG ->
            value is JsonPrimitive && !value.isString && INTEGER.matches(value.content)
        PrimitiveKind.FLOAT, PrimitiveKind.DOUBLE ->
            value is JsonPrimitive && !value.isString && NUMBER.matches(value.content)
        StructureKind.LIST -> value is JsonArray && value.all { fits(it, descriptor.getElementDescriptor(0)) }
        StructureKind.MAP -> value is JsonObject && value.values.all { fits(it, descriptor.getElementDescriptor(1)) }
        StructureKind.CLASS, StructureKind.OBJECT ->
            value is JsonObject && value.all { (name, member) ->
                val index = descriptor.getElementIndex(name)
                when {
                    index == CompositeDecoder.UNKNOWN_NAME -> isJson(member)
                    member is JsonNull -> takesNull(descriptor, index)
                    else -> fits(member, descriptor.getElementDescriptor(index))
                }
            }
        else -> descriptor.serialName.removeSuffix("?") == ANY_JSON && isJson(value)
    }
}

// What a contextual type is read as, by the serializer answerJson gives it; none where it gives none.
private fun contextual(descriptor: SerialDescriptor): SerialDescriptor? =
    answerJson.serializersModule.getContextualDescriptor(descriptor)

// Whether a member of a model takes null: one the document lets be null, which the generator writes
// as a member that may be null and has no default, since the document requires it; or one that holds
// any JSON, null among it. A member the document lets be left out is written as one that may be null,
// defaulting to null, so a null sent for any other is no value the document takes.
private fun takesNull(model: SerialDescriptor, index: Int): Boolean {
    val member = model.getElementDescriptor(index)
    if (!member.isNullable) {
        return false
    }
    if (!model.isElementOptional(index)) {
        return true
    }
    val held = if (member.kind == SerialKind.CONTEXTUAL) contextual(member) else member
    return held?.serialName?.removeSuffix("?") == ANY_JSON
}

// Whether a value is JSON, since kotlinx.serialization's tree reader takes a bare word as a value. It
// keeps its own stack, so that no depth of nesting runs past the thread's.
private fun isJson(value: JsonElement): Boolean {
    val left = ArrayDeque<JsonElement>()
    left.add(value)
    while (left.isNotEmpty()) {
        when (val next = left.removeLast()) {
            is JsonNull -> {}
            is JsonPrimitive ->
                if (!next.isString && next.content != "true" && next.content != "false" && !NUMBER.matches(next.content)) {
                    return false
                }
            is JsonArray -> left.addAll(next)
            is JsonObject -> left.addAll(next.values)
        }
    }
    return true
}
