package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.Bodies.HASH
import com.xiphub.xipsign.sdk.kotlin.Bodies.ID
import com.xiphub.xipsign.sdk.kotlin.Bodies.REFUSAL
import com.xiphub.xipsign.sdk.kotlin.Bodies.TOKEN
import com.xiphub.xipsign.sdk.kotlin.api.XipSignApi
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientException
import com.xiphub.xipsign.sdk.kotlin.model.CreateWebhook
import com.xiphub.xipsign.sdk.kotlin.model.SignSigningRequest
import com.xiphub.xipsign.sdk.kotlin.model.SignSigningRequestFieldsInner
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFilledInnerValue
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * The calls a connected app makes: its access token goes out as an API key does and no print, error
 * or redirect gives it away; a signing request is read, each value a document was filled with held
 * to its kind's members, and a kind added later handed on as it came; it is signed with its texts,
 * its ticks and the signer's words; a signing request's document link and a new webhook's secret
 * are read but not printed; and a webhook is deleted by a 204 alone.
 */
class ConnectedAppTest {

    // What a call is given where the stand-in answers it with status and body.
    private fun <T> answered(status: Int, body: String, call: suspend (XipSignApi) -> T): T =
        StandIn.answering(status, body).use { standIn ->
            runBlocking { call(XipSign(TOKEN, standIn.origin)) }
        }

    // The example the document gives of an operation's answer.
    private fun exampleOf(id: String): String = Contract.load().offered().single { it.id == id }.example

    private fun parsed(text: String): JsonElement = Json.parseToJsonElement(text)

    // The signing request's example, the value of its first filled field replaced.
    private fun filledWith(value: String): String {
        val request = parsed(exampleOf("getSigningRequest")).jsonObject
        val filled = request.getValue("filled").jsonArray
        val first = JsonObject(filled[0].jsonObject + ("value" to parsed(value)))
        val all = listOf<JsonElement>(first) + filled.drop(1)
        return JsonObject(request + ("filled" to JsonArray(all))).toString()
    }

    private fun valueRead(value: String): SigningRequestFilledInnerValue =
        answered(200, filledWith(value)) { it.getSigningRequest(ID) }.filled[0].value

    // The client's one credential is an API key or a connected app's access token, and both go out as
    // a bearer token, so what keeps a key from logs, errors and other hosts holds for a token too.
    @Test
    fun anAccessTokenIsSentAsAKeyIsAndNoPrintErrorOrRedirectGivesItAway() {
        lateinit var standIn: StandIn
        standIn = StandIn { asked ->
            if (asked.path == "/elsewhere") {
                StandIn.Answer(200, exampleOf("getConnection"))
            } else {
                StandIn.Answer(302, location = "${standIn.origin}/elsewhere")
            }
        }
        standIn.use {
            val following = OkHttpClient.Builder().followRedirects(true).followSslRedirects(true).build()
            val client = XipSign(TOKEN, it.origin, httpClient = following)

            val thrown = assertThrows<UnreadableAnswer> { runBlocking { client.getConnection() } }

            assertEquals(302, thrown.statusCode)
            assertEquals(listOf("/connection"), it.requests.map { asked -> asked.path })
            assertEquals(listOf("Bearer $TOKEN"), it.requests.single().headers["Authorization"])
            assertFalse(TOKEN in client.toString())
            assertFalse(TOKEN in thrown.toString())
        }
        val refused = assertThrows<ClientException> { answered(401, REFUSAL) { it.getConnection() } }
        assertFalse(TOKEN in refused.toString())
        val unsendable = assertThrows<IllegalArgumentException> { XipSign(TOKEN + "\n") }
        assertFalse(TOKEN in unsendable.toString())
    }

    @Test
    fun eachKindOfFilledValueIsReadWithItsMembers() {
        val text = valueRead("{\"kind\":\"text\",\"text\":\"$250,000\"}")
        val day = valueRead("{\"kind\":\"day\",\"day\":\"2026-12-10\"}")
        val box = valueRead("{\"kind\":\"checkbox\",\"checked\":true}")
        val file = valueRead("{\"kind\":\"file\",\"name\":\"Proof of funds.pdf\"}")
        val mark = valueRead(
            "{\"kind\":\"mark\",\"mark_sha256\":\"$HASH\",\"signer\":{\"name\":\"Jordan Reyes\"}}",
        )

        assertEquals("$250,000", text.text)
        assertEquals(LocalDate.of(2026, 12, 10), day.day)
        assertTrue(checkNotNull(box.checked))
        assertEquals("Proof of funds.pdf", file.name)
        assertEquals(HASH, mark.markSha256)
        assertEquals("Jordan Reyes", mark.signer?.name)
        for (value in listOf(text, day, box, file, mark)) {
            assertEquals(JsonObject(emptyMap()), value.otherMembers, value.kind)
        }
    }

    // A kind added later may name a member as a known kind does and give it another type, so its
    // members are read into none of the known kinds'. Written again, a value is as it came.
    @Test
    fun aKindOfValueAddedLaterAndAMemberAKnownKindGainsAreHandedOnAsTheyCame() {
        val later = "{\"kind\":\"amount\",\"text\":250000,\"currency\":\"USD\"}"
        val gained = "{\"kind\":\"text\",\"text\":\"$250,000\",\"day\":\"soon\"}"

        val amount = valueRead(later)
        val text = valueRead(gained)

        assertEquals("amount", amount.kind)
        assertNull(amount.text)
        assertEquals(parsed("{\"text\":250000,\"currency\":\"USD\"}"), amount.otherMembers)
        assertEquals("$250,000", text.text)
        assertNull(text.day)
        assertEquals(parsed("{\"day\":\"soon\"}"), text.otherMembers)
        assertEquals(parsed(later), parsed(answerJson.encodeToString(amount)))
        assertEquals(parsed(gained), parsed(answerJson.encodeToString(text)))
    }

    @Test
    fun aFilledValueShortOfItsKindsMembersMakesTheAnswerOneThatCantBeRead() {
        val mark = "{\"kind\":\"mark\",\"mark_sha256\":\"$HASH\""
        val values = listOf(
            "null",
            "\"text\"",
            "{}",
            "{\"text\":\"$250,000\"}",
            "{\"kind\":null}",
            "{\"kind\":1}",
            "{\"kind\":\"text\"}",
            "{\"kind\":\"text\",\"text\":null}",
            "{\"kind\":\"text\",\"text\":1}",
            "{\"kind\":\"day\",\"day\":\"2026-02-30\"}",
            "{\"kind\":\"day\",\"day\":\"2026-12-10T00:00:00Z\"}",
            "{\"kind\":\"day\",\"day\":\"+12026-12-10\"}",
            "{\"kind\":\"day\",\"day\":[2026,12,10]}",
            "{\"kind\":\"checkbox\",\"checked\":\"true\"}",
            "{\"kind\":\"file\"}",
            "$mark}",
            "$mark,\"signer\":{}}",
        )
        for (value in values) {
            val thrown = assertThrows<UnreadableAnswer>(value) { valueRead(value) }

            assertEquals(200, thrown.statusCode, value)
            assertEquals(Messages.UNREADABLE, thrown.message, value)
            assertNull(thrown.cause, value)
        }
    }

    @Test
    fun anAttachmentFieldAndAKindAddedLaterAreRead() {
        val request = parsed(exampleOf("getSigningRequest")).jsonObject
        val fields = request.getValue("fields").jsonArray
        val filled = request.getValue("filled").jsonArray
        val attachment = JsonObject(
            fields[0].jsonObject + mapOf(
                "kind" to JsonPrimitive("attachment"),
                "label" to JsonPrimitive("Proof of funds"),
                "max_bytes" to JsonPrimitive(10_485_760),
                "shown_when" to parsed("{\"field_id\":\"$ID\",\"checked\":true}"),
                "attached" to parsed("{\"sha256\":\"$HASH\",\"name\":\"Proof.pdf\",\"pages\":2}"),
            ),
        )
        val stamp = JsonObject(filled[0].jsonObject + ("kind" to JsonPrimitive("stamp")))
        val body = JsonObject(
            request + mapOf("fields" to JsonArray(listOf(attachment)), "filled" to JsonArray(listOf(stamp))),
        ).toString()

        val read = answered(200, body) { it.getSigningRequest(ID) }

        val field = read.fields[0]
        assertEquals("attachment", field.kind)
        assertEquals("Proof of funds", field.label)
        assertEquals(10_485_760L, checkNotNull(field.maxBytes))
        assertEquals(ID, field.shownWhen?.fieldId)
        assertTrue(checkNotNull(field.shownWhen).checked)
        assertEquals("Proof.pdf", field.attached?.name)
        assertEquals(2L, checkNotNull(field.attached).pages)
        assertEquals("stamp", read.filled[0].kind)
    }

    @Test
    fun aSigningRequestIsSignedWithItsTextsItsTicksAndAReference() {
        val request = SignSigningRequest(
            fields = listOf(
                SignSigningRequestFieldsInner(field = ID, text = "12 Alder Court"),
                SignSigningRequestFieldsInner(field = ID, checked = false),
            ),
            timeZone = "America/New_York",
            reference = "closing-12",
        )

        StandIn.answering(200, exampleOf("signSigningRequest")).use { standIn ->
            val signed = runBlocking {
                XipSign(TOKEN, standIn.origin).signSigningRequest(ID, "sign-1", request)
            }

            val sent = parsed(standIn.requests.single().body).jsonObject
            val fields = sent.getValue("fields").jsonArray
            assertEquals(JsonPrimitive("12 Alder Court"), fields[0].jsonObject["text"])
            assertFalse("checked" in fields[0].jsonObject)
            assertEquals(parsed("{\"field\":\"$ID\",\"checked\":false}"), fields[1])
            assertEquals(JsonPrimitive("closing-12"), sent["reference"])
            assertFalse("instruction" in sent)
            assertEquals(
                emptyList<String>(),
                Contract.load().readRequest(standIn.requests.single(), XipSign.API_VERSION).refused,
            )
            assertEquals("signed", signed.recipientStatus)
            assertEquals("sent", signed.envelopeStatus)
        }
    }

    @Test
    fun aSigningRequestCanBeSignedOnTheSignersWordsInPlaceOfAReference() {
        val request = SignSigningRequest(
            timeZone = "America/New_York",
            instruction = "Sign the closing agreement.",
        )

        StandIn.answering(200, exampleOf("signSigningRequest")).use { standIn ->
            runBlocking { XipSign(TOKEN, standIn.origin).signSigningRequest(ID, "sign-2", request) }

            val sent = parsed(standIn.requests.single().body).jsonObject
            assertEquals(JsonPrimitive("Sign the closing agreement."), sent["instruction"])
            assertFalse("reference" in sent)
            assertEquals(
                emptyList<String>(),
                Contract.load().readRequest(standIn.requests.single(), XipSign.API_VERSION).refused,
            )
        }
    }

    @Test
    fun aDocumentsLinkAndANewWebhooksSecretAreReadButNotPrinted() {
        val signing = answered(200, exampleOf("getSigningRequest")) { it.getSigningRequest(ID) }
        val webhook = answered(201, exampleOf("createWebhook")) {
            it.createWebhook("webhook-1", Bodies.exampleOf<CreateWebhook>("createWebhook"))
        }

        val link = signing.documents[0].link.url.toString()
        val secret = checkNotNull(webhook.secret)
        assertTrue(link.startsWith("https://"), link)
        assertTrue(secret.startsWith("whsec_"))
        assertFalse(link in signing.toString())
        assertTrue("url=*" in signing.documents[0].link.toString())
        assertFalse(secret in webhook.toString())
        assertTrue("secret=*" in webhook.toString())
    }

    @Test
    fun anEventTypeAddedLaterIsReadInAnAnswer() {
        val given = parsed(exampleOf("createWebhook")).jsonObject
        val body = JsonObject(given + ("events" to parsed("[\"recipient.viewed\"]"))).toString()

        val webhook = answered(201, body) {
            it.createWebhook("webhook-1", Bodies.exampleOf<CreateWebhook>("createWebhook"))
        }

        assertEquals(listOf("recipient.viewed"), webhook.events)
    }

    @Test
    fun aFieldKindAddedLaterIsReadInASigningRequest() {
        val given = parsed(exampleOf("getSigningRequest")).jsonObject
        val renamed = listOf("fields", "filled").associateWith { name ->
            val held = given.getValue(name).jsonArray
            val first = JsonObject(held[0].jsonObject + ("kind" to JsonPrimitive("dropdown")))
            JsonArray(listOf(first) + held.drop(1))
        }

        val request = answered(200, JsonObject(given + renamed).toString()) { it.getSigningRequest(ID) }

        assertEquals("dropdown", request.fields[0].kind)
        assertEquals("dropdown", request.filled[0].kind)
    }

    // The API answers 204, so a 200, as a gateway's own page answers, deleted nothing that the SDK
    // can tell of.
    @Test
    fun aWebhookIsDeletedByA204AloneAndNoAnswerAt200IsTakenForOne() {
        StandIn.answering(204, "").use { standIn ->
            runBlocking { XipSign(TOKEN, standIn.origin).deleteWebhook(ID) }

            assertEquals("DELETE", standIn.requests.single().method)
            assertEquals("/webhooks/$ID", standIn.requests.single().path)
        }
        for (body in listOf("", "{}", "<html>Sign in to this network</html>")) {
            val thrown = assertThrows<UnreadableAnswer>(body) { answered(200, body) { it.deleteWebhook(ID) } }

            assertEquals(200, thrown.statusCode, body)
            assertEquals(Messages.UNREADABLE, thrown.message, body)
            assertNull(thrown.cause, body)
        }
    }
}
