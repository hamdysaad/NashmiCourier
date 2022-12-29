package base.shgardi.basestructure.data_layer

import android.util.Log
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.remote.deferred.DeferredDataLayerBuilder
import base.shgardi.basestructure.data_layer.remote.retrofit_call.CallDataLayerBuilder
import base.shgardi.basestructure.data_layer.remote.sequential.SequentialDataLayerImpl
import base.shgardi.basestructure.data_layer.remote.sequential.SequentialExecutionBuilder
import kotlinx.coroutines.Deferred
import retrofit2.Call
import retrofit2.Response

object DataLayerFactory {

    fun <RESPONSE : BaseResponseModel?> withCall(type: () -> Call<RESPONSE>): CallDataLayerBuilder<RESPONSE> {
        return CallDataLayerBuilder(type)
    }

    fun <RESPONSE : BaseResponseModel?> withDeferred(type: () -> Deferred<Response<RESPONSE>>): DeferredDataLayerBuilder<RESPONSE> {
        return DeferredDataLayerBuilder(type)
    }
}

private val TAG = "DataLayerFactory"
suspend fun <RESPONSE : BaseResponseModel?> remoteDataLayerOf(type: suspend () -> RESPONSE?): SequentialExecutionBuilder<RESPONSE?> =
        object : SequentialExecutionBuilder<RESPONSE?>() {
            override suspend fun run(): Resource<RESPONSE?> {
                return object : SequentialDataLayerImpl<RESPONSE?>() {
                    override suspend fun fetchData(): RESPONSE? {
                        Log.e(TAG, "fetchData: ")
                        return type.invoke()
                    }

                    override fun onFetchErrorFromBody(errorBody: String?): String? {
                        Log.e(TAG, "onFetchErrorFromBody: " + errorBody)
                        return getOnFetchErrorFromBody()?.invoke(errorBody)
                                ?: super.onFetchErrorFromBody(
                                        errorBody
                                )
                    }

                    override fun onFetchFailure(t: Throwable): DataLayerError {
                        t.printStackTrace()
                        return getOnFailure()?.invoke(t) ?: ErrorStringRes(R.string.anErrorOccured)
                    }

                    override fun onError(t: Throwable): Resource<RESPONSE?>? {
                        t.printStackTrace()
                        return getOnError()?.invoke(t)
                    }
                }.getResult()
            }
        }