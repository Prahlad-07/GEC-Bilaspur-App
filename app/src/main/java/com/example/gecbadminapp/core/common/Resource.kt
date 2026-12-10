/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-01-15
 */
package com.example.gecbadminapp.core.common

import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.transform

sealed interface Resource<out T> {

    data object Loading : Resource<Nothing>

    data class Success<T>(val data: T) : Resource<T>

    data class Error(val message: String?, val cause: Throwable? = null) : Resource<Nothing>
}

fun <T> Flow<T>.asResource(): Flow<Resource<T>> =
    map<T, Resource<T>> { Resource.Success(it) }
        .onStart { emit(Resource.Loading) }
        .catch { emit(Resource.Error(it.message, it)) }

fun <T> Flow<Resource<T>>.retainLastSuccess(): Flow<Resource<T>> {
    val lastSuccess = AtomicReference<Resource.Success<T>?>(null)
    return transform { resource ->
        when (resource) {
            is Resource.Success -> lastSuccess.set(resource)
            is Resource.Error -> lastSuccess.set(null)
            Resource.Loading -> Unit
        }
        emit(if (resource is Resource.Loading) lastSuccess.get() ?: resource else resource)
    }
}
