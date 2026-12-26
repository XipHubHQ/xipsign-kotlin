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

data class EnvelopeCreatedRecipientsInner (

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
    val hostEmail: kotlin.String?

) {


}

