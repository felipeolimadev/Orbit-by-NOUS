package com.nous.customtabs

import android.content.Context
import android.content.Intent
import android.net.Uri

internal object FolioBridge {
    const val PACKAGE = "com.felipeserver.nous_readitlater"
    private fun send(uri: Uri) = Intent(Intent.ACTION_SEND).setType("text/plain")
        .setPackage(PACKAGE).putExtra(Intent.EXTRA_TEXT, uri.toString())
    fun available(context: Context): Boolean =
        context.packageManager.queryIntentActivities(Intent(Intent.ACTION_SEND).setType("text/plain").setPackage(PACKAGE), 0)
            .any { it.activityInfo?.let { a -> a.exported && a.enabled && a.applicationInfo.enabled && a.packageName == PACKAGE } == true }
    fun open(context: Context, uri: Uri): Boolean {
        if (!WebUrlPolicy.isValid(uri.toString()) || !available(context)) return false
        return runCatching { context.startActivity(send(uri)); true }.getOrDefault(false)
    }
}
