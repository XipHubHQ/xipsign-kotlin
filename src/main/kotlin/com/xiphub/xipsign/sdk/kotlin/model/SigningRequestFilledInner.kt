@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFilledInnerValue

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class SigningRequestFilledInner (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "kind")
    val kind: kotlin.String,

    @SerialName(value = "document_id")
    val documentId: kotlin.String,

    @SerialName(value = "page")
    val page: kotlin.Long,

    @SerialName(value = "x")
    val x: kotlin.Long,

    @SerialName(value = "y")
    val y: kotlin.Long,

    @SerialName(value = "width")
    val width: kotlin.Long,

    @SerialName(value = "height")
    val height: kotlin.Long,

    @SerialName(value = "value")
    val `value`: SigningRequestFilledInnerValue

) {


}

