@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestPageDataInner

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class SigningRequestPage (

    @SerialName(value = "data")
    val `data`: kotlin.collections.List<SigningRequestPageDataInner>,

    @SerialName(value = "has_more")
    val hasMore: kotlin.Boolean,

    @SerialName(value = "next_cursor")
    val nextCursor: kotlin.String?,

    @SerialName(value = "previous_cursor")
    val previousCursor: kotlin.String?

) {


}

