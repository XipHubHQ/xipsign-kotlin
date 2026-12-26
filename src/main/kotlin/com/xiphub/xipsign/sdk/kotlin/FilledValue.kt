package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFilledInnerValue
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFilledInnerValueSigner
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// How a value a signing request shows as filled in is read and written. It is one of several kinds,
// each with members of its own, as FILLED_KINDS has them from the document. A known kind is held to
// its members, each there, none null and each of its JSON type. A kind the document doesn't name,
// as one added later, is read by its kind alone, since its members may bear the names of a known
// kind's with another type. Every member the kind doesn't name is kept in otherMembers, as it came.
internal object FilledValue : KSerializer<SigningRequestFilledInnerValue> {
    // It names no member, so that readStrictly holds an object to being JSON and leaves the rest to
    // this reader.
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("com.xiphub.xipsign.sdk.kotlin.FilledValue")

    override fun deserialize(decoder: Decoder): SigningRequestFilledInnerValue {
        val input = decoder as? JsonDecoder ?: throw SerializationException("A filled value is read from JSON alone.")
        val value = input.decodeJsonElement() as? JsonObject ?: throw short()
        val kind = (value["kind"] as? JsonPrimitive)?.takeIf { it.isString }?.content ?: throw short()
        val own = FILLED_KINDS[kind].orEmpty()
        if (!value.keys.containsAll(own)) {
            throw short()
        }
        fun <T> member(name: String, serializer: KSerializer<T>): T? {
            if (name !in own) {
                return null
            }
            val held = value.getValue(name)
            if (held is JsonNull || !fits(held, serializer.descriptor)) {
                throw short()
            }
            return input.json.decodeFromJsonElement(serializer, held)
        }
        return SigningRequestFilledInnerValue(
            kind = kind,
            text = member("text", String.serializer()),
            day = member("day", Day),
            checked = member("checked", Boolean.serializer()),
            name = member("name", String.serializer()),
            markSha256 = member("mark_sha256", String.serializer()),
            signer = member("signer", SigningRequestFilledInnerValueSigner.serializer()),
            otherMembers = JsonObject(value.filterKeys { it != "kind" && it !in own }),
        )
    }

    override fun serialize(encoder: Encoder, value: SigningRequestFilledInnerValue) {
        val output = encoder as? JsonEncoder ?: throw SerializationException("A filled value is written as JSON alone.")
        output.encodeJsonElement(
            buildJsonObject {
                put("kind", value.kind)
                value.text?.let { put("text", it) }
                value.day?.let { put("day", it.toString()) }
                value.checked?.let { put("checked", it) }
                value.name?.let { put("name", it) }
                value.markSha256?.let { put("mark_sha256", it) }
                value.signer?.let {
                    put("signer", output.json.encodeToJsonElement(SigningRequestFilledInnerValueSigner.serializer(), it))
                }
                value.otherMembers.forEach { (name, member) -> put(name, member) }
            },
        )
    }

    private fun short() = SerializationException("A filled value doesn't hold what its kind does.")
}
