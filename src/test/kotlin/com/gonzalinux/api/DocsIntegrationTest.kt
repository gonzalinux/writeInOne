package com.gonzalinux.api

import com.gonzalinux.docs.DocsService
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class DocsIntegrationTest {

    @LocalServerPort
    var port: Int = 0

    @Autowired
    lateinit var docsService: DocsService

    lateinit var webTestClient: WebTestClient

    @BeforeEach
    fun setup() {
        webTestClient = WebTestClient.bindToServer().baseUrl("http://localhost:$port").build()
    }

    @Test
    fun `every docs link and anchor resolves within the same language`() {
        val roots = mapOf("en" to "/docs/en", "es" to "/docs/es")
        val pages = roots.flatMap { (lang, root) -> docsService.allSlugs(lang).map { "$root/$it" to lang } }
            .associate { (path, lang) -> path to (lang to fetch(path)) }

        val broken = pages.flatMap { (path, page) ->
            val (lang, doc) = page
            doc.select("#docsRendered a[href]").map { it.attr("href") }
                .filter { it.startsWith("/") || it.startsWith("#") }
                .filterNot { href ->
                    val target = pages[href.substringBefore('#').ifEmpty { path }]
                    val anchor = href.substringAfter('#', "")
                    target != null && target.first == lang &&
                            (anchor.isEmpty() || target.second.getElementById(anchor) != null)
                }
                .map { "$path -> $it" }
        }
        assertEquals(emptyList<String>(), broken)
    }

    @Test
    fun `docs pages link to the main page and to their translation`() {
        val en = fetch("/docs/en/guides/theming")
        assertEquals("en", en.selectFirst("html")!!.attr("lang"))
        assertEquals("/", en.selectFirst(".docs-sidebar__brand")!!.attr("href"))
        assertNotNull(en.selectFirst(".docs-toolbar a[href=/docs/es/guides/theming]"))

        val es = fetch("/docs/es/guides/theming")
        assertEquals("es", es.selectFirst("html")!!.attr("lang"))
        assertEquals("/es", es.selectFirst(".docs-sidebar__brand")!!.attr("href"))
        assertNotNull(es.selectFirst(".docs-toolbar a[href=/docs/en/guides/theming]"))
        assertEquals("https://writeinone.com/docs/es/guides/theming", es.selectFirst("link[rel=canonical]")!!.attr("href"))
    }

    @Test
    fun `docs roots redirect to the first page`() {
        for ((root, lang) in mapOf("/docs" to "en", "/docs/en" to "en", "/docs/es" to "es")) {
            webTestClient.get().uri(root).exchange()
                .expectStatus().isSeeOther
                .expectHeader().location("/docs/$lang/guides/quickstart")
        }
    }

    @Test
    fun `old unprefixed urls redirect permanently to English`() {
        for (path in listOf("guides/theming", "guides/theming.md")) {
            webTestClient.get().uri("/docs/$path").exchange()
                .expectStatus().isPermanentRedirect
                .expectHeader().location("/docs/en/$path")
        }
        webTestClient.get().uri("/docs/guides/nope").exchange().expectStatus().isNotFound
    }

    @Test
    fun `raw markdown declares its charset`() {
        webTestClient.get().uri("/docs/es/guides/quickstart.md").exchange()
            .expectStatus().isOk
            .expectHeader().contentType("text/markdown;charset=UTF-8")
    }

    private fun fetch(path: String): Document =
        Jsoup.parse(
            webTestClient.get().uri(path).exchange()
                .expectStatus().isOk
                .expectBody(String::class.java)
                .returnResult().responseBody!!
        )
}
