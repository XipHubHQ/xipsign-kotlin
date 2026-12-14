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

data class ApiErrorObject (

    @SerialName(value = "code")
    val code: kotlin.String,

    @SerialName(value = "message")
    val message: kotlin.String,

    @SerialName(value = "request_id")
    val requestId: kotlin.String,

    @Contextual @SerialName(value = "details")
    val details: kotlinx.serialization.json.JsonElement? = null,

    @SerialName(value = "valid_versions")
    val validVersions: kotlin.collections.List<kotlin.String>? = null

) {


}

