package com.bharat.browser.data.local

import com.bharat.browser.core.security.UrlValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataAndSearchTest {

    @Test
    fun `SearchEngines finds engines by name or url and builds encoded queries`() {
        assertEquals("DuckDuckGo", SearchEngines.findByName("duckduckgo").name)
        assertEquals("Google", SearchEngines.findByName("https://www.google.com/search?q=").name)
        assertEquals(
            "https://duckduckgo.com/?q=bharat+browser",
            SearchEngines.getSearchUrl("DuckDuckGo", "bharat browser")
        )
    }

    @Test
    fun `IndianStatesData covers all 36 states and union territories with districts`() {
        assertEquals(36, IndianStatesData.states.size)
        for ((state, districts) in IndianStatesData.states) {
            assertTrue("Expected districts for $state", districts.isNotEmpty())
        }
    }

    @Test
    fun `GovernmentLinksData contains safe https links`() {
        assertTrue(GovernmentLinksData.links.size >= 20)
        for (link in GovernmentLinksData.links) {
            assertTrue("Expected https link for ${link.name}", link.url.startsWith("https://"))
            assertTrue("Expected safe url for ${link.name}", UrlValidator.isSafeUrl(link.url))
        }
    }
}
