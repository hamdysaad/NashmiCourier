package base.shgardi.basestructure.data_layer.remote.deferred

import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerBuilder
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import kotlinx.coroutines.Deferred
import retrofit2.Response

class DeferredDataLayerBuilder<RESPONSE : BaseResponseModel?>(val type: () -> Deferred<Response<RESPONSE>>) : DataLayerBuilder<RESPONSE>() {

    override fun run() {
        object : CallDeferedDataLayer<RESPONSE>() {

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

            override fun fetchData(): Deferred<Response<RESPONSE>> {
                val  refreshTokenUseCase = RefreshTokenUseCase.getInstance()
                while (refreshTokenUseCase?.isRefreshingToken() == true) Thread.sleep(1 * 1000L)
                return type.invoke()
            }
        }
    }


}