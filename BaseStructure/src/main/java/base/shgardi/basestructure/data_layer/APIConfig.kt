package base.shgardi.basestructure.data_layer

import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.HashMap


abstract class APIConfig {

    abstract fun getBaseUrl() : String
    abstract fun <T> getApiService() :  Class<T>
    abstract fun getHeaders(): HashMap<String, String>?
    abstract fun getErrorHandler(): NetworkErrorHandler?
    abstract fun addOKHttpConfig(client: OkHttpClient.Builder)
    abstract fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder)

}