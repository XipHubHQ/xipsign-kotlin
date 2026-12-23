@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.Envelope

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

/**
 * @param recipientId The recipient whose turn the event tells of: recipient.signed, recipient.approved and recipient.handed_off each carry one, in their data. It is kept here, beside data, when the event is written out.
 */
@Serializable

data class WebhookEvent (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "type")
    val type: kotlin.String,

    @SerialName(value = "api_version")
    val apiVersion: kotlin.String,

    @Contextual @SerialName(value = "created_at")
    val createdAt: java.time.OffsetDateTime,

    @SerialName(value = "data")
    val `data`: Envelope,

    /* The recipient whose turn the event tells of: recipient.signed, recipient.approved and recipient.handed_off each carry one, in their data. It is kept here, beside data, when the event is written out. */
    @SerialName(value = "recipient_id")
    val recipientId: kotlin.String? = null

) {


}

