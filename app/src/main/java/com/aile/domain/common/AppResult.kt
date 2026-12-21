package com.aile.domain.common

import kotlinx.coroutines.CancellationException

sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Error(val exception: Throwable) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Error -> this
}

inline fun <T, R> AppResult<T>.fold(
    onSuccess: (T) -> R,
    onError: (Throwable) -> R
): R = when (this) {
    is AppResult.Success -> onSuccess(data)
    is AppResult.Error -> onError(exception)
}

inline fun <T> runResultCatching(block: () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (cancellationException: CancellationException) {
    // Preserve structured concurrency cancellation instead of treating it as a domain error.
    throw cancellationException
} catch (exception: Exception) {
    AppResult.Error(exception)
}
