package com.nous.customtabs

internal object DispatchPolicy {
    fun choose(self: String, selected: String?, validated: List<String>): String? {
        val allowed = validated.filter { it.isNotBlank() && it != self }.distinct().sorted()
        return selected?.takeIf { it in allowed } ?: allowed.firstOrNull()
    }
}
