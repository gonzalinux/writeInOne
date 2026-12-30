package com.gonzalinux.api

import com.gonzalinux.blogs.BlogService
import com.gonzalinux.common.BlogStrings
import com.gonzalinux.blogs.buildRobots
import com.gonzalinux.blogs.buildRss
import com.gonzalinux.blogs.buildSitemap
import com.gonzalinux.blogs.postJsonLd
import com.gonzalinux.blogs.siteJsonLd
import com.gonzalinux.common.RequestContextHolder.getUserId
import com.gonzalinux.common.SiteContextHolder.getPrefix
import com.gonzalinux.common.SiteContextHolder.getSite
import com.gonzalinux.config.setPageLang
import com.gonzalinux.domain.Languages
import com.gonzalinux.domain.site.LangConfig
import com.gonzalinux.domain.site.SiteConfig
import com.gonzalinux.domain.site.VerifyClient
import com.gonzalinux.docs.DocsService
import com.gonzalinux.utils.Utils
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.bodyToMono
import reactor.core.publisher.Mono
import kotlin.jvm.optionals.getOrNull
import java.util.Locale

@Component
class BlogsHandler(
    private val blogService: BlogService,
    private val verifyClient: VerifyClient,
    private val docsService: DocsService,
    private val blogStrings: BlogStrings,
) {

    fun index(request: ServerRequest): Mono<ServerResponse> =
        Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            val defaultLang = site.languages.firstOrNull()?.value ?: "en"
            langPostList(defaultLang, request)
        }

    fun postList(request: ServerRequest): Mono<ServerResponse> {
        return langPostList(request.pathVariable("lang"), request)
    }

    private fun langPostList(lang: String, request: ServerRequest): Mono<ServerResponse> {
        request.setPageLang(lang)
        val page = Utils.queryToInt(request.queryParam("page").getOrNull(), default = 0, min = 0)
        val tag = request.queryParam("tag").orElse(null)?.takeIf { it.isNotBlank() }
        val search = request.queryParam("search").orElse(null)?.takeIf { it.isNotBlank() }
        val sort = request.queryParam("sort").orElse(null)?.takeIf { it == "asc" }
        val size = Utils.queryToInt(request.queryParam("size").getOrNull(), default = 10, min = 1)
        return Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            val prefix = ctx.getPrefix().ifEmpty { "" }
            blogService.listPublished(site.id, lang, page, size, tag, search, sort)
                .flatMap { result ->
                    ServerResponse.ok().contentType(MediaType.TEXT_HTML)
                        .render(
                            "index", mapOf(
                                "site" to site,
                                "lang" to lang,
                                "t" to blogStrings.forLang(lang),
                                "locale" to Locale.forLanguageTag(lang),
                                "prefix" to prefix,
                                "langConfig" to site.config.forLang(lang),
                                "posts" to result.content,
                                "currentPage" to result.page,
                                "totalPages" to result.totalPages,
                                "activeTag" to tag,
                                "search" to search,
                                "activeSort" to sort,
                                "jsonLd" to siteJsonLd(
                                    site, "https://${site.domain}$prefix", lang,
                                    site.config.forLang(lang).title ?: site.name,
                                    site.config.forLang(lang).description ?: site.description
                                ),
                            )
                        )
                }
        }
    }

    fun postRoot(request: ServerRequest): Mono<ServerResponse> {
        return Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            val defaultLang = site.languages.firstOrNull()?.value ?: "en"
            postLang(defaultLang, request)
        }
    }

    fun post(request: ServerRequest): Mono<ServerResponse> {
        val lang = request.pathVariable("lang")
        return postLang(lang, request)
    }

    private fun postLang(lang: String, request: ServerRequest): Mono<ServerResponse> {
        request.setPageLang(lang)
        val slug = request.pathVariable("slug")
        return Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            val user = ctx.getUserId()
            val prefix = ctx.getPrefix().ifEmpty { "" }
            blogService.getBySlug(site.id, lang, slug, user)
                .flatMap { detail ->
                    val langSlugs = detail.allTranslations
                        .filter { it.currentVersionId != null || it.lang == lang }
                        .associate { it.lang to it.slug }
                    ServerResponse.ok().contentType(MediaType.TEXT_HTML)
                        .render(
                            if (user == null) "post" else "post_preview",
                            mapOf(
                                "site" to site,
                                "lang" to lang,
                                "t" to blogStrings.forLang(lang),
                                "locale" to Locale.forLanguageTag(lang),
                                "prefix" to prefix,
                                "langConfig" to site.config.forLang(lang),
                                "post" to detail.post,
                                "translation" to detail.translation,
                                "tags" to detail.tags,
                                "renderedBody" to detail.renderedBody,
                                "codeLanguages" to detail.codeLanguages,
                                "toc" to detail.toc,
                                "readingMinutes" to detail.readingMinutes,
                                "langSlugs" to langSlugs,
                                "jsonLd" to postJsonLd(
                                    site, "https://${site.domain}$prefix", lang,
                                    detail.post, detail.translation, detail.tags
                                )
                            )
                        )
                }
        }
    }

    fun rssRoot(request: ServerRequest): Mono<ServerResponse> =
        Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            val defaultLang = site.languages.firstOrNull()?.value ?: "en"
            langRss(defaultLang, request)
        }

    fun rss(request: ServerRequest): Mono<ServerResponse> {
        val lang = request.pathVariable("lang")
        return langRss(lang, request)
    }

    private fun langRss(lang: String, request: ServerRequest): Mono<ServerResponse> {
        return Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            blogService.listPublished(site.id, lang, 0, 20)
                .flatMap { result ->
                    val langConfig = site.config.forLang(lang)
                    val xml = buildRss(
                        siteTitle = langConfig.title ?: site.name,
                        siteDescription = langConfig.description ?: site.description ?: site.name,
                        domain = site.domain,
                        lang = lang,
                        posts = result.content,
                        prefix = ctx.getPrefix()
                    )
                    ServerResponse.ok()
                        .contentType(MediaType.valueOf("application/rss+xml;charset=UTF-8"))
                        .bodyValue(xml)
                }
        }
    }

    fun postListJson(request: ServerRequest): Mono<ServerResponse> {
        val lang = request.pathVariable("lang")
        val page = Utils.queryToInt(request.queryParam("page").getOrNull(), min = 0)
        val size = Utils.queryToInt(request.queryParam("size").getOrNull(), default = 10, min = 1, max = 100)
        val tag = request.queryParam("tag").getOrNull().takeIf { !it.isNullOrEmpty() }
        val search = request.queryParam("search").getOrNull().takeIf { !it.isNullOrEmpty() }
        val sort = request.queryParam("sort").getOrNull().takeIf { it == "asc" }
        return Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            blogService.listPublished(site.id, lang, page, size, tag, search, sort)

        }.flatMap { ServerResponse.ok().bodyValue(it) }
    }

    fun tagSearch(request: ServerRequest): Mono<ServerResponse> {
        val search = request.queryParam("search").getOrNull().takeIf { !it.isNullOrEmpty() }
        return Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            blogService.searchTags(site.id, search).collectList()
        }.flatMap { ServerResponse.ok().bodyValue(it) }
    }

    fun recordEvent(request: ServerRequest): Mono<ServerResponse> {
        val lang = request.pathVariable("lang")
        val slug = request.pathVariable("slug")
        val ip = request.headers().firstHeader("X-Forwarded-For")
            ?.split(",")?.firstOrNull()?.trim()
            ?: request.remoteAddress().orElse(null)?.address?.hostAddress ?: ""
        val ua = request.headers().firstHeader("User-Agent") ?: ""

        return request.bodyToMono<Map<String, String>>()
            .flatMap { body ->
                when (body["type"]) {
                    "view" -> Mono.deferContextual { ctx ->
                        val site = ctx.getSite()!!
                        blogService.recordView(site.id, lang, slug, ip, ua)
                            .then(ServerResponse.noContent().build())
                    }

                    else -> ServerResponse.badRequest().build()
                }
            }
    }

    fun sitemap(request: ServerRequest): Mono<ServerResponse> =
        Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            blogService.listAllForSitemap(site.id).collectList()
                .flatMap { entries ->
                    val xml = buildSitemap(site.domain, site.prefix, site.languages, entries)
                    ServerResponse.ok()
                        .contentType(MediaType.valueOf("application/xml;charset=UTF-8"))
                        .bodyValue(xml)
                }
        }

    fun robots(request: ServerRequest): Mono<ServerResponse> =
        Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            ServerResponse.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue(buildRobots(site.domain, site.prefix))
        }

    fun mainSitemap(request: ServerRequest): Mono<ServerResponse> {
        val docUrls = Languages.entries.flatMap { lang ->
            docsService.allSlugs(lang.value).map { "    <url><loc>https://writeinone.com/docs/${lang.value}/$it</loc></url>" }
        }.joinToString("\n")
        val xml = """<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
    <url><loc>https://writeinone.com/</loc></url>
    <url><loc>https://writeinone.com/es</loc></url>
$docUrls
</urlset>"""
        return ServerResponse.ok()
            .contentType(MediaType.valueOf("application/xml;charset=UTF-8"))
            .bodyValue(xml)
    }

    fun customCss(request: ServerRequest): Mono<ServerResponse> =
        Mono.deferContextual { ctx ->
            val css = ctx.getSite()!!.customCss ?: ""
            ServerResponse.ok()
                .contentType(MediaType.valueOf("text/css;charset=UTF-8"))
                .bodyValue(css)
        }

    fun verify(request: ServerRequest): Mono<ServerResponse> {
        return Mono.deferContextual { ctx ->
            val site = ctx.getSite()!!
            Mono.fromCallable { verifyClient.getToken(site.domain) ?: "No need to verify" }
        }.flatMap {
            ServerResponse.ok().bodyValue(it)
        }
    }
}

fun SiteConfig.forLang(lang: String): LangConfig = when (lang) {
    "en" -> en
    "es" -> es
    else -> LangConfig()
}
