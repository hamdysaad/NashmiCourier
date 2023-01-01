package base.shgardi.basestructure.app_base.data

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.APIConfig

open class AppAPIConfig(
    private val app: App,
    authenticate: ShgardiAuthenticate
) : APIConfig<BaseApiService>(authenticate) {

    override fun getIsDebugBuild(): Boolean {
        return app.getIsDebugBuild()
    }

    override fun getContext(): Context? {
        return app
    }


    override fun getApiService(): Class<BaseApiService> {
        return BaseApiService::class.java
    }

    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }


}