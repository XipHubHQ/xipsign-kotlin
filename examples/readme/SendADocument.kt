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
