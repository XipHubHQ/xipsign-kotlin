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
    val `data`: Envelope

) {


}

