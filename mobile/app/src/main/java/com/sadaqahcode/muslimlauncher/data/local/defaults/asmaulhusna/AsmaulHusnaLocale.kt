package com.sadaqahcode.muslimlauncher.data.local.defaults.asmaulhusna

import java.text.Normalizer

/**
 * Derives locale-specific transliterations from
 * canonical Arabic transliteration.
 *
 * References:
 * - arabic_transliteration.md, section 7.3
 * - transliteration_locales.md, section 2
 *
 * Currently supported locale:
 * - Indonesian (id)
 *
 * Other locales fall back to canonical transliteration.
 */
internal object AsmaulHusnaLocale {

    private val sunLetters = listOf(
        "th",
        "dh",
        "sh",
        "t",
        "d",
        "r",
        "z",
        "s",
        "ṣ",
        "ḍ",
        "ṭ",
        "ẓ",
        "l",
        "n",
    )

    private val sunLetterPattern =
        sunLetters.joinToString("|")

    /**
     * Optional endings that are pronounced when
     * continuing and omitted when stopping.
     */
    private val optionalEnding = Regex(
        pattern = "\\(([^()]*)\\)",
    )

    /**
     * Initial definite article followed by
     * a sun letter.
     *
     * al-Raḥmān -> ar-Raḥmān
     */
    private val initialArticle = Regex(
        pattern = "(^|[,.]\\s*)al-($sunLetterPattern)",
        option = RegexOption.IGNORE_CASE,
    )

    /**
     * Connected definite article following a vowel.
     *
     * yaghfiru l-dhunūba -> yaghfirudh-dhunūba
     */
    private val connectedArticle = Regex(
        pattern = "([aāiīuū])\\s+l-($sunLetterPattern)",
        option = RegexOption.IGNORE_CASE,
    )

    private val wordExceptions = mapOf(
        "anā" to "ana",
    )

    private val characterMappings = listOf(
        "Dh" to "Dz",
        "dh" to "dz",
        "Th" to "Ts",
        "th" to "ts",
        "Sh" to "Sy",
        "sh" to "sy",

        "Ṣ" to "S",
        "ṣ" to "s",
        "Ḍ" to "D",
        "ḍ" to "d",
        "Ṭ" to "T",
        "ṭ" to "t",
        "Ẓ" to "Z",
        "ẓ" to "z",
        "Ḥ" to "H",
        "ḥ" to "h",

        "ʿ" to "'",
        "ʾ" to "'",

        "Ā" to "Aa",
        "ā" to "aa",
        "Ī" to "Ii",
        "ī" to "ii",
        "Ū" to "Uu",
        "ū" to "uu",
    )

    fun localizedTransliterations(
        transliteration: String,
    ): Map<String, String> {
        if (transliteration.isBlank()) {
            return emptyMap()
        }

        return mapOf(
            "id" to toIndonesian(transliteration),
        )
    }

    private fun toIndonesian(
        transliteration: String,
    ): String {
        var value = normalize(transliteration.trim())

        // Step 1: Resolve optional endings.
        value = resolveOptionalEndings(value)

        // Step 2: Resolve definite articles.
        value = resolveDefiniteArticles(value)

        // Step 3: Apply locale word exceptions.
        value = applyWordExceptions(value)

        // Step 4: Apply locale character mappings.
        value = applyCharacterMappings(value)

        // Step 5: Normalize the final result.
        return normalize(value)
    }

    private fun resolveOptionalEndings(
        value: String,
    ): String =
        optionalEnding.replace(value) { match ->

            val remaining = value
                .substring(match.range.last + 1)
                .trimStart()

            val isStoppingPoint =
                remaining.isEmpty() ||
                        remaining.startsWith(",") ||
                        remaining.startsWith(".")

            if (isStoppingPoint) {
                ""
            } else {
                match.groupValues[1]
            }
        }

    private fun resolveDefiniteArticles(
        value: String,
    ): String {
        var result = initialArticle.replace(value) { match ->

            val prefix = match.groupValues[1]
            val letter = match.groupValues[2]

            "${prefix}a${letter.lowercase()}-$letter"
        }

        result = connectedArticle.replace(result) { match ->

            val vowel = match.groupValues[1]
            val letter = match.groupValues[2]

            "$vowel${letter.lowercase()}-$letter"
        }

        return result
    }

    private fun applyWordExceptions(
        value: String,
    ): String {
        var result = value

        wordExceptions.forEach { (source, target) ->
            result = result.replace(
                regex = Regex(
                    pattern = "\\b${Regex.escape(source)}\\b",
                ),
                replacement = target,
            )
        }

        return result
    }

    private fun applyCharacterMappings(
        value: String,
    ): String {
        var result = value

        characterMappings.forEach { (source, target) ->
            result = result.replace(
                oldValue = source,
                newValue = target,
            )
        }

        return result
    }

    private fun normalize(
        value: String,
    ): String =
        Normalizer.normalize(
            value,
            Normalizer.Form.NFC,
        )
}