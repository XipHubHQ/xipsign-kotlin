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

data class CreateEnvelopeFieldsInnerShownWhen (

    @SerialName(value = "field")
    val `field`: kotlin.Long,

    @SerialName(value = "checked")
    val checked: kotlin.Boolean

) {


}

