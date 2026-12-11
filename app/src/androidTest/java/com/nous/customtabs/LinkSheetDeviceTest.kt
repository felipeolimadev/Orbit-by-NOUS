package com.nous.customtabs

import android.content.Intent
import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.core.net.toUri
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

class LinkSheetDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun sharedLinkShowsActualContextualSheet() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, LinkToolsActivity::class.java)
            .setAction(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "https://example.com/?utm_source=test")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ActivityScenario.launch<LinkToolsActivity>(intent).use {
            compose.waitUntil(10_000) {
                compose.onAllNodes(androidx.compose.ui.test.hasTestTag("orbit_link_sheet_header")).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("orbit_link_sheet_header").assertIsDisplayed()
        }
    }

    @Test fun dockPendingIntentDoesNotBringMainTaskForward() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext.applicationContext as NousApplication
        val repo = app.container.preferences
        val before = runBlocking { repo.snapshot().actions }
        val sheet = AtomicReference<LinkToolsActivity?>()
        val callbacks = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, state: Bundle?) {
                if (activity is LinkToolsActivity) sheet.set(activity)
            }
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        }
        runBlocking { repo.setActions(true) }
        app.registerActivityLifecycleCallbacks(callbacks)
        try {
            ActivityScenario.launch(MainActivity::class.java).use { main ->
                var mainTask = -1
                main.onActivity { activity ->
                    mainTask = activity.taskId
                    val callback = TabLauncher.pending(activity, OrbitActionActivity.DOCK)
                    callback.send(activity, 0, Intent().setData("https://example.com/article".toUri())
                        .putExtra(androidx.browser.customtabs.CustomTabsIntent.EXTRA_REMOTEVIEWS_CLICKED_ID, R.id.orbit_toolbar_more))
                }
                compose.waitUntil(10_000) { sheet.get() != null }
                compose.waitUntil(10_000) {
                    compose.onAllNodes(androidx.compose.ui.test.hasTestTag("orbit_link_sheet_header")).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithTag("orbit_link_sheet_header").assertIsDisplayed()
                instrumentation.runOnMainSync {
                    val active = sheet.get()
                    assertNotNull(active)
                    assertNotEquals(mainTask, requireNotNull(active).taskId)
                    active.finish()
                }
            }
        } finally {
            instrumentation.runOnMainSync { sheet.get()?.finish() }
            app.unregisterActivityLifecycleCallbacks(callbacks)
            runBlocking { repo.setActions(before) }
        }
    }
}
