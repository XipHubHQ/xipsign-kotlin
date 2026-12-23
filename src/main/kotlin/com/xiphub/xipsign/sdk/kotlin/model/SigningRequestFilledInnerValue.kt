@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFilledInnerValueSigner

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable(with = com.xiphub.xipsign.sdk.kotlin.FilledValue::class)

data class SigningRequestFilledInnerValue (

    @SerialName(value = "kind")
    val kind: kotlin.String,

    @SerialName(value = "text")
    val text: kotlin.String? = null,

    @Contextual @SerialName(value = "day")
    val day: java.time.LocalDate? = null,

    @SerialName(value = "checked")
    val checked: kotlin.Boolean? = null,

    @SerialName(value = "name")
    val name: kotlin.String? = null,

    @SerialName(value = "mark_sha256")
    val markSha256: kotlin.String? = null,

    @SerialName(value = "signer")
    val signer: SigningRequestFilledInnerValueSigner? = null,

    /** The members its kind doesn't name, as they came: each member of a kind added since. */
    val otherMembers: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap())

) {


}

