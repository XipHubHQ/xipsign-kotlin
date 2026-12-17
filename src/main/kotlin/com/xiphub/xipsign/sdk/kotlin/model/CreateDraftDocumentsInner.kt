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

data class CreateDraftDocumentsInner (

    @SerialName(value = "name")
    val name: kotlin.String,

    @SerialName(value = "url")
    val url: kotlin.String,

    @SerialName(value = "sha256")
    val sha256: kotlin.String,

    @SerialName(value = "origin")
    val origin: kotlin.String

) {


}

