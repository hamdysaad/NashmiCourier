package base.shgardi.basestructure.app_base.data

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data.finance.FinanceServices
import base.shgardi.basestructure.data_layer.APIConfig
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.Retrofit
import java.util.*


open class WalletApiServiceConfig(
        private val authenticate: ShgardiAuthenticate,
       private val app: App
) : APIConfig<FinanceServices>(authenticate) {


    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {
        super.addRetrofitConfig(retrofitBuilder)
        retrofitBuilder
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addCallAdapterFactory(CoroutineCallAdapterFactory())
    }


    override fun getApiService(): Class<FinanceServices> {
        return FinanceServices::class.java
    }

    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }

    override fun getContext(): Context? {
        return app.applicationContext
    }

    override fun getIsDebugBuild(): Boolean {
        return app.getIsDebugBuild()
    }

}