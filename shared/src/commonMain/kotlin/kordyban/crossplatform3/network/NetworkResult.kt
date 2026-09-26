package kordyban.crossplatform3.network

sealed interface NetworkResult<out T> {
  data class Success<T>(val data: T) : NetworkResult<T>
  data class Error(val message: String) : NetworkResult<Nothing>
}

inline fun <T> NetworkResult<T>.onSuccess(action: (T) -> Unit): NetworkResult<T> {
  if (this is NetworkResult.Success) {
    action(data)
  }
  return this
}

inline fun <T> NetworkResult<T>.onFailure(action: (String) -> Unit): NetworkResult<T> {
  if (this is NetworkResult.Error) {
    action(message)
  }
  return this
}

inline fun <T, R> NetworkResult<T>.map(transform: (T) -> R): NetworkResult<R> {
  return when (this) {
    is NetworkResult.Success -> NetworkResult.Success(transform(data))
    is NetworkResult.Error -> NetworkResult.Error(message)
  }
}
