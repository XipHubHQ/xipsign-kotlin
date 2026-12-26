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

data class SignSigningRequestFieldsInner (

    @SerialName(value = "field")
    val `field`: kotlin.String,

    @SerialName(value = "text")
    val text: kotlin.String? = null,

    @SerialName(value = "checked")
    val checked: kotlin.Boolean? = null

) {


}

