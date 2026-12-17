package com.example

import com.example.scanner.HomoglyphNormalizer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomoglyphNormalizerTest {

    @Test
    fun `detects cyrillic homoglyph spoofing of google play`() {
        val spoofed = "G\u043E\u043Egle Play Services" // Cyrillic 'о'
        assertTrue(HomoglyphNormalizer.containsHomoglyphAttack(spoofed))
        assertTrue(HomoglyphNormalizer.matchesProtectedSystemOrBankName(spoofed))
    }

    @Test
    fun `detects arabic system and payment impersonation`() {
        assertTrue(HomoglyphNormalizer.matchesProtectedSystemOrBankName("تحديث النظام"))
        assertTrue(HomoglyphNormalizer.matchesProtectedSystemOrBankName("تحديـث نظـام"))
        assertTrue(HomoglyphNormalizer.matchesProtectedSystemOrBankName("خدمات الدفع السريع"))
    }

    @Test
    fun `detects streaming lure names`() {
        assertTrue(HomoglyphNormalizer.matchesStreamingLureName("Yacine Live TV"))
        assertTrue(HomoglyphNormalizer.matchesStreamingLureName("تطبيق بث مباشر للأفلام"))
        assertFalse(HomoglyphNormalizer.matchesStreamingLureName("حاسبة بسيطة"))
    }
}
