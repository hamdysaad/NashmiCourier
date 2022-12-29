package base.shgardi.basestructure.data_layer.remote.sequential

import base.shgardi.basestructure.app_base.data.AppErrorBaseResponse
import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.google.gson.Gson
import timber.log.Timber

abstract class SequentialDataLayer<CALL_TYPE , RESPONSE : BaseResponseModel?> {

    abstract suspend fun fetchData(): CALL_TYPE?

    abstract suspend  fun getResult() : Resource<RESPONSE>

    open fun onFetchErrorFromBody(errorBody: String?): String? {
        Timber.e("getErrorFromBody $errorBody")
        return try {
            Gson().fromJson(errorBody  , AppErrorBaseResponse::class.java).getError()
        }catch (ex : Exception){
            ex.printStackTrace()
            "An error occurred"
        }
    }

    open fun onFetchFailure(t: Throwable): DataLayerError {
        Timber.e(t)
        return NetworkErrorHandler.getHttpExceptionError(t)

    }


    open fun onError(t: Throwable): Resource<RESPONSE>? {
        return null

    }
}