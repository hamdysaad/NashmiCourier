package base.shgardi.basestructure.data_layer

import android.content.Context
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.app_base.data.AddHeadersIntercepter
import base.shgardi.basestructure.app_base.data.NetworkErrorHandlerImp
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

abstract class APIConfig<T>(private val authenticate: ShgardiAuthenticate) {

    abstract fun getBaseUrl(): String
    abstract fun getApiService(): Class<T>

    open fun addOKHttpConfig(client: OkHttpClient.Builder) {
        client.connectTimeout(getTimeoutInSeconds(), TimeUnit.SECONDS)
            .writeTimeout(getTimeoutInSeconds(), TimeUnit.SECONDS)
            .readTimeout(getTimeoutInSeconds(), TimeUnit.SECONDS)
            .cache(null)
            .retryOnConnectionFailure(true)
            .dispatcher(getDispatcher())
        addChunkInterceptor(client)
        addLoggingIntercepter(client)
    }

    open fun addLoggingIntercepter(client: OkHttpClient.Builder) {
//        if (!getIsDebugBuild()) return
//        client.addInterceptor(
//            LoggingInterceptor.Builder()
//                .setLevel(Level.BASIC)
//                .log(Platform.INFO)
//                .build()
//        )


        val interceptor = HttpLoggingInterceptor()
        interceptor.level = HttpLoggingInterceptor.Level.BODY
        client.addInterceptor(interceptor)
    }

    open fun getTimeoutInSeconds(): Long {
        return 100L
    }

    private fun getDispatcher(): Dispatcher {
        val dispatcher = Dispatcher()
        dispatcher.maxRequests = getMaxRequests()
        return dispatcher

    }

    open fun getMaxRequests(): Int = 5

    open fun addChunkInterceptor(client: OkHttpClient.Builder) {
        if (getIsDebugBuild() && getContext() != null)
            client.addInterceptor(ChuckerInterceptor.Builder(getContext()!!).build())
    }

    abstract fun getContext(): Context?

    abstract fun getIsDebugBuild(): Boolean

    open fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {
        retrofitBuilder
            .addConverterFactory(GsonConverterFactory.create(getGson()))
            .addCallAdapterFactory(CoroutineCallAdapterFactory())
    }

    open fun getGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }


    open fun getErrorHandler(): NetworkErrorHandler? {
        return NetworkErrorHandlerImp()
    }


    open fun getHeaders(): HashMap<String, String>? {
        return AddHeadersIntercepter.getHeaders(authenticate)
    }

}