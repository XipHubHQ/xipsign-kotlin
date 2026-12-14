package com.xiphub.xipsign.sdk.kotlin

import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ProxySelector
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketAddress
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import javax.net.SocketFactory
import kotlin.concurrent.thread
import org.junit.jupiter.api.Assertions.assertTrue

/** This machine's own address, which the specs' listeners take connections on. */
internal val LOOPBACK: InetAddress = InetAddress.getLoopbackAddress()

/** The address of a listener on this machine, over http. */
internal fun originOf(port: Int): String {
    val host = LOOPBACK.hostAddress
    return "http://" + (if (':' in host) "[$host]" else host) + ":" + port
}

/**
 * Stands in for a proxy on this machine: it takes each connection, keeps the head of what arrives,
 * as a proxy reads one before it answers, and closes it, so that it carries nothing anywhere.
 */
internal class ProxyStandIn : AutoCloseable {
    private val server = ServerSocket(0, 50, LOOPBACK)

    val address = InetSocketAddress(LOOPBACK, server.localPort)

    /** How many connections it has taken. */
    val accepted = AtomicInteger()

    /** The head of what each connection sent, as it arrived. */
    val heard = CopyOnWriteArrayList<String>()

    init {
        thread(isDaemon = true, name = "proxy stand-in") {
            while (true) {
                val socket = runCatching { server.accept() }.getOrNull() ?: break
                accepted.incrementAndGet()
                runCatching { socket.use { heard.add(headOf(it)) } }
            }
        }
    }

    override fun close() = server.close()
}

/**
 * What a connection sends, up to the blank line that ends an HTTP head, or until it sends nothing
 * for half a second or ends, as text with a character for each byte.
 */
internal fun headOf(socket: Socket): String {
    socket.soTimeout = 500
    val input = socket.getInputStream()
    val read = StringBuilder()
    while (!read.endsWith("\r\n\r\n") && read.length < 65_536) {
        val next = try {
            input.read()
        } catch (ended: IOException) {
            -1
        }
        if (next < 0) {
            break
        }
        read.append(next.toChar())
    }
    return read.toString()
}

/**
 * A ProxySelector as other code in the process might set: it sends every address it is asked about
 * to one proxy, http and https by HTTP and a socket by SOCKS, and keeps each address it is asked.
 */
internal class HostileSelector(private val proxy: InetSocketAddress) : ProxySelector() {
    val asked = CopyOnWriteArrayList<URI>()

    override fun select(uri: URI?): List<Proxy> {
        uri?.let(asked::add)
        val type = if (uri?.scheme == "socket") Proxy.Type.SOCKS else Proxy.Type.HTTP
        return listOf(Proxy(type, proxy))
    }

    // A proxy that fails changes nothing it answers.
    override fun connectFailed(uri: URI?, address: SocketAddress?, failed: IOException?) = Unit
}

/**
 * Makes sockets the one way OkHttp makes its own, by createSocket(), and refuses the factory's other
 * ways, which connect a socket as they make it.
 */
internal abstract class OneWay : SocketFactory() {
    abstract override fun createSocket(): Socket

    override fun createSocket(host: String?, port: Int): Socket = refused()

    override fun createSocket(host: String?, port: Int, localHost: InetAddress?, localPort: Int): Socket =
        refused()

    override fun createSocket(host: InetAddress?, port: Int): Socket = refused()

    override fun createSocket(
        address: InetAddress?,
        port: Int,
        localAddress: InetAddress?,
        localPort: Int,
    ): Socket = refused()

    private fun refused(): Nothing = throw IOException("only createSocket() makes a socket here")
}

/**
 * Makes sockets that keep each address they are sent to and connect nowhere, so that a call made with
 * them sends nothing off this machine.
 */
internal class Nowhere : OneWay() {
    /** Each address a socket was sent to. */
    val tried = CopyOnWriteArrayList<SocketAddress>()

    override fun createSocket(): Socket =
        object : Socket() {
            override fun connect(endpoint: SocketAddress?, timeout: Int) {
                endpoint?.let(tried::add)
                throw IOException("connected nowhere")
            }
        }
}

/**
 * Makes sockets that connect straight, through no proxy, and keeps each, so that a spec can tell a
 * connection made with one from any other.
 */
internal class Marking : OneWay() {
    /** Each socket it made. */
    val made = CopyOnWriteArrayList<Socket>()

    override fun createSocket(): Socket = Socket(Proxy.NO_PROXY).also { made.add(it) }
}

/** Runs block with the process's default ProxySelector set to selector, and sets it back after. */
internal fun <T> withDefaultSelector(selector: ProxySelector, block: () -> T): T {
    val before = ProxySelector.getDefault()
    ProxySelector.setDefault(selector)
    try {
        return block()
    } finally {
        ProxySelector.setDefault(before)
    }
}

/** Waits up to five seconds for what another thread does. */
internal fun eventually(what: String, done: () -> Boolean) {
    val until = System.nanoTime() + 5_000_000_000L
    while (!done()) {
        assertTrue(System.nanoTime() < until, "$what didn't happen")
        Thread.sleep(10)
    }
}
