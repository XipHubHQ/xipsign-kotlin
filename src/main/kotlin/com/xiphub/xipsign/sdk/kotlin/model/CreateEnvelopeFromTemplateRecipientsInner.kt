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

data class CreateEnvelopeFromTemplateRecipientsInner (

    @SerialName(value = "name")
    val name: kotlin.String,

    @SerialName(value = "email")
    val email: kotlin.String,

    @SerialName(value = "host_email")
    val hostEmail: kotlin.String? = null

) {


}

