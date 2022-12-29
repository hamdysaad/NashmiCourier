package base.shgardi.basestructure.data_layer



abstract class DataLayerBuilder<RESPONSE :BaseResponseModel?> {


      var onErrorCall: ((DataLayerError?) -> Unit) ?= null
      var onSuccessCall: ((RESPONSE?) -> Unit) ?= null

    var onFetchErrorFromBodyCall: ((String?) -> String?)? = null
    var onFailureCall: ((Throwable?) -> DataLayerError?)? = null

    fun  addOnSuccess(call: ((RESPONSE?) -> Unit)?): DataLayerBuilder<RESPONSE> {
        this.onSuccessCall = call
        return this
    }

    fun addOnFailure(call: ((Throwable?) -> DataLayerError?) ?): DataLayerBuilder<RESPONSE> {
        this.onFailureCall= call
        return this
    }

    fun addOnError(call: ((DataLayerError?) -> Unit)?): DataLayerBuilder<RESPONSE> {
        this.onErrorCall = call
        return this
    }

    fun addOnFetchErrorFromBody(call: ((String?) -> String?) ?): DataLayerBuilder<RESPONSE> {
        this.onFetchErrorFromBodyCall = call
        return this
    }

    abstract fun run()





}