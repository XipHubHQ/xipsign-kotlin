package com.xiphub.xipsign.sdk.kotlin

import com.xiphub.xipsign.sdk.kotlin.Bodies.ID
import com.xiphub.xipsign.sdk.kotlin.Bodies.KEY
import com.xiphub.xipsign.sdk.kotlin.Bodies.REFUSAL
import com.xiphub.xipsign.sdk.kotlin.Bodies.WAITING
import com.xiphub.xipsign.sdk.kotlin.api.XipSignApi
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ApiResponse
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientError
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ClientException
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ServerError
import com.xiphub.xipsign.sdk.kotlin.infrastructure.ServerException
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelope
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplate
import com.xiphub.xipsign.sdk.kotlin.model.CreateEnvelopeFromTemplateRecipientsInner
import com.xiphub.xipsign.sdk.kotlin.model.CreateSigningSession
import com.xiphub.xipsign.sdk.kotlin.model.SignSigningRequest
import java.io.IOException
import java.io.InterruptedIOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.net.URLDecoder
import java.time.OffsetDateTime
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.runBlocking
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.fail

// A call of an operation that takes an id, with the id given.
private typealias IdCall = suspend (XipSignApi, String) -> Any?

/**
 * The client: it starts only with a key a header can carry, calls https addresses and this machine's
 * alone, sends the key only there and over http through no proxy, on connections of its own, to
 * where the system finds localhost, whatever the client given and its interceptors say, names itself
 * and the version it is made from, prints no key, follows no redirect, sends no call again by itself,
 * stops a call at its time, its answer still coming or not, and reads a refusal in the API's words.
 */
class XipSignTest {

    // An answer given on the client's own side, so that nothing leaves this machine.
    private fun ok(request: Request): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(WAITING.toResponseBody("application/json".toMediaType()))
            .build()

    // A client that answers each call itself, and shows what the call was about to send.
    private fun unsent(see: (Interceptor.Chain) -> Unit): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                see(chain)
                ok(chain.request())
            }
            .build()

    private fun call(name: String, made: IdCall): Pair<String, IdCall> = name to made

    private val callsWithAnId: Map<String, IdCall> =
        mapOf(
            call("getEnvelope") { client, id -> client.getEnvelope(id) },
            call("getSealedCopy") { client, id -> client.getSealedCopy(id) },
            call("voidEnvelope") { client, id -> client.voidEnvelope(id, "void-1") },
            call("createSigningSession") { client, id ->
                client.createSigningSession(id, "session-1", SESSION)
            },
            call("createEnvelopeFromTemplate") { client, id ->
                client.createEnvelopeFromTemplate(id, "template-1", TEMPLATED)
            },
            call("getSigningRequest") { client, id -> client.getSigningRequest(id) },
            call("signSigningRequest") { client, id ->
                client.signSigningRequest(id, "sign-1", SignSigningRequest())
            },
            call("deleteWebhook") { client, id -> client.deleteWebhook(id) },
        )

    @Test
    fun refusesToStartWithoutAKeyARequestCanCarryAndQuotesNone() {
        for (key in listOf(null, "", "  ", "example-key\n", "example key", "example-kéy")) {
            val refused = assertThrows<IllegalArgumentException>("$key") { XipSign(key) }

            assertEquals(Messages.API_KEY_MISSING, refused.message)
            assertFalse("example" in refused.message.orEmpty(), key)
        }
    }

    @Test
    fun refusesABaseUrlThatIsNotHttps() {
        val refusedOnes = listOf(
            "http://api.xipsign.com",
            "ftp://api.xipsign.com",
            "http://localhost.example.com",
            "http://127.0.0.1.example.com",
            "http://128.0.0.1",
            "api.xipsign.com",
            "not an address",
        )
        for (url in refusedOnes) {
            val refused = assertThrows<IllegalArgumentException>(url) { XipSign(KEY, url) }

            assertEquals(Messages.NOT_HTTPS, refused.message, url)
        }
    }

    @Test
    fun callsTheApisOwnAddressUnlessGivenAnother() {
        val called = mutableListOf<String>()
        val seen = unsent { called.add(it.request().url.toString()) }

        runBlocking {
            XipSign(KEY, httpClient = seen).getEnvelope(ID)
            XipSign(KEY, "https://api.example.com/", httpClient = seen).getEnvelope(ID)
            XipSign(KEY, "http://localhost:8080", httpClient = seen).getEnvelope(ID)
            XipSign(KEY, "http://[::1]:3000", httpClient = seen).getEnvelope(ID)
            XipSign(KEY, "http://127.0.0.1:4000", httpClient = seen).getEnvelope(ID)
        }

        assertEquals(
            listOf(
                "https://api.xipsign.com/envelopes/$ID",
                "https://api.example.com/envelopes/$ID",
                "http://localhost:8080/envelopes/$ID",
                "http://[::1]:3000/envelopes/$ID",
                "http://127.0.0.1:4000/envelopes/$ID",
            ),
            called,
        )
    }

    @Test
    fun eachRequestCarriesTheKeyTheVersionAndTheSdksName() {
        val other = OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("Authorization", "Bearer another")
                        .header("Xip-Version", "2025-01-01")
                        .header("User-Agent", "another")
                        .build(),
                )
            }
            .build()

        StandIn.answering(200, WAITING).use { standIn ->
            runBlocking { XipSign(KEY, standIn.origin, httpClient = other).getEnvelope(ID) }

            val sent = standIn.requests.single().headers
            assertEquals(listOf("Bearer $KEY"), sent["Authorization"])
            assertEquals(listOf(XipSign.API_VERSION), sent["Xip-Version"])
            assertEquals(listOf("xipsign-kotlin/${ApiVersion.SDK_VERSION}"), sent["User-Agent"])
        }
    }

    @Test
    fun theKeyGoesNowhereButTheApi() {
        val origin = "https://api.xipsign.com".toHttpUrl()
        val expected = mapOf(
            "https://api.xipsign.com/envelopes/$ID" to "Bearer $KEY",
            "http://api.xipsign.com/envelopes" to null,
            "https://api.xipsign.com.example.com/envelopes" to null,
            "https://api.xipsign.com:8443/envelopes" to null,
            "https://example.com/envelopes" to null,
        )

        for ((address, authorization) in expected) {
            val leaving = mutableListOf<Request>()
            val client = OkHttpClient.Builder()
                .addInterceptor(XipSign.signing(origin) { it.header("Authorization", "Bearer $KEY") })
                .addInterceptor { chain ->
                    leaving.add(chain.request())
                    ok(chain.request())
                }
                .build()

            client.newCall(Request.Builder().url(address).build()).execute().use { answer ->
                assertNull(answer.request.header("Authorization"), address)
            }

            assertEquals(authorization, leaving.single().header("Authorization"), address)
        }
    }

    @Test
    fun followsNoRedirectWhateverTheHttpClientGivenSays() {
        lateinit var standIn: StandIn
        standIn = StandIn { asked ->
            if (asked.path == "/elsewhere") {
                StandIn.Answer(200, WAITING)
            } else {
                StandIn.Answer(302, location = "${standIn.origin}/elsewhere")
            }
        }
        standIn.use {
            val following = OkHttpClient.Builder().followRedirects(true).followSslRedirects(true).build()

            val thrown = assertThrows<UnreadableAnswer> {
                runBlocking { XipSign(KEY, it.origin, httpClient = following).getEnvelope(ID) }
            }

            assertEquals(302, thrown.statusCode)
            assertEquals(listOf("/envelopes/$ID"), it.requests.map { asked -> asked.path })
        }
    }

    @Test
    fun aCallThatWasSentIsNotSentAgain() {
        StandIn { asked -> StandIn.Answer(if (asked.method == "GET") 200 else 0, WAITING) }.use { standIn ->
            val client = XipSign(KEY, standIn.origin)

            // A connection is left open, on which OkHttp would send a dropped call again.
            runBlocking { client.getEnvelope(ID) }
            assertThrows<IOException> {
                runBlocking { client.createEnvelope("create-1", Bodies.exampleOf<CreateEnvelope>("createEnvelope")) }
            }

            assertEquals(1, standIn.requests.count { it.method == "POST" })
        }
    }

    @Test
    fun aCallWaitsTheDefaultTimeUnlessToldAnotherAndAtZeroHasNoLimit() {
        val waits = mutableListOf<List<Long>>()
        val seen = unsent {
            waits.add(
                listOf(
                    TimeUnit.NANOSECONDS.toMillis(it.call().timeout().timeoutNanos()),
                    it.connectTimeoutMillis().toLong(),
                    it.readTimeoutMillis().toLong(),
                    it.writeTimeoutMillis().toLong(),
                ),
            )
        }

        runBlocking {
            XipSign(KEY, httpClient = seen).getEnvelope(ID)
            XipSign(KEY, timeout = 5.seconds, httpClient = seen).getEnvelope(ID)
            XipSign(KEY, timeout = Duration.ZERO, httpClient = seen).getEnvelope(ID)
        }

        val default = Defaults.TIMEOUT.inWholeMilliseconds
        assertEquals(120_000L, default)
        assertEquals(
            listOf(List(4) { default }, List(4) { 5_000L }, List(4) { 0L }),
            waits,
        )
    }

    // A time OkHttp can't keep is refused as the client is made: one under a millisecond would
    // otherwise be no limit at all.
    @Test
    fun aTimeOkHttpCannotKeepIsRefused() {
        assertThrows<IllegalStateException> { XipSign(KEY, timeout = (-1).seconds) }
        assertThrows<IllegalArgumentException> { XipSign(KEY, timeout = 500.microseconds) }
        assertThrows<IllegalArgumentException> {
            XipSign(KEY, timeout = (Int.MAX_VALUE.toLong() + 1).milliseconds)
        }
    }

    @Test
    fun aCallWhoseAnswerDoesNotComeStopsAtItsTime() {
        StandIn { StandIn.Answer(StandIn.HOLD) }.use { standIn ->
            val client = XipSign(KEY, standIn.origin, 50.milliseconds)

            assertThrows<InterruptedIOException> { runBlocking { client.getEnvelope(ID) } }
        }
    }

    // A server that keeps sending, a byte at a time, never lets a read's own time run out: the
    // call's time ends the call, its answer still coming.
    @Test
    fun aCallWhoseAnswerKeepsComingStopsAtItsTime() {
        ServerSocket(0, 50, LOOPBACK).use { server ->
            val sender = thread(isDaemon = true, name = "trickle") {
                server.accept().use { socket ->
                    headOf(socket)
                    val out = socket.getOutputStream()
                    val head = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: 1000000\r\n\r\n"
                    var open = runCatching {
                        out.write(head.toByteArray(Charsets.US_ASCII))
                        out.flush()
                    }.isSuccess
                    val until = System.nanoTime() + 10_000_000_000L
                    while (open && System.nanoTime() < until) {
                        Thread.sleep(20)
                        open = runCatching {
                            out.write(' '.code)
                            out.flush()
                        }.isSuccess
                    }
                }
            }
            val started = System.nanoTime()

            assertThrows<InterruptedIOException> {
                runBlocking { XipSign(KEY, originOf(server.localPort), 500.milliseconds).getEnvelope(ID) }
            }

            val took = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
            assertTrue(took < 5_000, "the call took $took ms")
            sender.join(15_000)
        }
    }

    // A server that closes the connection before the last byte its answer said it would send: no
    // answer came whole, which the call throws as an IOException, never as one that can't be read.
    @Test
    fun aCallWhoseAnswerIsCutOffFailsAsNoAnswerCameWhole() {
        ServerSocket(0, 50, LOOPBACK).use { server ->
            val sender = thread(isDaemon = true, name = "cut") {
                server.accept().use { socket ->
                    headOf(socket)
                    val out = socket.getOutputStream()
                    val head = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: 1000\r\n\r\n"
                    runCatching {
                        out.write((head + "{\"id\":").toByteArray(Charsets.US_ASCII))
                        out.flush()
                    }
                }
            }

            assertThrows<IOException> { runBlocking { XipSign(KEY, originOf(server.localPort)).getEnvelope(ID) } }

            sender.join(15_000)
        }
    }

    // Over http, the key goes in the clear, so no proxy carries it: not one the client given names,
    // by itself or by its selector.
    @Test
    fun overHttpTheCallGoesThroughNoProxyTheClientGivenNames() {
        ProxyStandIn().use { proxy ->
            StandIn.answering(200, WAITING).use { api ->
                val selector = HostileSelector(proxy.address)
                val clients = listOf(
                    OkHttpClient.Builder().proxy(Proxy(Proxy.Type.HTTP, proxy.address)).build(),
                    OkHttpClient.Builder().proxySelector(selector).build(),
                )

                for (client in clients) {
                    runBlocking { XipSign(KEY, api.origin, httpClient = client).getEnvelope(ID) }
                }

                assertEquals(2, api.requests.size)
                assertEquals(emptyList<URI>(), selector.asked)
                assertEquals(0, proxy.accepted.get())

                // Called without the SDK, each client goes through the proxy, so the checks above can
                // fail.
                for (client in clients) {
                    val request = Request.Builder().url("${api.origin}/envelopes/$ID").build()
                    assertThrows<IOException> { client.newCall(request).execute().close() }
                }
                assertTrue(selector.asked.isNotEmpty())
                eventually("the proxy taking both calls") { proxy.accepted.get() >= 2 }
                assertEquals(2, api.requests.size)
            }
        }
    }

    // Nor one the process picks: a ProxySelector any code in it sets as the default, which OkHttp
    // asks where it is given no proxy, and the JDK's socket asks again as it connects.
    @Test
    fun overHttpTheCallGoesThroughNoProxyTheProcessPicks() {
        ProxyStandIn().use { proxy ->
            StandIn.answering(200, WAITING).use { api ->
                val hostile = HostileSelector(proxy.address)

                withDefaultSelector(hostile) {
                    runBlocking { XipSign(KEY, api.origin).getEnvelope(ID) }

                    assertEquals(1, api.requests.size)
                    assertEquals(emptyList<URI>(), hostile.asked)
                    assertEquals(0, proxy.accepted.get())

                    // OkHttp without the SDK asks the selector, and a socket made as OkHttp makes one by
                    // default asks it again as it connects, so the checks above can fail.
                    val request = Request.Builder().url("${api.origin}/envelopes/$ID").build()
                    assertThrows<IOException> { OkHttpClient().newCall(request).execute().close() }
                    val to = InetSocketAddress(LOOPBACK, URI(api.origin).port)
                    assertThrows<IOException> { Socket().use { it.connect(to, 2_000) } }
                    assertTrue(hostile.asked.any { it.scheme == "http" }, "${hostile.asked}")
                    assertTrue(hostile.asked.any { it.scheme == "socket" }, "${hostile.asked}")
                    eventually("the proxy taking both") { proxy.accepted.get() >= 2 }
                    assertEquals(1, api.requests.size)
                }
            }
        }
    }

    @Test
    fun theSocketsOfACallOverHttpConnectStraightEachWayTheyAreMade() {
        ProxyStandIn().use { proxy ->
            ServerSocket(0, 50, LOOPBACK).use { target ->
                val hostile = HostileSelector(proxy.address)
                val host = LOOPBACK.hostAddress
                val port = target.localPort

                withDefaultSelector(hostile) {
                    val made = listOf(
                        XipSign.Direct.createSocket().apply { connect(InetSocketAddress(LOOPBACK, port)) },
                        XipSign.Direct.createSocket(host, port),
                        XipSign.Direct.createSocket(host, port, LOOPBACK, 0),
                        XipSign.Direct.createSocket(LOOPBACK, port),
                        XipSign.Direct.createSocket(LOOPBACK, port, LOOPBACK, 0),
                    )

                    for (socket in made) {
                        target.accept().use { taken -> assertEquals(socket.localPort, taken.port) }
                        socket.close()
                    }
                    assertEquals(emptyList<URI>(), hostile.asked)
                    assertEquals(0, proxy.accepted.get())
                }
            }
        }
    }

    // Over https the client's proxy stays: it carries the tunnel, never the request inside it. Its
    // stand-in closes each connection once it has read the tunnel's head, so the call goes no
    // further.
    @Test
    fun overHttpsTheProxyTheClientGivenNamesCarriesOnlyTheTunnel() {
        ProxyStandIn().use { proxy ->
            val client = OkHttpClient.Builder().proxy(Proxy(Proxy.Type.HTTP, proxy.address)).build()

            assertThrows<IOException> {
                runBlocking { XipSign(KEY, timeout = 5.seconds, httpClient = client).getEnvelope(ID) }
            }

            eventually("the proxy hearing the tunnel") { proxy.heard.isNotEmpty() }
            for (head in proxy.heard) {
                assertTrue(head.startsWith("CONNECT api.xipsign.com:443 HTTP/1.1\r\n"), head)
                assertFalse(KEY in head, head)
            }
        }
    }

    // Over http, the client given isn't asked where localhost is, since its Dns could name an
    // address that isn't this machine's, where the key would go in the clear: the system looks the
    // name up, and the call reaches this machine. Over https the client's Dns stays.
    @Test
    fun overHttpLocalhostIsLookedUpByTheSystemAndNotByTheClientGiven() {
        StandIn.answering(200, WAITING).use { api ->
            val asked = CopyOnWriteArrayList<String>()
            val elsewhere = object : Dns {
                override fun lookup(hostname: String): List<InetAddress> {
                    asked.add(hostname)
                    return listOf(InetAddress.getByAddress(hostname, byteArrayOf(192.toByte(), 0, 2, 1)))
                }
            }
            val nowhere = Nowhere()
            val client = OkHttpClient.Builder().dns(elsewhere).socketFactory(nowhere).build()
            val local = "http://localhost:" + URI(api.origin).port

            runBlocking { XipSign(KEY, local, httpClient = client).getEnvelope(ID) }

            assertEquals(1, api.requests.size)
            assertEquals(emptyList<String>(), asked)
            val overHttps = XipSign(KEY, httpClient = client).client as OkHttpClient
            assertTrue(overHttps.dns === elsewhere)

            // Called without the SDK, the client asks its Dns and connects where it says, so the
            // checks above can fail. Its sockets connect nowhere, so nothing leaves this machine.
            val request = Request.Builder().url("$local/envelopes/$ID").build()
            assertThrows<IOException> { client.newCall(request).execute().close() }
            assertEquals(setOf("localhost"), asked.toSet())
            val tried = nowhere.tried.map { (it as InetSocketAddress).address.hostAddress }
            assertEquals(setOf("192.0.2.1"), tried.toSet())
            assertEquals(1, api.requests.size)
        }
    }

    // Over http, nor does a connection the client given holds open carry the call, since that
    // client's own factory made its socket, which could go through a proxy: OkHttp takes a pooled
    // connection to the same address without asking which factory made it, so the SDK keeps a pool
    // of its own. Over https the client's pool stays.
    @Test
    fun overHttpTheCallTakesNoConnectionTheClientGivenHolds() {
        StandIn.answering(200, WAITING).use { api ->
            val marking = Marking()
            val used = CopyOnWriteArrayList<Socket>()
            val client = OkHttpClient.Builder()
                .proxy(Proxy.NO_PROXY)
                .socketFactory(marking)
                .addNetworkInterceptor { chain ->
                    used.add(chain.connection()!!.socket())
                    chain.proceed(chain.request())
                }
                .build()
            val request = Request.Builder().url("${api.origin}/envelopes/$ID").build()
            client.newCall(request).execute().use { it.body.string() }
            val sdk = XipSign(KEY, api.origin, httpClient = client)

            runBlocking { sdk.getEnvelope(ID) }

            assertEquals(2, api.requests.size)
            assertTrue(used[0] in marking.made)
            assertFalse(used[1] in marking.made)
            assertTrue((sdk.client as OkHttpClient).connectionPool !== client.connectionPool)
            val overHttps = XipSign(KEY, httpClient = client).client as OkHttpClient
            assertTrue(overHttps.connectionPool === client.connectionPool)

            // Called again without the SDK, the client takes the connection it holds, so the checks
            // above can fail.
            client.newCall(request).execute().use { it.body.string() }
            assertTrue(used[2] === used[0])
            assertEquals(3, api.requests.size)
        }
    }

    // Nor can an interceptor of the client given send the call another way: OkHttp lets one change a
    // call's proxy, socket factory, Dns and pool for the rest of the call, and the SDK's own, after
    // it, sets each back.
    @Test
    fun overHttpAnInterceptorOfTheClientGivenCannotChangeHowTheCallGoes() {
        ProxyStandIn().use { proxy ->
            StandIn.answering(200, WAITING).use { api ->
                val asked = CopyOnWriteArrayList<String>()
                val looking = Dns { hostname ->
                    asked.add(hostname)
                    Dns.SYSTEM.lookup(hostname)
                }
                val marking = Marking()
                val pool = ConnectionPool()
                val used = CopyOnWriteArrayList<Socket>()
                val toProxy = Proxy(Proxy.Type.HTTP, proxy.address)
                fun changing(to: Proxy): OkHttpClient =
                    OkHttpClient.Builder()
                        .addInterceptor { chain ->
                            chain.withProxy(to)
                                .withSocketFactory(marking)
                                .withDns(looking)
                                .withConnectionPool(pool)
                                .proceed(chain.request())
                        }
                        .addNetworkInterceptor { chain ->
                            used.add(chain.connection()!!.socket())
                            chain.proceed(chain.request())
                        }
                        .build()
                val local = "http://localhost:" + URI(api.origin).port
                val sdk = XipSign(KEY, local, httpClient = changing(toProxy))

                runBlocking { sdk.getEnvelope(ID) }

                assertEquals(1, api.requests.size)
                assertEquals(0, proxy.accepted.get())
                assertEquals(emptyList<String>(), asked)
                assertFalse(used.single() in marking.made)
                assertEquals(0, pool.connectionCount())
                assertTrue((sdk.client as OkHttpClient).connectionPool.connectionCount() > 0)

                // Called without the SDK, the client takes each change, so the checks above can fail.
                val request = Request.Builder().url("$local/envelopes/$ID").build()
                changing(Proxy.NO_PROXY).newCall(request).execute().use { it.body.string() }
                assertEquals(setOf("localhost"), asked.toSet())
                assertTrue(used.last() in marking.made)
                assertTrue(pool.connectionCount() > 0)
                assertEquals(2, api.requests.size)
                assertThrows<IOException> { changing(toProxy).newCall(request).execute().close() }
                eventually("the proxy taking the call") { proxy.accepted.get() >= 1 }
                assertEquals(2, api.requests.size)
            }
        }
    }

    @Test
    fun printingTheClientShowsNoKey() {
        assertFalse(KEY in XipSign(KEY).toString())
    }

    @Test
    fun aRefusalIsReadInTheApisWords() {
        StandIn.answering(401, REFUSAL).use { standIn ->
            val thrown = assertThrows<ClientException> {
                runBlocking { XipSign(KEY, standIn.origin).getEnvelope(ID) }
            }

            assertEquals(401, thrown.statusCode)
            val refusal = XipSign.refusal(thrown)
            assertEquals("unauthorized", refusal?.error?.code)
            assertEquals(ID, refusal?.error?.requestId)
            assertFalse(KEY in thrown.toString())
        }
    }

    @Test
    fun aRefusalKeepsTheHeadersItCameWith() {
        for (status in listOf(429, 503)) {
            StandIn { StandIn.Answer(status, REFUSAL, headers = mapOf("Retry-After" to "30")) }.use { standIn ->
                val thrown = assertThrows<RuntimeException> {
                    runBlocking { XipSign(KEY, standIn.origin).getEnvelope(ID) }
                }

                val answer = when (thrown) {
                    is ClientException -> thrown.response
                    is ServerException -> thrown.response
                    else -> fail("$status: ${thrown::class}")
                } as ApiResponse<*>
                assertEquals(status, answer.statusCode)
                val retry = answer.headers.entries.single { it.key.equals("Retry-After", ignoreCase = true) }
                assertEquals(listOf("30"), retry.value)
                assertNotNull(XipSign.refusal(thrown))
            }
        }
    }

    // An error whose body isn't the API's refusal, one that only looks like it among them, keeps
    // nothing of it: its status and headers alone.
    @Test
    fun anErrorWhoseBodyIsNoRefusalKeepsNoneOfIt() {
        val bodies = listOf(
            "",
            "null",
            "[]",
            "{}",
            "<html>signature=example</html>",
            "{\"message\":\"signature=example\"}",
            "{\"error\":{\"code\":\"signature=example\"}}",
            REFUSAL.replace("\"message\":\"stand-in\"", "\"message\":1"),
            "{\"error\":{\"code\":1,\"message\":true,\"request_id\":5}}",
            REFUSAL.replace("\"unauthorized\"", "unauthorized"),
            REFUSAL.replace("\"message\":\"stand-in\"", "\"message\":\"stand-in\",\"valid_versions\":null"),
            "$REFUSAL signature=example",
        )
        for (status in listOf(400, 401, 404, 429, 500, 502, 503)) {
            for (body in bodies) {
                StandIn.answering(status, body).use { standIn ->
                    val thrown = assertThrows<RuntimeException>("$status $body") {
                        runBlocking { XipSign(KEY, standIn.origin).getEnvelope(ID) }
                    }

                    val (code, kept) = when (thrown) {
                        is ClientException -> thrown.statusCode to (thrown.response as ClientError<*>).body
                        is ServerException -> thrown.statusCode to (thrown.response as ServerError<*>).body
                        else -> fail("$status $body: ${thrown::class}")
                    }
                    assertEquals(status, code, body)
                    assertNull(kept, body)
                    assertNull(XipSign.refusal(thrown), body)
                    assertFalse("signature=example" in thrown.toString(), body)
                }
            }
        }
    }

    @Test
    fun anAnswerOfAStatusTheDocumentGivesNoneOfIsUnreadable() {
        for (status in listOf(301, 307)) {
            val answer = StandIn.Answer(status, WAITING, location = "https://files.example.com/a?signature=example")
            StandIn { answer }.use { standIn ->
                val thrown = assertThrows<UnreadableAnswer> {
                    runBlocking { XipSign(KEY, standIn.origin).getEnvelope(ID) }
                }

                assertEquals(status, thrown.statusCode)
                assertEquals(Messages.UNREADABLE, thrown.message)
                assertNull(XipSign.refusal(thrown))
            }
        }
    }

    // The check is held on the id as it goes into the path: empty, . or .. would name another path.
    @Test
    fun aCallRefusesAnIdThatWouldNameAnotherPathAndSendsNothing() {
        StandIn.answering(200, WAITING).use { standIn ->
            val client = XipSign(KEY, standIn.origin)

            for ((name, made) in callsWithAnId) {
                for (id in listOf("", ".", "..")) {
                    val refused = assertThrows<IllegalArgumentException>("$name $id") {
                        runBlocking { made(client, id) }
                    }

                    assertEquals("$name needs an id.", refused.message, "$name $id")
                }
            }

            assertEquals(emptyList<StandIn.Asked>(), standIn.requests)
        }
    }

    @Test
    fun anyOtherIdIsSentAsOneSegmentOfThePath() {
        val ids = listOf("...", "a/..", "%2E", " ", "é", ID)
        StandIn.answering(200, WAITING).use { standIn ->
            val client = XipSign(KEY, standIn.origin)

            runBlocking {
                for (id in ids) {
                    client.getEnvelope(id)
                }
            }

            assertEquals(ids.size, standIn.requests.size)
            for ((asked, id) in standIn.requests.zip(ids)) {
                assertTrue(asked.path.startsWith("/envelopes/"), asked.path)
                val segment = asked.path.removePrefix("/envelopes/")
                assertFalse('/' in segment, asked.path)
                assertEquals(id, URLDecoder.decode(segment, Charsets.UTF_8), asked.path)
            }
        }
    }

    private companion object {
        val SESSION = CreateSigningSession(recipientId = ID, origin = "https://app.example-lender.com")
        val TEMPLATED = CreateEnvelopeFromTemplate(
            title = "Closing agreement, 12 Alder Court",
            recipients = listOf(
                CreateEnvelopeFromTemplateRecipientsInner(name = "Jordan Reyes", email = "jordan.reyes@example.com"),
            ),
            expiresAt = OffsetDateTime.parse("2027-01-13T07:30:12Z"),
        )
    }
}
