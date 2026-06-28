package com.raman.verma.tripmmapp.core.data.result

sealed interface DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>
    data class Failure(val message: String, val throwable: Throwable? = null) : DataResult<Nothing>
}