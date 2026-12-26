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

data class EnvelopeRecipientsInner (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "order")
    val order: kotlin.Long,

    @SerialName(value = "name")
    val name: kotlin.String,

    @SerialName(value = "email")
    val email: kotlin.String,

    @SerialName(value = "role")
    val role: kotlin.String,

    @SerialName(value = "host_email")
    val hostEmail: kotlin.String?,

    @SerialName(value = "status")
    val status: kotlin.String,

    @Contextual @SerialName(value = "signed_at")
    val signedAt: java.time.OffsetDateTime?,

    @Contextual @SerialName(value = "approved_at")
    val approvedAt: java.time.OffsetDateTime?,

    @Contextual @SerialName(value = "declined_at")
    val declinedAt: java.time.OffsetDateTime?,

    @SerialName(value = "decline_reason")
    val declineReason: kotlin.String?,

    @Contextual @SerialName(value = "handed_off_at")
    val handedOffAt: java.time.OffsetDateTime?,

    @SerialName(value = "handed_off_to")
    val handedOffTo: kotlin.String?

) {


}

