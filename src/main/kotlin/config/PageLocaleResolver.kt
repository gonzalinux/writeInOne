package com.gonzalinux.config

import org.springframework.context.i18n.LocaleContext
import org.springframework.context.i18n.SimpleLocaleContext
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.i18n.LocaleContextResolver
import java.util.Locale

private const val PAGE_LANG = "pageLang"

/** Declares the language of the page about to be rendered. Pages that don't call this are in English. */
fun ServerRequest.setPageLang(lang: String) {
    exchange().attributes[PAGE_LANG] = lang
}

/**
 * Thymeleaf sends this locale as `Content-Language`. Spring's default takes it from the visitor's
 * `Accept-Language`, but our pages pick their language from the URL or a cookie, so the two could disagree.
 * The bean name is the one Spring looks up.
 */
@Component("localeContextResolver")
class PageLocaleResolver : LocaleContextResolver {

    override fun resolveLocaleContext(exchange: ServerWebExchange): LocaleContext =
        SimpleLocaleContext(exchange.getAttribute<String>(PAGE_LANG)?.let(Locale::forLanguageTag) ?: Locale.ENGLISH)

    override fun setLocaleContext(exchange: ServerWebExchange, localeContext: LocaleContext?): Unit =
        throw UnsupportedOperationException("Use ServerRequest.setPageLang")
}
