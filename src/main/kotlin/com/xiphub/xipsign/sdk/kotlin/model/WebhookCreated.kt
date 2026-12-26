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

data class WebhookCreated (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "url")
    val url: kotlin.String,

    @SerialName(value = "events")
    val events: kotlin.collections.List<kotlin.String>,

    @Contextual @SerialName(value = "created_at")
    val createdAt: java.time.OffsetDateTime,

    @SerialName(value = "secret")
    val secret: kotlin.String?

) {
    // What is its own credential prints as *.
    override fun toString(): kotlin.String =
        "WebhookCreated(id=${id}, url=${url}, events=${events}, createdAt=${createdAt}, secret=*)"



}

