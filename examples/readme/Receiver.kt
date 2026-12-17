import com.xiphub.xipsign.sdk.kotlin.XipSign
import com.xiphub.xipsign.sdk.kotlin.model.WebhookEvent

fun received(body: ByteArray, headers: Map<String, List<String>>): WebhookEvent =
    XipSign.verifyWebhook(body, headers, System.getenv("XIPSIGN_WEBHOOK_SECRET"))
