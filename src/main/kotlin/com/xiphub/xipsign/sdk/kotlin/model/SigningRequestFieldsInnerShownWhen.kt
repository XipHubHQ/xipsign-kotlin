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

data class SigningRequestFieldsInnerShownWhen (

    @SerialName(value = "field_id")
    val fieldId: kotlin.String,

    @SerialName(value = "checked")
    val checked: kotlin.Boolean

) {


}

