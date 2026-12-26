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

/**
 * @param url A webhook takes an https address on port 443 whose host resolves only to public addresses.
 */
@Serializable

data class CreateWebhook (

    /* A webhook takes an https address on port 443 whose host resolves only to public addresses. */
    @SerialName(value = "url")
    val url: kotlin.String,

    @SerialName(value = "events")
    val events: kotlin.collections.List<kotlin.String>

) {


}

