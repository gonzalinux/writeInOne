package com.gonzalinux.api

import com.gonzalinux.common.DocsStrings
import com.gonzalinux.common.I18nStrings.Companion.DEFAULT_LANG
import com.gonzalinux.docs.DocsService
import com.gonzalinux.config.setPageLang
import com.gonzalinux.domain.Languages
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import reactor.core.publisher.Mono
import java.net.URI

@Component
class DocsHandler(private val docsService: DocsService, private val docsStrings: DocsStrings) {

    fun index(request: ServerRequest): Mono<ServerResponse> = index(DEFAULT_LANG)

    private fun index(lang: String): Mono<ServerResponse> {
        val firstSlug = docsService.firstSlug()
            ?: return ServerResponse.notFound().build()
        return ServerResponse.seeOther(URI.create("/docs/$lang/$firstSlug")).build()
    }

    fun page(request: ServerRequest): Mono<ServerResponse> {
        val fullPath = request.path().removePrefix("/docs/").trim('/')
        val lang = fullPath.substringBefore('/')
        if (Languages.entries.none { it.value == lang }) return redirectUnprefixed(fullPath)

        val path = fullPath.removePrefix(lang).trim('/')
        if (path.isEmpty()) return index(lang)

        val isMarkdown = path.endsWith(".md")
        val slug = if (isMarkdown) path.removeSuffix(".md") else path
        val page = docsService.find(slug, lang)
            ?: return ServerResponse.notFound().build()

        if (isMarkdown) {
            return ServerResponse.ok()
                .contentType(MediaType.valueOf("text/markdown;charset=UTF-8"))
                .bodyValue(page.rawMarkdown)
        }

        request.setPageLang(lang)
        return ServerResponse.ok().render(
            "docs",
            mapOf(
                "lang" to lang,
                "t" to docsStrings.forLang(lang),
                "groups" to docsService.groups(lang),
                "activeSlug" to slug,
                "page" to page
            )
        )
    }

    /** English docs used to live at /docs/{slug}; those URLs are indexed and linked from outside. */
    private fun redirectUnprefixed(path: String): Mono<ServerResponse> =
        if (docsService.find(path.removeSuffix(".md")) == null) ServerResponse.notFound().build()
        else ServerResponse.permanentRedirect(URI.create("/docs/$DEFAULT_LANG/$path")).build()
}
