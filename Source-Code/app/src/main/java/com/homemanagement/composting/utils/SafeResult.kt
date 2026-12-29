package com.homemanagement.composting.utils

import kotlinx.coroutines.CancellationException

/**
 * Runs [block] inside a [Result], re-throwing [CancellationException] so
 * structured coroutine cancellation is never swallowed as a false error.
 */
suspend inline fun <T> safeSuspendRunCatching(crossinline block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        Result.failure(t)
    }

/**
 * Converts low-level database or I/O exceptions into user-friendly messages
 * without exposing raw stack traces or hiding real failures.
 */
fun Throwable.toFriendlyMessage(fallback: String): String {
    val msg = message?.trim().orEmpty()
    if (msg.isNotEmpty() &&
        !msg.contains("SQLite", ignoreCase = true) &&
        !msg.contains("Exception", ignoreCase = true) &&
        !msg.contains("ClassCast", ignoreCase = true) &&
        msg.length <= 140
    ) {
        return msg
    }
    return fallback
}
