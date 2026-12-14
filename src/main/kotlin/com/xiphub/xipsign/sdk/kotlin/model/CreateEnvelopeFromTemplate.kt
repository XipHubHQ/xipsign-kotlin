@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplateRecipientsInner

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class CreateEnvelopeFromTemplate (

    @SerialName(value = "title")
    val title: kotlin.String,

    @SerialName(value = "recipients")
    val recipients: kotlin.collections.List<CreateEnvelopeFromTemplateRecipientsInner>,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime

) {


}

