package base.shgardi.basestructure.data_layer.remote.execution

import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource


abstract class ExecutionBuilder<RESPONSE : BaseResponseModel?> {


    private var onFetchErrorFromBodyCall: ((String?) -> String?)? = null
    private var onFailureCall: ((Throwable?) -> DataLayerError?)? = null

    fun addOnFailure(call: ((Throwable?) -> DataLayerError?) ?): ExecutionBuilder<RESPONSE> {
        this.onFailureCall= call
        return this
    }


    fun addOnFetchErrorFromBody(call: ((String?) -> String?) ?): ExecutionBuilder<RESPONSE> {
        this.onFetchErrorFromBodyCall = call
        return this
    }

    fun getOnFetchErrorFromBody() = onFetchErrorFromBodyCall

    fun getOnFailure() = onFailureCall

   abstract fun run() : Resource<RESPONSE>





}