/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-01-16
 */
package com.example.gecbadminapp.core.common

import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        Result.failure(exception)
    }
