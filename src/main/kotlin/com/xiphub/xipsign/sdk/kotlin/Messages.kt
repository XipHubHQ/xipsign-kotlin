package com.xiphub.xipsign.sdk.kotlin

// The SDK's own messages, each what happened and what to do. Their text never holds a key, a
// secret, a signature or any of an answer. A call's own, where its id would name another path, is
// scripts/generate.sh's, which writes it into the calls.
internal object Messages {
    // The client's, where it is given no key or token a request can carry.
    const val API_KEY_MISSING =
        "XipSign needs your API key or access token: XipSign(apiKey). " +
            "Make an API key at ${Defaults.API_KEYS_URL}."

    // The client's, where its base URL is neither https nor http on this machine: the key would go
    // in the clear.
    const val NOT_HTTPS = "baseUrl needs an https address."

    // UnreadableAnswer's, where an answer isn't one the SDK reads: it quotes nothing of it.
    const val UNREADABLE = "The answer couldn't be read."

    // WebhookVerificationException's, where a request isn't one XipSign signed with your secret.
    const val WEBHOOK_UNVERIFIED = "XipSign couldn't verify this webhook. Don't act on it."
}
