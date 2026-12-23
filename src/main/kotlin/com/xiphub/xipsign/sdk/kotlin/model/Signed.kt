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

data class Signed (

    @SerialName(value = "recipient_status")
    val recipientStatus: kotlin.String,

    @SerialName(value = "envelope_status")
    val envelopeStatus: kotlin.String,

    @Contextual @SerialName(value = "signed_at")
    val signedAt: java.time.OffsetDateTime

) {


}

