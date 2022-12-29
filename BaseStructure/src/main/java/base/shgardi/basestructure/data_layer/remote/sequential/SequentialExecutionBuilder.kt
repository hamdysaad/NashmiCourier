package base.shgardi.basestructure.data_layer.remote.sequential

import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource


abstract class SequentialExecutionBuilder<RESPONSE : BaseResponseModel?> {


    private var onFetchErrorFromBodyCall: ((String?) -> String?)? = null
    private var onFailureCall: ((Throwable?) -> DataLayerError?)? = null
    private var onException: ((Throwable?) -> Resource<RESPONSE?>)? = null

    fun addOnFailure(call: ((Throwable?) -> DataLayerError?) ?): SequentialExecutionBuilder<RESPONSE> {
        this.onFailureCall= call
        return this
    }

    fun addOnFetchErrorFromBody(call: ((String?) -> String?) ?): SequentialExecutionBuilder<RESPONSE> {
        this.onFetchErrorFromBodyCall = call
        return this
    }

    fun addOnError(call: ((Throwable?) -> Resource<RESPONSE?>)?): SequentialExecutionBuilder<RESPONSE> {
        this.onException = call
        return this
    }

    fun getOnError() = onException

    fun getOnFetchErrorFromBody() = onFetchErrorFromBodyCall

    fun getOnFailure() = onFailureCall

    abstract suspend fun run() : Resource<RESPONSE>





}