package com.gonzalinux.docs

import com.gonzalinux.common.I18nStrings.Companion.DEFAULT_LANG
import com.gonzalinux.domain.Languages
import com.gonzalinux.utils.Utils
import com.vladsch.flexmark.html.HtmlRenderer
import com.vladsch.flexmark.parser.Parser
import org.jsoup.Jsoup
import org.springframework.core.io.support.ResourcePatternResolver
import org.springframework.stereotype.Service

data class DocPage(
    val slug: String,
    val group: String,
    val groupLabel: String,
    val order: Int,
    val title: String,
    val description: String?,
    val renderedHtml: String,
    val rawMarkdown: String
)

data class DocGroup(val name: String, val label: String, val order: Int, val pages: List<DocPage>)

@Service
class DocsService(
    private val mdParser: Parser,
    private val mdRenderer: HtmlRenderer,
    private val resourceResolver: ResourcePatternResolver
) {

    private val groupsByLang: Map<String, List<DocGroup>>

    init {
        groupsByLang = Languages.entries.associate { it.value to loadGroups(it.value) }

        val expected = allSlugs().toSet()
        groupsByLang.keys.forEach { lang ->
            val slugs = allSlugs(lang).toSet()
            check(slugs == expected) {
                "docs: '$lang' pages differ from '$DEFAULT_LANG': ${(slugs - expected) + (expected - slugs)}"
            }
        }
    }

    private fun loadGroups(lang: String): List<DocGroup> =
        resourceResolver.getResources("classpath:docs/$lang/**/*.md")
            .map { resource ->
                val relativePath = resource.url.toString()
                    .substringAfterLast("/docs/$lang/")
                    .removeSuffix(".md")
                val raw = resource.inputStream.bufferedReader().use { it.readText() }
                val (groupOrder, group) = splitOrderPrefix(relativePath.substringBefore('/'))
                val (order, fileName) = splitOrderPrefix(relativePath.substringAfterLast('/'))
                val title = raw.lineSequence().firstOrNull { it.startsWith("# ") }
                    ?.removePrefix("# ")?.trim()
                    ?: humanize(fileName)

                DocPage(
                    slug = "$group/$fileName",
                    group = group,
                    groupLabel = humanize(group),
                    order = order,
                    title = title,
                    description = extractDescription(raw),
                    renderedHtml = render(raw),
                    rawMarkdown = raw
                ) to groupOrder
            }
            .sortedWith(compareBy({ it.first.order }, { it.first.title }))
            .groupBy { (page, groupOrder) -> Triple(page.group, page.groupLabel, groupOrder) }
            .map { (key, groupPages) -> DocGroup(key.first, key.second, key.third, groupPages.map { it.first }) }
            .sortedWith(compareBy({ it.order }, { it.label }))

    fun groups(lang: String = DEFAULT_LANG): List<DocGroup> = groupsByLang.getValue(lang)

    fun find(slug: String, lang: String = DEFAULT_LANG): DocPage? =
        groups(lang).flatMap { it.pages }.find { it.slug == slug.trim('/') }

    fun firstSlug(): String? = groups().firstOrNull()?.pages?.firstOrNull()?.slug

    fun allSlugs(lang: String = DEFAULT_LANG): List<String> = groups(lang).flatMap { it.pages }.map { it.slug }

    private fun render(markdown: String): String {
        val doc = Jsoup.parseBodyFragment(mdRenderer.render(mdParser.parse(markdown)))
        doc.outputSettings().prettyPrint(false)
        Utils.addHeadingIds(doc.body())
        return doc.body().html()
    }

    /**
     * First paragraph after the title heading, used as the page's meta description.
     * Stops at the next heading, code fence, or blank line following collected text.
     */
    private fun extractDescription(raw: String): String? {
        val lines = raw.lineSequence().iterator()
        var pastTitle = false
        val paragraph = StringBuilder()
        while (lines.hasNext()) {
            val line = lines.next()
            if (!pastTitle) {
                if (line.startsWith("# ")) pastTitle = true
                continue
            }
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("```")) {
                if (paragraph.isNotEmpty()) break else continue
            }
            if (paragraph.isNotEmpty()) paragraph.append(' ')
            paragraph.append(trimmed)
        }
        if (paragraph.isEmpty()) return null
        val plain = paragraph.toString()
            .replace(Regex("\\[([^]]+)]\\([^)]+\\)"), "$1")
            .replace(Regex("[`*_]"), "")
        return if (plain.length > 160) plain.take(157).trimEnd() + "…" else plain
    }

    /**
     * Strips an optional leading "N-" ordering prefix (e.g. "1-quickstart" -> 1 to "quickstart").
     * Segments without a numeric prefix sort after ordered ones, alphabetically.
     */
    private fun splitOrderPrefix(segment: String): Pair<Int, String> {
        val match = Regex("^(\\d+)-(.+)$").find(segment)
        return if (match != null) match.groupValues[1].toInt() to match.groupValues[2]
        else Int.MAX_VALUE to segment
    }

    private fun humanize(name: String): String =
        if (name.equals("api", ignoreCase = true)) "API"
        else name.split('-', '_').joinToString(" ") { it.replaceFirstChar(Char::uppercase) }
}
