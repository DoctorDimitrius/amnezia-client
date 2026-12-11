package org.amnezia.vpn.protocol

import java.net.InetAddress
import org.amnezia.vpn.util.net.InetNetwork
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class Ipv4OnlyPolicyTest {

    @Test
    fun filtersIpv6AddressesDnsAndRoutes() {
        val config = ProtocolConfig.Builder(false)
            .setIpv4Only(true)
            .addAddress(InetNetwork.parse("10.0.0.2/32"))
            .addAddress(InetNetwork.parse("fd00::2/128"))
            .addDnsServer(InetAddress.getByName("1.1.1.1"))
            .addDnsServer(InetAddress.getByName("2606:4700:4700::1111"))
            .addRoute(InetNetwork.parse("0.0.0.0/0"))
            .addRoute(InetNetwork.parse("::/0"))
            .setMtu(1280)
            .build()

        assertEquals(1, config.addresses.size)
        assertTrue(config.addresses.all { it.isIpv4 })
        assertEquals(1, config.dnsServers.size)
        assertTrue(config.dnsServers.all { it.address.size == 4 })
        assertEquals(1, config.routes.size)
        assertTrue(config.routes.all { it.inetNetwork.isIpv4 })
    }

    @Test
    fun failsClosedWhenOnlyIpv6RouteWasConfigured() {
        val error = assertNotNull(runCatching {
            ProtocolConfig.Builder(false)
                .setIpv4Only(true)
                .addAddress(InetNetwork.parse("10.0.0.2/32"))
                .addRoute(InetNetwork.parse("2001:db8::/32"))
                .setMtu(1280)
                .build()
        }.exceptionOrNull())

        assertTrue(error is BadConfigException)
        assertFalse(error.message.isNullOrBlank())
    }
}
