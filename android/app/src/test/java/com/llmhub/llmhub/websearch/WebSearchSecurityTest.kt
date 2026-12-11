package com.llmhub.llmhub.websearch

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

class WebSearchSecurityTest {

    @Test
    fun allowsPublicUrls() {
        assertNotNull(DuckDuckGoSearchService.normalizeReadableUrl("https://example.com/article"))
        assertNotNull(DuckDuckGoSearchService.normalizeReadableUrl("http://93.184.216.34/page"))
    }

    @Test
    fun blocksLoopbackPrivateAndMetadataUrls() {
        val blocked = listOf(
            "http://localhost:8080/secret",
            "http://foo.localhost/secret",
            "http://printer.local/",
            "http://metadata.internal/",
            "http://127.0.0.1:8642/v1/models",
            "http://10.0.0.1/admin",
            "http://172.16.0.5/internal",
            "http://192.168.1.1/router",
            "http://169.254.169.254/latest/meta-data/",
            "http://100.64.0.1/",
            "http://0.0.0.0/",
            "http://[::1]/",
            "http://[fe80::1]/",
            "http://[fc00::1]/",
            "http://[::ffff:127.0.0.1]/",
            "http://2130706433/",
            "http://0x7f000001/",
            "file:///etc/passwd",
            "ftp://example.com/file"
        )
        for (url in blocked) {
            assertNull("Expected URL to be blocked: $url", DuckDuckGoSearchService.normalizeReadableUrl(url))
        }
    }

    @Test
    fun classifiesPublicVsPrivateInetAddresses() {
        assertTrue(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(1, 1, 1, 1))))
        assertTrue(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(8, 8, 8, 8))))
        assertFalse(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))))
        assertFalse(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(10, 0, 0, 1))))
        assertFalse(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(172.toByte(), 20, 0, 1))))
        assertFalse(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(192.toByte(), 168.toByte(), 0, 1))))
        assertFalse(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(169.toByte(), 254.toByte(), 169.toByte(), 254.toByte()))))
        assertFalse(DuckDuckGoSearchService.isPublicInetAddress(InetAddress.getByAddress(byteArrayOf(100, 100, 0, 1))))
    }
}
