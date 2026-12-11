package com.nous.customtabs

internal data class SitePreset(val name: String, val hosts: List<String>, val packages: List<String>)

internal object SitePresets {
    val all = listOf(
        SitePreset("YouTube", listOf("youtube.com", "youtu.be"), listOf("com.google.android.youtube")),
        SitePreset("Instagram", listOf("instagram.com"), listOf("com.instagram.android")),
        SitePreset("X", listOf("x.com", "twitter.com"), listOf("com.twitter.android")),
        SitePreset("Reddit", listOf("reddit.com", "redd.it"), listOf("com.reddit.frontpage")),
        SitePreset("TikTok", listOf("tiktok.com"), listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")),
        SitePreset("Facebook", listOf("facebook.com", "fb.watch"), listOf("com.facebook.katana", "com.facebook.lite")),
        SitePreset("Spotify", listOf("open.spotify.com"), listOf("com.spotify.music")),
        SitePreset("GitHub", listOf("github.com"), listOf("com.github.android")),
        SitePreset("Google Maps", listOf("maps.google.com", "maps.app.goo.gl"), listOf("com.google.android.apps.maps")),
        SitePreset("Telegram", listOf("t.me"), listOf("org.telegram.messenger", "org.telegram.messenger.web")),
        SitePreset("WhatsApp", listOf("wa.me"), listOf("com.whatsapp", "com.whatsapp.w4b"))
    )

    // Host-bound catalog; do not match deceptive suffixes or unrelated packages.
    fun packagesForHost(host: String): List<String> {
        val normalized = RoutingPolicy.normalizeHost(host) ?: return emptyList()
        return all.filter { preset -> preset.hosts.any { normalized == it || normalized.endsWith("." + it) } }
            .flatMap { it.packages }.distinct()
    }

    // A preset never changes or shadows an existing rule silently. All aliases
    // are added together or none are written. Existing matching rules remain editable.
    fun append(existing: List<DomainRule>, preset: SitePreset, mode: TabPresentation, provider: String?,
               ids: List<String>): List<DomainRule> {
        require(preset in all && ids.size == preset.hosts.size)
        require(mode in setOf(TabPresentation.DEFAULT, TabPresentation.FULL, TabPresentation.ADAPTIVE, TabPresentation.ASK, TabPresentation.NATIVE))
        require(if (mode == TabPresentation.NATIVE) provider in preset.packages else provider == null)
        val proposed = preset.hosts.zip(ids).map { (host, id) ->
            requireNotNull(RoutingPolicy.normalize(DomainRule(id, host, true, provider = provider, presentation = mode)))
        }
        require(existing.size + proposed.size <= RoutingPolicy.MAX_RULES)
        require(proposed.none { rule -> existing.any { old ->
            RoutingPolicy.sameScope(old, rule) || RoutingPolicy.overlaps(old.copy(enabled = true), rule)
        } })
        require((existing + proposed).map { it.id }.distinct().size == existing.size + proposed.size)
        return existing + proposed
    }

    fun hasExisting(rules: List<DomainRule>, preset: SitePreset): Boolean =
        preset.hosts.any { host -> rules.any { RoutingPolicy.overlaps(it.copy(enabled = true), DomainRule("preview", host, true)) } }
}
