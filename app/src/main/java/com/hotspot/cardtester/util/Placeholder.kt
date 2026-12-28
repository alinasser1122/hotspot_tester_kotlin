package com.hotspot.cardtester.util

import java.net.URI

/**
 * Placeholder handling inside URLs.
 *
 * Supported forms (the variable name inside the markers is replaced by the current card value):
 *   - `@CARD@`  → primary syntax (at signs)
 *   - `/CARD/`  → also accepted (uppercase name between slashes), e.g.
 *     `http://<host>/login?username=@CARD@&password=/CARD/`
 */
object Placeholder {
    // Accepts @CARD@, @512304079@, @USER_1@ … (letters or digits, 1–24 chars).
    private val atRegex = Regex("@([A-Za-z0-9][A-Za-z0-9_]{0,23})@")
    private val slashRegex = Regex("/([A-Z0-9][A-Z0-9_]{0,23})/")

    fun contains(template: String): Boolean =
        atRegex.containsMatchIn(template) || slashRegex.containsMatchIn(template)

    fun find(template: String): String? =
        atRegex.find(template)?.value ?: slashRegex.find(template)?.value

    fun replace(template: String, value: String): String {
        // Percent-encode the value (UTF-8) so any character (Arabic letters, spaces, symbols…)
        // keeps the URL valid; plain ASCII card values (e.g. digits and '-') stay unchanged.
        val encoded = java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20")
        var out = atRegex.replace(template) { encoded }
        out = slashRegex.replace(out) { encoded }
        // Never leak stray '@' delimiters into the final request URL.
        out = out.replace("@", "")
        return out
    }

    fun isValidHttpUrl(url: String): Boolean = try {
        val uri = URI(url.trim())
        val scheme = uri.scheme?.lowercase()
        (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
    } catch (e: Exception) {
        false
    }

    /** scheme://host/path — strips query/fragment so credentials never reach the logs. */
    fun endpointMasked(url: String): String =
        url.trim().substringBefore('?').substringBefore('#')
}
