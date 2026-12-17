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

data class SealedCopyDownload (

    @SerialName(value = "size_bytes")
    val sizeBytes: kotlin.Long,

    @SerialName(value = "sha256")
    val sha256: kotlin.String,

    @Contextual @SerialName(value = "sealed_at")
    val sealedAt: java.time.OffsetDateTime,

    @Contextual @SerialName(value = "url")
    val url: java.net.URI,

    @Contextual @SerialName(value = "expires_at")
    val expiresAt: java.time.OffsetDateTime

) {
    // The address is its own credential: it prints as *.
    override fun toString(): kotlin.String =
        "SealedCopyDownload(sizeBytes=${sizeBytes}, sha256=${sha256}, sealedAt=${sealedAt}, url=*, expiresAt=${expiresAt})"



}

