package base.shgardi.basestructure.data_layer.remote.execution

import base.shgardi.basestructure.app_base.data.AppErrorBaseResponse
import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.google.gson.Gson
import timber.log.Timber

abstract class DataLayerExecution<CALL_TYPE , RESPONSE : BaseResponseModel?> {

    abstract  fun fetchData(): CALL_TYPE?

    abstract   fun getResult() : Resource<RESPONSE>

    open fun onFetchErrorFromBody(errorBody: String?): String? {
        Timber.e("getErrorFromBody $errorBody")
        return try {
            Gson().fromJson(errorBody  , AppErrorBaseResponse::class.java).getError()
        }catch (ex : Exception){
            "An error occurred"
        }
    }

    open fun onFetchFailure(t: Throwable): DataLayerError {
        Timber.e(t)
        return NetworkErrorHandler.getHttpExceptionError(t)

    }

}