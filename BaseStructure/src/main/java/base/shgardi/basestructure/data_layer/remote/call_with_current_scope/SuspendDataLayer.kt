package base.shgardi.basestructure.data_layer.remote.call_with_current_scope

import base.shgardi.basestructure.data_layer.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

abstract class SuspendDataLayer<RESPONSE : BaseResponseModel?> : DataLayer<Call<RESPONSE>  , RESPONSE>() {


    init {
        createCall()
    }

    private fun createCall() {
        call()
    }


     override fun call() {

         try {
             val response = fetchData()?.execute()

             if (response?.isSuccessful == true) {

                 val body = response.body()

                 if (body is BaseResponseModel && body.isError()) {
                     onErrorMessage(body.getMessageError())
                 } else {
                     onFetchSuccess(body)
                 }

             } else {

                 val errorBody = response?.errorBody()?.string()

                 val message =  onFetchErrorFromBody(errorBody)

                 onErrorMessage(message)
             }
         }catch (ex : Exception){
             val errorMessage =  onFetchFailure(Throwable(ex))
             onError(errorMessage)
         }
    }

}