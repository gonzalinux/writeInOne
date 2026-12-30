package com.gonzalinux.common

import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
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

/**
 * UI strings for the public blog. Templates receive the current language's map as `t` (`${t['search']}`);
 * `layout :: head` also exposes it to page scripts as `window.BLOG_T`.
 */
@Component
class BlogStrings(objectMapper: ObjectMapper) : I18nStrings(objectMapper, "i18n/blog.json")

/**
 * UI strings for the console. Templates receive the current language's map as `t` (`${t['auth.logIn']}`);
 * `fragments/admin :: head` also exposes it to page scripts as `window.ADMIN_T`.
 */
@Component
class AdminStrings(objectMapper: ObjectMapper) : I18nStrings(objectMapper, "i18n/admin.json")

/** UI strings around the docs pages, available to the template as `t`. The pages themselves are Markdown files. */
@Component
class DocsStrings(objectMapper: ObjectMapper) : I18nStrings(objectMapper, "i18n/docs.json")
