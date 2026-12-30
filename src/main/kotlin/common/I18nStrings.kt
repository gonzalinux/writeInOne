package com.gonzalinux.common

import org.springframework.core.io.ClassPathResource
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue

/** UI strings loaded once at startup from a JSON file (language → label → text). Every language must have the same keys. */
abstract class I18nStrings(objectMapper: ObjectMapper, file: String) {
    private val langs: Map<String, Map<String, String>> =
        ClassPathResource(file).inputStream.use { objectMapper.readValue(it) }

    init {
        val expected = langs.getValue(DEFAULT_LANG).keys
        langs.forEach { (lang, strings) ->
            check(strings.keys == expected) {
                "$file: '$lang' keys differ from '$DEFAULT_LANG': ${(strings.keys - expected) + (expected - strings.keys)}"
            }
        }
    }

    fun forLang(lang: String): Map<String, String> = langs[lang] ?: langs.getValue(DEFAULT_LANG)

    companion object {
        const val DEFAULT_LANG = "en"
    }
}
