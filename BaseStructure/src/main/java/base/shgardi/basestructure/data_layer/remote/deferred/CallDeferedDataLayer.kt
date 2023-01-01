package base.shgardi.basestructure.data_layer.remote.deferred


import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayer
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import kotlinx.coroutines.*
import retrofit2.Response

abstract class CallDeferedDataLayer<RESPONSE : BaseResponseModel?> : DataLayer<Deferred<Response<RESPONSE>>, RESPONSE>() {


    private val refreshTokenUseCase =  RefreshTokenUseCase.getInstance()
    private val authenticate : ShgardiAuthenticate? = Auth.getInstance()

    init {
        createCall()
    }

    private fun createCall() {
        call()
    }

    override fun call() {

        CoroutineScope(Dispatchers.IO).launch {
            try {
                while (refreshTokenUseCase?.isRefreshingToken() == true) delay(200L)

                val response = fetchData()?.await()
                val code = response?.code()
                if(code == 401 && authenticate?.isHasAccessTokenAndRefreshToken() == true &&  refreshTokenUseCase?.invoke()?.status == Status.SUCCESS){
                    createCall()
                    return@launch
                }
                if (response?.isSuccessful == true) {
                    val body = response.body()
                    if (body is BaseResponseModel && body.isError()) {
                        onErrorMessage(body.getMessageError())
                    } else {
                        onFetchSuccess(body)
                    }
                } else {
                    val errorBody = response?.errorBody()?.string()
                    val message = onFetchErrorFromBody(errorBody)
                    onErrorMessage(message)
                }

            } catch (e: Exception) {
                val errorMessage = onFetchFailure(Throwable(e))
                onError(errorMessage)

            }
        }
    }

}