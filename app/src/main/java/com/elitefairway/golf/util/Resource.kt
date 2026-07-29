package com.elitefairway.golf.util

/**
 * A generic wrapper describing the outcome of an operation that can succeed or fail.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}
