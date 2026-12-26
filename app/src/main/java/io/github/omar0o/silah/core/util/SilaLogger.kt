package io.github.omar0o.silah.core.util

import android.util.Log
import io.github.omar0o.silah.BuildConfig

/**
 * Centralized 100% local debug logging utility for Silah.
 * Suppresses all developer logs in release builds with zero cloud/network reporting.
 */
object SilaLogger {

    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, message)
        }
    }

    fun i(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.i(tag, message)
        }
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        if (BuildConfig.DEBUG) {
            Log.w(tag, message, throwable)
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (BuildConfig.DEBUG) {
            Log.e(tag, message, throwable)
        }
    }
}
