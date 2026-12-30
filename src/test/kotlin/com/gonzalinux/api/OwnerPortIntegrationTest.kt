package com.gonzalinux.api

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient

/**
 * The owner dashboard has no authentication: being reachable only on the management port is its sole
 * protection, so it must never be served on the public app port.
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["management.server.port=0"]
)
@ActiveProfiles("test")
class OwnerPortIntegrationTest {

    @LocalServerPort
    var appPort: Int = 0

    @Value("\${local.management.port}")
    var managementPort: Int = 0

    private fun client(port: Int): WebTestClient =
        WebTestClient.bindToServer().baseUrl("http://localhost:$port")
            .codecs { it.defaultCodecs().maxInMemorySize(5 * 1024 * 1024) }
            .build()

    @Test
    fun `dashboard is not served on the app port`() {
        client(appPort).get().uri("/owner").exchange().expectStatus().isNotFound
    }

    @Test
    fun `site verification is not served on the app port`() {
        client(appPort).post().uri("/owner/sites/-1/verify").exchange().expectStatus().isNotFound
    }

    @Test
    fun `dashboard is served on the management port`() {
        client(managementPort).get().uri("/owner").exchange().expectStatus().isOk
    }

    @Test
    fun `site verification is served on the management port`() {
        client(managementPort).post().uri("/owner/sites/-1/verify").exchange().expectStatus().isSeeOther
    }
}
