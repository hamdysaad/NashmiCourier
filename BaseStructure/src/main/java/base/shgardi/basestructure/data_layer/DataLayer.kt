package base.shgardi.basestructure.data_layer

import base.shgardi.basestructure.app_base.data.AppErrorBaseResponse
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.google.gson.Gson
import timber.log.Timber

abstract class DataLayer<CALL_TYPE , RESPONSE : BaseResponseModel?> {


    abstract fun fetchData(): CALL_TYPE?


    abstract fun onFetchSuccess(response: RESPONSE?)

    abstract fun onError(messageError: DataLayerError)


    abstract fun call()

    fun onErrorMessage(messageError: Int) {
         onError(ErrorStringRes(messageError))
    }


    fun onErrorMessage(messageError: String?) {
         onError(ErrorString(messageError))
    }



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