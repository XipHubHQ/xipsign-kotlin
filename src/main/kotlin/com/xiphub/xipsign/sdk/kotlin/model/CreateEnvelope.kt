@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeDocumentsInner
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFieldsInner
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeRecipientsInner

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class CreateEnvelope (

    @SerialName(value = "title")
    val title: kotlin.String,

    @SerialName(value = "documents")
    val documents: kotlin.collections.List<CreateEnvelopeDocumentsInner>,

    @SerialName(value = "recipients")
    val recipients: kotlin.collections.List<CreateEnvelopeRecipientsInner>,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime,

    @SerialName(value = "routing")
    val routing: kotlin.String? = "in_order",

    @SerialName(value = "fields")
    val fields: kotlin.collections.List<CreateEnvelopeFieldsInner>? = null

) {


}

