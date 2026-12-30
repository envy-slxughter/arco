package com.envyslxughter.arco.data

import android.content.Context

/**
 * A one-time notice for people who had the app under its old package
 * (com.envyslxughter.arco, up to 1.4.1). Arco is com.envyslxughter.arco from 1.5.0, so
 * to Android it is a separate app: it installs beside the old one and starts
 * empty, and nothing carries over on its own. The notice points at Export data
 * in the old app and Import data here.
 */
object OldAppNotice {

    private const val OLD_PACKAGE = "com.envyslxughter.arco"
    private const val NEW_PACKAGE = "com.envyslxughter.arco"
    private const val PREFS = "dial_old_app_notice"
    private const val KEY_SEEN = "seen"

    /** Only in Arco itself, only while the old app is installed, and only until it has been answered. */
    fun shouldShow(context: Context): Boolean {
        if (context.packageName != NEW_PACKAGE) return false
        if (context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SEEN, false)) return false
        return runCatching { context.packageManager.getPackageInfo(OLD_PACKAGE, 0) }.isSuccess
    }

    fun markSeen(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SEEN, true).apply()
    }
}
