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

data class SigningRequestFieldsInnerAttached (

    @SerialName(value = "sha256")
    val sha256: kotlin.String,

    @SerialName(value = "name")
    val name: kotlin.String,

    @SerialName(value = "pages")
    val pages: kotlin.Long

) {


}

