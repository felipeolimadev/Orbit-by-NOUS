package com.nous.customtabs

import org.json.JSONArray
import org.json.JSONObject

internal object RuleStorage {
    fun decode(value: String?): List<DomainRule> {
        if (value == null) return emptyList()
        val root = JSONObject(value)
        require(root.getInt("version") == 1)
        val array = root.getJSONArray("rules")
        require(array.length() <= RoutingPolicy.MAX_RULES)
        val rules = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            RoutingPolicy.normalize(DomainRule(item.getString("id"), item.getString("host"),
                item.getBoolean("subdomains"), item.getString("path"),
                if (item.isNull("provider")) null else item.getString("provider"),
                requireNotNull(TabPresentation.fromStored(item.getString("mode"))), item.getBoolean("enabled")))
                ?: error("Invalid routing rule")
        }
        validateUnique(rules)
        return rules
    }
    fun encode(rules: List<DomainRule>): String {
        require(rules.size <= RoutingPolicy.MAX_RULES)
        val normalized = rules.map { requireNotNull(RoutingPolicy.normalize(it)) }
        validateUnique(normalized)
        val array = JSONArray()
        normalized.forEach { r ->
            array.put(JSONObject().put("id", r.id).put("host", r.host).put("subdomains", r.includeSubdomains)
                .put("path", r.pathPrefix).put("provider", r.provider ?: JSONObject.NULL)
                .put("mode", r.presentation.name).put("enabled", r.enabled))
        }
        return JSONObject().put("version", 1).put("rules", array).toString()
    }
    private fun validateUnique(rules: List<DomainRule>) {
        require(rules.map { it.id }.distinct().size == rules.size)
        require(rules.map { Triple(it.host, it.includeSubdomains, it.pathPrefix) }.distinct().size == rules.size)
    }
}
