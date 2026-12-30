package com.gonzalinux.api

import com.gonzalinux.blogs.BlogService
import com.gonzalinux.common.AdminStrings
import com.gonzalinux.common.I18nStrings
import com.gonzalinux.common.RequestContextHolder.getUserId
import com.gonzalinux.config.setPageLang
import com.gonzalinux.domain.Languages
import org.springframework.core.io.ClassPathResource
import org.springframework.http.MediaType
import org.springframework.http.ResponseCookie
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.util.UriUtils
import reactor.core.publisher.Mono
import com.gonzalinux.common.BlogStrings
import java.time.Duration
import java.util.Locale

@Component
class AdminHandler(
    private val blogService: BlogService,
    private val blogStrings: BlogStrings,
    private val adminStrings: AdminStrings,
) {

    fun serve(request: ServerRequest): Mono<ServerResponse> {
        val path = request.path().trimEnd('/')
        val file = when {
            path == "/admin" -> "index.html"
            path == "/admin/login" -> return render(request, "admin/login")
            path == "/admin/register" -> return render(request, "admin/register")
            path == "/admin/invitations/accept" -> "invitation-accept.html"
            path == "/admin/service-accounts" -> "service-accounts.html"
            path.matches(Regex(".*/service-accounts/[^/]+/sites")) -> "service-account-sites.html"
            path.matches(Regex(".*/sites/[^/]+/posts/[^/]+/edit")) -> "post-form.html"
            path.matches(Regex(".*/sites/[^/]+/posts/new")) -> "post-form.html"
            path.matches(Regex(".*/sites/[^/]+/posts")) -> "post-list.html"
            path.matches(Regex(".*/sites/[^/]+/edit")) -> "site-form.html"
            path == "/admin/sites/new" -> "site-form.html"
            path.matches(Regex(".*/sites/[^/]+/style-editor")) -> "style-editor.html"
            else -> "index.html"
        }
        val resource = ClassPathResource("static/admin/$file")
        return ServerResponse.ok().contentType(MediaType.TEXT_HTML).bodyValue(resource)
    }

    /** Fills in the labels only — page data is still fetched by the browser from the JSON API. */
    private fun render(request: ServerRequest, template: String): Mono<ServerResponse> {
        val chosen = request.queryParam("lang").orElse(null)?.takeIf(::isSupported)
        val lang = chosen
            ?: request.cookies().getFirst(LANG_COOKIE)?.value?.takeIf(::isSupported)
            ?: I18nStrings.DEFAULT_LANG
        request.setPageLang(lang)
        val t = adminStrings.forLang(lang)
        val redirect = request.queryParam("redirect")
            .map { "&redirect=" + UriUtils.encode(it, Charsets.UTF_8) }.orElse("")

        val response = ServerResponse.ok().contentType(MediaType.TEXT_HTML)
        if (chosen != null) {
            response.cookie(
                ResponseCookie.from(LANG_COOKIE).value(chosen)
                    .path("/").sameSite("Lax").maxAge(Duration.ofDays(365)).build()
            )
        }
        return response.render(
            template,
            mapOf(
                "lang" to lang,
                "t" to t,
                "switchLangUrl" to "${request.path()}?lang=${t["otherLang"]}$redirect",
            )
        )
    }

    private fun isSupported(lang: String): Boolean = Languages.entries.any { it.value == lang }

    fun preview(request: ServerRequest): Mono<ServerResponse> {
        val lang = request.pathVariable("lang")
        val slug = request.pathVariable("slug")
        request.setPageLang(lang)
        val siteId = request.pathVariable("siteId").toLongOrNull()
            ?: return ServerResponse.badRequest().build()
        val versionId = request.queryParam("versionId").orElse(null)?.toLongOrNull()

        return Mono.deferContextual { ctx ->
            val userId = ctx.getUserId()!!
            blogService.getPreviewPost(siteId, userId, lang, slug, versionId)
                .flatMap { preview ->
                    val langSlugs = preview.detail.allTranslations.associate { it.lang to it.slug }
                    ServerResponse.ok().contentType(MediaType.TEXT_HTML)
                        .render(
                            "post_preview",
                            mapOf(
                                "site" to preview.site,
                                "lang" to lang,
                                "t" to blogStrings.forLang(lang),
                                "locale" to Locale.forLanguageTag(lang),
                                "prefix" to "",
                                "inlineCss" to true,
                                "langConfig" to preview.site.config.forLang(lang),
                                "post" to preview.detail.post,
                                "translation" to preview.detail.translation,
                                "tags" to preview.detail.tags,
                                "langSlugs" to langSlugs,
                                "versions" to preview.versions,
                                "selectedVersion" to preview.selectedVersion,
                                "renderedSelectedBody" to preview.renderedSelectedBody,
                                "canPublish" to preview.canPublish,
                            )
                        )
                }
        }
    }

    private companion object {
        const val LANG_COOKIE = "lang"
    }
}
