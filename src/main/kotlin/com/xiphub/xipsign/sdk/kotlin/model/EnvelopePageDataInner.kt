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

data class EnvelopePageDataInner (

    @SerialName(value = "id")
    val id: kotlin.String,

    @SerialName(value = "title")
    val title: kotlin.String,

    @SerialName(value = "status")
    val status: kotlin.String,

    @SerialName(value = "recipients")
    val recipients: kotlin.collections.List<kotlin.String>,

    @SerialName(value = "waiting_on")
    val waitingOn: kotlin.collections.List<kotlin.String>,

    @SerialName(value = "declined_by")
    val declinedBy: kotlin.String?,

    @Contextual @SerialName(value = "updated_at")
    val updatedAt: java.time.OffsetDateTime,

    @SerialName(value = "state")
    val state: kotlin.String

) {


}

