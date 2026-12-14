@file:Suppress(
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport"
)

package com.xiphub.xipsign.sdk.kotlin.model

import com.xiphub.xipsign.sdk.kotlin.model.CreateDraftDocumentsInner

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Contextual

@Serializable

data class CreateDraft (

    @SerialName(value = "sender_email")
    val senderEmail: kotlin.String,

    @SerialName(value = "documents")
    val documents: kotlin.collections.List<CreateDraftDocumentsInner>

) {


}

