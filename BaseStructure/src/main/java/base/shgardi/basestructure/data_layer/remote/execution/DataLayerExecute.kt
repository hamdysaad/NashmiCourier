package base.shgardi.basestructure.data_layer.remote.execution

import base.shgardi.basestructure.data_layer.*
import retrofit2.Call

abstract class DataLayerExecute<RESPONSE : BaseResponseModel?> : DataLayerExecution<Call<RESPONSE>, RESPONSE>() {


    override  fun getResult() : Resource<RESPONSE>{

        var resource: Resource<RESPONSE>

        try {
            val response = fetchData()?.execute()

            resource = if (response?.isSuccessful == true) {
                val body = response.body()
                if (body is BaseResponseModel && body.isError()) {
                    Resource.error(body.getMessageError())
                } else {
                    Resource.success(body)
                }
            } else {
                val errorBody = response?.errorBody()?.string()
                val message = onFetchErrorFromBody(errorBody)
                Resource.error(dataLayerError = ErrorString(message))
            }
        } catch (ex: Exception) {
            val errorMessage = onFetchFailure(Throwable(ex))
            resource = Resource.error(errorMessage)
        }

        return resource
    }
}