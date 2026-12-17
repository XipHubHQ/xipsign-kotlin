@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model


import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class SigningSession (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "envelope_id")
    val envelopeId: kotlin.String,

    @SerialName(value = "recipient_id")
    val recipientId: kotlin.String,

    @SerialName(value = "origin")
    val origin: kotlin.String,

    @Contextual @SerialName(value = "embed_url")
    val embedUrl: java.net.URI?,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime

) {
    // The address is its own credential: it prints as *.
    override fun toString(): kotlin.String =
        "SigningSession(id=${id}, envelopeId=${envelopeId}, recipientId=${recipientId}, origin=${origin}, embedUrl=*, expiresAt=${expiresAt})"



}

