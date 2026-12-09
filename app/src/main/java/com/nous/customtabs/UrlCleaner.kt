package com.nous.customtabs

import android.net.Uri
import androidx.core.net.toUri

object UrlCleaner {
    fun clean(uri: Uri): Uri {
        val original = uri.toString()
        val cleaned = WebUrlPolicy.clean(original)
        return if (original == cleaned) uri else cleaned.toUri()
    }

    fun hasTrackingParams(uri: Uri): Boolean = WebUrlPolicy.clean(uri.toString()) != uri.toString()
}
