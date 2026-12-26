package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.WebhookVerificationException.Reason
import com.xiphub.xipsign.sdk.kotlin.model.WebhookEvent
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.time.Duration
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

// The check that a webhook came from XipSign: Standard Webhooks' v1 signature, the base64
// HMAC-SHA256, under your signing secret, of the request's webhook-id, a dot, its
// webhook-timestamp, a dot and its body as it came. Each signature is compared by
// MessageDigest.isEqual, in a time that depends on its length alone. testdata/webhooks.json holds
// the cases it is held to, which XipSign's other SDKs read as they are.
internal object Webhooks {
    // What a signing secret starts with, before the base64 of its key.
    private const val SECRET_PREFIX = "whsec_"

    // The version of the scheme each signature this check takes starts with.
    private const val SIGNATURE_VERSION = "v1"

    // A webhook-timestamp's form: whole seconds, in digits alone.
    private val TIMESTAMP_FORM = Regex("[0-9]+")

    // Standard base64, padded.
    private val BASE64_FORM = Regex("[A-Za-z0-9+/]*={0,2}")

    // The check, at the instant now: the secrets, the tolerance, the headers, the timestamp and how
    // far it is from now, the signature, then the event, in that order, each refusal its reason.
    fun verifyAt(
        now: Instant,
        body: ByteArray?,
        headers: Map<String, List<String>>?,
        tolerance: Duration,
        secrets: Array<out String?>?,
    ): WebhookEvent {
        val keys = keysOf(secrets) ?: throw WebhookVerificationException(Reason.SECRET_INVALID)
        if (tolerance.isNegative()) {
            throw WebhookVerificationException(Reason.TOLERANCE_INVALID)
        }
        val id = headerOf(headers, "webhook-id")
        val timestamp = headerOf(headers, "webhook-timestamp")
        val signatures = headerOf(headers, "webhook-signature")
        if (id.isEmpty() || timestamp.isEmpty() || signatures.isEmpty()) {
            throw WebhookVerificationException(Reason.HEADERS_MISSING)
        }
        if (!TIMESTAMP_FORM.matches(timestamp)) {
            throw WebhookVerificationException(Reason.TIMESTAMP_INVALID)
        }
        // A count of seconds past a Long's is digits too, and as far from now as a count can be.
        val seconds = timestamp.toLongOrNull()
            ?: throw WebhookVerificationException(Reason.TIMESTAMP_OUTSIDE_TOLERANCE)
        if (distance(now.epochSecond, seconds) > tolerance.inWholeSeconds) {
            throw WebhookVerificationException(Reason.TIMESTAMP_OUTSIDE_TOLERANCE)
        }
        val content = body ?: ByteArray(0)
        val signed = "$id.$timestamp.".toByteArray(Charsets.UTF_8) + content
        if (!signedByAny(keys, signatures, signed)) {
            throw WebhookVerificationException(Reason.SIGNATURE_MISMATCH)
        }
        return try {
            eventOf(content.decodeToString(throwOnInvalidSequence = true))
        } catch (unread: Exception) {
            throw WebhookVerificationException(Reason.BODY_INVALID)
        }
    }

    // The event a body holds. An event of a recipient's turn carries that recipient's id in its
    // data, which the event answers; an event of an envelope carries none there.
    private fun eventOf(text: String): WebhookEvent {
        val event = readStrictly(WebhookEvent.serializer(), text)
        val data = (answerJson.parseToJsonElement(text) as? JsonObject)?.get("data") as? JsonObject
        val recipient = data?.get("recipient_id") as? JsonPrimitive
        return event.copy(recipientId = recipient?.takeIf { it.isString }?.content)
    }

    // How far apart two counts of seconds are, either way. Neither is below 0, so neither the
    // difference nor its negation runs past a Long.
    private fun distance(first: Long, second: Long): Long {
        val distance = first - second
        return if (distance < 0) -distance else distance
    }

    // The HMAC key of each secret given, or null where none is given or one isn't whsec_ and the
    // base64 of a key.
    private fun keysOf(secrets: Array<out String?>?): List<ByteArray>? {
        if (secrets.isNullOrEmpty()) {
            return null
        }
        return secrets.map { secret ->
            if (secret == null || !secret.startsWith(SECRET_PREFIX)) {
                return null
            }
            val key = base64Bytes(secret.substring(SECRET_PREFIX.length))
            if (key == null || key.isEmpty()) {
                return null
            }
            key
        }
    }

    // A header's values, by its name in any case, joined by spaces, or "" where the request has none:
    // each name is matched in any case, in the order of the names as written, and each name's values
    // in the order given. A name is matched by its ASCII letters alone, as an HTTP header's name is
    // ASCII. A map from Java may hold a null name or value, which is passed over or read as "".
    private fun headerOf(headers: Map<String, List<String>>?, name: String): String {
        if (headers == null) {
            return ""
        }
        val named = sortedMapOf<String, List<String?>?>()
        for (header in headers.entries) {
            val written: String? = header.key
            if (written != null && asciiLowerCase(written) == name) {
                named[written] = header.value
            }
        }
        return named.values.flatMap { values -> values.orEmpty().map { it ?: "" } }.joinToString(" ")
    }

    // A name with its ASCII capitals made small, and every other character as it is.
    private fun asciiLowerCase(name: String): String =
        buildString(name.length) {
            for (c in name) {
                append(if (c in 'A'..'Z') c + ('a' - 'A') else c)
            }
        }

    // Whether any v1 signature in the header is the HMAC of signed under any of the keys.
    private fun signedByAny(keys: List<ByteArray>, header: String, signed: ByteArray): Boolean {
        for (entry in header.split(" ")) {
            val comma = entry.indexOf(',')
            if (comma < 0 || entry.substring(0, comma) != SIGNATURE_VERSION) {
                continue
            }
            val signature = base64Bytes(entry.substring(comma + 1)) ?: continue
            if (keys.any { key -> MessageDigest.isEqual(hmac(key, signed), signature) }) {
                return true
            }
        }
        return false
    }

    // The HMAC-SHA256 of signed under key, which every JDK holds.
    private fun hmac(key: ByteArray, signed: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(signed)
    }

    // The bytes text holds in standard, padded base64, or null where it isn't.
    private fun base64Bytes(text: String): ByteArray? {
        if (text.length % 4 != 0 || !BASE64_FORM.matches(text)) {
            return null
        }
        return try {
            Base64.getDecoder().decode(text)
        } catch (unread: IllegalArgumentException) {
            null
        }
    }
}
