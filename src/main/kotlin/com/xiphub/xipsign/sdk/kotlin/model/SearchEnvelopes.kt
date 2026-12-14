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

data class SearchEnvelopes (

    @SerialName(value = "q")
    val q: kotlin.String,

    @SerialName(value = "state")
    val state: kotlin.String? = null,

    @SerialName(value = "starting_after")
    val startingAfter: kotlin.String? = null,

    @SerialName(value = "ending_before")
    val endingBefore: kotlin.String? = null,

    @SerialName(value = "limit")
    val limit: kotlin.Int? = 20

) {


}

