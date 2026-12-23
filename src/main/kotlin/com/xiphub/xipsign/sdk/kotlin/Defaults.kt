package com.xiphub.xipsign.sdk.kotlin

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

// The SDK's defaults: the one place each is set, which the code and its specs read, and which a
// call may replace with a value of its own.
internal object Defaults {
    // How long a call waits for its answer, unless the client is given its own.
    val TIMEOUT: Duration = 120.seconds

    // How far a webhook's webhook-timestamp may be from now, either way, for verifyWebhook to take
    // it, unless it is given its own: Standard Webhooks' five minutes.
    val WEBHOOK_TOLERANCE: Duration = 5.minutes

    // Where a key is made: the developer console's Keys, which the message for a missing key names.
    const val API_KEYS_URL = "https://developer.xipsign.com/console/keys"
}
