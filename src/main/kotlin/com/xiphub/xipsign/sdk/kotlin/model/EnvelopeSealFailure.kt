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

data class EnvelopeSealFailure (

    @SerialName(value = "code")
    val code: kotlin.String,

    @Contextual @SerialName(value = "failed_at")
    val failedAt: java.time.OffsetDateTime

) {


}

