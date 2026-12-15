package com.nous.customtabs

import org.json.JSONObject
import java.io.InputStream

internal object SettingsBackup {
    const val MAX_BYTES = 262144
    fun readBounded(input: InputStream): String {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            require(output.size() + count <= MAX_BYTES) { "Backup exceeds size limit" }
            output.write(buffer, 0, count)
        }
        return output.toString("UTF-8")
    }
    fun encode(p: OrbitPreferences): String = JSONObject().apply {
        put("format", "orbit-settings"); put("version", 1)
        put("browser", p.selectedBrowserPackage ?: JSONObject.NULL); put("color", p.colorScheme.name)
        put("title", p.showTitle); put("hiding", p.urlBarHiding); put("share", p.shareState)
        put("strip", p.stripTrackingParams); put("warmup", p.warmup); put("presentation", p.presentation.name)
        put("animations", p.animations); put("actions", p.actions); put("toolbar", p.secondaryToolbar)
        put("fallback", p.allowRuleFallback); put("onboarding", p.onboardingDone)
        put("downloadMode", p.downloadMode.name)
        put("expandOnScroll", p.expandOnScroll)
        put("rules", JSONObject(RuleStorage.encode(p.rules)))
    }.toString(2)
    fun decode(raw: String, self: String): OrbitPreferences {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BYTES)
        val o = JSONObject(raw)
        require(o.getString("format") == "orbit-settings" && o.getInt("version") == 1)
        val browser = if (o.isNull("browser")) null else o.getString("browser")
        require(browser == null || (browser != self && browser.length <= 255 && browser.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))))
        val mode = requireNotNull(TabPresentation.fromStored(o.getString("presentation")))
        require(mode != TabPresentation.DEFAULT && mode != TabPresentation.NATIVE)
        val rules = RuleStorage.decode(o.getJSONObject("rules").toString())
        require(rules.none { it.provider == self })
        return OrbitPreferences(browser, PreferencesRepository.ColorScheme.valueOf(o.getString("color")),
            o.getBoolean("title"), o.getBoolean("hiding"), o.getBoolean("share"), o.getBoolean("strip"),
            o.getBoolean("warmup"), mode, o.getBoolean("animations"), o.getBoolean("actions") || o.getBoolean("toolbar"),
            o.getBoolean("actions") || o.getBoolean("toolbar"), o.getBoolean("fallback"), rules, o.optBoolean("onboarding", true), DownloadMode.fromStored(o.optString("downloadMode")), if (o.has("expandOnScroll")) o.getBoolean("expandOnScroll") else true)
    }
}
