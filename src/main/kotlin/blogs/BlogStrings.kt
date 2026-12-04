package com.gonzalinux.blogs

import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue

/**
 * UI strings for the public blog, loaded once at startup from `i18n/blog.json` (language → label → text).
 * Templates receive the current language's map as `t` (`${t['search']}`); `layout :: head` also exposes it to
 * page scripts as `window.BLOG_T`.
 */
@Component
class BlogStrings(objectMapper: ObjectMapper) {
    private val langs: Map<String, Map<String, String>> =
        ClassPathResource("i18n/blog.json").inputStream.use { objectMapper.readValue(it) }

    init {
        val expected = forLang(DEFAULT_LANG).keys
        langs.forEach { (lang, strings) ->
            check(strings.keys == expected) {
                "i18n/blog.json: '$lang' keys differ from '$DEFAULT_LANG': ${(strings.keys - expected) + (expected - strings.keys)}"
            }
        }
    }

    fun forLang(lang: String): Map<String, String> = langs[lang] ?: langs.getValue(DEFAULT_LANG)

    private companion object {
        const val DEFAULT_LANG = "en"
    }
}
