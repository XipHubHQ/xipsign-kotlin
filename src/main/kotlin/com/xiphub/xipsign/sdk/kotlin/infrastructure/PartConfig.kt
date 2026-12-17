package com.xiphub.xipsign.sdk.kotlin.infrastructure

/**
 * Defines a config object for a given part of a multi-part request.
 */
data class PartConfig<T>(
    val headers: MutableMap<String, String> = mutableMapOf(),
    val body: T? = null
)
