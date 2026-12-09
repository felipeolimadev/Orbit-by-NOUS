package com.nous.customtabs

internal object PolicyCases {
    val cleaning = listOf(
        "https://example.com/a?utm_source=x&a=%2f+%20&a=2&flag&empty=&si=1&ref=2#frag%20x" to "https://example.com/a?a=%2f+%20&a=2&flag&empty=&si=1&ref=2#frag%20x",
        "https://example.com/?utm_source=x#fragment" to "https://example.com/#fragment",
        "https://example.com/?a=1&&gclid=2&" to "https://example.com/?a=1&&",
        "https://example.com/?a=%2F&b=+&origin=x&source=y&referrer=z" to "https://example.com/?a=%2F&b=+&origin=x&source=y&referrer=z",
        "https://example.com/?X-Amz-Signature=abc&utm_source=x" to "https://example.com/?X-Amz-Signature=abc&utm_source=x",
        "https://example.com/?signature=abc&fbclid=x" to "https://example.com/?signature=abc&fbclid=x",
        "https://example.com/?%73ig=abc&fbclid=x" to "https://example.com/?%73ig=abc&fbclid=x",
        "https://example.com/oauth/callback?utm_source=x" to "https://example.com/oauth/callback?utm_source=x",
        "https://example.com/?a=1;b=2&fbclid=x" to "https://example.com/?a=1;b=2&fbclid=x",
        "https://example.com/?access_token=abc&utm_source=x" to "https://example.com/?access_token=abc&utm_source=x",
        "https://example.com/?" to "https://example.com/?",
        "https://example.com/#?utm_source=x" to "https://example.com/#?utm_source=x",
        "https://example.com/?UTM_SOURCE=x&flag" to "https://example.com/?flag",
        "https://example.com/?fbclid=x&" to "https://example.com/?",
        "https://example.com/?sv=1&sig=abc&gclid=x" to "https://example.com/?sv=1&sig=abc&gclid=x"
    )
    val valid = listOf("https://example.com", "http://localhost:8080/a", "https://[::1]/", "https://xn--bcher-kva.example/", "https://example.com/a?flag&empty=")
    val invalid = listOf("https:example.com", "https:///foo", "https://", "file:///etc/passwd", "javascript:alert(1)", "content://example.com", "https://user@example.com", "https://bad_host/", "https://example.com:99999/", "https://example.com:/", "https://example.com/a b", "https://example.com/%zz", "https://example.com\\evil", "//example.com")
    fun run(): Int {
        cleaning.forEachIndexed { index, (raw, expected) -> check(WebUrlPolicy.clean(raw) == expected) { "Cleaning case " + index } }
        valid.forEachIndexed { index, raw -> check(WebUrlPolicy.isValid(raw)) { "Valid URL case " + index } }
        invalid.forEachIndexed { index, raw -> check(!WebUrlPolicy.isValid(raw)) { "Invalid URL case " + index } }
        val self = "com.nous.customtabs"
        check(DispatchPolicy.choose(self, self, listOf(self)) == null)
        check(DispatchPolicy.choose(self, "b", listOf("a", "b", "b", self)) == "b")
        check(DispatchPolicy.choose(self, "missing", listOf("z", "a", self)) == "a")
        check(DispatchPolicy.choose(self, null, emptyList()) == null)
        check(DispatchPolicy.choose(self, null, listOf("", self, "z")) == "z")
        return cleaning.size + valid.size + invalid.size + 5
    }
}
