@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestDocumentsInner
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestEnvelope
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFieldsInner
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestFilledInner
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestRecipient
import com.xiphub.xipsign.sdk.kotlin.model.SigningRequestSender

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class SigningRequest (

    @SerialName(value = "envelope")
    val envelope: SigningRequestEnvelope,

    @SerialName(value = "sender")
    val sender: SigningRequestSender,

    @SerialName(value = "recipient")
    val recipient: SigningRequestRecipient,

    @SerialName(value = "fields")
    val fields: kotlin.collections.List<SigningRequestFieldsInner>,

    @SerialName(value = "documents")
    val documents: kotlin.collections.List<SigningRequestDocumentsInner>,

    @SerialName(value = "filled")
    val filled: kotlin.collections.List<SigningRequestFilledInner>

) {


}

