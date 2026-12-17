package com.xiphub.xipsign.sdk.kotlin

/**
 * What [XipSign.verifyWebhook] throws where it refuses a request: one message, with [reason] saying
 * why.
 */
class WebhookVerificationException internal constructor(
    /** Why the request wasn't taken. */
    val reason: Reason,
) : Exception(Messages.WEBHOOK_UNVERIFIED) {

    /** Why [XipSign.verifyWebhook] refused a request. */
    enum class Reason {
        /** No secret was given, or one isn't `whsec_` and the base64 of a key. */
        SECRET_INVALID,

        /** The tolerance given is less than 0. */
        TOLERANCE_INVALID,

        /** The request has no `webhook-id`, `webhook-timestamp` or `webhook-signature`. */
        HEADERS_MISSING,

        /** `webhook-timestamp` isn't a count of whole seconds. */
        TIMESTAMP_INVALID,

        /** `webhook-timestamp` is further from now than the tolerance. */
        TIMESTAMP_OUTSIDE_TOLERANCE,

        /** The body, signed, isn't an event. */
        BODY_INVALID,

        /** No v1 signature in `webhook-signature` is the request's under any secret given. */
        SIGNATURE_MISMATCH,
    }
}
