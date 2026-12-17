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

data class CreateSigningSession (

    @SerialName(value = "recipient_id")
    val recipientId: kotlin.String,

    @SerialName(value = "origin")
    val origin: kotlin.String

) {


}

