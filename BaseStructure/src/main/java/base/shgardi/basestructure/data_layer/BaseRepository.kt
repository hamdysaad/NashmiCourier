package base.shgardi.basestructure.data_layer

import base.shgardi.basestructure.App
import base.shgardi.basestructure.NetworkConstants.forbidden
import base.shgardi.basestructure.NetworkConstants.genericError
import base.shgardi.basestructure.NetworkConstants.genericException
import base.shgardi.basestructure.NetworkConstants.serverSideError
import base.shgardi.basestructure.NetworkConstants.socketTimeoutException
import base.shgardi.basestructure.NetworkConstants.sslHandshakeException
import base.shgardi.basestructure.NetworkConstants.successWithoutBody
import base.shgardi.basestructure.NetworkConstants.unknownHostException
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.google.gson.Gson
import kotlinx.coroutines.delay
import retrofit2.Response
import timber.log.Timber
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

//TODO need to be refactored
@Deprecated("Don't use any more, please use kotlin coroutines")
open class BaseRepository(
    private val authenticate: ShgardiAuthenticate,
    private val app: App
) {

    protected suspend fun <T : Any> callApi(call: suspend () -> Response<T>): Any {

        try {
            while (RefreshTokenUseCase.getInstance()?.isRefreshingToken() == true) delay(200L)
            val response = call.invoke()
            if (response.isSuccessful) {
                response.body()?.let { apiResponse ->
                    return APICallResult.Success(apiResponse) //a.k.a 200
                } ?: run {
                    return APICallResult.Success(successWithoutBody) //a.k.a 204
                }
            } else {

                val code = response.code()
                when {
                    code == 400 && code in 404..450 -> {
                        val gson = Gson()
                        val stringToParse = response.errorBody()?.string()
                        val errorObject =
                            gson.fromJson(stringToParse, YourResponseClass::class.java)
                        errorObject.message
                        return APICallResult.Error(errorObject.message)
                    }
                    code == 403 -> APICallResult.Error(forbidden)
                    code == 401 && authenticate.isLoggedIn() -> {
                        val refreshResult = RefreshTokenUseCase.getInstance()!!.invoke()
                        if (refreshResult.status == Status.ERROR)
                            logout()
                        if (refreshResult.status == Status.SUCCESS && refreshResult.data != null) {
                            return callApi(call)
                        } else
                            return APICallResult.Error(serverSideError)
                    }
                    code in 500..598 -> APICallResult.Error(serverSideError)
                }
            }

        } catch (exception: Exception) {

            Timber.d("error_exception    ${exception.localizedMessage}")

            return when (exception) {
                is UnknownHostException -> APICallResult.Error(
                    unknownHostException
                )
                is SocketTimeoutException -> APICallResult.Error(socketTimeoutException)
                is SSLHandshakeException -> APICallResult.Error(sslHandshakeException)
                else -> APICallResult.Error(genericException)
            }
        }

        return APICallResult.Error(genericError)
    }

    private fun logout() {
        app.getLogoutCallback().onLogout()
    }

    class YourResponseClass {
        val message: String = ""
    }

    companion object {
        val TAG = BaseRepository::class.java.name
    }

}