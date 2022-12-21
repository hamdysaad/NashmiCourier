package base.shgardi.basestructure.data_layer

import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.R

sealed class APICallResult<out T : Any> {
    data class Success<out T : Any>(val data: T) : APICallResult<T>()
    data class Error<out T : Any>(val error: T) : APICallResult<T>()
}


fun APICallResult.Error<*>.toErrorMessage(): Int {
    return when (this.error) {
        NetworkConstants.unknownHostException -> R.string.unknown_host_exception_and_socket_timeout_exception_message
        NetworkConstants.socketTimeoutException -> R.string.unknown_host_exception_and_socket_timeout_exception_message
        NetworkConstants.sslHandshakeException -> R.string.ssl_handshake_exception_message
        NetworkConstants.clientSideError -> R.string.client_side_error_message
        NetworkConstants.serverSideError -> R.string.server_side_error_message
        NetworkConstants.forbidden -> R.string.api_query_limit_exceeded_error_message
        else -> R.string.generic_exception_and_generic_error_message
    }
}