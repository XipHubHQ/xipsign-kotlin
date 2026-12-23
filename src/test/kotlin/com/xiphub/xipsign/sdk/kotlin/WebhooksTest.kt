package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.Bodies.WEBHOOK_SECRET
import com.xiphub.xipsign.sdk.kotlin.Bodies.signedAt
import com.xiphub.xipsign.sdk.kotlin.WebhookVerificationException.Reason
import com.xiphub.xipsign.sdk.kotlin.model.WebhookEvent
import java.io.File
import java.time.Instant
import java.util.Base64
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.fail

/**
 * The webhook check: each case of testdata/webhooks.json, which XipSign's other SDKs read as they
 * are, is taken or refused for its reason, with the request's header names as written and with
 * capitals; a refusal says one thing and quotes nothing of the request; verifyWebhook reads now and
 * the tolerance it is given; what is given as nothing is refused for its reason; and a signed event
 * with a member of another JSON type than the document's, or two events, or bytes that aren't
 * UTF-8, is refused as a body that can't be read. An event names the recipient whose turn it tells
 * of, and none where it tells of no one's, and one with a role or a status added later is taken.
 */
class WebhooksTest {

    private fun cases(): List<JsonObject> {
        val cases = Json.parseToJsonElement(File("testdata", "webhooks.json").readText())
            .jsonObject.getValue("cases").jsonArray.map { it.jsonObject }
        assertFalse(cases.isEmpty(), "testdata/webhooks.json holds no case")
        return cases
    }

    private fun text(test: JsonObject, name: String): String = test.getValue(name).jsonPrimitive.content

    // A case's headers twice: by their names as written, and with each word of a name a capital's,
    // as a server may hand them.
    private fun headersOf(test: JsonObject): List<Map<String, List<String>>> {
        val written = linkedMapOf<String, List<String>>()
        val capitals = linkedMapOf<String, List<String>>()
        for ((name, value) in test.getValue("headers").jsonObject) {
            written[name] = listOf(value.jsonPrimitive.content)
            capitals[capitalized(name)] = listOf(value.jsonPrimitive.content)
        }
        return listOf(written, capitals)
    }

    private fun capitalized(name: String): String =
        name.split("-").joinToString("-") { word -> word.replaceFirstChar { it.uppercaseChar() } }

    private fun secretsOf(test: JsonObject): Array<String> =
        test.getValue("secrets").jsonArray.map { it.jsonPrimitive.content }.toTypedArray()

    private fun verify(test: JsonObject, headers: Map<String, List<String>>): WebhookEvent =
        Webhooks.verifyAt(
            Instant.ofEpochSecond(test.getValue("now").jsonPrimitive.long),
            text(test, "body").toByteArray(Charsets.UTF_8),
            headers,
            test["tolerance_seconds"]?.jsonPrimitive?.long?.seconds ?: Defaults.WEBHOOK_TOLERANCE,
            secretsOf(test),
        )

    // The body of the first case the check takes, an event as XipSign sends one.
    private fun takenBody(): ByteArray =
        text(cases().first { "event" in it }, "body").toByteArray(Charsets.UTF_8)

    @Test
    fun eachCaseIsTakenOrRefusedForItsReason() {
        for (test in cases()) {
            val name = text(test, "name")
            for (headers in headersOf(test)) {
                val event = test["event"]?.jsonObject
                if (event != null) {
                    val taken = try {
                        verify(test, headers)
                    } catch (refused: WebhookVerificationException) {
                        fail("$name: ${refused.reason}")
                    }

                    assertEquals(text(event, "id"), taken.id, name)
                    assertEquals(text(event, "type"), taken.type, name)
                } else {
                    val refused = assertThrows<WebhookVerificationException>(name) { verify(test, headers) }

                    assertEquals(Reason.valueOf(text(test, "reason").uppercase()), refused.reason, name)
                }
            }
        }
    }

    @Test
    fun aRefusalSaysOneThingAndQuotesNothingOfTheRequest() {
        val said = sortedSetOf<String>()
        for (test in cases()) {
            if ("event" in test) {
                continue
            }
            val name = text(test, "name")
            val refused = assertThrows<WebhookVerificationException>(name) { verify(test, headersOf(test)[0]) }

            said.add(refused.message.orEmpty())
            assertNull(refused.cause, name)
            val quoted = secretsOf(test).toList() + text(test, "body") +
                test.getValue("headers").jsonObject.values.map { it.jsonPrimitive.content }
            for (value in quoted.filter { it.length > 3 }) {
                assertFalse(value in refused.toString(), "$name: quotes $value")
            }
        }
        assertEquals(setOf(Messages.WEBHOOK_UNVERIFIED), said)
    }

    @Test
    fun verifyWebhookTakesARequestSignedNowAndNotOneSignedAnHourAgo() {
        val body = takenBody()
        val anHourAgo = signedAt(Instant.now().minusSeconds(3600), body)

        assertNotNull(XipSign.verifyWebhook(body, signedAt(Instant.now(), body), WEBHOOK_SECRET))
        assertEquals(
            Reason.TIMESTAMP_OUTSIDE_TOLERANCE,
            assertThrows<WebhookVerificationException> {
                XipSign.verifyWebhook(body, anHourAgo, WEBHOOK_SECRET)
            }.reason,
        )
    }

    @Test
    fun verifyWebhookTakesTheToleranceGiven() {
        val body = takenBody()
        val headers = signedAt(Instant.now().minusSeconds(600), body)

        assertEquals(
            Reason.TIMESTAMP_OUTSIDE_TOLERANCE,
            assertThrows<WebhookVerificationException> {
                XipSign.verifyWebhook(body, headers, WEBHOOK_SECRET)
            }.reason,
        )
        assertNotNull(XipSign.verifyWebhook(body, headers, WEBHOOK_SECRET, tolerance = 15.minutes))
        assertEquals(
            Reason.TOLERANCE_INVALID,
            assertThrows<WebhookVerificationException> {
                XipSign.verifyWebhook(body, headers, WEBHOOK_SECRET, tolerance = (-1).seconds)
            }.reason,
        )
    }

    @Test
    fun signaturesGivenAsSeveralValuesOfTheHeaderOrUnderSeveralOfItsNamesAreEachRead() {
        val body = takenBody()
        val signed = signedAt(Instant.now(), body)
        val ours = signed.getValue("webhook-signature")[0]
        val other = "v1," + Base64.getEncoder().encodeToString(ByteArray(32))
        val values = signed + ("webhook-signature" to listOf(other, ours))
        val names = signed - "webhook-signature" +
            mapOf("Webhook-Signature" to listOf(other), "webhook-signature" to listOf(ours))

        assertNotNull(XipSign.verifyWebhook(body, values, WEBHOOK_SECRET))
        assertNotNull(XipSign.verifyWebhook(body, names, WEBHOOK_SECRET))
    }

    @Test
    fun whatIsGivenAsNothingIsRefusedForItsReason() {
        val body = takenBody()
        val headers = signedAt(Instant.now(), body)
        val ofNoBody = signedAt(Instant.now(), ByteArray(0))

        assertEquals(
            Reason.SECRET_INVALID,
            assertThrows<WebhookVerificationException> { XipSign.verifyWebhook(body, headers) }.reason,
        )
        assertEquals(
            Reason.SECRET_INVALID,
            assertThrows<WebhookVerificationException> { XipSign.verifyWebhook(body, headers, null) }.reason,
        )
        assertEquals(
            Reason.HEADERS_MISSING,
            assertThrows<WebhookVerificationException> {
                XipSign.verifyWebhook(body, null, WEBHOOK_SECRET)
            }.reason,
        )
        assertEquals(
            Reason.BODY_INVALID,
            assertThrows<WebhookVerificationException> {
                XipSign.verifyWebhook(null, ofNoBody, WEBHOOK_SECRET)
            }.reason,
        )
    }

    @Test
    fun aSignedEventOfAnotherTypeOrTwoEventsOrNotInUtf8IsRefusedAsABodyThatCantBeRead() {
        val taken = takenBody().decodeToString()
        val title = "Closing".toByteArray(Charsets.UTF_8)
        val notUtf8 = takenBody().also { bytes ->
            val at = (0..bytes.size - title.size).first { start -> title.indices.all { bytes[start + it] == title[it] } }
            bytes[at] = 0xFF.toByte()
        }
        val bodies = listOf(
            taken.replace("\"size_bytes\":214310", "\"size_bytes\":\"214310\""),
            taken.replace("\"type\":\"envelope.completed\"", "\"type\":1"),
            taken.replace("\"type\":\"envelope.completed\"", "\"type\":envelope"),
            taken.replace("\"created_at\":\"2026-12-10T21:12:16.000Z\",\"data\"", "\"created_at\":1765400000,\"data\""),
            "$taken,$taken",
        ).map { it.toByteArray(Charsets.UTF_8) } + listOf(notUtf8)

        for (body in bodies) {
            val shown = body.decodeToString()
            assertNotEquals(taken, shown)
            val refused = assertThrows<WebhookVerificationException>(shown) {
                XipSign.verifyWebhook(body, signedAt(Instant.now(), body), WEBHOOK_SECRET)
            }

            assertEquals(Reason.BODY_INVALID, refused.reason, shown)
        }
    }

    // An event of XipSign's as the check takes it, signed now.
    private fun taken(body: String): WebhookEvent {
        val bytes = body.toByteArray(Charsets.UTF_8)
        return XipSign.verifyWebhook(bytes, signedAt(Instant.now(), bytes), WEBHOOK_SECRET)
    }

    // The example of recipient.signed, its data changed.
    private fun recipientSigned(data: (JsonObject) -> Map<String, JsonElement>): String {
        val example = Contract.load().webhookExamples.getValue("recipient.signed")
        val event = Json.parseToJsonElement(example).jsonObject
        val changed = JsonObject(data(event.getValue("data").jsonObject))
        return JsonObject(event + ("data" to changed)).toString()
    }

    @Test
    fun anEventNamesTheRecipientWhoseTurnItTellsOfAndOtherwiseNone() {
        val naming = sortedSetOf<String>()
        for ((name, example) in Contract.load().webhookExamples) {
            val data = Json.parseToJsonElement(example).jsonObject.getValue("data").jsonObject
            val recipient = data["recipient_id"]?.jsonPrimitive?.content

            assertEquals(recipient, taken(example).recipientId, name)
            if (recipient != null) {
                naming.add(name)
            }
        }
        assertEquals(sortedSetOf("recipient.approved", "recipient.handed_off", "recipient.signed"), naming)
        val example = Contract.load().webhookExamples.getValue("recipient.signed")
        val later = example.replace("\"recipient.signed\"", "\"recipient.viewed\"")
        assertNotEquals(example, later)
        assertEquals("recipient.viewed", taken(later).type)
        assertEquals(taken(example).recipientId, taken(later).recipientId)
    }

    // The recipient's id is the one member of an event the check refuses it for nowhere: an event
    // that is XipSign's is taken, and answers no recipient where it names none.
    @Test
    fun anEventIsTakenWhateverItsDataHoldsAsARecipient() {
        val bodies = listOf(
            recipientSigned { it - "recipient_id" },
            recipientSigned { it + ("recipient_id" to JsonPrimitive(1)) },
            recipientSigned { it + ("recipient_id" to JsonNull) },
        )
        for (body in bodies) {
            val event = taken(body)

            assertEquals("recipient.signed", event.type, body)
            assertNull(event.recipientId, body)
        }
    }

    @Test
    fun anEventWithAnErrorCodeAddedLaterIsTaken() {
        val given = Contract.load().webhookExamples.getValue("envelope.completed")
        val body = given.replace(
            "\"seal_failure\":null",
            "\"seal_failure\":{\"code\":\"seal_moved\",\"failed_at\":\"2026-12-10T21:12:16.000Z\"}",
        )
        assertNotEquals(given, body)

        assertEquals("seal_moved", taken(body).data.sealFailure?.code)
    }

    @Test
    fun anEventWithARoleAndAStatusAddedLaterIsTaken() {
        val given = takenBody().decodeToString()
        val body = given
            .replace("\"role\":\"signer\"", "\"role\":\"witness\"")
            .replace("\"status\":\"signed\"", "\"status\":\"delegated\"")
        assertNotEquals(given, body)

        val recipient = taken(body).data.recipients[0]

        assertEquals("witness", recipient.role)
        assertEquals("delegated", recipient.status)
    }
}
