package com.example.scanner

import java.text.Normalizer

object HomoglyphNormalizer {

    private val confusables = mapOf(
        // Cyrillic lookalikes
        'а' to 'a', 'А' to 'a',
        'е' to 'e', 'Е' to 'e',
        'ё' to 'e', 'Ё' to 'e',
        'о' to 'o', 'О' to 'o',
        'р' to 'p', 'Р' to 'p',
        'с' to 'c', 'С' to 'c',
        'х' to 'x', 'Х' to 'x',
        'і' to 'i', 'І' to 'i',
        'ї' to 'i', 'Ї' to 'i',
        'у' to 'y', 'У' to 'y',
        'к' to 'k', 'К' to 'k',
        'м' to 'm', 'М' to 'm',
        'т' to 't', 'Т' to 't',
        'н' to 'h', 'Н' to 'h',
        'в' to 'b', 'В' to 'b',
        // Greek lookalikes
        'α' to 'a', 'Α' to 'a',
        'β' to 'b', 'Β' to 'b',
        'ε' to 'e', 'Ε' to 'e',
        'ι' to 'i', 'Ι' to 'i',
        'κ' to 'k', 'Κ' to 'k',
        'μ' to 'm', 'Μ' to 'm',
        'ν' to 'n', 'Ν' to 'v',
        'ο' to 'o', 'Ο' to 'o',
        'ρ' to 'p', 'Ρ' to 'p',
        'τ' to 't', 'Τ' to 't',
        'χ' to 'x', 'Χ' to 'x',
        // Digit / symbol lookalikes
        '0' to 'o',
        '1' to 'l',
        '!' to 'i'
    )

    private val protectedImpersonationKeywords = listOf(
        "google play",
        "play services",
        "google services",
        "system update",
        "android system",
        "security update",
        "settings service",
        "تحديث النظام",
        "تحديث نظام",
        "خدمات جوجل",
        "متجر بلاي",
        "تحديث الأمان",
        "خدمات الدفع"
    )

    private val streamingLureKeywords = listOf(
        "iptv",
        "live tv",
        "smart tv",
        "cinema",
        "stream",
        "movies",
        "player tv",
        "aflam",
        "shahid",
        "yacine",
        "أفلام",
        "افلام",
        "بث مباشر",
        "مباريات",
        "مسلسلات",
        "تلفاز",
        "قنوات",
        "سينما"
    )

    fun normalize(input: String): String {
        val nfkc = Normalizer.normalize(input, Normalizer.Form.NFKC)
        val sb = StringBuilder(nfkc.length)
        for (ch in nfkc) {
            // Strip zero-width characters & Arabic diacritics / tatweel
            if (ch == '\u200B' || ch == '\u200C' || ch == '\u200D' || ch == '\uFEFF' || ch == '\u0640') {
                continue
            }
            val type = Character.getType(ch)
            if (type == Character.NON_SPACING_MARK.toInt() || type == Character.FORMAT.toInt()) {
                continue
            }
            val mapped = confusables[ch] ?: ch.lowercaseChar()
            // Normalize Arabic alef & teh marbuta variants for reliable matching
            val arabicNorm = when (mapped) {
                'أ', 'إ', 'آ' -> 'ا'
                'ى' -> 'ي'
                'ة' -> 'ه'
                else -> mapped
            }
            sb.append(arabicNorm)
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    fun containsHomoglyphAttack(rawLabel: String): Boolean {
        val hasCyrillicOrGreek = rawLabel.any { ch ->
            val block = Character.UnicodeBlock.of(ch)
            block == Character.UnicodeBlock.CYRILLIC || block == Character.UnicodeBlock.GREEK
        }
        val hasLatinOrArabic = rawLabel.any { ch ->
            val block = Character.UnicodeBlock.of(ch)
            block == Character.UnicodeBlock.BASIC_LATIN || block == Character.UnicodeBlock.ARABIC
        }
        return hasCyrillicOrGreek && hasLatinOrArabic
    }

    fun matchesProtectedSystemOrBankName(rawLabel: String): Boolean {
        val normalized = normalize(rawLabel)
        return protectedImpersonationKeywords.any { keyword ->
            normalized.contains(normalize(keyword))
        }
    }

    fun matchesStreamingLureName(rawLabel: String): Boolean {
        val normalized = normalize(rawLabel)
        return streamingLureKeywords.any { keyword ->
            normalized.contains(normalize(keyword))
        }
    }
}
