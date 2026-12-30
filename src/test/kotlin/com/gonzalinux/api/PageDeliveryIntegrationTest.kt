package com.gonzalinux.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

/** How pages are delivered: language header, compression, and which third parties they load. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PageDeliveryIntegrationTest {

    @LocalServerPort
    var port: Int = 0

    lateinit var webTestClient: WebTestClient

    @BeforeEach
    fun setup() {
        webTestClient = WebTestClient.bindToServer().baseUrl("http://localhost:$port").build()
    }

    @Test
    fun `content-language follows the page, not the visitor's browser`() {
        val pages = mapOf(
            "/" to "en",
            "/es" to "es",
            "/docs/en/guides/theming" to "en",
            "/docs/es/guides/theming" to "es",
            "/admin/login" to "en",
            "/admin/login?lang=es" to "es",
        )
        for ((path, lang) in pages) {
            val opposite = if (lang == "es") "en-US" else "es-ES"
            val actual = webTestClient.get().uri(path).header(HttpHeaders.ACCEPT_LANGUAGE, opposite).exchange()
                .expectStatus().isOk
                .returnResult(Void::class.java).responseHeaders.getFirst(HttpHeaders.CONTENT_LANGUAGE)
            assertEquals(lang, actual, path)
        }
    }

    @Test
    fun `html is compressed when the client accepts it`() {
        // Plain JDK client: WebTestClient decompresses the body and drops the header.
        val request = HttpRequest.newBuilder(URI.create("http://localhost:$port/"))
            .header(HttpHeaders.ACCEPT_ENCODING, "gzip").build()
        val response = HttpClient.newHttpClient().use { it.send(request, HttpResponse.BodyHandlers.discarding()) }

        assertEquals("gzip", response.headers().firstValue(HttpHeaders.CONTENT_ENCODING).orElse(null))
    }

    @Test
    fun `the webfont is served by us, not by Google`() {
        val css = body("/css/common.css")
        assertFalse(css.contains("googleapis"), "Google Fonts is still referenced")

        val fonts = Regex("""\.\./(fonts/[\w-]+\.woff2)""").findAll(css).map { it.groupValues[1] }.toList()
        assertEquals(2, fonts.size)
        for (font in fonts) {
            webTestClient.get().uri("/$font").exchange()
                .expectStatus().isOk
                .expectHeader().contentType("font/woff2")
        }
    }

    @Test
    fun `analytics load on public pages but never on console pages`() {
        for (path in listOf("/", "/es", "/docs/en/guides/theming")) {
            assertTrue(body(path).contains("stats.gonzalo-leon.site"), path)
        }
        // Console URLs can carry invitation and password-reset tokens.
        for (path in listOf("/admin/login", "/admin/register")) {
            assertFalse(body(path).contains("stats.gonzalo-leon.site"), path)
        }
    }

    @Test
    fun `landing and register pages link to the legal pages in their own language`() {
        val pages = mapOf(
            "/" to "en", "/es" to "es",
            "/admin/register" to "en", "/admin/register?lang=es" to "es",
        )
        for ((path, lang) in pages) {
            val html = body(path)
            for (page in listOf("privacy", "terms")) {
                val url = "/docs/$lang/legal/$page"
                assertTrue(html.contains("href=\"$url\""), "$path should link to $url")
                webTestClient.get().uri(url).exchange().expectStatus().isOk
            }
        }
    }

    private fun body(path: String): String =
        webTestClient.get().uri(path).exchange()
            .expectStatus().isOk
            .expectBody(String::class.java)
            .returnResult().responseBody!!
}
