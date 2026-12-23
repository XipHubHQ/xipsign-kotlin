@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFieldsInnerShownWhen

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class CreateEnvelopeFieldsInner (

    @SerialName(value = "kind")
    val kind: kotlin.String,

    @SerialName(value = "recipient")
    val recipient: kotlin.Long,

    @SerialName(value = "document")
    val document: kotlin.Long,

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

    @SerialName(value = "shown_when")
    val shownWhen: CreateEnvelopeFieldsInnerShownWhen? = null,

    @Contextual @SerialName(value = "value")
    val `value`: kotlinx.serialization.json.JsonElement? = null,

    @SerialName(value = "label")
    val label: kotlin.String? = null

) {


}

