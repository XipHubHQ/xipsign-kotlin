@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeDocumentsInner
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeRecipientsInner
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeSealFailure
import com.xiphub.xipsign.sdk.kotlin.model.EnvelopeSealedCopy

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class Envelope (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "title")
    val title: kotlin.String,

    @SerialName(value = "status")
    val status: kotlin.String,

    @SerialName(value = "seal_failure")
    val sealFailure: EnvelopeSealFailure?,

    @SerialName(value = "sealed_copy")
    val sealedCopy: EnvelopeSealedCopy?,

    @SerialName(value = "routing")
    val routing: kotlin.String,

    @Contextual @SerialName(value = "created_at")
    val createdAt: java.time.OffsetDateTime,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime,

    @SerialName(value = "documents")
    val documents: kotlin.collections.List<EnvelopeDocumentsInner>,

    @SerialName(value = "recipients")
    val recipients: kotlin.collections.List<EnvelopeRecipientsInner>

) {


}

