package com.nous.customtabs

import android.net.Uri

object UrlCleaner {
    fun clean(uri: Uri): Uri {
        val original = uri.toString()
        val cleaned = WebUrlPolicy.clean(original)
        return if (original == cleaned) uri else Uri.parse(cleaned)
    }

    fun hasTrackingParams(uri: Uri): Boolean = WebUrlPolicy.clean(uri.toString()) != uri.toString()
}
