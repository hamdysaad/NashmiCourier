package base.shgardi.basestructure.data_layer.remote.retrofit_call

import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayer
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

abstract class CallDataLayer<RESPONSE : BaseResponseModel?> :
    DataLayer<Call<RESPONSE>, RESPONSE>() {

    private val refreshTokenUseCase =  RefreshTokenUseCase.getInstance()
    private val authenticate : ShgardiAuthenticate? = Auth.getInstance()
    init {
        createCall()
    }

    private fun createCall() {
        CoroutineScope(Dispatchers.IO).launch {
            call()
        }
    }

    override fun call() {
        while (refreshTokenUseCase?.isRefreshingToken() == true) Thread.sleep(200L)
        fetchData()?.enqueue(object : Callback<RESPONSE> {
            override fun onFailure(call: Call<RESPONSE>, t: Throwable) {
                val errorMessage =  onFetchFailure(t)
                onError(errorMessage)
            }

            override fun onResponse(call: Call<RESPONSE>, response: Response<RESPONSE>) {

                CoroutineScope(Dispatchers.IO).launch {
                    val code = response.code()
                    if(code == 401 && authenticate?.isHasAccessTokenAndRefreshToken() == true && RefreshTokenUseCase.getInstance()?.invoke()?.status == Status.SUCCESS){
                        createCall()
                        return@launch
                    }
                }

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body is BaseResponseModel && body.isError()) {
                        onErrorMessage(body.getMessageError())
                    } else {
                        onFetchSuccess(body)
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val message = onFetchErrorFromBody(errorBody)
                    onErrorMessage(message)
                }
            }
        })
    }


}