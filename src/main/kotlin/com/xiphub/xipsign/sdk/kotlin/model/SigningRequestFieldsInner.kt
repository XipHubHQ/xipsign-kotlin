@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFieldsInnerAttached
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFieldsInnerShownWhen

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class SigningRequestFieldsInner (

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

    @SerialName(value = "text")
    val text: kotlin.String?,

    @SerialName(value = "checked")
    val checked: kotlin.Boolean?,

    @SerialName(value = "shown_when")
    val shownWhen: SigningRequestFieldsInnerShownWhen?,

    @SerialName(value = "label")
    val label: kotlin.String?,

    @SerialName(value = "attached")
    val attached: SigningRequestFieldsInnerAttached?,

    @SerialName(value = "max_bytes")
    val maxBytes: kotlin.Long?

) {


}

