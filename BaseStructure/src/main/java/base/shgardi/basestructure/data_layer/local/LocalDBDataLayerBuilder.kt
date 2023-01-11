package base.shgardi.basestructure.data_layer.local

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerBuilder
import base.shgardi.basestructure.data_layer.DataLayerError

class LocalDBDataLayerBuilder<RESPONSE : BaseResponseModel?>(val type: () -> LiveData<RESPONSE>) :
    DataLayerBuilder<RESPONSE>() {

    override fun run() {
        object : LocalDBDataLayer<RESPONSE>() {

            override fun fetchData(): LiveData<RESPONSE>? {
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