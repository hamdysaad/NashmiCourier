package base.shgardi.basestructure.data_layer.remote.call_with_current_scope

import base.shgardi.basestructure.data_layer.BaseResponseModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource


abstract class SuspendDataLayerBuilder<RESPONSE : BaseResponseModel?> {


    private var onFetchErrorFromBodyCall: ((String?) -> String?)? = null
    private var onFailureCall: ((Throwable?) -> DataLayerError?)? = null

    fun addOnFailure(call: ((Throwable?) -> DataLayerError?) ?): SuspendDataLayerBuilder<RESPONSE> {
        this.onFailureCall= call
        return this
    }


    fun addOnFetchErrorFromBody(call: ((String?) -> String?) ?): SuspendDataLayerBuilder<RESPONSE> {
        this.onFetchErrorFromBodyCall = call
        return this
    }

    fun getOnFetchErrorFromBody() = onFetchErrorFromBodyCall

    fun getOnFailure() = onFailureCall

   abstract suspend fun run() : Resource<RESPONSE>





}