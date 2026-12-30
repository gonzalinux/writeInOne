package com.gonzalinux.api

import com.gonzalinux.common.I18nStrings
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

/**
 * UI strings for the console. Templates receive the current language's map as `t` (`${t['auth.logIn']}`);
 * `fragments/admin :: head` also exposes it to page scripts as `window.ADMIN_T`.
 */
@Component
class AdminStrings(objectMapper: ObjectMapper) : I18nStrings(objectMapper, "i18n/admin.json")
