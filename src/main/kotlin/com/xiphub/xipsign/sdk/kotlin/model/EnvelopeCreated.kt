@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeCreatedDocumentsInner
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeCreatedRecipientsInner

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class EnvelopeCreated (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "status")
    val status: kotlin.String,

    @SerialName(value = "routing")
    val routing: kotlin.String,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime,

    @SerialName(value = "documents")
    val documents: kotlin.collections.List<EnvelopeCreatedDocumentsInner>,

    @SerialName(value = "recipients")
    val recipients: kotlin.collections.List<EnvelopeCreatedRecipientsInner>

) {


}

