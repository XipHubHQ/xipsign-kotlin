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

data class SigningRequestDocumentsInnerLink (

    @Contextual @SerialName(value = "url")
    val url: java.net.URI,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime

) {
    // What is its own credential prints as *.
    override fun toString(): kotlin.String =
        "SigningRequestDocumentsInnerLink(url=*, expiresAt=${expiresAt})"



}

