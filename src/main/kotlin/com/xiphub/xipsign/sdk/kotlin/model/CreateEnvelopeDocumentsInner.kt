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

data class CreateEnvelopeDocumentsInner (

    @SerialName(value = "name")
    val name: kotlin.String,

    @SerialName(value = "content_type")
    val contentType: kotlin.String,

    @SerialName(value = "content_base64")
    val contentBase64: kotlin.String

) {


}

