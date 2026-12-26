@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.SignSigningRequestFieldsInner

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class SignSigningRequest (

    @SerialName(value = "fields")
    val fields: kotlin.collections.List<SignSigningRequestFieldsInner>? = null,

    @SerialName(value = "time_zone")
    val timeZone: kotlin.String? = null,

    @SerialName(value = "instruction")
    val instruction: kotlin.String? = null,

    @SerialName(value = "reference")
    val reference: kotlin.String? = null

) {


}

