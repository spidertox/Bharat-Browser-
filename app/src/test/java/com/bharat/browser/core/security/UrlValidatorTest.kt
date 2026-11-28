package com.bharat.browser.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlValidatorTest {

    @Test
    fun `isValidUrl accepts valid web urls and localhost`() {
        assertTrue(UrlValidator.isValidUrl("https://india.gov.in"))
        assertTrue(UrlValidator.isValidUrl("http://example.com/path?q=1"))
        assertTrue(UrlValidator.isValidUrl("ncert.nic.in"))
        assertTrue(UrlValidator.isValidUrl("localhost:8080"))
        assertTrue(UrlValidator.isValidUrl("example.com:8443/test"))
        assertTrue(UrlValidator.isValidUrl("192.168.1.1"))
        assertTrue(UrlValidator.isValidUrl("127.0.0.1:3000"))
        assertTrue(UrlValidator.isValidUrl("about:blank"))
    }

    @Test
    fun `isSafeUrl and sanitizeUrl block dangerous and obfuscated schemes`() {
        val dangerousInputs = listOf(
            "javascript:alert(1)",
            "java\tscript:alert(1)",
            "java%73cript:alert(1)",
            "\u200Bjavascript:alert(1)",
            "data:text/html,<script>alert(1)</script>",
            "file:///etc/passwd",
            "content://com.android.contacts/contacts",
            "vbscript:msgbox(1)",
            "intent://scan/#Intent;end",
            "http:javascript:alert(1)"
        )
        for (input in dangerousInputs) {
            assertFalse("Expected unsafe URL: $input", UrlValidator.isSafeUrl(input))
            assertEquals("about:blank", UrlValidator.sanitizeUrl(input))
        }
    }

    @Test
    fun `isSearchQuery distinguishes queries from domains`() {
        assertTrue(UrlValidator.isSearchQuery("bharat browser android"))
        assertTrue(UrlValidator.isSearchQuery("?weather delhi"))
        assertTrue(UrlValidator.isSearchQuery("site:gov.in scholarship"))
        assertFalse(UrlValidator.isSearchQuery("digilocker.gov.in"))
        assertFalse(UrlValidator.isSearchQuery("https://www.upsc.gov.in"))
        assertFalse(UrlValidator.isSearchQuery("about:blank"))
    }

    @Test
    fun `isGovernmentUrl enforces strict domain boundaries and blocks userinfo spoofing`() {
        assertTrue(UrlValidator.isGovernmentUrl("https://www.digilocker.gov.in"))
        assertTrue(UrlValidator.isGovernmentUrl("https://ncert.nic.in"))
        assertTrue(UrlValidator.isGovernmentUrl("https://mygov.in"))
        assertFalse(UrlValidator.isGovernmentUrl("https://india.gov.in@evil.com"))
        assertFalse(UrlValidator.isGovernmentUrl("https://gov.in.evil.com"))
        assertFalse(UrlValidator.isGovernmentUrl("https://fake-gov.in"))
        assertFalse(UrlValidator.isGovernmentUrl("javascript:alert(1)"))
    }

    @Test
    fun `extractDomain returns normalized host or null for unsafe urls`() {
        assertEquals("uidai.gov.in", UrlValidator.extractDomain("https://UIDAI.GOV.IN/en/"))
        assertNull(UrlValidator.extractDomain("javascript:alert(1)"))
        assertNull(UrlValidator.extractDomain("about:blank"))
    }
}
