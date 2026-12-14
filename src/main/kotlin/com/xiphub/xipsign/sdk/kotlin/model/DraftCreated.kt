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

data class DraftCreated (

    @SerialName(value = "id")
    val id: kotlin.String,

    @Contextual @SerialName(value = "prepare_url")
    val prepareUrl: java.net.URI?,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime

) {
    // The address is its own credential: it prints as *.
    override fun toString(): kotlin.String =
        "DraftCreated(id=${id}, prepareUrl=*, expiresAt=${expiresAt})"



}

