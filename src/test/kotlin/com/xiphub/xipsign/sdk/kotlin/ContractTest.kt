package com.xiphub.xipsign.sdk.kotlin

import com.sun.net.httpserver.Headers
import com.xiphub.xipsign.sdk.kotlin.Bodies.ID
import com.xiphub.xipsign.sdk.kotlin.Bodies.KEY
import com.xiphub.xipsign.sdk.kotlin.Bodies.TOKEN
import com.xiphub.xipsign.sdk.kotlin.Bodies.WEBHOOK_SECRET
import com.xiphub.xipsign.sdk.kotlin.Bodies.signedAt
import com.xiphub.xipsign.sdk.kotlin.WebhookVerificationException.Reason
import com.xiphub.xipsign.sdk.kotlin.api.XipSignApi
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientException
import com.xiphub.xipsign.sdk.kotlin.infrastructure.Serializer
import com.xiphub.xipsign.sdk.kotlin.model.ConvertDocument
import com.xiphub.xipsign.sdk.kotlin.model.CreateDraft
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelope
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplate
import com.xiphub.xipsign.sdk.kotlin.model.CreateSigningSession
import com.xiphub.xipsign.sdk.kotlin.model.CreateWebhook
import com.xiphub.xipsign.sdk.kotlin.model.SearchEnvelopes
import com.xiphub.xipsign.sdk.kotlin.model.SignSigningRequest
import com.xiphub.xipsign.sdk.kotlin.model.WebhookEvent
import java.lang.reflect.Modifier
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

// One call of an operation, given the document's example of its body.
private typealias Call = suspend (XipSignApi, String) -> Any?

/**
 * Each of the SDK's calls sends the request the API's document asks for: its method and path, the
 * key or access token as a bearer token, the version, and every parameter and body as the
 * document's schemas take them. The calls are typed by the SDK, so they compile only as the
 * generated code allows, and each request they send is read against the document itself. The
 * stand-in answers each with the document's own example, which the SDK reads. And the SDK reads
 * what the document says, no more and no less, but for the form of an address and of an id, which
 * it doesn't hold: each answer, refusal and event the document's examples give, with each member
 * left out or of another kind of JSON in turn, at every depth, is read by the SDK where the
 * document takes it and refused where the document refuses it.
 */
class ContractTest {

    private val json = Serializer.kotlinxSerializationJson

    private inline fun <reified T> body(example: String): T = json.decodeFromString<T>(example)

    // One request of each operation, with arguments the document takes and, where it takes a body,
    // the document's example of it.
    private val calls: Map<String, Call> =
        mapOf(
            call("convertDocument") { client, example -> client.convertDocument(body<ConvertDocument>(example)) },
            call("createDraft") { client, example -> client.createDraft("draft-1", body<CreateDraft>(example)) },
            call("createEnvelope") { client, example ->
                client.createEnvelope("create-1", body<CreateEnvelope>(example))
            },
            call("createEnvelopeFromTemplate") { client, example ->
                client.createEnvelopeFromTemplate(ID, "template-1", body<CreateEnvelopeFromTemplate>(example))
            },
            call("createSigningSession") { client, example ->
                client.createSigningSession(ID, "session-1", body<CreateSigningSession>(example))
            },
            call("getEnvelope") { client, _ -> client.getEnvelope(ID) },
            call("getSealedCopy") { client, _ -> client.getSealedCopy(ID) },
            call("listEnvelopes") { client, _ ->
                client.listEnvelopes(XipSignApi.StateListEnvelopes.COMPLETED, "cursor", null, 20)
            },
            call("searchEnvelopes") { client, example -> client.searchEnvelopes(body<SearchEnvelopes>(example)) },
            call("voidEnvelope") { client, _ -> client.voidEnvelope(ID, "void-1") },
            call("getConnection") { client, _ -> client.getConnection() },
            call("listSigningRequests") { client, _ -> client.listSigningRequests("cursor", null, 20) },
            call("getSigningRequest") { client, _ -> client.getSigningRequest(ID) },
            call("signSigningRequest") { client, example ->
                client.signSigningRequest(ID, "sign-1", body<SignSigningRequest>(example))
            },
            call("createWebhook") { client, example ->
                client.createWebhook("webhook-1", body<CreateWebhook>(example))
            },
            call("deleteWebhook") { client, _ -> client.deleteWebhook(ID) },
        )

    private fun call(name: String, made: Call): Pair<String, Call> = name to made

    @Test
    fun theSdkHasACallForEveryOperationItOffersAndNoOther() {
        val offered = Contract.load().offered().map { it.id }.sorted()

        assertEquals(offered, calls.keys.sorted())
        val generated = XipSignApi::class.java.declaredMethods
            .filter { Modifier.isPublic(it.modifiers) && !it.isSynthetic && it.name.endsWith("RequestConfig") }
            .map { it.name.removeSuffix("RequestConfig") }
            .sorted()
        assertEquals(offered, generated)
    }

    @Test
    fun theVersionTheSdkNamesIsTheDocumentsAndOneXipVersionTakes() {
        val document = Contract.load()

        assertEquals(document.version, XipSign.API_VERSION)
        for (operation in document.offered()) {
            assertEquals(
                emptyList<String>(), document.versionRefused(operation, XipSign.API_VERSION), operation.id,
            )
        }
    }

    @Test
    fun eachCallSendsItsRequestAsTheDocumentAsksAndReadsItsExample() {
        val document = Contract.load()
        for (operation in document.offered()) {
            val credential = if (operation.takesKey) KEY else TOKEN
            StandIn { StandIn.Answer(operation.success, operation.example, type = operation.type) }.use { standIn ->
                runBlocking {
                    calls.getValue(operation.id)(XipSign(credential, standIn.origin), operation.requestExample)
                }

                assertEquals(1, standIn.requests.size, operation.id)
                val asked = standIn.requests[0]
                assertEquals(listOf("Bearer $credential"), asked.headers["Authorization"], operation.id)
                val read = document.readRequest(asked, XipSign.API_VERSION)
                assertEquals(operation.id, read.id, asked.path)
                assertEquals(emptyList<String>(), read.refused, operation.id)
                assertEquals(
                    emptyList<String>(),
                    document.readAnswer(operation, operation.success, operation.example),
                    operation.id,
                )
            }
        }
    }

    // Each event the webhooks post, signed and checked as a receiver checks one, then written again
    // with each member it holds, null ones among them, fits the document's schema of its body.
    @Test
    fun eachBodyTheWebhooksPostIsTypedByTheSdk() {
        val document = Contract.load()
        assertEquals(
            listOf(
                "envelope.completed",
                "envelope.declined",
                "envelope.expired",
                "envelope.voided",
                "recipient.approved",
                "recipient.handed_off",
                "recipient.signed",
            ),
            document.webhooks.keys.sorted(),
        )

        for ((name, example) in document.webhookExamples) {
            val sent = example.toByteArray(Charsets.UTF_8)
            val now = Instant.now()
            val event = Webhooks.verifyAt(now, sent, signedAt(now, sent), Defaults.WEBHOOK_TOLERANCE, arrayOf(WEBHOOK_SECRET))
            val written = inItsEnvelope(
                document.parsed(answerJson.encodeToString(WebhookEvent.serializer(), event))!!,
            )

            assertEquals(name, event.type)
            assertEquals(
                emptyList<String>(),
                document.check(document.webhooks.getValue(name), asInstants(written, document.parsed(example)!!), name),
                name,
            )
        }
    }

    // An event answers the recipient whose turn it tells of itself, where the wire holds them in its
    // envelope, so what is written is put back where the wire has it.
    private fun inItsEnvelope(written: JsonElement): JsonElement {
        val event = written as JsonObject
        // An event of no recipient's turn is written with no recipient_id.
        val recipient = event["recipient_id"] ?: return written
        val rest = event - "recipient_id"
        val data = JsonObject((rest.getValue("data") as JsonObject) + ("recipient_id" to recipient))
        return JsonObject(rest + ("data" to data))
    }

    // Java writes a time with no more decimals than it needs, so each time written is held to the
    // example's at its place as an instant, and the example's own string takes its place.
    private fun asInstants(written: JsonElement, example: JsonElement?): JsonElement = when {
        written is JsonObject -> JsonObject(
            written.mapValues { (name, member) -> asInstants(member, (example as? JsonObject)?.get(name)) },
        )
        written is JsonArray -> JsonArray(
            written.mapIndexed { index, item -> asInstants(item, (example as? JsonArray)?.getOrNull(index)) },
        )
        written is JsonPrimitive && written.isString -> {
            val at = try {
                OffsetDateTime.parse(written.content)
            } catch (notATime: DateTimeParseException) {
                null
            }
            if (at == null) {
                written
            } else {
                val given = (example as JsonPrimitive).content
                assertEquals(at.toInstant(), OffsetDateTime.parse(given).toInstant())
                JsonPrimitive(given)
            }
        }
        else -> written
    }

    // The walks: what the document takes, the SDK reads, and what it refuses, the SDK refuses, each
    // body one change from an example of the document's.

    @Test
    fun eachAnswerTheDocumentTakesIsReadAndEachItRefusesIsNot() {
        val document = Contract.load()
        val answer = AtomicReference<StandIn.Answer>()
        val differ = mutableListOf<String>()

        StandIn { answer.get() }.use { standIn ->
            val client = XipSign(KEY, standIn.origin)
            // A 204 has no body to change.
            for (operation in document.offered().filter { it.success != 204 }) {
                val held = changes(document.parsed(operation.example)!!, operation.id)
                    .filterNot { (said, _) -> isFormAlone(said) }
                for ((said, changed) in held) {
                    val sent = changed.toString()
                    answer.set(StandIn.Answer(operation.success, sent, type = operation.type))

                    val taken = document.readAnswer(operation, operation.success, sent).isEmpty()
                    val read = try {
                        runBlocking { calls.getValue(operation.id)(client, operation.requestExample) }
                        true
                    } catch (unread: UnreadableAnswer) {
                        false
                    }
                    if (taken != read) {
                        differ.add("$said: the document ${verdict(taken)} it, and the SDK ${verdict(read)} it")
                    }
                }
            }
        }
        assertEquals(emptyList<String>(), differ)
    }

    @Test
    fun eachRefusalTheDocumentTakesIsReadAndEachItRefusesIsNot() {
        val document = Contract.load()
        val getEnvelope = document.offered().single { it.id == "getEnvelope" }
        val whole = "{\"error\":{\"code\":\"not_found\",\"message\":\"stand-in\",\"details\":{\"id\":\"$ID\"}," +
            "\"request_id\":\"$ID\",\"valid_versions\":[\"${XipSign.API_VERSION}\"]}}"
        assertEquals(emptyList<String>(), document.readAnswer(getEnvelope, 404, whole))
        val answer = AtomicReference<StandIn.Answer>()
        val differ = mutableListOf<String>()

        StandIn { answer.get() }.use { standIn ->
            val client = XipSign(KEY, standIn.origin)
            for ((said, changed) in changes(document.parsed(whole)!!, "refusal")) {
                val sent = changed.toString()
                answer.set(StandIn.Answer(404, sent))

                val taken = document.readAnswer(getEnvelope, 404, sent).isEmpty()
                val thrown = assertThrows<ClientException>(said) { runBlocking { client.getEnvelope(ID) } }
                val read = XipSign.refusal(thrown) != null
                if (taken != read) {
                    differ.add("$said: the document ${verdict(taken)} it, and the SDK ${verdict(read)} it")
                }
            }
        }
        assertEquals(emptyList<String>(), differ)
    }

    @Test
    fun eachEventTheDocumentTakesIsTakenAndEachItRefusesIsNot() {
        val document = Contract.load()
        val differ = mutableListOf<String>()

        // The SDK refuses no event for what its data holds as recipient_id, so a change there is
        // held by WebhooksTest instead.
        for ((name, example) in document.webhookExamples) {
            val held = changes(document.parsed(example)!!, name)
                .filterNot { (said, _) -> said.startsWith("$name.data.recipient_id") || isFormAlone(said) }
            for ((said, changed) in held) {
                val sent = changed.toString().toByteArray(Charsets.UTF_8)
                val now = Instant.now()

                val taken = document.check(document.webhooks.getValue(name), changed, name).isEmpty()
                val read = try {
                    Webhooks.verifyAt(now, sent, signedAt(now, sent), Defaults.WEBHOOK_TOLERANCE, arrayOf(WEBHOOK_SECRET))
                    true
                } catch (refused: WebhookVerificationException) {
                    assertEquals(Reason.BODY_INVALID, refused.reason, said)
                    false
                }
                if (taken != read) {
                    differ.add("$said: the document ${verdict(taken)} it, and the SDK ${verdict(read)} it")
                }
            }
        }
        assertEquals(emptyList<String>(), differ)
    }

    private fun verdict(taken: Boolean): String = if (taken) "takes" else "refuses"

    // A string put where the examples hold null as an address or an id, which the document refuses
    // by its form alone and the SDK reads.
    private fun isFormAlone(said: String): Boolean =
        said.endsWith(".host_email as \"1\"") || said.endsWith(".handed_off_to as \"1\"")

    // What a value is in JSON: null, a string, a number, a boolean, an object or an array.
    private fun kindOf(value: JsonElement): String = when (value) {
        is JsonNull -> "null"
        is JsonObject -> "object"
        is JsonArray -> "array"
        is JsonPrimitive -> when {
            value.isString -> "string"
            value.content == "true" || value.content == "false" -> "boolean"
            else -> "number"
        }
    }

    // Each value one change from value, with where the change is and what it is: a member left out,
    // or a value of another kind of JSON in the place of one, the whole value's among them, at every
    // depth.
    private fun changes(value: JsonElement, at: String): List<Pair<String, JsonElement>> {
        val found = OTHERS.filter { kindOf(it) != kindOf(value) }.map { "$at as $it" to it }.toMutableList()
        when (value) {
            is JsonObject -> for ((name, member) in value) {
                found.add("$at.$name left out" to JsonObject(value - name))
                for ((said, changed) in changes(member, "$at.$name")) {
                    found.add(said to JsonObject(value + (name to changed)))
                }
            }
            is JsonArray -> value.forEachIndexed { index, item ->
                for ((said, changed) in changes(item, "$at[$index]")) {
                    found.add(said to JsonArray(value.toMutableList().also { it[index] = changed }))
                }
            }
            else -> {}
        }
        return found
    }

    // The reader is held to failing too: each thing the document refuses in a request or an answer
    // is refused, by name, so that a spec reading the SDK's requests as fitting can fail.

    @Test
    fun theReaderRefusesWhatARequestGetsWrong() {
        val headers = Headers().apply { add("Xip-Version", "2025-01-01") }

        val read = Contract.load().readRequest(
            StandIn.Asked("GET", "/envelopes", "limit=101&sort=name", headers, ""),
            XipSign.API_VERSION,
        )

        assertEquals("listEnvelopes", read.id)
        assertEquals(
            listOf(
                "Authorization is not one bearer key",
                "Xip-Version is not ${XipSign.API_VERSION}",
                "query limit is past its maximum of 100",
                "header Xip-Version is \"2025-01-01\", none of [\"2026-09-26\"]",
                "query sort is no parameter of listEnvelopes",
            ),
            read.refused,
        )
    }

    @Test
    fun theReaderRefusesWhatAnAnswerGetsWrong() {
        val document = Contract.load()
        val getEnvelope = document.offered().first { it.id == "getEnvelope" }

        val refused = document.readAnswer(getEnvelope, 200, "{\"id\":\"$ID\",\"x\":1}")

        assertTrue("answer.title is missing" in refused, refused.joinToString("; "))
        assertTrue("answer.x is no member it takes" in refused, refused.joinToString("; "))
    }

    @Test
    fun theReaderRefusesASchemaKeywordItDoesNotRead() {
        val document = Contract.load()

        assertEquals(
            listOf("value: the contract reads no multipleOf, which its schema gives"),
            document.check(document.parsed("{\"multipleOf\":2}")!!, JsonPrimitive(4), "value"),
        )
    }

    private companion object {
        // A value of each kind of JSON, to put in the place of one of another kind.
        val OTHERS: List<JsonElement> = listOf(
            JsonNull,
            JsonPrimitive("1"),
            JsonPrimitive(1),
            JsonPrimitive(true),
            JsonObject(emptyMap()),
            JsonArray(emptyList()),
        )
    }
}
