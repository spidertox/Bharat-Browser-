package com.bharat.browser.feature.adblock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AdBlockEngineTest {

    private lateinit var engine: AdBlockEngine

    @Before
    fun setUp() {
        engine = AdBlockEngine()
        engine.isEnabled = true
        engine.resetBlockedCount()
        engine.updateExceptions(emptyList())
    }

    @Test
    fun `shouldBlock blocks known ad domains and subdomains`() {
        assertTrue(engine.shouldBlock("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js", "https://example.org"))
        assertTrue(engine.shouldBlock("https://ads.pubmatic.com/AdServer/js", "https://example.org"))
        assertTrue(engine.shouldBlock("https://sub.doubleclick.net/pixel", "https://example.org"))
        assertEquals(3, engine.blockedCount)
    }

    @Test
    fun `shouldBlock blocks tracker path rules while allowing normal pages`() {
        assertTrue(engine.shouldBlock("https://www.facebook.com/tr?id=123", "https://news.example.com"))
        assertFalse(engine.shouldBlock("https://www.wikipedia.org/wiki/India", "https://www.wikipedia.org"))
    }

    @Test
    fun `shouldBlock respects per-site exceptions and master toggle`() {
        engine.updateExceptions(listOf("example.org"))
        assertFalse(engine.shouldBlock("https://doubleclick.net/ad.js", "https://news.example.org/story"))

        engine.updateExceptions(emptyList())
        engine.isEnabled = false
        assertFalse(engine.shouldBlock("https://doubleclick.net/ad.js", "https://other.org"))
    }
}
