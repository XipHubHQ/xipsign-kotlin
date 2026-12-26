package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.api.XipSignApi
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientError
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientException
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ServerError
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ServerException
import com.xiphub.xipsign.sdk.kotlin.model.ApiError
import com.xiphub.xipsign.sdk.kotlin.model.WebhookEvent
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.time.Instant
import javax.net.SocketFactory
import kotlin.time.Duration
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink

/**
 * Calls XipSign's API. The client takes one credential, your API key or the access token of an app
 * a person connected to their organization, which the calls for connected apps take. Each request
 * to the API carries it as Authorization, and Xip-Version with the version of the document. A call
 * that makes something takes the caller's Idempotency-Key; the client makes up none. Unless it is
 * given another time, a call may take 120 seconds, from its start to its answer read whole.
 *
 * ```
 * val xipsign = XipSign(System.getenv("XIPSIGN_KEY"))
 * val envelope = xipsign.getEnvelope(envelopeId)
 * ```
 */
object XipSign {

    /** The version of XipSign's API this SDK was made for. */
    const val API_VERSION: String = ApiVersion.API_VERSION

    // A loopback address written out, so that no name is looked up.
    private val LOOPBACK = Regex("""127(\.[0-9]{1,3}){3}""")

    /**
     * Makes a client.
     *
     * @param apiKey your API key, or a connected app's access token
     * @param baseUrl where the API answers: https://api.xipsign.com unless you name another. Your
     *   key or token is sent to that address alone, over https, or over http on this machine.
     * @param timeout how long a call may take, from its start to its answer read whole: 120 seconds
     *   unless you say, and no limit at zero. OkHttp refuses one below zero, under a millisecond or
     *   past Int.MAX_VALUE milliseconds.
     * @param httpClient your own OkHttp client; the SDK sends with a copy that follows no redirect,
     *   and that, over http on this machine, connects straight, through no proxy, with a connection
     *   pool of its own, and looks names up as the system does
     * @return the client, whose methods are the API's
     * @throws IllegalArgumentException when no key a request can carry is given, or the base URL
     *   is neither https nor http on this machine
     */
    operator fun invoke(
        apiKey: String?,
        baseUrl: String = ApiVersion.ORIGIN,
        timeout: Duration = Defaults.TIMEOUT,
        httpClient: OkHttpClient = OkHttpClient(),
    ): XipSignApi {
        val sign = bearing(apiKey)
        val origin = address(baseUrl)
        // The call's timeout ends the whole call, its answer read or not, where a read's timeout
        // starts again with each read, so a server that keeps sending would hold a call past it.
        // Connecting, reading and writing are each given the same time, so that none of the client's
        // own, OkHttp's 10 seconds unless it is set, ends a call sooner, and at zero none has a limit.
        val client = httpClient.newBuilder()
            .addInterceptor(signing(origin, sign))
            .followRedirects(false)
            .followSslRedirects(false)
            .callTimeout(timeout)
            .connectTimeout(timeout)
            .readTimeout(timeout)
            .writeTimeout(timeout)
        // Over http, which only this machine takes, the key goes in the clear, so no proxy may carry
        // it: not the caller's, and not one the process picks. Given no proxy, OkHttp asks the default
        // ProxySelector, which any code in the process can set; and a socket the default SocketFactory
        // makes asks that selector again as it connects, for a SOCKS proxy. Nor may the caller's own
        // Dns say where localhost is, since it could name an address that isn't this machine's: the
        // system's lookup finds it. Nor may a connection the caller's client holds open carry it,
        // since that client's own factory made its socket, and OkHttp takes a pooled connection to
        // the same address without asking which factory made it: the copy keeps a pool of its own.
        // Set last, these hold whatever the caller's client says; and since OkHttp lets an
        // interceptor change each for the rest of a call, one of the SDK's, after the caller's, sets
        // them back. https keeps its proxy, which carries only the tunnel, its Dns and its pool.
        if (!origin.isHttps) {
            val pool = ConnectionPool()
            client.proxy(Proxy.NO_PROXY).socketFactory(Direct).dns(Dns.SYSTEM).connectionPool(pool)
                .addInterceptor(straight(pool))
        }
        return XipSignApi(baseUrl.removeSuffix("/"), client.build())
    }

    /**
     * Reads what the API said when it refused a call: its code, message and details.
     *
     * @param error what a call threw
     * @return the refusal, or null where the error is not one
     */
    fun refusal(error: Throwable): ApiError? {
        val body = when (error) {
            is ClientException -> (error.response as? ClientError<*>)?.body
            is ServerException -> (error.response as? ServerError<*>)?.body
            else -> null
        } as? String ?: return null
        return readRefusal(body)
    }

    /**
     * Answers the event a webhook carries, once its signature is XipSign's under one of your
     * secrets and its webhook-timestamp is no further from now than the tolerance. Take each event
     * once: XipSign sends one that isn't taken again, with the same webhook-id.
     *
     * @param body the request's body as it came: a body read as JSON and written again isn't the
     *   one XipSign signed
     * @param headers the request's headers, their names in any case
     * @param secrets the webhook's signing secret, `whsec_` and the rest, or each of them while you
     *   hold two
     * @param tolerance how far the request's webhook-timestamp may be from now, either way, in
     *   whole seconds: five minutes unless you say, Standard Webhooks' own
     * @return the event the webhook carries
     * @throws WebhookVerificationException where the request isn't one XipSign signed with your
     *   secret, or its time is too far from now
     */
    @Throws(WebhookVerificationException::class)
    fun verifyWebhook(
        body: ByteArray?,
        headers: Map<String, List<String>>?,
        vararg secrets: String?,
        tolerance: Duration = Defaults.WEBHOOK_TOLERANCE,
    ): WebhookEvent = Webhooks.verifyAt(Instant.now(), body, headers, tolerance, secrets)

    // The one place the API key or access token is kept: inside the function that puts it on a
    // request. No field is declared for it. A key is printable ASCII with no space, whole: OkHttp's
    // own refusal of a header would quote the value, the key with it.
    private fun bearing(apiKey: String?): (Request.Builder) -> Unit {
        require(!apiKey.isNullOrEmpty() && apiKey.all { it in '!'..'~' }) { Messages.API_KEY_MISSING }
        return { request -> request.header("Authorization", "Bearer $apiKey") }
    }

    // Where a client calls: https, or http on this machine, by its name or a loopback address.
    private fun address(baseUrl: String): HttpUrl {
        val url = baseUrl.toHttpUrlOrNull()
        val local = url != null &&
            (url.host == "localhost" || url.host == "::1" || LOOPBACK.matches(url.host))
        require(url != null && (url.isHttps || local)) { Messages.NOT_HTTPS }
        return url
    }

    // What each request gets as it leaves: the SDK's name and the version, and the key only where it
    // goes to the API. The answer is given back with the request as it was asked for, and without
    // what OkHttp keeps of the request it sent, so nothing that holds the answer holds the key.
    internal fun signing(origin: HttpUrl, sign: (Request.Builder) -> Unit): Interceptor =
        Interceptor { chain ->
            val asked = chain.request()
            val leaving = asked.newBuilder()
                .header("User-Agent", "xipsign-kotlin/${ApiVersion.SDK_VERSION}")
                .header("Xip-Version", API_VERSION)
            asked.body?.let { leaving.method(asked.method, sentOnce(it)) }
            val to = asked.url
            if (to.scheme == origin.scheme && to.host == origin.host && to.port == origin.port) {
                sign(leaving)
            }
            chain.proceed(leaving.build())
                .newBuilder()
                .request(asked)
                .networkResponse(null)
                .cacheResponse(null)
                .priorResponse(null)
                .build()
        }

    // How a call over http goes, set again on it after the caller's interceptors, each of which
    // OkHttp lets change a call's proxy, socket factory, Dns and connection pool for the rest of
    // it. A call given a proxy asks no ProxySelector.
    private fun straight(pool: ConnectionPool): Interceptor =
        Interceptor { chain ->
            chain.withProxy(Proxy.NO_PROXY)
                .withSocketFactory(Direct)
                .withDns(Dns.SYSTEM)
                .withConnectionPool(pool)
                .proceed(chain.request())
        }

    // Sockets that connect straight to where they are sent: a socket made with Proxy.NO_PROXY asks no
    // ProxySelector. OkHttp makes each of its own by createSocket() and connects it; the factory's
    // other ways make a socket the same way, connected.
    internal object Direct : SocketFactory() {
        override fun createSocket(): Socket = Socket(Proxy.NO_PROXY)

        override fun createSocket(host: String?, port: Int): Socket =
            connected(InetSocketAddress(host, port), null)

        override fun createSocket(host: String?, port: Int, localHost: InetAddress?, localPort: Int): Socket =
            connected(InetSocketAddress(host, port), InetSocketAddress(localHost, localPort))

        override fun createSocket(host: InetAddress?, port: Int): Socket =
            connected(InetSocketAddress(host, port), null)

        override fun createSocket(
            address: InetAddress?,
            port: Int,
            localAddress: InetAddress?,
            localPort: Int,
        ): Socket = connected(InetSocketAddress(address, port), InetSocketAddress(localAddress, localPort))

        private fun connected(to: InetSocketAddress, from: InetSocketAddress?): Socket {
            val socket = createSocket()
            try {
                from?.let(socket::bind)
                socket.connect(to)
            } catch (failed: IOException) {
                socket.close()
                throw failed
            }
            return socket
        }
    }

    // OkHttp sends a request again by itself when a connection fails, unless its body can be sent
    // once alone. A call that was sent is left for the caller to send again.
    private fun sentOnce(body: RequestBody): RequestBody =
        object : RequestBody() {
            override fun contentType() = body.contentType()

            override fun contentLength() = body.contentLength()

            override fun writeTo(sink: BufferedSink) = body.writeTo(sink)

            override fun isOneShot() = true
        }
}
