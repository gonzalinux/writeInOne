package com.gonzalinux.blogs

import com.gonzalinux.common.I18nStrings
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

/**
 * UI strings for the public blog. Templates receive the current language's map as `t` (`${t['search']}`);
 * `layout :: head` also exposes it to page scripts as `window.BLOG_T`.
 */
@Component
class BlogStrings(objectMapper: ObjectMapper) : I18nStrings(objectMapper, "i18n/blog.json")
