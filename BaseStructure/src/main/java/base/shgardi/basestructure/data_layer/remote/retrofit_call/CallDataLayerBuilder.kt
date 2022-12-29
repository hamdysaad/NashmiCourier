package base.shgardi.basestructure.data_layer.remote.retrofit_call

import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerBuilder
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import kotlinx.coroutines.delay
import retrofit2.Call

class CallDataLayerBuilder<RESPONSE : BaseResponseModel?>(val type: () -> Call<RESPONSE>) : DataLayerBuilder<RESPONSE>() {

    override fun run() {
        object : CallDataLayer<RESPONSE>() {

            override fun fetchData(): Call<RESPONSE>? {
                return type.invoke()
            }

            override fun onFetchSuccess(response: RESPONSE?) {
                onSuccessCall?.invoke(response)
            }

            override fun onError(messageError: DataLayerError) {
                onErrorCall?.invoke(messageError)
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                return onFetchErrorFromBodyCall?.invoke(errorBody) ?: super.onFetchErrorFromBody(
                    errorBody
                )
            }

            override fun onFetchFailure(t: Throwable): DataLayerError {
                return onFailureCall?.invoke(t) ?: super.onFetchFailure(t)
            }
        }
    }




}