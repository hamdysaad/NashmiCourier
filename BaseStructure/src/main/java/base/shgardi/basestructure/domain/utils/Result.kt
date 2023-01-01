package base.shgardi.basestructure.domain.utils

sealed class Result<out T : Any> {
    class Success<out T : Any>(val data: T) : Result<T>()
    class Failure(val exception: Throwable) : Result<Nothing>()
}