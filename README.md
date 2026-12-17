# xipsign-kotlin

XipSign's API for Kotlin, generated from its OpenAPI document, and a check that each webhook came
from XipSign.

## Send a document

Make a key in the [developer console](https://developer.xipsign.com/console/keys), then:

```kotlin
import com.xiphub.xipsign.sdk.kotlin.XipSign
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelope
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeDocumentsInner
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeRecipientsInner
import java.io.File
import java.time.OffsetDateTime
import java.util.Base64
import java.util.UUID

suspend fun main() {
    val xipsign = XipSign(System.getenv("XIPSIGN_KEY"))
    val pdf = File("Closing agreement.pdf").readBytes()

    val envelope = xipsign.createEnvelope(
        UUID.randomUUID().toString(),
        CreateEnvelope(
            title = "Closing agreement, 12 Alder Court",
            documents = listOf(
                CreateEnvelopeDocumentsInner(
                    name = "Closing agreement.pdf",
                    contentType = "application/pdf",
                    contentBase64 = Base64.getEncoder().encodeToString(pdf),
                ),
            ),
            recipients = listOf(
                CreateEnvelopeRecipientsInner(
                    name = "Jordan Reyes",
                    email = "jordan.reyes@example.com",
                    role = "signer",
                ),
            ),
            expiresAt = OffsetDateTime.now().plusDays(30),
        ),
    )
    println(envelope.id)
}
```

Each method is an operation of the API, named by its operation id. Where the API refuses a call,
the method throws a `ClientException` or a `ServerException` that `XipSign.refusal` reads.

## Verify a webhook

```kotlin
import com.xiphub.xipsign.sdk.kotlin.XipSign
import com.xiphub.xipsign.sdk.kotlin.model.WebhookEvent

fun received(body: ByteArray, headers: Map<String, List<String>>): WebhookEvent =
    XipSign.verifyWebhook(body, headers, System.getenv("XIPSIGN_WEBHOOK_SECRET"))
```

It answers the event, or throws a `WebhookVerificationException` whose `reason` says why.
