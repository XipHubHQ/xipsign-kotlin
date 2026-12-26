package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.Bodies.AT
import com.xiphub.xipsign.sdk.kotlin.Bodies.CREATED
import com.xiphub.xipsign.sdk.kotlin.Bodies.HASH
import com.xiphub.xipsign.sdk.kotlin.Bodies.ID
import com.xiphub.xipsign.sdk.kotlin.Bodies.KEY
import com.xiphub.xipsign.sdk.kotlin.Bodies.PAGE
import com.xiphub.xipsign.sdk.kotlin.Bodies.WAITING
import com.xiphub.xipsign.sdk.kotlin.api.XipSignApi
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientException
import com.xiphub.xipsign.sdk.kotlin.infrastructure.Serializer
import com.xiphub.xipsign.sdk.kotlin.model.CreateDraft
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelope
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFieldsInner
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFieldsInnerShownWhen
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplate
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplateRecipientsInner
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeRecipientsInner
import com.xiphub.xipsign.sdk.kotlin.model.CreateSigningSession
import java.lang.reflect.Modifier
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * What is sent and what is read: a member the API sends as null is read as null, an answer that
 * has gained a member or a value is still read, a size past 32 bits is read whole, an expiry and a
 * field's value are sent as they are given, an address an answer holds is read but not printed, an
 * answer that can't be read is quoted by no error, a member of another JSON type than the
 * document's or a date-time not in RFC 3339's form makes an answer one that can't be read, a
 * date-time in each of RFC 3339's forms is read as the instant it names, and nothing in the
 * process can change how the SDK reads and writes. A recipient's roles and a host's address are
 * sent and read, with fields shown only once a box is checked, and a role, a status or an error
 * code added later is read as it came.
 */
class AnswersTest {

    // What a call is given where the stand-in answers it with status and body.
    private fun <T> answered(status: Int, body: String, call: suspend (XipSignApi) -> T): T =
        StandIn.answering(status, body).use { standIn ->
            runBlocking { call(XipSign(KEY, standIn.origin)) }
        }

    // The body a request carried, as JSON.
    private fun sent(asked: StandIn.Asked): JsonObject = Json.parseToJsonElement(asked.body).jsonObject

    private fun field(kind: String, value: JsonElement? = null) =
        CreateEnvelopeFieldsInner(kind, 1, 1, 1, 72, 640, 216, 48, value = value)

    @Test
    fun anEnvelopeWhoseSealAndSignatureAreNullIsRead() {
        val envelope = answered(200, WAITING) { it.getEnvelope(ID) }

        val signer = envelope.recipients[0]
        assertEquals(ID, envelope.id)
        assertNull(envelope.sealFailure)
        assertNull(envelope.sealedCopy)
        assertNull(signer.signedAt)
        assertNull(signer.declinedAt)
        assertNull(signer.declineReason)
    }

    @Test
    fun aPageWithNoCursorsIsRead() {
        val page = answered(200, PAGE) { it.listEnvelopes() }

        assertEquals(ID, page.data[0].id)
        assertNull(page.data[0].declinedBy)
        assertNull(page.nextCursor)
        assertNull(page.previousCursor)
    }

    @Test
    fun aSessionAndADraftWithNoAddressAreRead() {
        val opened = "{\"id\":\"$ID\",\"envelope_id\":\"$ID\",\"recipient_id\":\"$ID\"," +
            "\"origin\":\"https://app.example-lender.com\",\"embed_url\":null,\"expires_at\":\"$AT\"}"
        val drafted = "{\"id\":\"$ID\",\"prepare_url\":null,\"expires_at\":\"$AT\"}"

        val session = answered(201, opened) { it.createSigningSession(ID, "session-1", SESSION) }
        val draft = answered(201, drafted) { it.createDraft("draft-1", DRAFT) }

        assertEquals(ID, session.id)
        assertNull(session.embedUrl)
        assertEquals(ID, draft.id)
        assertNull(draft.prepareUrl)
    }

    @Test
    fun anAnswerThatGainsAMemberAndAValueIsRead() {
        val body = WAITING.replace("\"status\":\"sent\"", "\"status\":\"archived\",\"starred\":true")

        val envelope = answered(200, body) { it.getEnvelope(ID) }

        assertEquals("archived", envelope.status)
        assertEquals("Jordan Reyes", envelope.recipients[0].name)
    }

    @Test
    fun aSizePastThirtyTwoBitsIsRead() {
        val size = 3_000_000_000L
        val body = WAITING.replace("\"size_bytes\":214310", "\"size_bytes\":$size")

        val envelope = answered(200, body) { it.getEnvelope(ID) }

        assertEquals(size, envelope.documents[0].sizeBytes)
    }

    // An expiry is written as the instant it is, with its own offset, Z for UTC, and the fraction
    // of a second only where it has one: each form the document's date-time takes, the README's
    // own expiry among them, wherever it runs.
    @Test
    fun anExpiryIsSentAsTheInstantItIsWithItsOffset() {
        val document = Contract.load()
        val envelope = Bodies.exampleOf<CreateEnvelope>("createEnvelope")
        val utc = OffsetDateTime.of(2027, 1, 13, 7, 30, 12, 0, ZoneOffset.UTC)
        val expiries = listOf(
            utc,
            utc.withOffsetSameInstant(ZoneOffset.ofHours(2)),
            utc.plusNanos(123_000_000),
            OffsetDateTime.now().plusDays(30),
        )

        StandIn.answering(201, CREATED).use { standIn ->
            val client = XipSign(KEY, standIn.origin)
            runBlocking {
                expiries.forEachIndexed { index, expiry ->
                    client.createEnvelope("create-$index", envelope.copy(expiresAt = expiry))
                }
            }

            val written = standIn.requests.map { sent(it).getValue("expires_at").jsonPrimitive.content }
            assertEquals("2027-01-13T07:30:12Z", written[0])
            assertEquals("2027-01-13T09:30:12+02:00", written[1])
            assertEquals("2027-01-13T07:30:12.123Z", written[2])
            expiries.forEachIndexed { index, expiry ->
                assertEquals(expiry.toInstant(), OffsetDateTime.parse(written[index]).toInstant(), written[index])
                assertEquals(
                    emptyList<String>(),
                    document.readRequest(standIn.requests[index], XipSign.API_VERSION).refused,
                    written[index],
                )
            }
        }
    }

    @Test
    fun aFieldsValueIsSentAsItIsGivenAndLeftOutWhereNoneIs() {
        val envelope = Bodies.exampleOf<CreateEnvelope>("createEnvelope").copy(
            fields = listOf(
                field("signature"),
                field("text", JsonPrimitive("12 Alder Court")),
                field("checkbox", JsonPrimitive(true)),
            ),
        )

        StandIn.answering(201, CREATED).use { standIn ->
            runBlocking { XipSign(KEY, standIn.origin).createEnvelope("create-1", envelope) }

            val fields = sent(standIn.requests[0]).getValue("fields").jsonArray
            assertFalse("value" in fields[0].jsonObject)
            assertEquals(JsonPrimitive("12 Alder Court"), fields[1].jsonObject["value"])
            assertEquals(JsonPrimitive(true), fields[2].jsonObject["value"])
            assertEquals(
                emptyList<String>(),
                Contract.load().readRequest(standIn.requests[0], XipSign.API_VERSION).refused,
            )
        }
    }

    @Test
    fun anAddressAnAnswerHoldsIsReadButNotPrinted() {
        val copy = "{\"size_bytes\":268944,\"sha256\":\"$HASH\",\"sealed_at\":\"$AT\"," +
            "\"url\":\"https://files.example.com/d/1?signature=example\",\"expires_at\":\"$AT\"}"
        val session = "{\"id\":\"$ID\",\"envelope_id\":\"$ID\",\"recipient_id\":\"$ID\"," +
            "\"origin\":\"https://app.example-lender.com\"," +
            "\"embed_url\":\"https://backend.example.com/sign/embed/1#signature=example\"," +
            "\"expires_at\":\"$AT\"}"
        val draft = "{\"id\":\"$ID\"," +
            "\"prepare_url\":\"https://app.example.com/drafts/open#signature=example\"," +
            "\"expires_at\":\"$AT\"}"

        val download = answered(200, copy) { it.getSealedCopy(ID) }
        val opened = answered(201, session) { it.createSigningSession(ID, "session-1", SESSION) }
        val drafted = answered(201, draft) { it.createDraft("draft-1", DRAFT) }

        assertTrue(download.url.toString().endsWith("signature=example"))
        assertTrue(opened.embedUrl.toString().endsWith("signature=example"))
        assertTrue(drafted.prepareUrl.toString().endsWith("signature=example"))
        for (answer in listOf<Any>(download, opened, drafted)) {
            assertFalse("signature=example" in answer.toString(), answer::class.java.name)
        }
    }

    @Test
    fun anAnswerThatCannotBeReadIsQuotedByNoErrorAndSaysOneThing() {
        val bodies = listOf(
            "<html>signature=example</html>",
            "{\"id\":\"$ID\"} signature=example",
            "{\"id\":\"$ID\"},{\"id\":\"signature=example\"}",
            "{\"id\":\"$ID\"}{\"id\":\"signature=example\"}",
            "$WAITING signature=example",
            "$WAITING,$WAITING",
            "",
            "null",
            "[\"signature=example\"]",
        )
        for (body in bodies) {
            val thrown = assertThrows<UnreadableAnswer>(body) { answered(200, body) { it.getEnvelope(ID) } }

            assertEquals(200, thrown.statusCode, body)
            assertEquals(Messages.UNREADABLE, thrown.message, body)
            assertNull(thrown.cause, body)
            assertFalse("signature=example" in thrown.toString(), body)
        }
        for (type in listOf("text/plain", "text/html", "application/octet-stream")) {
            StandIn { StandIn.Answer(200, WAITING, type = type) }.use { standIn ->
                val thrown = assertThrows<UnreadableAnswer>(type) {
                    runBlocking { XipSign(KEY, standIn.origin).getEnvelope(ID) }
                }

                assertEquals(200, thrown.statusCode, type)
                assertEquals(Messages.UNREADABLE, thrown.message, type)
                assertNull(thrown.cause, type)
            }
        }
    }

    // kotlinx.serialization, as it comes, reads a number or a boolean written in quotes as one, and
    // in a tree a bare word as a value; java.time reads a date-time with no seconds, an offset in
    // hours alone or without its colon, and a year past four digits. The SDK reads each member only
    // as the JSON type the document gives it, an integer in digits alone, and a date-time only in
    // RFC 3339's form.
    @Test
    fun aMemberOfAnotherTypeThanTheDocumentsMakesTheAnswerOneThatCantBeRead() {
        val size = "\"size_bytes\":214310"
        val title = "\"title\":\"Closing agreement, 12 Alder Court\""
        val created = "\"created_at\":\"$AT\""
        val more = "\"has_more\":false"
        val envelopes = listOf(
            WAITING.replace(size, "\"size_bytes\":\"214310\""),
            WAITING.replace(size, "\"size_bytes\":214310.5"),
            WAITING.replace(size, "\"size_bytes\":214310.0"),
            WAITING.replace(size, "\"size_bytes\":2.1431e5"),
            WAITING.replace(size, "\"size_bytes\":0x34526"),
            WAITING.replace(size, "\"size_bytes\":\"\""),
            WAITING.replace(size, "\"size_bytes\":true"),
            WAITING.replace(size, "\"size_bytes\":null"),
            WAITING.replace("\"order\":1", "\"order\":\"1\""),
            WAITING.replace(title, "\"title\":1"),
            WAITING.replace(title, "\"title\":true"),
            WAITING.replace(title, "\"title\":yes"),
            WAITING.replace(title, "\"title\":[\"Closing agreement\"]"),
            WAITING.replace("\"name\":\"Jordan Reyes\"", "\"name\":false"),
            WAITING.replace("\"decline_reason\":null", "\"decline_reason\":1"),
            WAITING.replace("\"seal_failure\":null", "\"seal_failure\":\"none\""),
            WAITING.replace("\"routing\":\"in_order\"", "\"routing\":\"in_order\",\"starred\":yes"),
            WAITING.replace("\"documents\":[", "\"documents\":{\"0\":").replace("}],\"recipients\"", "}},\"recipients\""),
            WAITING.replace(created, "\"created_at\":1765400000"),
            WAITING.replace(created, "\"created_at\":\"1765400000\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10T21:12Z\""),
            WAITING.replace(created, "\"created_at\":\" 2026-12-10T21:12:16Z\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10 21:12:16Z\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10T21:12:16+0200\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10T21:12:16+02\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10T21:12:16+02:00:30\""),
            WAITING.replace(created, "\"created_at\":\"+12026-12-10T21:12:16Z\""),
            WAITING.replace(created, "\"created_at\":\"12026-12-10T21:12:16Z\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10T21:12:16\""),
            WAITING.replace(created, "\"created_at\":\"2026-02-30T21:12:16Z\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10T24:00:00Z\""),
            WAITING.replace(created, "\"created_at\":\"2026-12-10T21:12:16.Z\""),
            WAITING.replace(created, "\"created_at\":\"20261210T211216Z\""),
        )
        val pages = listOf(
            PAGE.replace(more, "\"has_more\":\"false\""),
            PAGE.replace(more, "\"has_more\":0"),
            PAGE.replace(more, "\"has_more\":\"\""),
            PAGE.replace("\"recipients\":[\"Jordan Reyes\"]", "\"recipients\":[1]"),
        )

        for (body in envelopes) {
            assertNotEquals(WAITING, body)
            val thrown = assertThrows<UnreadableAnswer>(body) { answered(200, body) { it.getEnvelope(ID) } }

            assertEquals(Messages.UNREADABLE, thrown.message, body)
            assertNull(thrown.cause, body)
        }
        for (body in pages) {
            assertNotEquals(PAGE, body)
            val thrown = assertThrows<UnreadableAnswer>(body) { answered(200, body) { it.listEnvelopes() } }

            assertEquals(Messages.UNREADABLE, thrown.message, body)
            assertNull(thrown.cause, body)
        }
    }

    @Test
    fun aDateTimeInEachOfRfc3339sFormsIsReadAsTheInstantItNames() {
        val forms = mapOf(
            "2026-12-10T21:12:16Z" to Instant.parse("2026-12-10T21:12:16Z"),
            "2026-12-10t21:12:16z" to Instant.parse("2026-12-10T21:12:16Z"),
            "2026-12-10T23:12:16.5+02:00" to Instant.parse("2026-12-10T21:12:16.500Z"),
            "2026-12-10T15:42:16.123456789-05:30" to Instant.parse("2026-12-10T21:12:16.123456789Z"),
            "2026-12-10T21:12:16.12345678912Z" to Instant.parse("2026-12-10T21:12:16.123456789Z"),
        )

        for ((form, instant) in forms) {
            val body = WAITING.replace("\"created_at\":\"$AT\"", "\"created_at\":\"$form\"")

            val envelope = answered(200, body) { it.getEnvelope(ID) }

            assertEquals(instant, envelope.createdAt.toInstant(), form)
        }
    }

    // How the SDK reads is made whole where it is declared, and how it writes is the generated
    // Serializer's, which this SDK leaves with no setter and no field a host can change.
    @Test
    fun nothingInTheProcessChangesHowTheSdkReadsAndWrites() {
        val type = Serializer::class.java

        assertEquals(emptyList<String>(), type.methods.map { it.name }.filter { it.startsWith("set") })
        assertEquals(
            emptyList<String>(),
            type.declaredFields.filter { !Modifier.isFinal(it.modifiers) }.map { it.name },
        )
    }

    @Test
    fun theNewRolesAndFieldsAreSentAsTheDocumentTakesThem() {
        val given = Bodies.exampleOf<CreateEnvelope>("createEnvelope")
        val host = "maya@example.com"
        val envelope = given.copy(
            recipients = given.recipients + listOf(
                CreateEnvelopeRecipientsInner("Sam Okafor", "sam.okafor@example.com", role = "approver"),
                CreateEnvelopeRecipientsInner("Lee Chen", "lee.chen@example.com", hostEmail = host),
            ),
            fields = listOf(
                field("signature"),
                field("checkbox"),
                field("attachment").copy(
                    label = "Proof of funds",
                    shownWhen = CreateEnvelopeFieldsInnerShownWhen(field = 2, checked = true),
                ),
            ),
        )
        val templated = CreateEnvelopeFromTemplate(
            title = given.title,
            recipients = listOf(
                CreateEnvelopeFromTemplateRecipientsInner("Lee Chen", "lee.chen@example.com", hostEmail = host),
            ),
            expiresAt = given.expiresAt,
        )

        StandIn.answering(201, CREATED).use { standIn ->
            runBlocking {
                val client = XipSign(KEY, standIn.origin)
                client.createEnvelope("create-1", envelope)
                client.createEnvelopeFromTemplate(ID, "template-1", templated)
            }

            val created = sent(standIn.requests[0])
            val recipients = created.getValue("recipients").jsonArray
            val first = given.recipients.size
            assertEquals(JsonPrimitive("approver"), recipients[first].jsonObject["role"])
            assertEquals(JsonPrimitive(host), recipients[first + 1].jsonObject["host_email"])
            val attachment = created.getValue("fields").jsonArray[2].jsonObject
            assertEquals(JsonPrimitive("attachment"), attachment["kind"])
            assertEquals(JsonPrimitive("Proof of funds"), attachment["label"])
            assertEquals(Json.parseToJsonElement("{\"field\":2,\"checked\":true}"), attachment["shown_when"])
            val fromTemplate = sent(standIn.requests[1]).getValue("recipients").jsonArray
            assertEquals(JsonPrimitive(host), fromTemplate[0].jsonObject["host_email"])
            assertEquals(
                emptyList<String>(),
                Contract.load().readRequest(standIn.requests[0], XipSign.API_VERSION).refused,
            )
        }
    }

    @Test
    fun anApproverAHostAndAHandOffAreRead() {
        val body = WAITING
            .replace("\"role\":\"signer\"", "\"role\":\"approver\"")
            .replace("\"status\":\"opened\"", "\"status\":\"handed_off\"")
            .replace("\"host_email\":null", "\"host_email\":\"maya@example.com\"")
            .replace("\"approved_at\":null", "\"approved_at\":\"$AT\"")
            .replace("\"handed_off_at\":null", "\"handed_off_at\":\"$AT\"")
            .replace("\"handed_off_to\":null", "\"handed_off_to\":\"$ID\"")

        val read = answered(200, body) { it.getEnvelope(ID) }.recipients[0]

        assertEquals("approver", read.role)
        assertEquals("handed_off", read.status)
        assertEquals("maya@example.com", read.hostEmail)
        assertEquals(Instant.parse(AT), read.approvedAt?.toInstant())
        assertEquals(Instant.parse(AT), read.handedOffAt?.toInstant())
        assertEquals(ID, read.handedOffTo)
    }

    @Test
    fun aRoleARecipientsStatusAndAnErrorCodeAddedLaterAreRead() {
        val body = WAITING
            .replace("\"role\":\"signer\"", "\"role\":\"witness\"")
            .replace("\"status\":\"opened\"", "\"status\":\"delegated\"")
        val refusal = "{\"error\":{\"code\":\"recipient_moved\",\"message\":\"stand-in\"," +
            "\"request_id\":\"$ID\"}}"

        val read = answered(200, body) { it.getEnvelope(ID) }.recipients[0]
        val thrown = assertThrows<ClientException> { answered(409, refusal) { it.getEnvelope(ID) } }

        assertEquals("witness", read.role)
        assertEquals("delegated", read.status)
        assertEquals("recipient_moved", XipSign.refusal(thrown)?.error?.code)
    }

    private companion object {
        val SESSION = CreateSigningSession(ID, "https://app.example-lender.com")
        val DRAFT: CreateDraft = Bodies.exampleOf("createDraft")
    }
}
