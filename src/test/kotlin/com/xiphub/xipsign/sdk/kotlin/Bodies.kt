package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.infrastructure.Serializer
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlinx.serialization.decodeFromString

/**
 * What the specs send and answer: a key and a webhook's secret made up for them, and answers as the
 * API's document gives them, in its examples' names.
 */
internal object Bodies {
    const val ID = "01JF8Q4ZK3M7T2V9W5X1YH0RAB"
    const val AT = "2026-12-10T21:12:16.000Z"
    val HASH = "0".repeat(64)

    // A key in the API's form, made up: no request that carries it reaches the API.
    val KEY = "xipsign_key_test_" + "a".repeat(32)

    // A connected app's access token, made up.
    val TOKEN = "stand-in-" + "t".repeat(40)

    // The key of a webhook's signing secret, made up, and the secret that carries it.
    private val WEBHOOK_KEY = "k".repeat(32).toByteArray(Charsets.US_ASCII)
    val WEBHOOK_SECRET = "whsec_" + Base64.getEncoder().encodeToString(WEBHOOK_KEY)

    // An envelope waiting on its signer, as the API answers one: no seal tried or made, and the
    // signer's host, signature, approval, decline, reason and hand-off all null.
    val WAITING =
        "{\"id\":\"$ID\",\"title\":\"Closing agreement, 12 Alder Court\",\"status\":\"sent\"," +
            "\"seal_failure\":null,\"sealed_copy\":null,\"routing\":\"in_order\"," +
            "\"created_at\":\"$AT\",\"expires_at\":\"$AT\"," +
            "\"documents\":[{\"id\":\"$ID\",\"name\":\"Closing agreement.pdf\"," +
            "\"content_type\":\"application/pdf\",\"size_bytes\":214310,\"sha256\":\"$HASH\"}]," +
            "\"recipients\":[{\"id\":\"$ID\",\"order\":1,\"name\":\"Jordan Reyes\"," +
            "\"email\":\"jordan.reyes@example.com\",\"role\":\"signer\",\"status\":\"opened\"," +
            "\"host_email\":null,\"signed_at\":null,\"approved_at\":null,\"declined_at\":null," +
            "\"decline_reason\":null,\"handed_off_at\":null,\"handed_off_to\":null}]}"

    // A page of the list with that envelope alone, and no page before or after it.
    val PAGE =
        "{\"data\":[{\"id\":\"$ID\",\"title\":\"Closing agreement, 12 Alder Court\"," +
            "\"status\":\"sent\",\"recipients\":[\"Jordan Reyes\"],\"waiting_on\":[\"Jordan Reyes\"]," +
            "\"declined_by\":null,\"updated_at\":\"$AT\",\"state\":\"waiting\"}]," +
            "\"has_more\":false,\"next_cursor\":null,\"previous_cursor\":null}"

    // The answer to an envelope made.
    val CREATED =
        "{\"id\":\"$ID\",\"status\":\"sent\",\"routing\":\"in_order\",\"expires_at\":\"$AT\"," +
            "\"documents\":[],\"recipients\":[]}"

    // The API's refusal of a call with no key it takes.
    val REFUSAL = "{\"error\":{\"code\":\"unauthorized\",\"message\":\"stand-in\",\"request_id\":\"$ID\"}}"

    /** A request's headers for body, signed under WEBHOOK_SECRET as XipSign signs one, at the instant given. */
    fun signedAt(at: Instant, body: ByteArray): Map<String, List<String>> {
        val id = "msg_stand-in"
        val timestamp = at.epochSecond.toString()
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(WEBHOOK_KEY, "HmacSHA256"))
        mac.update("$id.$timestamp.".toByteArray(Charsets.UTF_8))
        mac.update(body)
        val signature = "v1," + Base64.getEncoder().encodeToString(mac.doFinal())
        return mapOf(
            "webhook-id" to listOf(id),
            "webhook-timestamp" to listOf(timestamp),
            "webhook-signature" to listOf(signature),
        )
    }

    /** The body the document gives as an operation's example, as the call takes it. */
    inline fun <reified T> exampleOf(operationId: String): T =
        Serializer.kotlinxSerializationJson.decodeFromString<T>(
            Contract.load().offered().single { it.id == operationId }.requestExample,
        )
}
