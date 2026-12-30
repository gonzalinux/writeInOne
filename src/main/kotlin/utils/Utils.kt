package com.gonzalinux.utils

import org.jsoup.nodes.Element
import java.text.Normalizer

object Utils {

    fun queryToInt(query: String?, default: Int = 0, min: Int = Int.MIN_VALUE, max: Int = Int.MAX_VALUE): Int {
        val number = if (query.isNullOrBlank()) {
            default
        } else {
            query.toIntOrNull() ?: default
        }
        return number.coerceIn(min, max)
    }

    /** Gives every h2/h3 under [root] an anchor id made from its text, numbering repeats. */
    fun addHeadingIds(root: Element) {
        val used = mutableSetOf<String>()
        root.select("h2, h3").forEach { h ->
            val base = slugify(h.text()).ifEmpty { "section" }
            var id = base
            var n = 2
            while (!used.add(id)) id = "$base-${n++}"
            h.attr("id", id)
        }
    }

    private fun slugify(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
}
